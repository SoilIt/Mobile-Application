package com.github.user.soilitouraplication.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.github.user.soilitouraplication.SoilItApp
import com.github.user.soilitouraplication.data.catalog.AgronomyContent
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.CampaignArticle
import com.github.user.soilitouraplication.data.model.InferenceMode
import com.github.user.soilitouraplication.data.model.InferenceResult
import com.github.user.soilitouraplication.data.model.IotPresetScenario
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.IotSourceMode
import com.github.user.soilitouraplication.data.model.ModelManifest
import com.github.user.soilitouraplication.data.model.ModelUpdateStatus
import com.github.user.soilitouraplication.data.model.ScanRecord
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.data.model.UpdateFrequency
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.util.PdfReportGenerator
import com.github.user.soilitouraplication.util.SampleSoilGenerator
import com.github.user.soilitouraplication.util.SoilDemoSample
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class SoilItViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as SoilItApp).container
    private val repo = container.repository

    val settings: StateFlow<AppSettings> = repo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings()
    )

    val scans: StateFlow<List<ScanRecord>> = repo.allScansFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val latestScan: StateFlow<ScanRecord?> = repo.latestScanFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val modelUpdateStatus: StateFlow<ModelUpdateStatus> = repo.modelUpdateManager.status

    private val _campaigns = MutableStateFlow(AgronomyContent.campaigns)
    val campaigns: StateFlow<List<CampaignArticle>> = _campaigns.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _livePrediction = MutableStateFlow<InferenceResult?>(null)
    val livePrediction: StateFlow<InferenceResult?> = _livePrediction.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Calculator pre-fill soil key
    private val _calculatorSoilKey = MutableStateFlow("vulkanik")
    val calculatorSoilKey: StateFlow<String> = _calculatorSoilKey.asStateFlow()

    // IoT Telemetry State
    private val _iotMode = MutableStateFlow(IotSourceMode.SIMULATOR)
    val iotMode: StateFlow<IotSourceMode> = _iotMode.asStateFlow()

    private val initialIot = IotReading(
        temperatureCelsius = 25.4f,
        moisturePercent = 48.0f,
        condition = AgronomicCalculator.evaluateIotCondition(25.4f, 48.0f),
        source = IotSourceMode.SIMULATOR,
        sensorLabel = "Sim • ESP32 DHT11 + FC28"
    )
    private val _iotReading = MutableStateFlow(initialIot)
    val iotReading: StateFlow<IotReading> = _iotReading.asStateFlow()

    private val _iotHistory = MutableStateFlow(buildInitialTelemetrySeries())
    val iotHistory: StateFlow<List<IotReading>> = _iotHistory.asStateFlow()

    private val _iotPolling = MutableStateFlow(false)
    val iotPolling: StateFlow<Boolean> = _iotPolling.asStateFlow()

    private var simJob: Job? = null
    private var simTargetTemp = 25.4f
    private var simTargetMoisture = 48.0f

    init {
        viewModelScope.launch {
            runCatching { repo.inferenceEngine.reloadModel() }
        }
        viewModelScope.launch {
            runCatching { _campaigns.value = repo.loadCampaigns() }
        }
        startSimulatorStream()
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun selectSoilForCalculator(soilKey: String) {
        _calculatorSoilKey.value = soilKey
    }

    // --- Language, Theme & Profile ---

    fun toggleLanguage() {
        val next = if (settings.value.language == AppLanguage.INDONESIAN) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.INDONESIAN
        }
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repo.settingsStore.setLanguage(language) }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch { repo.settingsStore.setTheme(theme) }
    }

    fun updateUserProfile(name: String, email: String) {
        viewModelScope.launch {
            repo.settingsStore.setUserProfile(name, email)
            showToast(
                if (settings.value.language == AppLanguage.INDONESIAN) "Profil disimpan" else "Profile saved"
            )
        }
    }

    // --- AI Soil Scanning & Analysis ---

    fun analyzeBitmap(
        bitmap: Bitmap,
        onCompleted: (ScanRecord) -> Unit
    ) {
        if (_isAnalyzing.value) return
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val record = repo.analyzeAndSaveScan(
                    bitmap = bitmap,
                    attachedIot = _iotReading.value
                )
                _calculatorSoilKey.value = record.soilKey
                onCompleted(record)
            } catch (e: Exception) {
                showToast("Analysis error: ${e.message ?: "Unknown error"}")
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun analyzeGalleryUri(
        uri: Uri,
        onCompleted: (ScanRecord) -> Unit
    ) {
        if (_isAnalyzing.value) return
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val bitmap = withContext(Dispatchers.IO) { decodeOrientedBitmap(uri) }
                    ?: error("Unable to open image")
                val record = repo.analyzeAndSaveScan(
                    bitmap = bitmap,
                    attachedIot = _iotReading.value
                )
                _calculatorSoilKey.value = record.soilKey
                onCompleted(record)
            } catch (e: Exception) {
                showToast("Gallery scan error: ${e.message ?: "Unknown error"}")
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun analyzeDemoSample(
        sample: SoilDemoSample,
        onCompleted: (ScanRecord) -> Unit
    ) {
        if (_isAnalyzing.value) return
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val bmp = withContext(Dispatchers.Default) {
                    SampleSoilGenerator.generateBitmap(sample)
                }
                val record = repo.analyzeAndSaveScan(
                    bitmap = bmp,
                    attachedIot = _iotReading.value
                )
                _calculatorSoilKey.value = record.soilKey
                onCompleted(record)
            } catch (e: Exception) {
                showToast("Sample analysis error: ${e.message ?: "Unknown"}")
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun runLivePreviewFrame(bitmap: Bitmap) {
        viewModelScope.launch {
            runCatching {
                _livePrediction.value = repo.inferenceEngine.classifyLiveFrame(bitmap)
            }
        }
    }

    fun clearLivePrediction() {
        _livePrediction.value = null
    }

    // --- Scan Actions (IoT Attach, PDF, Cloud Sync, Delete) ---

    fun attachCurrentIotToScan(scanId: String) {
        viewModelScope.launch {
            val updated = repo.attachIotToScan(scanId, _iotReading.value)
            if (updated != null) {
                showToast(
                    if (settings.value.language == AppLanguage.INDONESIAN)
                        "Data sensor IoT dilampirkan ke laporan"
                    else
                        "IoT telemetry attached to report"
                )
            }
        }
    }

    fun syncScanToCloud(scanId: String) {
        viewModelScope.launch {
            val res = repo.syncScanToCloud(scanId)
            res.fold(
                onSuccess = {
                    showToast(
                        if (settings.value.language == AppLanguage.INDONESIAN)
                            "Berhasil disinkronkan ke Cloud SoilIt"
                        else
                            "Synced to SoilIt Cloud successfully"
                    )
                },
                onFailure = { err ->
                    showToast(
                        if (settings.value.language == AppLanguage.INDONESIAN)
                            "Sinkronisasi cloud gagal (data tetap aman lokal): ${err.message?.take(48)}"
                        else
                            "Cloud sync unavailable (saved offline): ${err.message?.take(48)}"
                    )
                }
            )
        }
    }

    fun exportScanPdf(record: ScanRecord) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                PdfReportGenerator.generateAndShare(
                    context = getApplication(),
                    record = record,
                    language = settings.value.language
                )
            }
            res.onFailure {
                showToast("PDF export failed: ${it.message}")
            }
        }
    }

    fun deleteScan(scanId: String) {
        viewModelScope.launch {
            repo.deleteScan(scanId)
            showToast(
                if (settings.value.language == AppLanguage.INDONESIAN) "Riwayat dihapus" else "Scan deleted"
            )
        }
    }

    // --- AI Model Hub, Hybrid Engine & OTA Updates ---

    fun setInferenceMode(mode: InferenceMode) {
        viewModelScope.launch { repo.settingsStore.setInferenceMode(mode) }
    }

    fun setHybridThreshold(threshold: Float) {
        viewModelScope.launch { repo.settingsStore.setHybridThreshold(threshold) }
    }

    fun checkForModelUpdate() {
        viewModelScope.launch { repo.modelUpdateManager.checkForUpdate() }
    }

    fun installModelUpdate(manifest: ModelManifest) {
        viewModelScope.launch {
            val result = repo.modelUpdateManager.downloadAndActivate(manifest)
            result.onSuccess {
                showToast("Activated ${it.modelName} v${it.version}!")
            }
        }
    }

    fun importLocalModel(uri: Uri, displayName: String) {
        viewModelScope.launch {
            val res = repo.modelUpdateManager.importLocalTflite(uri, displayName)
            res.onSuccess {
                showToast("Loaded local TFLite model: ${it.modelName}")
            }
        }
    }

    fun rollbackToBundledModel() {
        viewModelScope.launch {
            repo.modelUpdateManager.rollbackToBundled()
            showToast(
                if (settings.value.language == AppLanguage.INDONESIAN)
                    "Kembali ke model MobileNetV2 bawaan"
                else
                    "Restored bundled MobileNetV2 model"
            )
        }
    }

    fun updatePeriodicSyncSchedule(frequency: UpdateFrequency, wifiOnly: Boolean) {
        viewModelScope.launch {
            repo.modelUpdateManager.configurePeriodicSync(frequency, wifiOnly)
            showToast(
                if (settings.value.language == AppLanguage.INDONESIAN)
                    "Jadwal update OTA diperbarui"
                else
                    "OTA sync schedule updated"
            )
        }
    }

    fun saveEndpointConfig(
        backendUrl: String,
        cloudInferenceUrl: String,
        manifestUrl: String,
        iotUrl: String
    ) {
        viewModelScope.launch {
            repo.settingsStore.setEndpoints(
                backendBaseUrl = backendUrl,
                cloudInferenceUrl = cloudInferenceUrl,
                modelManifestUrl = manifestUrl,
                iotSensorUrl = iotUrl
            )
            showToast(
                if (settings.value.language == AppLanguage.INDONESIAN)
                    "Konfigurasi endpoint disimpan"
                else
                    "Endpoint configuration saved"
            )
        }
    }

    // --- IoT Soil Telemetry ---

    fun setIotMode(mode: IotSourceMode) {
        _iotMode.value = mode
        if (mode == IotSourceMode.SIMULATOR) {
            startSimulatorStream()
        } else {
            simJob?.cancel()
            pollLiveIotNow()
        }
    }

    fun applyIotPreset(preset: IotPresetScenario) {
        _iotMode.value = IotSourceMode.SIMULATOR
        simTargetTemp = preset.tempC
        simTargetMoisture = preset.moisturePct
        pushIotReading(
            IotReading(
                temperatureCelsius = preset.tempC,
                moisturePercent = preset.moisturePct,
                condition = AgronomicCalculator.evaluateIotCondition(preset.tempC, preset.moisturePct),
                source = IotSourceMode.SIMULATOR,
                sensorLabel = "Sim • ${preset.labelEn}"
            )
        )
        startSimulatorStream()
    }

    fun updateSimulatorValues(tempC: Float, moisturePct: Float) {
        simTargetTemp = tempC
        simTargetMoisture = moisturePct
        pushIotReading(
            IotReading(
                temperatureCelsius = tempC,
                moisturePercent = moisturePct,
                condition = AgronomicCalculator.evaluateIotCondition(tempC, moisturePct),
                source = IotSourceMode.SIMULATOR,
                sensorLabel = "Sim • Custom Field Probe"
            )
        )
    }

    fun updateIotUrl(url: String) {
        viewModelScope.launch { repo.settingsStore.setIotSensorUrl(url) }
    }

    fun pollLiveIotNow() {
        viewModelScope.launch {
            _iotPolling.value = true
            val url = settings.value.iotSensorUrl
            val res = repo.networkClient.pollIotSensor(url)
            res.fold(
                onSuccess = { reading ->
                    pushIotReading(reading)
                    showToast(
                        if (settings.value.language == AppLanguage.INDONESIAN)
                            "Data ESP32 diterima: ${"%.1f".format(reading.temperatureCelsius)}°C / ${reading.moisturePercent.toInt()}%"
                        else
                            "Sensor reading updated: ${"%.1f".format(reading.temperatureCelsius)}°C / ${reading.moisturePercent.toInt()}%"
                    )
                },
                onFailure = { err ->
                    showToast(
                        if (settings.value.language == AppLanguage.INDONESIAN)
                            "Sensor tidak terjangkau (${err.message?.take(40)}). Gunakan mode Simulator."
                        else
                            "Sensor unreachable (${err.message?.take(40)}). Try Field Simulator."
                    )
                }
            )
            _iotPolling.value = false
        }
    }

    private fun startSimulatorStream() {
        simJob?.cancel()
        simJob = viewModelScope.launch {
            while (isActive && _iotMode.value == IotSourceMode.SIMULATOR) {
                delay(4_500L)
                val jitterTemp = (simTargetTemp + (Random.nextFloat() - 0.5f) * 0.6f).coerceIn(5f, 45f)
                val jitterMoist = (simTargetMoisture + (Random.nextFloat() - 0.5f) * 2.4f).coerceIn(2f, 98f)
                pushIotReading(
                    IotReading(
                        temperatureCelsius = jitterTemp,
                        moisturePercent = jitterMoist,
                        condition = AgronomicCalculator.evaluateIotCondition(jitterTemp, jitterMoist),
                        source = IotSourceMode.SIMULATOR,
                        sensorLabel = "Sim • ESP32 DHT11 + FC28"
                    )
                )
            }
        }
    }

    private fun pushIotReading(reading: IotReading) {
        _iotReading.value = reading
        _iotHistory.value = (_iotHistory.value + reading).takeLast(18)
    }

    private fun buildInitialTelemetrySeries(): List<IotReading> {
        val now = System.currentTimeMillis()
        val temps = listOf(24.2f, 24.5f, 24.9f, 25.1f, 25.6f, 25.8f, 25.5f, 25.4f)
        val moists = listOf(51f, 50f, 49.5f, 49f, 48.5f, 47.8f, 48.2f, 48f)
        return temps.indices.map { i ->
            IotReading(
                temperatureCelsius = temps[i],
                moisturePercent = moists[i],
                condition = AgronomicCalculator.evaluateIotCondition(temps[i], moists[i]),
                source = IotSourceMode.SIMULATOR,
                timestampMillis = now - (temps.size - i) * 5_000L
            )
        }
    }

    private fun decodeOrientedBitmap(uri: Uri): Bitmap? {
        val resolver = getApplication<Application>().contentResolver
        val rawBitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            ?: return null
        val orientation = resolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return rawBitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
    }
}
