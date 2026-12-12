package com.github.user.soilitouraplication.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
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
import com.github.user.soilitouraplication.data.model.SoilPrediction
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.data.model.UpdateFrequency
import com.github.user.soilitouraplication.domain.AgronomicCalculator
import com.github.user.soilitouraplication.util.BitmapDecoder
import com.github.user.soilitouraplication.util.PdfReportGenerator
import com.github.user.soilitouraplication.util.SampleSoilGenerator
import com.github.user.soilitouraplication.util.SoilDemoSample
import kotlinx.coroutines.CancellationException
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
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

/**
 * High-performance ViewModel engineered for smooth 60fps UX even on 2 GB RAM devices:
 * - Zero eager TFLite model loading at startup (loads lazily on first scan)
 * - Auto-releases native XNNPACK memory on low-RAM devices when leaving Scanner
 * - IoT simulator runs ONLY while telemetry UI is actively visible (0% idle CPU)
 * - Bounded 640px Bitmap decoding prevents OOM spikes on high-MP phone cameras
 */
class SoilItViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as SoilItApp
    private val container = app.container
    private val repo by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { container.repository }

    val isLowRamDevice: Boolean get() = container.isLowRamDevice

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

    val modelUpdateStatus: StateFlow<ModelUpdateStatus>
        get() = repo.modelUpdateManager.status

    private val _campaigns = MutableStateFlow(AgronomyContent.campaigns)
    val campaigns: StateFlow<List<CampaignArticle>> = _campaigns.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _livePrediction = MutableStateFlow<InferenceResult?>(null)
    val livePrediction: StateFlow<InferenceResult?> = _livePrediction.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _calculatorSoilKey = MutableStateFlow("vulkanik")
    val calculatorSoilKey: StateFlow<String> = _calculatorSoilKey.asStateFlow()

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

    private companion object {
        const val MAX_IOT_HISTORY_POINTS = 24
    }

    private var simJob: Job? = null
    private var liveFrameJob: Job? = null
    private val isLiveFrameRunning = AtomicBoolean(false)
    private var simTargetTemp = 25.4f
    private var simTargetMoisture = 48.0f
    private var iotScreenActive = false

    init {
        // Defer optional remote campaign fetch on Dispatchers.IO so cold start
        // first frame retains 100% main-thread priority.
        viewModelScope.launch(Dispatchers.IO) {
            delay(1_500L)
            val loaded = runCatching { repo.loadCampaigns() }.getOrNull()
            if (!loaded.isNullOrEmpty() && loaded != _campaigns.value) {
                _campaigns.value = loaded
            }
        }
    }

    override fun onCleared() {
        simJob?.cancel()
        simJob = null
        liveFrameJob?.cancel()
        liveFrameJob = null
        _livePrediction.value = null
        super.onCleared()
    }

    fun parsePredictions(json: String): List<SoilPrediction> = repo.parsePredictions(json)

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun selectSoilForCalculator(soilKey: String) {
        _calculatorSoilKey.value = soilKey
    }

    /**
     * Activates/pauses the IoT simulation stream strictly when the IoT Monitor screen
     * is visible, preventing idle recompositions and battery drain on other tabs.
     */
    fun setIotStreamActive(active: Boolean) {
        iotScreenActive = active
        if (active && _iotMode.value == IotSourceMode.SIMULATOR) {
            startSimulatorStream()
        } else {
            simJob?.cancel()
            simJob = null
        }
    }

    fun onScannerClosed() {
        liveFrameJob?.cancel()
        liveFrameJob = null
        _livePrediction.value = null
        if (isLowRamDevice && container.engineAccessed) {
            viewModelScope.launch(Dispatchers.IO) {
                runCatching { container.inferenceEngine.releaseMemory() }
            }
        }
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
                if (settings.value.language == AppLanguage.INDONESIAN) "Profil diperbarui" else "Profile updated"
            )
        }
    }

    // --- AI Soil Scanning & Analysis ---

    fun analyzeBitmap(
        bitmap: Bitmap,
        recycleAfter: Boolean = true,
        onCompleted: (ScanRecord) -> Unit
    ) {
        if (_isAnalyzing.value) {
            if (recycleAfter && !bitmap.isRecycled) bitmap.recycle()
            return
        }
        liveFrameJob?.cancel()
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val record = repo.analyzeAndSaveScan(
                    bitmap = bitmap,
                    attachedIot = _iotReading.value
                )
                _calculatorSoilKey.value = record.soilKey
                onCompleted(record)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showToast("Analysis error: ${e.message ?: "Unknown error"}")
            } finally {
                if (recycleAfter && !bitmap.isRecycled) bitmap.recycle()
                _isAnalyzing.value = false
            }
        }
    }

    fun analyzeGalleryUri(
        uri: Uri,
        onCompleted: (ScanRecord) -> Unit
    ) {
        if (_isAnalyzing.value) return
        liveFrameJob?.cancel()
        viewModelScope.launch {
            _isAnalyzing.value = true
            var decoded: Bitmap? = null
            try {
                decoded = withContext(Dispatchers.IO) {
                    BitmapDecoder.decodeBoundedFromUri(app.contentResolver, uri)
                } ?: error("Unable to open selected image")
                val record = repo.analyzeAndSaveScan(
                    bitmap = decoded,
                    attachedIot = _iotReading.value
                )
                _calculatorSoilKey.value = record.soilKey
                onCompleted(record)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showToast("Gallery scan error: ${e.message ?: "Unknown error"}")
            } finally {
                if (decoded != null && !decoded.isRecycled) decoded.recycle()
                _isAnalyzing.value = false
            }
        }
    }

    fun analyzeDemoSample(
        sample: SoilDemoSample,
        onCompleted: (ScanRecord) -> Unit
    ) {
        if (_isAnalyzing.value) return
        liveFrameJob?.cancel()
        viewModelScope.launch {
            _isAnalyzing.value = true
            var bmp: Bitmap? = null
            try {
                bmp = withContext(Dispatchers.Default) {
                    SampleSoilGenerator.generateBitmap(sample, size = 320)
                }
                val record = repo.analyzeAndSaveScan(
                    bitmap = bmp,
                    attachedIot = _iotReading.value
                )
                _calculatorSoilKey.value = record.soilKey
                onCompleted(record)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showToast("Sample error: ${e.message ?: "Unknown error"}")
            } finally {
                if (bmp != null && !bmp.isRecycled) bmp.recycle()
                _isAnalyzing.value = false
            }
        }
    }

    fun runLivePreviewFrame(bitmap: Bitmap) {
        if (_isAnalyzing.value || !isLiveFrameRunning.compareAndSet(false, true)) {
            if (!bitmap.isRecycled) bitmap.recycle()
            return
        }
        liveFrameJob = viewModelScope.launch {
            try {
                val prediction = repo.inferenceEngine.classifyLiveFrame(bitmap)
                if (isActive) {
                    _livePrediction.value = prediction
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Ignore transient live frame failure
            } finally {
                if (!bitmap.isRecycled) bitmap.recycle()
                isLiveFrameRunning.set(false)
            }
        }
    }

    fun clearLivePrediction() {
        _livePrediction.value = null
    }

    // --- Scan Actions ---

    fun attachCurrentIotToScan(scanId: String) {
        viewModelScope.launch {
            val updated = repo.attachIotToScan(scanId, _iotReading.value)
            if (updated != null) {
                showToast(
                    if (settings.value.language == AppLanguage.INDONESIAN)
                        "Data IoT dilampirkan"
                    else
                        "IoT telemetry attached"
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
                            "Tersinkron ke Cloud SoilIt"
                        else
                            "Synced to SoilIt Cloud"
                    )
                },
                onFailure = { err ->
                    showToast(
                        if (settings.value.language == AppLanguage.INDONESIAN)
                            "Cloud tidak terjangkau (tersimpan lokal): ${err.message?.take(42)}"
                        else
                            "Cloud unavailable (saved offline): ${err.message?.take(42)}"
                    )
                }
            )
        }
    }

    fun exportScanPdf(record: ScanRecord) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                PdfReportGenerator.generateAndShare(
                    context = app,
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

    // --- AI Model Hub & OTA ---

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
            result.onSuccess { showToast("Activated ${it.modelName} v${it.version}") }
        }
    }

    fun importLocalModel(uri: Uri, displayName: String) {
        viewModelScope.launch {
            val res = repo.modelUpdateManager.importLocalTflite(uri, displayName)
            res.onSuccess { showToast("Loaded local model: ${it.modelName}") }
        }
    }

    fun rollbackToBundledModel() {
        viewModelScope.launch {
            repo.modelUpdateManager.rollbackToBundled()
            showToast(
                if (settings.value.language == AppLanguage.INDONESIAN)
                    "Model bawaan dipulihkan"
                else
                    "Bundled model restored"
            )
        }
    }

    fun updatePeriodicSyncSchedule(frequency: UpdateFrequency, wifiOnly: Boolean) {
        viewModelScope.launch {
            repo.modelUpdateManager.configurePeriodicSync(frequency, wifiOnly)
            showToast(
                if (settings.value.language == AppLanguage.INDONESIAN)
                    "Jadwal update OTA disimpan"
                else
                    "OTA sync schedule saved"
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
                    "Endpoints saved"
            )
        }
    }

    // --- IoT Telemetry ---

    fun setIotMode(mode: IotSourceMode) {
        _iotMode.value = mode
        if (mode == IotSourceMode.SIMULATOR && iotScreenActive) {
            startSimulatorStream()
        } else {
            simJob?.cancel()
            simJob = null
            if (mode == IotSourceMode.LIVE_HTTP) pollLiveIotNow()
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
        if (iotScreenActive) startSimulatorStream()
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
                sensorLabel = "Sim • Field Probe"
            )
        )
    }

    fun updateIotUrl(url: String) {
        viewModelScope.launch { repo.settingsStore.setIotSensorUrl(url) }
    }

    fun pollLiveIotNow() {
        if (_iotPolling.value) return
        viewModelScope.launch {
            _iotPolling.value = true
            try {
                val url = settings.value.iotSensorUrl
                val res = repo.networkClient.pollIotSensor(url)
                res.fold(
                    onSuccess = { reading ->
                        pushIotReading(reading)
                        showToast(
                            "${String.format(Locale.US, "%.1f", reading.temperatureCelsius)}°C • ${reading.moisturePercent.toInt()}%"
                        )
                    },
                    onFailure = { err ->
                        showToast(
                            if (settings.value.language == AppLanguage.INDONESIAN)
                                "Sensor tidak terjangkau (${err.message?.take(36)})"
                            else
                                "Sensor unreachable (${err.message?.take(36)})"
                        )
                    }
                )
            } finally {
                _iotPolling.value = false
            }
        }
    }

    private fun startSimulatorStream() {
        if (simJob?.isActive == true) return
        simJob = viewModelScope.launch {
            while (isActive && iotScreenActive && _iotMode.value == IotSourceMode.SIMULATOR) {
                delay(3_500L)
                val jitterTemp = (simTargetTemp + (Random.nextFloat() - 0.5f) * 0.5f).coerceIn(5f, 45f)
                val jitterMoist = (simTargetMoisture + (Random.nextFloat() - 0.5f) * 2.0f).coerceIn(2f, 98f)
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
        val current = _iotHistory.value
        val keepCount = current.size.coerceAtMost(MAX_IOT_HISTORY_POINTS - 1)
        val startIdx = current.size - keepCount
        val next = ArrayList<IotReading>(keepCount + 1)
        for (i in startIdx until current.size) {
            next.add(current[i])
        }
        next.add(reading)
        _iotHistory.value = next
    }

    private fun buildInitialTelemetrySeries(): List<IotReading> {
        val now = System.currentTimeMillis()
        val temps = floatArrayOf(24.2f, 24.5f, 24.9f, 25.1f, 25.6f, 25.8f, 25.5f, 25.4f)
        val moists = floatArrayOf(51f, 50f, 49.5f, 49f, 48.5f, 47.8f, 48.2f, 48f)
        return List(temps.size) { i ->
            IotReading(
                temperatureCelsius = temps[i],
                moisturePercent = moists[i],
                condition = AgronomicCalculator.evaluateIotCondition(temps[i], moists[i]),
                source = IotSourceMode.SIMULATOR,
                timestampMillis = now - (temps.size - i) * 4_000L
            )
        }
    }
}
