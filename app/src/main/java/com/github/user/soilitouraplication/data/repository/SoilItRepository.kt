package com.github.user.soilitouraplication.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.github.user.soilitouraplication.ai.ModelUpdateManager
import com.github.user.soilitouraplication.ai.SoilInferenceEngine
import com.github.user.soilitouraplication.data.catalog.AgronomyContent
import com.github.user.soilitouraplication.data.local.ScanRecordDao
import com.github.user.soilitouraplication.data.local.SettingsStore
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.BilingualText
import com.github.user.soilitouraplication.data.model.CampaignArticle
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.data.model.SoilPrediction
import com.github.user.soilitouraplication.data.remote.SoilItNetworkClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.min

class SoilItRepository(
    private val context: Context,
    private val scanDao: ScanRecordDao,
    val settingsStore: SettingsStore,
    val networkClient: SoilItNetworkClient,
    val inferenceEngine: SoilInferenceEngine,
    val modelUpdateManager: ModelUpdateManager,
    val gson: Gson = Gson()
) {
    private val predictionsListType = object : TypeToken<List<SoilPrediction>>() {}.type

    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow
    val allScansFlow: Flow<List<ScanRecord>> = scanDao.observeAll()
    val latestScanFlow: Flow<ScanRecord?> = scanDao.observeLatest()

    fun parsePredictions(json: String): List<SoilPrediction> =
        runCatching { gson.fromJson<List<SoilPrediction>>(json, predictionsListType) }
            .getOrNull()
            .orEmpty()

    suspend fun getScanById(id: String): ScanRecord? = scanDao.getById(id)

    suspend fun deleteScan(id: String) = withContext(Dispatchers.IO) {
        val record = scanDao.getById(id)
        if (record != null && record.imagePath.startsWith(context.filesDir.absolutePath)) {
            runCatching { File(record.imagePath).delete() }
        }
        scanDao.deleteById(id)
    }

    suspend fun analyzeAndSaveScan(
        bitmap: Bitmap,
        attachedIot: IotReading?,
        modeOverride: InferenceMode? = null
    ): ScanRecord = withContext(Dispatchers.IO) {
        val result = inferenceEngine.classify(bitmap, modeOverride)
        val id = UUID.randomUUID().toString()
        val savedImagePath = persistCompactThumbnail(id, bitmap)

        val record = ScanRecord(
            id = id,
            soilKey = result.topPrediction.soilKey,
            confidence = result.topPrediction.confidence,
            topPredictionsJson = gson.toJson(result.allPredictions),
            imagePath = savedImagePath,
            moisturePercent = attachedIot?.moisturePercent,
            temperatureCelsius = attachedIot?.temperatureCelsius,
            soilCondition = attachedIot?.condition?.apiLabel ?: SoilConditionStatus.UNKNOWN.apiLabel,
            modelVersion = result.modelVersion,
            inferenceEngine = result.engineUsed.name,
            inferenceLatencyMs = result.latencyMs,
            notes = result.fallbackNote.orEmpty(),
            syncedToCloud = false,
            createdAtMillis = System.currentTimeMillis()
        )
        scanDao.upsert(record)
        record
    }

    suspend fun attachIotToScan(scanId: String, reading: IotReading): ScanRecord? =
        withContext(Dispatchers.IO) {
            val current = scanDao.getById(scanId) ?: return@withContext null
            val updated = current.copy(
                moisturePercent = reading.moisturePercent,
                temperatureCelsius = reading.temperatureCelsius,
                soilCondition = reading.condition.apiLabel
            )
            scanDao.upsert(updated)
            updated
        }

    suspend fun syncScanToCloud(scanId: String): Result<String> = withContext(Dispatchers.IO) {
        val record = scanDao.getById(scanId) ?: return@withContext Result.failure(Exception("Scan not found"))
        val settings = settingsStore.current()
        val file = File(record.imagePath)
        if (!file.exists()) {
            return@withContext Result.failure(Exception("Scan image file not found"))
        }
        val userId = settings.userEmail.ifBlank { settings.userDisplayName }
        val result = networkClient.syncScanToBackend(
            backendBaseUrl = settings.backendBaseUrl,
            imageFile = file,
            userId = userId,
            soilType = record.soilKey,
            moisture = record.moisturePercent?.toInt()?.toString() ?: "0",
            temperature = record.temperatureCelsius?.let { "%.1f".format(it) } ?: "0",
            condition = record.soilCondition
        )
        if (result.isSuccess) {
            scanDao.markSynced(scanId)
        }
        result
    }

    suspend fun loadCampaigns(): List<CampaignArticle> = withContext(Dispatchers.IO) {
        val curated = AgronomyContent.campaigns
        val settings = settingsStore.current()
        val remote = networkClient.fetchRemoteCampaigns(settings.backendBaseUrl).getOrNull().orEmpty()
        val mappedRemote = remote.map { item ->
            CampaignArticle(
                id = "remote_${item.id}",
                title = BilingualText(item.name, item.name),
                summary = BilingualText(item.description.take(120), item.description.take(120)),
                body = BilingualText(item.description, item.description),
                category = BilingualText("Kampanye SoilIt", "SoilIt Campaign"),
                readTimeMinutes = 3,
                dateLabel = item.createdAt?.take(10) ?: "Cloud",
                accentHex = 0xFF1D7A4E,
                imageUrl = item.image
            )
        }
        curated + mappedRemote
    }

    /**
     * Persists a clean square 512px JPEG thumbnail (~35–55 KB) so History stays instant
     * and never consumes excessive storage or RAM on budget phones.
     */
    private fun persistCompactThumbnail(id: String, source: Bitmap): String {
        val dir = File(context.filesDir, "scans").apply { mkdirs() }
        val file = File(dir, "scan_$id.jpg")
        val target = 512
        val dim = min(source.width, source.height)
        val x = (source.width - dim) / 2
        val y = (source.height - dim) / 2
        val square = if (source.width != source.height) {
            Bitmap.createBitmap(source, x, y, dim, dim)
        } else {
            source
        }
        val outBmp = if (square.width > target) {
            Bitmap.createScaledBitmap(square, target, target, true).also {
                if (square !== source) square.recycle()
            }
        } else {
            square
        }
        try {
            FileOutputStream(file).use { out ->
                outBmp.compress(Bitmap.CompressFormat.JPEG, 84, out)
            }
        } finally {
            if (outBmp !== source) outBmp.recycle()
        }
        return file.absolutePath
    }
}
