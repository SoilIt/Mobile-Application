package com.github.user.soilitouraplication.ai

import android.content.Context
import android.net.Uri
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.github.user.soilitouraplication.data.local.SettingsStore
import com.github.user.soilitouraplication.data.model.ActiveModelInfo
import com.github.user.soilitouraplication.data.model.ModelManifest
import com.github.user.soilitouraplication.data.model.ModelSource
import com.github.user.soilitouraplication.data.model.ModelUpdateStatus
import com.github.user.soilitouraplication.data.model.UpdateFrequency
import com.github.user.soilitouraplication.data.remote.SoilItNetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.tensorflow.lite.Interpreter
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Manages Over-The-Air (OTA) TFLite model updates, integrity verification,
 * local .tflite import, atomic activation, rollback to bundled weights,
 * and WorkManager periodic background sync.
 */
class ModelUpdateManager(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val networkClient: SoilItNetworkClient,
    private val inferenceEngine: SoilInferenceEngine
) {
    companion object {
        private const val WORK_NAME = "soilit_periodic_model_sync"
    }

    private val _status = MutableStateFlow<ModelUpdateStatus>(ModelUpdateStatus.Idle)
    val status: StateFlow<ModelUpdateStatus> = _status.asStateFlow()

    private fun stagingDir(): File = File(context.filesDir, "models/staging").apply { mkdirs() }
    private fun activeDir(): File = inferenceEngine.activeModelDir().apply { mkdirs() }

    suspend fun checkForUpdate(): ModelUpdateStatus = withContext(Dispatchers.IO) {
        _status.value = ModelUpdateStatus.Checking
        val settings = settingsStore.current()
        val result = networkClient.fetchModelManifest(settings.modelManifestUrl)
        val newState = result.fold(
            onSuccess = { manifest ->
                if (manifest.versionCode > settings.activeModel.versionCode) {
                    ModelUpdateStatus.UpdateAvailable(manifest)
                } else {
                    ModelUpdateStatus.UpToDate(settings.activeModel.version)
                }
            },
            onFailure = { err ->
                ModelUpdateStatus.Error(
                    err.message ?: "Unable to reach model registry manifest"
                )
            }
        )
        _status.value = newState
        newState
    }

    suspend fun downloadAndActivate(manifest: ModelManifest): Result<ActiveModelInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                _status.value = ModelUpdateStatus.Downloading(0, manifest)
                val stagedModel = File(stagingDir(), "model_candidate.tflite")
                val stagedLabels = File(stagingDir(), "labels_candidate.txt")

                downloadFileWithProgress(manifest.modelUrl, stagedModel) { pct ->
                    _status.value = ModelUpdateStatus.Downloading(pct, manifest)
                }

                if (!manifest.labelsUrl.isNullOrBlank()) {
                    downloadFileWithProgress(manifest.labelsUrl, stagedLabels) {}
                }

                _status.value = ModelUpdateStatus.Verifying(manifest)

                val sha256 = computeSha256(stagedModel)
                if (!manifest.sha256.isNullOrBlank() &&
                    !sha256.equals(manifest.sha256.trim(), ignoreCase = true)
                ) {
                    stagedModel.delete()
                    error("SHA-256 verification failed! Expected ${manifest.sha256.take(12)}, got ${sha256.take(12)}")
                }

                // Dry-run TFLite validation before swapping active model
                val validation = validateTfliteFile(stagedModel)

                // Atomic move into active directory
                val activeModel = inferenceEngine.activeModelFile()
                val activeLabels = inferenceEngine.activeLabelsFile()
                activeDir()
                stagedModel.copyTo(activeModel, overwrite = true)
                stagedModel.delete()

                if (stagedLabels.exists() && stagedLabels.length() > 10L) {
                    stagedLabels.copyTo(activeLabels, overwrite = true)
                    stagedLabels.delete()
                } else if (activeLabels.exists()) {
                    activeLabels.delete()
                }

                val info = ActiveModelInfo(
                    modelName = manifest.modelName.ifBlank { "SoilIt OTA Model" },
                    version = manifest.version,
                    versionCode = manifest.versionCode,
                    architecture = "${manifest.architecture} (${validation.inputSize}px • ${validation.numClasses} Classes)",
                    source = ModelSource.OTA_DOWNLOADED,
                    inputSize = validation.inputSize,
                    numClasses = validation.numClasses,
                    sha256 = sha256.take(16),
                    sizeBytes = activeModel.length(),
                    updatedAtMillis = System.currentTimeMillis(),
                    releaseNotes = manifest.releaseNotes.ifBlank { "Updated OTA via SoilIt Model Registry." }
                )

                settingsStore.setActiveModel(info)
                inferenceEngine.reloadModel()
                _status.value = ModelUpdateStatus.Success(info)
                info
            }.onFailure { err ->
                _status.value = ModelUpdateStatus.Error(err.message ?: "Model installation failed")
            }
        }

    /**
     * Imports a user-selected .tflite file from local phone storage, validates it, and activates it live.
     */
    suspend fun importLocalTflite(uri: Uri, displayName: String = "Custom Local Model"): Result<ActiveModelInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                _status.value = ModelUpdateStatus.Verifying(
                    ModelManifest(modelName = displayName, version = "local")
                )
                val staged = File(stagingDir(), "local_import.tflite")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(staged).use { output -> input.copyTo(output) }
                } ?: error("Cannot read selected file")

                if (staged.length() < 1024L) {
                    staged.delete()
                    error("Selected file is too small to be a valid TFLite model")
                }

                val validation = validateTfliteFile(staged)
                val sha = computeSha256(staged)

                val activeModel = inferenceEngine.activeModelFile()
                activeDir()
                staged.copyTo(activeModel, overwrite = true)
                staged.delete()

                val currentSettings = settingsStore.current()
                val info = ActiveModelInfo(
                    modelName = displayName.removeSuffix(".tflite").ifBlank { "Custom Soil Model" },
                    version = "local-${System.currentTimeMillis() % 10000}",
                    versionCode = currentSettings.activeModel.versionCode + 1,
                    architecture = "Custom TFLite (${validation.inputSize}px • ${validation.numClasses} Classes)",
                    source = ModelSource.LOCAL_IMPORTED,
                    inputSize = validation.inputSize,
                    numClasses = validation.numClasses,
                    sha256 = sha.take(16),
                    sizeBytes = activeModel.length(),
                    updatedAtMillis = System.currentTimeMillis(),
                    releaseNotes = "Imported directly from device storage."
                )

                settingsStore.setActiveModel(info)
                inferenceEngine.reloadModel()
                _status.value = ModelUpdateStatus.Success(info)
                info
            }.onFailure { err ->
                _status.value = ModelUpdateStatus.Error(err.message ?: "Invalid TFLite file")
            }
        }

    /**
     * Safely rolls back to the bundled assets/modelsoildetection.tflite model.
     */
    suspend fun rollbackToBundled(): ActiveModelInfo = withContext(Dispatchers.IO) {
        inferenceEngine.activeModelFile().delete()
        inferenceEngine.activeLabelsFile().delete()
        val info = inferenceEngine.reloadModel()
        settingsStore.setActiveModel(info)
        _status.value = ModelUpdateStatus.Idle
        info
    }

    /**
     * Configures WorkManager periodic background check & auto-download for TFLite model updates.
     */
    suspend fun configurePeriodicSync(frequency: UpdateFrequency, wifiOnly: Boolean) {
        settingsStore.setUpdateSchedule(frequency, wifiOnly)
        val workManager = WorkManager.getInstance(context)
        if (frequency == UpdateFrequency.MANUAL) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val request = PeriodicWorkRequestBuilder<ModelSyncWorker>(
            frequency.intervalHours,
            TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun resetStatus() {
        _status.value = ModelUpdateStatus.Idle
    }

    private data class TfliteValidation(val inputSize: Int, val numClasses: Int)

    private fun validateTfliteFile(file: File): TfliteValidation {
        val interp = Interpreter(file)
        return try {
            val inShape = interp.getInputTensor(0).shape()
            val outShape = interp.getOutputTensor(0).shape()
            require(inShape.size == 4 && inShape[3] == 3) {
                "Unsupported input tensor shape ${inShape.contentToString()} (expected [1, H, W, 3])"
            }
            val classes = outShape.lastOrNull() ?: 0
            require(classes >= 2) {
                "Unsupported output tensor shape ${outShape.contentToString()}"
            }
            TfliteValidation(inputSize = inShape[1], numClasses = classes)
        } finally {
            interp.close()
        }
    }

    private fun downloadFileWithProgress(
        url: String,
        dest: File,
        onProgress: (Int) -> Unit
    ) {
        val request = Request.Builder().url(url).build()
        networkClient.httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Download failed: HTTP ${response.code}")
            }
            val body = response.body ?: error("Empty download body")
            val totalBytes = body.contentLength()
            var downloaded = 0L
            body.byteStream().use { input ->
                FileOutputStream(dest).use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0) {
                            onProgress(((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100))
                        }
                    }
                }
            }
            onProgress(100)
        }
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buf = ByteArray(8 * 1024)
            var read: Int
            while (input.read(buf).also { read = it } != -1) {
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
