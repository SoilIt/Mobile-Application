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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import kotlin.math.min

class SoilItRepository internal constructor(
    private val context: Context,
    scanDaoProvider: Lazy<ScanRecordDao>,
    val settingsStore: SettingsStore,
    networkClientProvider: Lazy<SoilItNetworkClient>,
    inferenceEngineProvider: Lazy<SoilInferenceEngine>,
    modelUpdateManagerProvider: Lazy<ModelUpdateManager>,
    gsonProvider: Lazy<Gson>
) {
    constructor(
        context: Context,
        scanDao: ScanRecordDao,
        settingsStore: SettingsStore,
        networkClient: SoilItNetworkClient,
        inferenceEngine: SoilInferenceEngine,
        modelUpdateManager: ModelUpdateManager,
        gson: Gson = Gson()
    ) : this(
        context = context,
        scanDaoProvider = lazyOf(scanDao),
        settingsStore = settingsStore,
        networkClientProvider = lazyOf(networkClient),
        inferenceEngineProvider = lazyOf(inferenceEngine),
        modelUpdateManagerProvider = lazyOf(modelUpdateManager),
        gsonProvider = lazyOf(gson)
    )

    private companion object {
        const val SCANS_DIR_NAME = "scans"
        const val THUMBNAIL_SIZE_PX = 480
        const val THUMBNAIL_JPEG_QUALITY = 82
    }

    private val scanDao: ScanRecordDao by scanDaoProvider
    val networkClient: SoilItNetworkClient by networkClientProvider
    val inferenceEngine: SoilInferenceEngine by inferenceEngineProvider
    val modelUpdateManager: ModelUpdateManager by modelUpdateManagerProvider
    val gson: Gson by gsonProvider

    private val predictionsListType by lazy(LazyThreadSafetyMode.NONE) {
        object : TypeToken<List<SoilPrediction>>() {}.type
    }

    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow
    val allScansFlow: Flow<List<ScanRecord>> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        scanDao.observeAll().distinctUntilChanged()
    }
    val latestScanFlow: Flow<ScanRecord?> by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        scanDao.observeLatest().distinctUntilChanged()
    }

    fun parsePredictions(json: String): List<SoilPrediction> {
        if (json.isBlank()) return emptyList()
        return runCatching { gson.fromJson<List<SoilPrediction>>(json, predictionsListType) }
            .getOrNull()
            .orEmpty()
    }

    suspend fun getScanById(id: String): ScanRecord? = scanDao.getById(id)

    suspend fun deleteScan(id: String) = withContext(Dispatchers.IO) {
        val record = scanDao.getById(id)
        scanDao.deleteById(id)
        deleteThumbnailFile(id, record?.imagePath)
    }

    suspend fun analyzeAndSaveScan(
        bitmap: Bitmap,
        attachedIot: IotReading?,
        modeOverride: InferenceMode? = null
    ): ScanRecord = withContext(Dispatchers.IO) {
        val result = inferenceEngine.classify(bitmap, modeOverride)
        val id = UUID.randomUUID().toString()
        val savedImagePath = saveScanThumbnail(id, bitmap)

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
            temperature = record.temperatureCelsius?.let { String.format(Locale.US, "%.1f", it) } ?: "0",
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
        if (remote.isEmpty()) return@withContext curated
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
     * Persists a clean square 480px JPEG thumbnail (quality 82, ~25–45 KB) so History
     * stays instant and never bloats storage or RAM on 2 GB RAM devices.
     */
    private fun saveScanThumbnail(id: String, source: Bitmap): String {
        val dir = File(context.filesDir, SCANS_DIR_NAME).apply { mkdirs() }
        val file = File(dir, "scan_$id.jpg")
        val dim = min(source.width, source.height)
        val x = (source.width - dim) / 2
        val y = (source.height - dim) / 2
        var square: Bitmap? = null
        var scaled: Bitmap? = null
        try {
            val cropped = if (source.width != source.height) {
                Bitmap.createBitmap(source, x, y, dim, dim)
            } else {
                source
            }
            square = cropped
            val outBmp = if (cropped.width > THUMBNAIL_SIZE_PX) {
                val downscaled = Bitmap.createScaledBitmap(
                    cropped,
                    THUMBNAIL_SIZE_PX,
                    THUMBNAIL_SIZE_PX,
                    true
                )
                scaled = downscaled
                if (cropped !== source && !cropped.isRecycled) {
                    cropped.recycle()
                }
                downscaled
            } else {
                cropped
            }
            FileOutputStream(file).use { out ->
                outBmp.compress(Bitmap.CompressFormat.JPEG, THUMBNAIL_JPEG_QUALITY, out)
            }
        } finally {
            val s = scaled
            if (s != null && s !== source && !s.isRecycled) s.recycle()
            val sq = square
            if (sq != null && sq !== source && !sq.isRecycled) sq.recycle()
        }
        return file.absolutePath
    }

    private fun deleteThumbnailFile(id: String, imagePath: String?) {
        val filesRootCanonical = runCatching { context.filesDir.canonicalPath + File.separator }.getOrNull()
        val filesRootAbsolute = context.filesDir.absolutePath + File.separator
        if (!imagePath.isNullOrBlank()) {
            runCatching {
                val file = File(imagePath)
                val isInsideAppFiles = if (filesRootCanonical != null) {
                    file.canonicalPath.startsWith(filesRootCanonical)
                } else {
                    file.absolutePath.startsWith(filesRootAbsolute)
                }
                if (isInsideAppFiles && file.exists()) {
                    file.delete()
                }
            }
        }
        runCatching {
            val expectedFile = File(File(context.filesDir, SCANS_DIR_NAME), "scan_$id.jpg")
            if (expectedFile.exists()) {
                expectedFile.delete()
            }
        }
    }
}
