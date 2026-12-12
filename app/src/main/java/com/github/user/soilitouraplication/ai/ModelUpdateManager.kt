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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.tensorflow.lite.Interpreter
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Manages Over-The-Air (OTA) TFLite model updates, single-pass SHA-256 integrity verification,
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
        private const val STREAM_BUFFER_BYTES = 8 * 1024 // Fixed 8 KB streaming buffer
        private const val MIN_VALID_MODEL_BYTES = 1024L
        private val HEX_CHARS = "0123456789abcdef".toCharArray()
    }

    private val _status = MutableStateFlow<ModelUpdateStatus>(ModelUpdateStatus.Idle)
    val status: StateFlow<ModelUpdateStatus> = _status.asStateFlow()

    private fun stagingDir(): File = File(context.filesDir, "models/staging").apply { mkdirs() }
    private fun activeDir(): File = inferenceEngine.activeModelDir().apply { mkdirs() }

    suspend fun checkForUpdate(): ModelUpdateStatus = withContext(Dispatchers.IO) {
        _status.value = ModelUpdateStatus.Checking
        val settings = settingsStore.current()
        if (settings.modelManifestUrl.isBlank()) {
            val state = ModelUpdateStatus.Error("Model manifest URL is not configured")
            _status.value = state
            return@withContext state
        }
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
            val stageDir = stagingDir()
            val stagedModel = File(stageDir, "model_candidate.tflite")
            val stagedLabels = File(stageDir, "labels_candidate.txt")
            try {
                _status.value = ModelUpdateStatus.Downloading(0, manifest)

                // Single-pass 8 KB streaming download + SHA-256 digest (halves disk I/O)
                val sha256 = downloadFileWithSha256(
                    url = manifest.modelUrl,
                    dest = stagedModel,
                    computeDigest = true
                ) { pct ->
                    _status.value = ModelUpdateStatus.Downloading(pct, manifest)
                }

                if (stagedModel.length() < MIN_VALID_MODEL_BYTES) {
                    error("Downloaded model file is empty or corrupted")
                }

                if (!manifest.labelsUrl.isNullOrBlank()) {
                    downloadFileWithSha256(
                        url = manifest.labelsUrl,
                        dest = stagedLabels,
                        computeDigest = false
                    ) {}
                }

                _status.value = ModelUpdateStatus.Verifying(manifest)

                if (!manifest.sha256.isNullOrBlank() &&
                    !sha256.equals(manifest.sha256.trim(), ignoreCase = true)
                ) {
                    error("SHA-256 verification failed! Expected ${manifest.sha256.take(12)}, got ${sha256.take(12)}")
                }

                // Dry-run TFLite validation before swapping active model
                val validation = validateTfliteFile(stagedModel)

                // Atomic rename/move into active directory (zero extra storage duplication)
                val activeModel = inferenceEngine.activeModelFile()
                val activeLabels = inferenceEngine.activeLabelsFile()
                activeDir()
                moveAtomically(stagedModel, activeModel)

                if (stagedLabels.exists() && stagedLabels.length() > 10L) {
                    moveAtomically(stagedLabels, activeLabels)
                } else if (activeLabels.exists()) {
                    activeLabels.deleteQuietly()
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
                Result.success(info)
            } catch (ce: CancellationException) {
                _status.value = ModelUpdateStatus.Idle
                throw ce
            } catch (t: Throwable) {
                _status.value = ModelUpdateStatus.Error(t.message ?: "Model installation failed")
                Result.failure(t)
            } finally {
                stagedModel.deleteQuietly()
                stagedLabels.deleteQuietly()
            }
        }

    /**
     * Imports a user-selected .tflite file from local phone storage, validates it, and activates it live.
     */
    suspend fun importLocalTflite(uri: Uri, displayName: String = "Custom Local Model"): Result<ActiveModelInfo> =
        withContext(Dispatchers.IO) {
            val staged = File(stagingDir(), "local_import.tflite")
            try {
                _status.value = ModelUpdateStatus.Verifying(
                    ModelManifest(modelName = displayName, version = "local")
                )
                val sha = context.contentResolver.openInputStream(uri)?.use { input ->
                    copyStreamWithSha256(input, staged)
                } ?: error("Cannot read selected file")

                if (staged.length() < MIN_VALID_MODEL_BYTES) {
                    error("Selected file is too small to be a valid TFLite model")
                }

                val validation = validateTfliteFile(staged)

                val activeModel = inferenceEngine.activeModelFile()
                activeDir()
                moveAtomically(staged, activeModel)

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
                Result.success(info)
            } catch (ce: CancellationException) {
                _status.value = ModelUpdateStatus.Idle
                throw ce
            } catch (t: Throwable) {
                _status.value = ModelUpdateStatus.Error(t.message ?: "Invalid TFLite file")
                Result.failure(t)
            } finally {
                staged.deleteQuietly()
            }
        }

    /**
     * Safely rolls back to the bundled assets/modelsoildetection.tflite model.
     */
    suspend fun rollbackToBundled(): ActiveModelInfo = withContext(Dispatchers.IO) {
        inferenceEngine.activeModelFile().deleteQuietly()
        inferenceEngine.activeLabelsFile().deleteQuietly()
        stagingDir().listFiles()?.forEach { it.deleteQuietly() }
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
            .setRequiresStorageNotLow(true)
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
        // Lightweight single-thread validation without XNNPACK avoids ~35 MB scratch spike on 2 GB RAM devices
        val options = Interpreter.Options().apply {
            setNumThreads(1)
            setUseXNNPACK(false)
        }
        val interp = Interpreter(file, options)
        return try {
            val inShape = interp.getInputTensor(0).shape()
            val outShape = interp.getOutputTensor(0).shape()
            require(inShape.size == 4 && inShape[1] > 0 && inShape[2] > 0 && inShape[3] == 3) {
                "Unsupported input tensor shape ${inShape.contentToString()} (expected [1, H, W, 3])"
            }
            val classes = outShape.lastOrNull() ?: 0
            require(classes >= 2) {
                "Unsupported output tensor shape ${outShape.contentToString()}"
            }
            TfliteValidation(inputSize = inShape[1], numClasses = classes)
        } finally {
            runCatching { interp.close() }
        }
    }

    private suspend fun downloadFileWithSha256(
        url: String,
        dest: File,
        computeDigest: Boolean,
        onProgress: (Int) -> Unit
    ): String {
        val request = Request.Builder().url(url).build()
        networkClient.httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Download failed: HTTP ${response.code}")
            }
            val body = response.body ?: error("Empty download body")
            val totalBytes = body.contentLength()
            val digest = if (computeDigest) MessageDigest.getInstance("SHA-256") else null
            var downloaded = 0L
            var lastReportedPct = -1

            body.byteStream().use { input ->
                FileOutputStream(dest).use { output ->
                    val buffer = ByteArray(STREAM_BUFFER_BYTES)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        currentCoroutineContext().ensureActive()
                        output.write(buffer, 0, read)
                        digest?.update(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastReportedPct) {
                                lastReportedPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                    output.flush()
                }
            }
            if (lastReportedPct < 100) onProgress(100)
            return digest?.let { bytesToHex(it.digest()) }.orEmpty()
        }
    }

    private suspend fun copyStreamWithSha256(input: InputStream, dest: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileOutputStream(dest).use { output ->
            val buffer = ByteArray(STREAM_BUFFER_BYTES)
            var read: Int
            while (input.read(buffer).also { read = it } != -1) {
                currentCoroutineContext().ensureActive()
                output.write(buffer, 0, read)
                digest.update(buffer, 0, read)
            }
            output.flush()
        }
        return bytesToHex(digest.digest())
    }

    private fun moveAtomically(source: File, target: File) {
        target.parentFile?.mkdirs()
        if (source.renameTo(target)) return
        FileInputStream(source).use { input ->
            FileOutputStream(target).use { output ->
                val buffer = ByteArray(STREAM_BUFFER_BYTES)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    output.write(buffer, 0, read)
                }
                output.flush()
            }
        }
        source.deleteQuietly()
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val out = CharArray(bytes.size * 2)
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            out[i * 2] = HEX_CHARS[v ushr 4]
            out[i * 2 + 1] = HEX_CHARS[v and 0x0F]
        }
        return String(out)
    }

    private fun File.deleteQuietly() {
        runCatching { if (exists()) delete() }
    }
}
