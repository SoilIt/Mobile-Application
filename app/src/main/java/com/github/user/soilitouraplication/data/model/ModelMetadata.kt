package com.github.user.soilitouraplication.data.model

import androidx.compose.runtime.Immutable

enum class InferenceMode(val storageKey: String) {
    ON_DEVICE_TFLITE("on_device"),
    HYBRID_AUTO("hybrid"),
    CLOUD_API("cloud_api");

    companion object {
        fun fromKey(key: String?): InferenceMode =
            entries.firstOrNull { it.storageKey == key } ?: ON_DEVICE_TFLITE
    }
}

enum class ModelSource(val storageKey: String) {
    BUNDLED("bundled"),
    OTA_DOWNLOADED("ota_downloaded"),
    LOCAL_IMPORTED("local_imported");

    companion object {
        fun fromKey(key: String?): ModelSource =
            entries.firstOrNull { it.storageKey == key } ?: BUNDLED
    }
}

enum class UpdateFrequency(val storageKey: String, val intervalHours: Long) {
    MANUAL("manual", 0L),
    DAILY("daily", 24L),
    WEEKLY("weekly", 168L);

    companion object {
        fun fromKey(key: String?): UpdateFrequency =
            entries.firstOrNull { it.storageKey == key } ?: WEEKLY
    }
}

@Immutable
data class ActiveModelInfo(
    val modelName: String = "SoilIt MobileNetV2",
    val version: String = "1.0.0-bundled",
    val versionCode: Int = 100,
    val architecture: String = "MobileNetV2 (FP32 • 11 Classes)",
    val source: ModelSource = ModelSource.BUNDLED,
    val inputSize: Int = 224,
    val numClasses: Int = 11,
    val sha256: String = "f85dbb53e8c770ba",
    val sizeBytes: Long = 9_520_312L,
    val updatedAtMillis: Long = 0L,
    val releaseNotes: String = "Bundled 11-class Indonesian soil model trained on MobileNetV2."
)

@Immutable
data class ModelManifest(
    val version: String = "1.0.0",
    val versionCode: Int = 100,
    val modelName: String = "SoilIt MobileNetV2",
    val architecture: String = "MobileNetV2",
    val inputSize: Int = 224,
    val accuracy: String = "91.4%",
    val releaseNotes: String = "",
    val modelUrl: String = "",
    val labelsUrl: String? = null,
    val sha256: String? = null,
    val sizeBytes: Long = 0L,
    val publishedAt: String = ""
)

@Immutable
sealed interface ModelUpdateStatus {
    data object Idle : ModelUpdateStatus
    data object Checking : ModelUpdateStatus
    @Immutable data class UpToDate(val currentVersion: String) : ModelUpdateStatus
    @Immutable data class UpdateAvailable(val manifest: ModelManifest) : ModelUpdateStatus
    @Immutable data class Downloading(val progressPercent: Int, val manifest: ModelManifest) : ModelUpdateStatus
    @Immutable data class Verifying(val manifest: ModelManifest) : ModelUpdateStatus
    @Immutable data class Success(val info: ActiveModelInfo) : ModelUpdateStatus
    @Immutable data class Error(val message: String) : ModelUpdateStatus
}

@Immutable
data class SoilPrediction(
    val soilKey: String,
    val confidence: Float
)

@Immutable
data class InferenceResult(
    val topPrediction: SoilPrediction,
    val allPredictions: List<SoilPrediction>,
    val engineUsed: InferenceMode,
    val modelVersion: String,
    val latencyMs: Long,
    val fallbackNote: String? = null
)
