package com.github.user.soilitouraplication.data.model

import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String, val label: String) {
    INDONESIAN("id", "Indonesia"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: INDONESIAN
    }
}

enum class ThemePreference(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemePreference =
            entries.firstOrNull { it.storageKey == key } ?: SYSTEM
    }
}

@Immutable
data class AppSettings(
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val userDisplayName: String = "Agronomist",
    val userEmail: String = "",
    val inferenceMode: InferenceMode = InferenceMode.ON_DEVICE_TFLITE,
    val hybridConfidenceThreshold: Float = 0.72f,
    val updateFrequency: UpdateFrequency = UpdateFrequency.WEEKLY,
    val updateWifiOnly: Boolean = true,
    val backendBaseUrl: String = "https://soilit-api-iwwdg24ftq-et.a.run.app/",
    val cloudInferenceUrl: String = "https://soilit-api-iwwdg24ftq-et.a.run.app/predict",
    val modelManifestUrl: String = "https://raw.githubusercontent.com/SoilIt/Machine-Learning-Application/main/TF%20Lite/manifest.json",
    val iotSensorUrl: String = "http://192.168.0.9/sensor",
    val activeModel: ActiveModelInfo = ActiveModelInfo()
)

@Immutable
data class CampaignArticle(
    val id: String,
    val title: BilingualText,
    val summary: BilingualText,
    val body: BilingualText,
    val category: BilingualText,
    val readTimeMinutes: Int,
    val dateLabel: String,
    val accentHex: Long,
    val imageUrl: String? = null
)

@Immutable
data class FaqEntry(
    val id: String,
    val category: BilingualText,
    val question: BilingualText,
    val answer: BilingualText
)
