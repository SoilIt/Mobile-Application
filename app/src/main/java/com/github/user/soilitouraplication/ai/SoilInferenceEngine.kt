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
import java.nio.FloatBuffer
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.exp
import kotlin.math.min

/**
 * Low-RAM Optimized Hybrid Soil AI Engine (safe even on 2 GB RAM devices).
 *
 * Performance engineering highlights:
 * - Lazy on-demand TFLite initialization (0 MB native RAM until first scan)
 * - Reusable direct ByteBuffer, FloatBuffer view, pixel IntArray & output score buffers
 *   (zero intermediate array allocations per live camera frame)
 * - In-place numerically stable softmax normalization
 * - Non-blocking `tryLock()` live-frame gate that drops frames gracefully under CPU load
 * - Deterministic `try/finally` recycling of intermediate cropped/scaled Bitmaps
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
        private const val CLOUD_JPEG_INITIAL_CAPACITY = 32 * 1024
        private val FLOAT_LUT: FloatArray = FloatArray(256) { it / 255f }
    }

    private val interpreterLock = Mutex()
    private var interpreter: Interpreter? = null
    private var loadedLabels: List<String> = emptyList()
    private var loadedInputSize: Int = DEFAULT_INPUT_SIZE
    private var loadedInputDataType: DataType = DataType.FLOAT32
    private var loadedOutputClasses: Int = 0
    private var loadedOutputDataType: DataType = DataType.FLOAT32
    private var loadedVersionTag: String = "1.0.0-bundled"

    // Pre-allocated reusable buffers to eliminate per-inference heap & native GC churn.
    // All cleared in closeInternal() / releaseMemory() so idle footprint drops to ~0 MB.
    private var reusableInputBuffer: ByteBuffer? = null
    private var reusableInputFloatView: FloatBuffer? = null
    private var reusablePixels: IntArray? = null
    private var reusableOutputScores: FloatArray? = null
    private var reusableFloatOutput: Array<FloatArray>? = null
    private var reusableByteOutput: Array<ByteArray>? = null

    @Volatile
    private var lastLiveResult: InferenceResult? = null

    fun activeModelDir(): File = File(context.filesDir, "models/active")
    fun activeModelFile(): File = File(activeModelDir(), "model.tflite")
    fun activeLabelsFile(): File = File(activeModelDir(), "labels.txt")

    suspend fun reloadModel(): ActiveModelInfo = withContext(Dispatchers.IO) {
        interpreterLock.withLock {
            reloadModelLocked()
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

    /**
     * Classifies a live camera preview frame without queuing coroutines when CPU is saturated.
     * Uses non-blocking `tryLock()` so busy frames drop gracefully on 2 GB RAM devices.
     */
    suspend fun classifyLiveFrame(bitmap: Bitmap): InferenceResult = withContext(Dispatchers.Default) {
        if (bitmap.isRecycled) {
            return@withContext lastLiveResult
                ?: throw IllegalStateException("Live frame bitmap already recycled")
        }
        if (!interpreterLock.tryLock()) {
            return@withContext lastLiveResult
                ?: throw IllegalStateException("Inference engine busy; live frame dropped")
        }
        try {
            if (interpreter == null) {
                withContext(Dispatchers.IO) { reloadModelLocked() }
            }
            val result = runOnDeviceLocked(bitmap)
            lastLiveResult = result
            result
        } finally {
            interpreterLock.unlock()
        }
    }

    /**
     * Releases TFLite Interpreter + XNNPACK native buffers + reusable byte/pixel/score buffers immediately.
     */
    suspend fun releaseMemory() {
        interpreterLock.withLock {
            closeInternal()
        }
    }

    private suspend fun runOnDevice(bitmap: Bitmap): InferenceResult = interpreterLock.withLock {
        if (interpreter == null) {
            withContext(Dispatchers.IO) { reloadModelLocked() }
        }
        runOnDeviceLocked(bitmap)
    }

    private fun runOnDeviceLocked(bitmap: Bitmap): InferenceResult {
        val interp = interpreter ?: error("TFLite interpreter unavailable")
        val start = SystemClock.elapsedRealtime()

        val prepared = centerCropAndScale(bitmap, loadedInputSize)
        val inputBuffer = try {
            fillInputBuffer(prepared, loadedInputSize, loadedInputDataType)
        } finally {
            if (prepared !== bitmap && !prepared.isRecycled) prepared.recycle()
        }

        val numClasses = loadedOutputClasses
        val scores = reusableOutputScores?.takeIf { it.size == numClasses }
            ?: FloatArray(numClasses).also {
                reusableOutputScores = it
                reusableFloatOutput = arrayOf(it)
            }

        if (loadedOutputDataType == DataType.UINT8) {
            val byteOut = reusableByteOutput?.takeIf { it[0].size == numClasses }
                ?: arrayOf(ByteArray(numClasses)).also { reusableByteOutput = it }
            interp.run(inputBuffer, byteOut)
            val rawBytes = byteOut[0]
            val lut = FLOAT_LUT
            for (i in 0 until numClasses) {
                scores[i] = lut[rawBytes[i].toInt() and 0xFF]
            }
        } else {
            val floatOut = reusableFloatOutput?.takeIf { it[0] === scores }
                ?: arrayOf(scores).also { reusableFloatOutput = it }
            interp.run(inputBuffer, floatOut)
        }

        normalizeProbabilitiesInPlace(scores)

        val predictions = ArrayList<SoilPrediction>(numClasses)
        for (idx in 0 until numClasses) {
            predictions.add(
                SoilPrediction(
                    soilKey = loadedLabels[idx],
                    confidence = scores[idx].coerceIn(0f, 1f)
                )
            )
        }
        predictions.sortByDescending { it.confidence }

        val elapsed = SystemClock.elapsedRealtime() - start
        return InferenceResult(
            topPrediction = predictions.first(),
            allPredictions = predictions,
            engineUsed = InferenceMode.ON_DEVICE_TFLITE,
            modelVersion = loadedVersionTag,
            latencyMs = elapsed
        )
    }

    private suspend fun reloadModelLocked(): ActiveModelInfo {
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
            var customInterp: Interpreter? = null
            try {
                val mapped = mapFile(customModel)
                customInterp = Interpreter(mapped, options)
                val labels = if (customLabels.exists()) {
                    readLabelsFromFile(customLabels)
                } else {
                    readLabelsFromAssets()
                }
                bindInterpreter(customInterp, labels, settings.activeModel.version)
                customInterp = null
                return settings.activeModel.copy(
                    inputSize = loadedInputSize,
                    numClasses = loadedOutputClasses
                )
            } catch (_: Exception) {
                runCatching { customInterp?.close() }
                closeInternal()
            }
        }

        var bundledInterp: Interpreter? = null
        try {
            val bundledBuffer = mapAsset(BUNDLED_MODEL_ASSET)
            bundledInterp = Interpreter(bundledBuffer, options)
            val labels = readLabelsFromAssets()
            bindInterpreter(bundledInterp, labels, "1.0.0-bundled")
            bundledInterp = null
        } catch (t: Throwable) {
            runCatching { bundledInterp?.close() }
            closeInternal()
            throw t
        }

        val bundledInfo = ActiveModelInfo(
            modelName = "SoilIt MobileNetV2",
            version = "1.0.0-bundled",
            versionCode = 100,
            architecture = "MobileNetV2 (${loadedInputDataType.name} • $loadedOutputClasses Classes)",
            source = ModelSource.BUNDLED,
            inputSize = loadedInputSize,
            numClasses = loadedOutputClasses,
            sha256 = "f85dbb53e8c770ba",
            sizeBytes = 9_520_312L
        )
        if (settings.activeModel.source != ModelSource.BUNDLED) {
            settingsStore.setActiveModel(bundledInfo)
        }
        return bundledInfo
    }

    private fun bindInterpreter(interp: Interpreter, labels: List<String>, versionTag: String) {
        val inputTensor = interp.getInputTensor(0)
        val shape = inputTensor.shape()
        val outputTensor = interp.getOutputTensor(0)
        val outputShape = outputTensor.shape()

        loadedInputSize = if (shape.size >= 3 && shape[1] > 0) shape[1] else DEFAULT_INPUT_SIZE
        loadedInputDataType = inputTensor.dataType()
        loadedOutputDataType = outputTensor.dataType()
        val numClasses = outputShape.lastOrNull()?.takeIf { it > 0 } ?: labels.size.coerceAtLeast(1)
        loadedOutputClasses = numClasses
        loadedLabels = List(numClasses) { idx ->
            labels.getOrNull(idx)?.trim()?.lowercase()?.ifEmpty { "class_$idx" } ?: "class_$idx"
        }
        loadedVersionTag = versionTag
        interpreter = interp

        // Reset reusable buffers so dimensions match the newly bound model tensors
        reusableInputBuffer = null
        reusableInputFloatView = null
        reusablePixels = null
        reusableOutputScores = null
        reusableFloatOutput = null
        reusableByteOutput = null
        lastLiveResult = null
    }

    private fun centerCropAndScale(source: Bitmap, targetSize: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width == targetSize && height == targetSize) return source

        val dim = min(width, height)
        val square = if (width != height) {
            val xOffset = (width - dim) / 2
            val yOffset = (height - dim) / 2
            Bitmap.createBitmap(source, xOffset, yOffset, dim, dim)
        } else {
            source
        }

        if (square.width == targetSize && square.height == targetSize) {
            return square
        }

        var scaled: Bitmap? = null
        return try {
            scaled = Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
            scaled
        } finally {
            if (square !== source && square !== scaled && !square.isRecycled) {
                square.recycle()
            }
        }
    }

    private fun fillInputBuffer(
        bitmap: Bitmap,
        inputSize: Int,
        dataType: DataType
    ): ByteBuffer {
        val isUint8 = dataType == DataType.UINT8
        val bytesPerChannel = if (isUint8) 1 else 4
        val requiredBytes = bytesPerChannel * inputSize * inputSize * 3
        val buffer = reusableInputBuffer?.takeIf { it.capacity() == requiredBytes }
            ?: ByteBuffer.allocateDirect(requiredBytes).order(ByteOrder.nativeOrder()).also {
                reusableInputBuffer = it
                reusableInputFloatView = if (isUint8) null else it.asFloatBuffer()
            }
        buffer.clear()

        val pixelCount = inputSize * inputSize
        val pixels = reusablePixels?.takeIf { it.size == pixelCount }
            ?: IntArray(pixelCount).also { reusablePixels = it }
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)

        if (isUint8) {
            for (i in 0 until pixelCount) {
                val p = pixels[i]
                buffer.put(((p shr 16) and 0xFF).toByte())
                buffer.put(((p shr 8) and 0xFF).toByte())
                buffer.put((p and 0xFF).toByte())
            }
        } else {
            val floatView = reusableInputFloatView ?: buffer.asFloatBuffer().also {
                reusableInputFloatView = it
            }
            floatView.clear()
            val lut = FLOAT_LUT
            for (i in 0 until pixelCount) {
                val p = pixels[i]
                floatView.put(lut[(p shr 16) and 0xFF])
                floatView.put(lut[(p shr 8) and 0xFF])
                floatView.put(lut[p and 0xFF])
            }
        }
        buffer.rewind()
        return buffer
    }

    private fun normalizeProbabilitiesInPlace(scores: FloatArray) {
        val n = scores.size
        if (n == 0) return

        var sum = 0f
        var hasNegativeOrNonFinite = false
        var maxVal = Float.NEGATIVE_INFINITY
        for (i in 0 until n) {
            val v = scores[i]
            if (!v.isFinite()) {
                hasNegativeOrNonFinite = true
                scores[i] = 0f
            } else {
                if (v < 0f) hasNegativeOrNonFinite = true
                sum += v
                if (v > maxVal) maxVal = v
            }
        }
        if (!hasNegativeOrNonFinite && sum in 0.95f..1.05f) return

        if (!maxVal.isFinite()) maxVal = 0f
        var expSum = 0f
        for (i in 0 until n) {
            val e = exp((scores[i] - maxVal).toDouble()).toFloat()
            scores[i] = e
            expSum += e
        }
        val invSum = 1f / expSum.coerceAtLeast(1e-6f)
        for (i in 0 until n) {
            scores[i] *= invSum
        }
    }

    private fun bitmapToScaledJpegBytes(bitmap: Bitmap, size: Int): ByteArray {
        val scaled = centerCropAndScale(bitmap, size)
        return try {
            ByteArrayOutputStream(CLOUD_JPEG_INITIAL_CAPACITY).use { stream ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, stream)
                stream.toByteArray()
            }
        } finally {
            if (scaled !== bitmap && !scaled.isRecycled) scaled.recycle()
        }
    }

    private fun mapAsset(assetPath: String): MappedByteBuffer =
        context.assets.openFd(assetPath).use { afd ->
            FileInputStream(afd.fileDescriptor).use { input ->
                input.channel.use { channel ->
                    channel.map(FileChannel.MapMode.READ_ONLY, afd.startOffset, afd.declaredLength)
                }
            }
        }

    private fun mapFile(file: File): MappedByteBuffer =
        FileInputStream(file).use { input ->
            input.channel.use { channel ->
                channel.map(FileChannel.MapMode.READ_ONLY, 0L, channel.size())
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
        reusableInputFloatView = null
        reusablePixels = null
        reusableOutputScores = null
        reusableFloatOutput = null
        reusableByteOutput = null
        lastLiveResult = null
    }
}
