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
import kotlin.math.min

/**
 * Production-grade Hybrid Soil AI Inference Engine.
 *
 * Supports:
 * 1) ON_DEVICE_TFLITE: Ultra-fast offline MobileNetV2 inference using either:
 *    - Dynamically downloaded/imported model in filesDir/models/active/model.tflite
 *    - Or bundled fallback assets/modelsoildetection.tflite
 * 2) CLOUD_API: Sends compressed soil JPEG to configurable ML REST API.
 * 3) HYBRID_AUTO: Runs on-device TFLite first; if confidence < configured threshold and online,
 *    verifies/enhances using Cloud API with seamless offline fallback.
 */
class SoilInferenceEngine(
    private val context: Context,
    private val settingsStore: SettingsStore,
    private val networkClient: SoilItNetworkClient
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

    fun activeModelDir(): File = File(context.filesDir, "models/active")
    fun activeModelFile(): File = File(activeModelDir(), "model.tflite")
    fun activeLabelsFile(): File = File(activeModelDir(), "labels.txt")

    /**
     * Hot-reloads the on-device TFLite Interpreter (called on startup and immediately after OTA update or rollback).
     */
    suspend fun reloadModel(): ActiveModelInfo = withContext(Dispatchers.IO) {
        interpreterLock.withLock {
            closeInternal()
            val settings = settingsStore.current()
            val customModel = activeModelFile()
            val customLabels = activeLabelsFile()

            val options = Interpreter.Options().apply {
                setNumThreads(Runtime.getRuntime().availableProcessors().coerceIn(2, 4))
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
                    // Corrupted dynamic model -> safe automatic fallback to bundled model
                    closeInternal()
                }
            }

            // Default bundled model in assets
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

    /**
     * Classifies a soil bitmap according to the active InferenceMode (or explicit override).
     */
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
                val jpeg = bitmapToJpegBytes(centerCropAndScale(bitmap, DEFAULT_INPUT_SIZE))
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
                        // Resilient fallback to on-device TFLite so farmer is never blocked in the field!
                        val fallback = runOnDevice(bitmap)
                        fallback.copy(
                            fallbackNote = "Cloud API unavailable (${err.message?.take(48)}); used On-Device TFLite."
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
                    val jpeg = bitmapToJpegBytes(centerCropAndScale(bitmap, DEFAULT_INPUT_SIZE))
                    val cloud = networkClient.classifyWithCloudApi(settings.cloudInferenceUrl, jpeg)
                    val cloudLatency = SystemClock.elapsedRealtime() - start
                    cloud.fold(
                        onSuccess = { payload ->
                            InferenceResult(
                                topPrediction = payload.predictions.first(),
                                allPredictions = payload.predictions,
                                engineUsed = InferenceMode.CLOUD_API,
                                modelVersion = "${payload.modelVersion} (Hybrid Cloud)",
                                latencyMs = edgeResult.latencyMs + cloudLatency,
                                fallbackNote = "Low on-device confidence (${(edgeResult.topPrediction.confidence * 100).toInt()}%) verified via Cloud API."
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

    /**
     * Fast on-device preview classification for live CameraX ImageAnalysis HUD.
     */
    suspend fun classifyLiveFrame(bitmap: Bitmap): InferenceResult = withContext(Dispatchers.Default) {
        runOnDevice(bitmap)
    }

    private suspend fun runOnDevice(bitmap: Bitmap): InferenceResult {
        if (interpreter == null) {
            reloadModel()
        }
        return interpreterLock.withLock {
            val interp = interpreter ?: error("TFLite interpreter failed to initialize")
            val start = SystemClock.elapsedRealtime()

            val prepared = centerCropAndScale(bitmap, loadedInputSize)
            val inputBuffer = bitmapToInputBuffer(prepared, loadedInputSize, loadedInputDataType)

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
        val shape = inputTensor.shape() // [1, H, W, 3]
        loadedInputSize = if (shape.size >= 3 && shape[1] > 0) shape[1] else DEFAULT_INPUT_SIZE
        loadedInputDataType = inputTensor.dataType()
        loadedLabels = labels
        loadedVersionTag = versionTag
        interpreter = interp
    }

    private fun centerCropAndScale(source: Bitmap, targetSize: Int): Bitmap {
        val dim = min(source.width, source.height)
        val xOffset = (source.width - dim) / 2
        val yOffset = (source.height - dim) / 2
        val square = Bitmap.createBitmap(source, xOffset, yOffset, dim, dim)
        return if (square.width == targetSize && square.height == targetSize) {
            square
        } else {
            Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
        }
    }

    private fun bitmapToInputBuffer(
        bitmap: Bitmap,
        inputSize: Int,
        dataType: DataType
    ): ByteBuffer {
        val bytesPerChannel = if (dataType == DataType.UINT8) 1 else 4
        val buffer = ByteBuffer.allocateDirect(bytesPerChannel * inputSize * inputSize * 3)
        buffer.order(ByteOrder.nativeOrder())
        val pixels = IntArray(inputSize * inputSize)
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        if (dataType == DataType.UINT8) {
            for (pixel in pixels) {
                buffer.put(((pixel shr 16) and 0xFF).toByte())
                buffer.put(((pixel shr 8) and 0xFF).toByte())
                buffer.put((pixel and 0xFF).toByte())
            }
        } else {
            for (pixel in pixels) {
                buffer.putFloat(((pixel shr 16) and 0xFF) / 255.0f)
                buffer.putFloat(((pixel shr 8) and 0xFF) / 255.0f)
                buffer.putFloat((pixel and 0xFF) / 255.0f)
            }
        }
        buffer.rewind()
        return buffer
    }

    private fun normalizeProbabilities(raw: FloatArray): FloatArray {
        val sum = raw.sum()
        val hasNegative = raw.any { it < 0f }
        if (!hasNegative && sum in 0.95f..1.05f) return raw
        // Apply numerically stable softmax if model outputs raw logits
        val maxVal = raw.maxOrNull() ?: 0f
        val exps = FloatArray(raw.size) { kotlin.math.exp((raw[it] - maxVal).toDouble()).toFloat() }
        val expSum = exps.sum().coerceAtLeast(1e-6f)
        return FloatArray(raw.size) { exps[it] / expSum }
    }

    private fun bitmapToJpegBytes(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        return stream.toByteArray()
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
    }

    suspend fun close() {
        interpreterLock.withLock { closeInternal() }
    }
}
