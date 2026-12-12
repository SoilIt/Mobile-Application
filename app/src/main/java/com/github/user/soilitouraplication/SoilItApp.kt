package com.github.user.soilitouraplication

import android.app.ActivityManager
import android.app.Application
import android.content.ComponentCallbacks2
import android.graphics.Bitmap
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.github.user.soilitouraplication.ai.ModelUpdateManager
import com.github.user.soilitouraplication.ai.SoilInferenceEngine
import com.github.user.soilitouraplication.data.local.SettingsStore
import com.github.user.soilitouraplication.data.local.SoilItDatabase
import com.github.user.soilitouraplication.data.remote.SoilItNetworkClient
import com.github.user.soilitouraplication.data.repository.SoilItRepository
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Fully lazy Dependency Container: zero database, network, or TFLite allocations
 * execute on the main thread during Application.onCreate() cold start.
 */
class AppContainer(private val app: Application) {
    val isLowRamDevice: Boolean by lazy(LazyThreadSafetyMode.NONE) {
        val am = app.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        (am?.isLowRamDevice == true) || totalRamGb <= 3.1
    }

    val gson: Gson by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { Gson() }
    val database: SoilItDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { SoilItDatabase.create(app) }
    val settingsStore: SettingsStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { SettingsStore(app) }
    val networkClient: SoilItNetworkClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { SoilItNetworkClient(gson) }
    val inferenceEngine: SoilInferenceEngine by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        engineAccessed = true
        SoilInferenceEngine(
            context = app,
            settingsStore = settingsStore,
            networkClient = networkClient,
            lowRamMode = isLowRamDevice
        )
    }
    val modelUpdateManager: ModelUpdateManager by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        ModelUpdateManager(
            context = app,
            settingsStore = settingsStore,
            networkClient = networkClient,
            inferenceEngine = inferenceEngine
        )
    }
    val repository: SoilItRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SoilItRepository(
            context = app,
            scanDao = database.scanRecordDao(),
            settingsStore = settingsStore,
            networkClient = networkClient,
            inferenceEngine = inferenceEngine,
            modelUpdateManager = modelUpdateManager,
            gson = gson
        )
    }

    @Volatile internal var engineAccessed: Boolean = false
}

class SoilItApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    /**
     * Strict 2 GB RAM-safe Coil ImageLoader:
     * - Caps RAM cache to 10% on low-RAM phones (15% otherwise)
     * - Uses RGB_565 (50% less bitmap RAM) on low-RAM devices
     * - Bounded 24 MB disk cache
     */
    override fun newImageLoader(): ImageLoader {
        val lowRam = container.isLowRamDevice
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(if (lowRam) 0.10 else 0.16)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(24L * 1024L * 1024L)
                    .build()
            }
            .bitmapConfig(if (lowRam) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888)
            .allowHardware(true)
            .crossfade(if (lowRam) 0 else 150)
            .build()
    }

    /**
     * Proactively releases native TFLite XNNPACK memory (~45–60 MB) when the OS reports
     * backgrounding or memory pressure — preventing LMK kills on 2 GB RAM phones.
     */
    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
        ) {
            if (container.engineAccessed) {
                appScope.launch {
                    runCatching { container.inferenceEngine.releaseMemory() }
                }
            }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (container.engineAccessed) {
            appScope.launch {
                runCatching { container.inferenceEngine.releaseMemory() }
            }
        }
    }
}
