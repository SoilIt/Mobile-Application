package com.github.user.soilitouraplication.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.github.user.soilitouraplication.data.model.ActiveModelInfo
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.ModelSource
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.data.model.UpdateFrequency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.soilitSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "soilit_settings"
)

class SettingsStore(context: Context) {

    private val dataStore: DataStore<Preferences> = context.applicationContext.soilitSettingsDataStore

    private companion object {
        val DEFAULT_SETTINGS = AppSettings()
    }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val INFERENCE_MODE = stringPreferencesKey("inference_mode")
        val HYBRID_THRESHOLD = floatPreferencesKey("hybrid_threshold")
        val UPDATE_FREQUENCY = stringPreferencesKey("update_frequency")
        val UPDATE_WIFI_ONLY = booleanPreferencesKey("update_wifi_only")
        val BACKEND_BASE_URL = stringPreferencesKey("backend_base_url")
        val CLOUD_INFERENCE_URL = stringPreferencesKey("cloud_inference_url")
        val MODEL_MANIFEST_URL = stringPreferencesKey("model_manifest_url")
        val IOT_SENSOR_URL = stringPreferencesKey("iot_sensor_url")

        val MODEL_NAME = stringPreferencesKey("model_name")
        val MODEL_VERSION = stringPreferencesKey("model_version")
        val MODEL_VERSION_CODE = intPreferencesKey("model_version_code")
        val MODEL_ARCH = stringPreferencesKey("model_arch")
        val MODEL_SOURCE = stringPreferencesKey("model_source")
        val MODEL_INPUT_SIZE = intPreferencesKey("model_input_size")
        val MODEL_NUM_CLASSES = intPreferencesKey("model_num_classes")
        val MODEL_SHA256 = stringPreferencesKey("model_sha256")
        val MODEL_SIZE_BYTES = longPreferencesKey("model_size_bytes")
        val MODEL_UPDATED_AT = longPreferencesKey("model_updated_at")
        val MODEL_NOTES = stringPreferencesKey("model_notes")
    }

    val settingsFlow: Flow<AppSettings> = dataStore.data
        .catch { err ->
            if (err is IOException) emit(emptyPreferences()) else throw err
        }
        .map { prefs -> mapPreferences(prefs) }
        .distinctUntilChanged()

    private fun mapPreferences(prefs: Preferences): AppSettings {
        val default = DEFAULT_SETTINGS
        val defaultModel = default.activeModel
        return AppSettings(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            theme = ThemePreference.fromKey(prefs[Keys.THEME]),
            userDisplayName = prefs[Keys.USER_NAME] ?: default.userDisplayName,
            userEmail = prefs[Keys.USER_EMAIL] ?: default.userEmail,
            inferenceMode = InferenceMode.fromKey(prefs[Keys.INFERENCE_MODE]),
            hybridConfidenceThreshold = prefs[Keys.HYBRID_THRESHOLD] ?: default.hybridConfidenceThreshold,
            updateFrequency = UpdateFrequency.fromKey(prefs[Keys.UPDATE_FREQUENCY]),
            updateWifiOnly = prefs[Keys.UPDATE_WIFI_ONLY] ?: default.updateWifiOnly,
            backendBaseUrl = prefs[Keys.BACKEND_BASE_URL] ?: default.backendBaseUrl,
            cloudInferenceUrl = prefs[Keys.CLOUD_INFERENCE_URL] ?: default.cloudInferenceUrl,
            modelManifestUrl = prefs[Keys.MODEL_MANIFEST_URL] ?: default.modelManifestUrl,
            iotSensorUrl = prefs[Keys.IOT_SENSOR_URL] ?: default.iotSensorUrl,
            activeModel = ActiveModelInfo(
                modelName = prefs[Keys.MODEL_NAME] ?: defaultModel.modelName,
                version = prefs[Keys.MODEL_VERSION] ?: defaultModel.version,
                versionCode = prefs[Keys.MODEL_VERSION_CODE] ?: defaultModel.versionCode,
                architecture = prefs[Keys.MODEL_ARCH] ?: defaultModel.architecture,
                source = ModelSource.fromKey(prefs[Keys.MODEL_SOURCE]),
                inputSize = prefs[Keys.MODEL_INPUT_SIZE] ?: defaultModel.inputSize,
                numClasses = prefs[Keys.MODEL_NUM_CLASSES] ?: defaultModel.numClasses,
                sha256 = prefs[Keys.MODEL_SHA256] ?: defaultModel.sha256,
                sizeBytes = prefs[Keys.MODEL_SIZE_BYTES] ?: defaultModel.sizeBytes,
                updatedAtMillis = prefs[Keys.MODEL_UPDATED_AT] ?: defaultModel.updatedAtMillis,
                releaseNotes = prefs[Keys.MODEL_NOTES] ?: defaultModel.releaseNotes
            )
        )
    }

    suspend fun current(): AppSettings = settingsFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setTheme(theme: ThemePreference) {
        dataStore.edit { it[Keys.THEME] = theme.storageKey }
    }

    suspend fun setUserProfile(name: String, email: String) {
        dataStore.edit {
            it[Keys.USER_NAME] = name.trim().ifBlank { "Agronomist" }
            it[Keys.USER_EMAIL] = email.trim()
        }
    }

    suspend fun setInferenceMode(mode: InferenceMode) {
        dataStore.edit { it[Keys.INFERENCE_MODE] = mode.storageKey }
    }

    suspend fun setHybridThreshold(threshold: Float) {
        dataStore.edit { it[Keys.HYBRID_THRESHOLD] = threshold.coerceIn(0.4f, 0.95f) }
    }

    suspend fun setUpdateSchedule(frequency: UpdateFrequency, wifiOnly: Boolean) {
        dataStore.edit {
            it[Keys.UPDATE_FREQUENCY] = frequency.storageKey
            it[Keys.UPDATE_WIFI_ONLY] = wifiOnly
        }
    }

    suspend fun setEndpoints(
        backendBaseUrl: String,
        cloudInferenceUrl: String,
        modelManifestUrl: String,
        iotSensorUrl: String
    ) {
        dataStore.edit {
            if (backendBaseUrl.isNotBlank()) it[Keys.BACKEND_BASE_URL] = backendBaseUrl.trim()
            if (cloudInferenceUrl.isNotBlank()) it[Keys.CLOUD_INFERENCE_URL] = cloudInferenceUrl.trim()
            if (modelManifestUrl.isNotBlank()) it[Keys.MODEL_MANIFEST_URL] = modelManifestUrl.trim()
            if (iotSensorUrl.isNotBlank()) it[Keys.IOT_SENSOR_URL] = iotSensorUrl.trim()
        }
    }

    suspend fun setIotSensorUrl(url: String) {
        dataStore.edit { it[Keys.IOT_SENSOR_URL] = url.trim() }
    }

    suspend fun setActiveModel(info: ActiveModelInfo) {
        dataStore.edit {
            it[Keys.MODEL_NAME] = info.modelName
            it[Keys.MODEL_VERSION] = info.version
            it[Keys.MODEL_VERSION_CODE] = info.versionCode
            it[Keys.MODEL_ARCH] = info.architecture
            it[Keys.MODEL_SOURCE] = info.source.storageKey
            it[Keys.MODEL_INPUT_SIZE] = info.inputSize
            it[Keys.MODEL_NUM_CLASSES] = info.numClasses
            it[Keys.MODEL_SHA256] = info.sha256
            it[Keys.MODEL_SIZE_BYTES] = info.sizeBytes
            it[Keys.MODEL_UPDATED_AT] = info.updatedAtMillis
            it[Keys.MODEL_NOTES] = info.releaseNotes
        }
    }
}
