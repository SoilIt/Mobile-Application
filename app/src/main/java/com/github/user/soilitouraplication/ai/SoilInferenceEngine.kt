package com.github.user.soilitouraplication.ai

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.github.user.soilitouraplication.data.local.SettingsStore
import com.github.user.soilitouraplication.data.model.ActiveModelInfo
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.InferenceResult
import com.github.user.soilitouraplication.data.model.ModelSource
import com.github.user.soilitouraplication.data.model.SoilPrediction
import com.github.user.soilitouraplication.data.remote.SoilItNetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.exp
import kotlin.math.min

/**
 * Low-RAM Optimized Hybrid Soil AI Engine (safe even on 2 GB RAM devices).
 *
 * Performance engineering highlights:
 * - Lazy on-demand TFLite initialization (0 MB native RAM until first scan)
 * - Reusable direct ByteBuffer & pixel IntArray (eliminates 800 KB/frame GC churn)
 * - Deterministic recycling of intermediate cropped/scaled Bitmaps
 * - Adaptive CPU thread count (2 threads on <= 3 GB RAM devices)
 * - `releaseMemory()` hook wired to Application.onTrimMemory() & scanner teardown
 */
class SoilInferenceEngine(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val networkClient: SoilItNetworkClient,
    private val lowRamMode: Boolean = false
) {
    companion object {
        const val BUNDLED_MODEL_ASSET = "modelsoildetection.tflite"
        const val BUNDLED_LABELS_ASSET = "labels.txt"
        const val DEFAULT_INPUT_SIZE = 224
    }

    private val interpreterLock = Mutex()
    private var interpreter: Interpreter? = null
    private var loadedLabels: List<String> = emptyList()
    private var loadedInputSize: Int = DEFAULT_INPUT_SIZE
    private var loadedInputDataType: DataType = DataType.FLOAT32
    private var loadedVersionTag: String = "1.0.0-bundled"

    // Pre-allocated reusable buffers to eliminate per-inference heap/native churn
    private var reusableInputBuffer: ByteBuffer? = null
    private var reusablePixels: IntArray? = null

    fun activeModelDir(): File = File(context.filesDir, "models/active")
    fun activeModelFile(): File = File(activeModelDir(), "model.tflite")
    fun activeLabelsFile(): File = File(activeModelDir(), "labels.txt")

    suspend fun reloadModel(): ActiveModelInfo = withContext(Dispatchers.IO) {
        interpreterLock.withLock {
            closeInternal()
            val settings = settingsStore.current()
            val customModel = activeModelFile()
            val customLabels = activeLabelsFile()

            val threads = if (lowRamMode) 2 else Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
            val options = Interpreter.Options().apply {
                setNumThreads(threads)
                setUseXNNPACK(true)
            }

            if (customModel.exists() && customModel.length() > 1024L) {
                try {
                    val mapped = mapFile(customModel)
                    val interp = Interpreter(mapped, options)
                    val labels = if (customLabels.exists()) {
                        readLabelsFromFile(customLabels)
                    } else {
                        readLabelsFromAssets()
                    }
                    bindInterpreter(interp, labels, settings.activeModel.version)
                    return@withLock settings.activeModel.copy(
                        inputSize = loadedInputSize,
                        numClasses = labels.size
                    )
                } catch (_: Exception) {
                    closeInternal()
                }
            }

            val bundledBuffer = mapAsset(BUNDLED_MODEL_ASSET)
            val interp = Interpreter(bundledBuffer, options)
            val labels = readLabelsFromAssets()
            bindInterpreter(interp, labels, "1.0.0-bundled")
            val bundledInfo = ActiveModelInfo(
                modelName = "SoilIt MobileNetV2",
                version = "1.0.0-bundled",
                versionCode = 100,
                architecture = "MobileNetV2 (${loadedInputDataType.name} • ${labels.size} Classes)",
                source = ModelSource.BUNDLED,
                inputSize = loadedInputSize,
                numClasses = labels.size,
                sha256 = "f85dbb53e8c770ba",
                sizeBytes = 9_520_312L
            )
            if (settings.activeModel.source != ModelSource.BUNDLED) {
                settingsStore.setActiveModel(bundledInfo)
            }
            bundledInfo
        }
    }

    suspend fun classify(
        bitmap: Bitmap,
        modeOverride: InferenceMode? = null
    ): InferenceResult = withContext(Dispatchers.Default) {
        val settings = settingsStore.current()
        val mode = modeOverride ?: settings.inferenceMode

        return@withContext when (mode) {
            InferenceMode.ON_DEVICE_TFLITE -> runOnDevice(bitmap)

            InferenceMode.CLOUD_API -> {
                val start = SystemClock.elapsedRealtime()
                val jpeg = bitmapToScaledJpegBytes(bitmap, DEFAULT_INPUT_SIZE)
                val cloudResult = networkClient.classifyWithCloudApi(settings.cloudInferenceUrl, jpeg)
                val elapsed = SystemClock.elapsedRealtime() - start
                cloudResult.fold(
                    onSuccess = { payload ->
                        InferenceResult(
                            topPrediction = payload.predictions.first(),
                            allPredictions = payload.predictions,
                            engineUsed = InferenceMode.CLOUD_API,
                            modelVersion = payload.modelVersion,
                            latencyMs = elapsed
                        )
                    },
                    onFailure = { err ->
                        val fallback = runOnDevice(bitmap)
                        fallback.copy(
                            fallbackNote = "Cloud API unavailable (${err.message?.take(44)}); used On-Device TFLite."
                        )
                    }
                )
            }

            InferenceMode.HYBRID_AUTO -> {
                val edgeResult = runOnDevice(bitmap)
                if (edgeResult.topPrediction.confidence >= settings.hybridConfidenceThreshold) {
                    edgeResult.copy(engineUsed = InferenceMode.HYBRID_AUTO)
                } else {
                    val start = SystemClock.elapsedRealtime()
                    val jpeg = bitmapToScaledJpegBytes(bitmap, DEFAULT_INPUT_SIZE)
                    val cloud = networkClient.classifyWithCloudApi(settings.cloudInferenceUrl, jpeg)
                    val cloudLatency = SystemClock.elapsedRealtime() - start
                    cloud.fold(
                        onSuccess = { payload ->
                            InferenceResult(
                                topPrediction = payload.predictions.first(),
                                allPredictions = payload.predictions,
                                engineUsed = InferenceMode.CLOUD_API,
                                modelVersion = "${payload.modelVersion} (Hybrid)",
                                latencyMs = edgeResult.latencyMs + cloudLatency,
                                fallbackNote = "Verified via Cloud API (edge was ${(edgeResult.topPrediction.confidence * 100).toInt()}%)."
                            )
                        },
                        onFailure = {
                            edgeResult.copy(
                                engineUsed = InferenceMode.HYBRID_AUTO,
                                fallbackNote = "Offline — completed with On-Device TFLite."
                            )
                        }
                    )
                }
            }
        }
    }

    suspend fun classifyLiveFrame(bitmap: Bitmap): InferenceResult = withContext(Dispatchers.Default) {
        runOnDevice(bitmap)
    }

    /**
     * Releases TFLite Interpreter + XNNPACK native buffers + reusable byte buffers immediately.
     */
    suspend fun releaseMemory() {
        interpreterLock.withLock {
            closeInternal()
        }
    }

    private suspend fun runOnDevice(bitmap: Bitmap): InferenceResult {
        if (interpreter == null) {
            reloadModel()
        }
        return interpreterLock.withLock {
            val interp = interpreter ?: error("TFLite interpreter unavailable")
            val start = SystemClock.elapsedRealtime()

            val prepared = centerCropAndScale(bitmap, loadedInputSize)
            val inputBuffer = try {
                fillInputBuffer(prepared, loadedInputSize, loadedInputDataType)
            } finally {
                if (prepared !== bitmap) prepared.recycle()
            }

            val outputShape = interp.getOutputTensor(0).shape()
            val numClasses = outputShape.lastOrNull() ?: loadedLabels.size
            val outputType = interp.getOutputTensor(0).dataType()

            val scores = FloatArray(numClasses)
            if (outputType == DataType.UINT8) {
                val rawOut = Array(1) { ByteArray(numClasses) }
                interp.run(inputBuffer, rawOut)
                for (i in 0 until numClasses) {
                    scores[i] = (rawOut[0][i].toInt() and 0xFF) / 255.0f
                }
            } else {
                val rawOut = Array(1) { FloatArray(numClasses) }
                interp.run(inputBuffer, rawOut)
                rawOut[0].copyInto(scores)
            }

            val normalizedScores = normalizeProbabilities(scores)
            val predictions = normalizedScores.indices.map { idx ->
                val rawLabel = loadedLabels.getOrNull(idx)?.trim()?.lowercase() ?: "class_$idx"
                SoilPrediction(
                    soilKey = rawLabel,
                    confidence = normalizedScores[idx].coerceIn(0f, 1f)
                )
            }.sortedByDescending { it.confidence }

            val elapsed = SystemClock.elapsedRealtime() - start
            InferenceResult(
                topPrediction = predictions.first(),
                allPredictions = predictions,
                engineUsed = InferenceMode.ON_DEVICE_TFLITE,
                modelVersion = loadedVersionTag,
                latencyMs = elapsed
            )
        }
    }

    private fun bindInterpreter(interp: Interpreter, labels: List<String>, versionTag: String) {
        val inputTensor = interp.getInputTensor(0)
        val shape = inputTensor.shape()
        loadedInputSize = if (shape.size >= 3 && shape[1] > 0) shape[1] else DEFAULT_INPUT_SIZE
        loadedInputDataType = inputTensor.dataType()
        loadedLabels = labels
        loadedVersionTag = versionTag
        interpreter = interp
        // Reset reusable buffers to match new tensor dimensions
        reusableInputBuffer = null
        reusablePixels = null
    }

    private fun centerCropAndScale(source: Bitmap, targetSize: Int): Bitmap {
        val dim = min(source.width, source.height)
        val xOffset = (source.width - dim) / 2
        val yOffset = (source.height - dim) / 2
        val needsCrop = source.width != source.height
        val square = if (needsCrop) {
            Bitmap.createBitmap(source, xOffset, yOffset, dim, dim)
        } else {
            source
        }
        return if (square.width == targetSize && square.height == targetSize) {
            square
        } else {
            val scaled = Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
            if (square !== source) square.recycle()
            scaled
        }
    }

    private fun fillInputBuffer(
        bitmap: Bitmap,
        inputSize: Int,
        dataType: DataType
    ): ByteBuffer {
        val bytesPerChannel = if (dataType == DataType.UINT8) 1 else 4
        val requiredBytes = bytesPerChannel * inputSize * inputSize * 3
        val buffer = reusableInputBuffer?.takeIf { it.capacity() == requiredBytes }
            ?: ByteBuffer.allocateDirect(requiredBytes).order(ByteOrder.nativeOrder()).also {
                reusableInputBuffer = it
            }
        buffer.rewind()

        val pixelCount = inputSize * inputSize
        val pixels = reusablePixels?.takeIf { it.size == pixelCount }
            ?: IntArray(pixelCount).also { reusablePixels = it }
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        if (dataType == DataType.UINT8) {
            for (i in 0 until pixelCount) {
                val p = pixels[i]
                buffer.put(((p shr 16) and 0xFF).toByte())
                buffer.put(((p shr 8) and 0xFF).toByte())
                buffer.put((p and 0xFF).toByte())
            }
        } else {
            val inv255 = 1f / 255f
            for (i in 0 until pixelCount) {
                val p = pixels[i]
                buffer.putFloat(((p shr 16) and 0xFF) * inv255)
                buffer.putFloat(((p shr 8) and 0xFF) * inv255)
                buffer.putFloat((p and 0xFF) * inv255)
            }
        }
        buffer.rewind()
        return buffer
    }

    private fun normalizeProbabilities(raw: FloatArray): FloatArray {
        val sum = raw.sum()
        val hasNegative = raw.any { it < 0f }
        if (!hasNegative && sum in 0.95f..1.05f) return raw
        val maxVal = raw.maxOrNull() ?: 0f
        val exps = FloatArray(raw.size) { exp((raw[it] - maxVal).toDouble()).toFloat() }
        val expSum = exps.sum().coerceAtLeast(1e-6f)
        return FloatArray(raw.size) { exps[it] / expSum }
    }

    private fun bitmapToScaledJpegBytes(bitmap: Bitmap, size: Int): ByteArray {
        val scaled = centerCropAndScale(bitmap, size)
        return try {
            ByteArrayOutputStream().use { stream ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, stream)
                stream.toByteArray()
            }
        } finally {
            if (scaled !== bitmap) scaled.recycle()
        }
    }

    private fun mapAsset(assetPath: String): MappedByteBuffer {
        val fd = context.assets.openFd(assetPath)
        FileInputStream(fd.fileDescriptor).use { input ->
            return input.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
        }
    }

    private fun mapFile(file: File): MappedByteBuffer {
        FileInputStream(file).use { input ->
            return input.channel.map(FileChannel.MapMode.READ_ONLY, 0, file.length())
        }
    }

    private fun readLabelsFromAssets(): List<String> =
        context.assets.open(BUNDLED_LABELS_ASSET).bufferedReader().useLines { lines ->
            lines.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toList()
        }

    private fun readLabelsFromFile(file: File): List<String> =
        file.bufferedReader().useLines { lines ->
            lines.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toList()
        }

    private fun closeInternal() {
        runCatching { interpreter?.close() }
        interpreter = null
        reusableInputBuffer = null
        reusablePixels = null
    }
}
