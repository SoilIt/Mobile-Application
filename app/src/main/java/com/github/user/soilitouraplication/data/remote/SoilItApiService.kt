package com.github.user.soilitouraplication.data.remote

import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.IotSourceMode
import com.github.user.soilitouraplication.data.model.ModelManifest
import com.github.user.soilitouraplication.data.model.SoilPrediction
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.concurrent.TimeUnit

data class CloudInferencePayload(
    val predictions: List<SoilPrediction>,
    val modelVersion: String
)

data class RemoteCampaignItem(
    val id: String,
    val name: String,
    val description: String,
    val image: String?,
    val createdAt: String?
)

class SoilItNetworkClient(
    private val gson: Gson = Gson()
) {
    private companion object {
        val MEDIA_TYPE_JPEG = "image/jpeg".toMediaType()
    }

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectionPool(ConnectionPool(3, 30, TimeUnit.SECONDS))
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    /**
     * Derived OkHttpClient for OTA `.tflite` model downloads (60s read timeout)
     * sharing the exact same ConnectionPool and Dispatcher as [httpClient].
     */
    val downloadClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        httpClient.newBuilder()
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Fetches a remote OTA TFLite Model Manifest JSON.
     * Supports standard JSON keys: version, versionCode, modelName, architecture, inputSize,
     * accuracy, releaseNotes, modelUrl, labelsUrl, sha256, sizeBytes, publishedAt.
     */
    suspend fun fetchModelManifest(manifestUrl: String): Result<ModelManifest> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(manifestUrl)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}: ${response.message}")
                }
                val body = response.body?.use { it.string() } ?: error("Empty manifest response")
                val manifest = gson.fromJson(body, ModelManifest::class.java)
                    ?: error("Invalid manifest JSON")
                if (manifest.modelUrl.isBlank()) {
                    error("Manifest is missing modelUrl")
                }
                manifest
            }
        }
    }

    /**
     * Sends a JPEG soil image to a configurable Cloud ML Inference API endpoint (e.g., FastAPI / Cloud Run / TF Serving gateway).
     * Accepts flexible response schemas:
     * 1) { "soil_type": "vulkanik", "confidence": 0.94, "model_version": "2.1.0", "predictions": [{"label": "vulkanik", "confidence": 0.94}, ...] }
     * 2) { "prediction": "humus", "probabilities": {"humus": 0.88, "aluvial": 0.08} }
     */
    suspend fun classifyWithCloudApi(
        endpointUrl: String,
        imageBytes: ByteArray
    ): Result<CloudInferencePayload> = withContext(Dispatchers.IO) {
        runCatching {
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    "soil_sample.jpg",
                    imageBytes.toRequestBody(MEDIA_TYPE_JPEG)
                )
                .build()

            val request = Request.Builder()
                .url(endpointUrl)
                .post(body)
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Cloud API HTTP ${response.code}: ${response.message}")
                }
                val raw = response.body?.use { it.string() } ?: error("Empty Cloud API response")
                parseCloudInferenceResponse(raw)
            }
        }
    }

    internal fun parseCloudInferenceResponse(rawJson: String): CloudInferencePayload {
        val root = JsonParser.parseString(rawJson).asJsonObject
        val container = if (root.has("data") && root.get("data").isJsonObject) {
            root.getAsJsonObject("data")
        } else {
            root
        }

        val modelVersion = container.getStringOrNull("model_version")
            ?: container.getStringOrNull("version")
            ?: "cloud-api"

        val parsed = mutableListOf<SoilPrediction>()

        // Schema A: predictions array [{label/soil_type, confidence/score}]
        val predsElem = container.get("predictions") ?: container.get("top_k")
        if (predsElem != null && predsElem.isJsonArray) {
            predsElem.asJsonArray.forEach { el ->
                if (el.isJsonObject) {
                    val obj = el.asJsonObject
                    val key = (obj.getStringOrNull("label")
                        ?: obj.getStringOrNull("soil_type")
                        ?: obj.getStringOrNull("class")
                        ?: "").trim().lowercase()
                    val conf = obj.getFloatOrNull("confidence")
                        ?: obj.getFloatOrNull("score")
                        ?: obj.getFloatOrNull("probability")
                        ?: 0f
                    if (key.isNotBlank()) {
                        parsed.add(SoilPrediction(key, conf.coerceIn(0f, 1f)))
                    }
                }
            }
        }

        // Schema B: probabilities map {"vulkanik": 0.91, ...}
        val probsElem = container.get("probabilities")
        if (parsed.isEmpty() && probsElem != null && probsElem.isJsonObject) {
            probsElem.asJsonObject.entrySet().forEach { (k, v) ->
                val score = v.asFloatOrNull() ?: 0f
                parsed.add(SoilPrediction(k.trim().lowercase(), score.coerceIn(0f, 1f)))
            }
        }

        // Schema C: single top-1 fields
        if (parsed.isEmpty()) {
            val key = (container.getStringOrNull("soil_type")
                ?: container.getStringOrNull("prediction")
                ?: container.getStringOrNull("label")
                ?: "").trim().lowercase()
            val conf = container.getFloatOrNull("confidence")
                ?: container.getFloatOrNull("score")
                ?: 0.85f
            if (key.isNotBlank()) {
                parsed.add(SoilPrediction(key, conf.coerceIn(0f, 1f)))
            }
        }

        if (parsed.isEmpty()) {
            error("Unrecognized inference response schema")
        }

        return CloudInferencePayload(
            predictions = parsed.sortedByDescending { it.confidence },
            modelVersion = modelVersion
        )
    }

    /**
     * Polls live soil telemetry from ESP32 IoT sensor or REST telemetry endpoint.
     * Supports:
     * 1) { "temperature": 27.4, "moisture": 54.0, "condition": "Good" }
     * 2) Legacy SoilIt ESP32: { "type": "temperature", "value": 27, "unit": "C" }
     */
    suspend fun pollIotSensor(sensorUrl: String): Result<IotReading> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(sensorUrl)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Sensor HTTP ${response.code}: ${response.message}")
                }
                val raw = response.body?.use { it.string() } ?: error("Empty sensor response")
                val obj = JsonParser.parseString(raw).asJsonObject
                val temp = obj.getFloatOrNull("temperature")
                    ?: obj.getFloatOrNull("soil_temperature")
                    ?: obj.getFloatOrNull("value")
                    ?: 26.0f
                val moisture = obj.getFloatOrNull("moisture")
                    ?: obj.getFloatOrNull("soil_moisture")
                    ?: obj.getFloatOrNull("humidity")
                    ?: 45.0f
                val condition = AgronomicCalculator.evaluateIotCondition(temp, moisture)
                IotReading(
                    temperatureCelsius = temp,
                    moisturePercent = moisture.coerceIn(0f, 100f),
                    condition = condition,
                    source = IotSourceMode.LIVE_HTTP,
                    timestampMillis = System.currentTimeMillis(),
                    sensorLabel = "Live • ${sensorUrl.removePrefix("http://").removePrefix("https://").take(26)}"
                )
            }
        }
    }

    /**
     * Uploads a scan record to the SoilIt Backend-Application (`POST /history`).
     */
    suspend fun syncScanToBackend(
        backendBaseUrl: String,
        imageFile: File,
        userId: String,
        soilType: String,
        moisture: String,
        temperature: String,
        condition: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val url = backendBaseUrl.trimEnd('/') + "/history"
            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file",
                    imageFile.name,
                    imageFile.asRequestBody(MEDIA_TYPE_JPEG)
                )
                .addFormDataPart("user_id", userId)
                .addFormDataPart("soil_type", soilType)
                .addFormDataPart("soil_moisture", moisture)
                .addFormDataPart("soil_temperature", temperature)
                .addFormDataPart("soil_condition", condition)
                .build()

            val request = Request.Builder().url(url).post(multipart).build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Backend sync failed: HTTP ${response.code}")
                }
                response.body?.use { it.string() } ?: "Synced"
            }
        }
    }

    /**
     * Optionally fetches campaign articles from Backend-Application (`GET /campaign/limit`).
     */
    suspend fun fetchRemoteCampaigns(backendBaseUrl: String): Result<List<RemoteCampaignItem>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = backendBaseUrl.trimEnd('/') + "/campaign/limit"
                val request = Request.Builder().url(url).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("HTTP ${response.code}")
                    val raw = response.body?.use { it.string() } ?: error("Empty response")
                    val root = JsonParser.parseString(raw).asJsonObject
                    val arr = root.getAsJsonArray("data") ?: return@runCatching emptyList()
                    arr.mapNotNull { elem ->
                        if (!elem.isJsonObject) return@mapNotNull null
                        val o = elem.asJsonObject
                        RemoteCampaignItem(
                            id = o.getStringOrNull("id") ?: return@mapNotNull null,
                            name = o.getStringOrNull("name") ?: return@mapNotNull null,
                            description = o.getStringOrNull("description") ?: "",
                            image = o.getStringOrNull("image"),
                            createdAt = o.getStringOrNull("created_at")
                        )
                    }
                }
            }
        }

    private fun JsonObject.getStringOrNull(key: String): String? =
        if (has(key) && !get(key).isJsonNull) runCatching { get(key).asString }.getOrNull() else null

    private fun JsonObject.getFloatOrNull(key: String): Float? =
        if (has(key) && !get(key).isJsonNull) get(key).asFloatOrNull() else null

    private fun JsonElement.asFloatOrNull(): Float? =
        runCatching { asFloat }.getOrNull() ?: runCatching { asString.toFloatOrNull() }.getOrNull()
}
