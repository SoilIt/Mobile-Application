package com.github.user.soilitouraplication.data.model

import androidx.compose.runtime.Immutable
import java.util.Locale

enum class SoilConditionStatus(val apiLabel: String) {
    GOOD("Good"),
    AVERAGE("Average"),
    BAD("Bad"),
    UNKNOWN("Unknown");

    companion object {
        fun fromLabel(label: String?): SoilConditionStatus = when (label?.trim()?.lowercase(Locale.ROOT)) {
            "good", "baik", "optimal" -> GOOD
            "average", "sedang", "cukup", "moderate" -> AVERAGE
            "bad", "buruk", "critical", "poor" -> BAD
            else -> UNKNOWN
        }
    }
}

enum class IotSourceMode {
    SIMULATOR,
    LIVE_HTTP
}

@Immutable
data class IotReading(
    val temperatureCelsius: Float,
    val moisturePercent: Float,
    val condition: SoilConditionStatus,
    val source: IotSourceMode,
    val timestampMillis: Long = System.currentTimeMillis(),
    val sensorLabel: String = "ESP32 • DHT11 + FC28"
)

enum class IotPresetScenario(
    val labelId: String,
    val labelEn: String,
    val tempC: Float,
    val moisturePct: Float
) {
    OPTIMAL_MORNING("Pagi Optimal", "Optimal Morning", 24.8f, 48f),
    MIDDAY_DROUGHT("Kering Siang Hari", "Midday Drought Stress", 34.6f, 14f),
    OVERWATERED_PEAT("Jenuh Air / Basah", "Overwatered / Saturated", 23.2f, 82f),
    HIGHLAND_COOL("Dataran Tinggi Sejuk", "Cool Highland", 16.5f, 55f)
}
