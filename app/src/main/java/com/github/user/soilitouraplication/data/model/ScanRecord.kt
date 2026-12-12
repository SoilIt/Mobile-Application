package com.github.user.soilitouraplication.data.model

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey val id: String,
    val soilKey: String,
    val confidence: Float,
    val topPredictionsJson: String, // JSON list of SoilPrediction
    val imagePath: String, // Local saved file path or remote URL
    val moisturePercent: Float?,
    val temperatureCelsius: Float?,
    val soilCondition: String, // Good, Average, Bad, Unknown
    val modelVersion: String,
    val inferenceEngine: String, // ON_DEVICE_TFLITE, CLOUD_API, HYBRID_AUTO
    val inferenceLatencyMs: Long,
    val notes: String = "",
    val syncedToCloud: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
