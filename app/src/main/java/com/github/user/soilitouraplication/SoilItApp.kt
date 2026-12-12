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
 * Fully lazy Dependency Container: zero database, network, Gson, or TFLite allocations
 * execute on the main thread during Application.onCreate() cold start.
 */
class AppContainer(private val app: Application) {
    val isLowRamDevice: Boolean by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val am = app.getSystemService(ActivityManager::class.java)
        if (am == null) {
            false
        } else {
            val memInfo = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memInfo)
            val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
            am.isLowRamDevice || (memInfo.totalMem > 0L && totalRamGb <= 3.1)
        }
    }

    private val gsonLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { Gson() }
    val gson: Gson by gsonLazy

    private val databaseLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { SoilItDatabase.create(app) }
    val database: SoilItDatabase by databaseLazy

    private val scanDaoLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { database.scanRecordDao() }

    val settingsStore: SettingsStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { SettingsStore(app) }

    private val networkClientLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) { SoilItNetworkClient(gson) }
    val networkClient: SoilItNetworkClient by networkClientLazy

    private val inferenceEngineLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        engineAccessed = true
        SoilInferenceEngine(
            context = app,
            settingsStore = settingsStore,
            networkClient = networkClient,
            lowRamMode = isLowRamDevice
        )
    }
    val inferenceEngine: SoilInferenceEngine by inferenceEngineLazy

    private val modelUpdateManagerLazy = lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        ModelUpdateManager(
            context = app,
            settingsStore = settingsStore,
            networkClient = networkClient,
            inferenceEngine = inferenceEngine
        )
    }
    val modelUpdateManager: ModelUpdateManager by modelUpdateManagerLazy

    val repository: SoilItRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SoilItRepository(
            context = app,
            scanDaoProvider = scanDaoLazy,
            settingsStore = settingsStore,
            networkClientProvider = networkClientLazy,
            inferenceEngineProvider = inferenceEngineLazy,
            modelUpdateManagerProvider = modelUpdateManagerLazy,
            gsonProvider = gsonLazy
        )
    }

    @Volatile internal var engineAccessed: Boolean = false
}

class SoilItApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    private val appScope: CoroutineScope by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    @Volatile
    private var cachedImageLoader: ImageLoader? = null

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    /**
     * Strict 2 GB RAM-safe Coil ImageLoader:
     * - Caps RAM cache to 10% on low-RAM phones (15% otherwise)
     * - Uses RGB_565 (50% less bitmap RAM) on low-RAM devices
     * - Hardware bitmaps keep decoded pixel buffers off the Java heap on Android 8+
     * - Bounded 16 MB (low-RAM) / 24 MB disk cache, ignoring stale HTTP cache headers
     * - Lazily shares the single compact OkHttpClient via callFactory
     */
    override fun newImageLoader(): ImageLoader {
        val lowRam = container.isLowRamDevice
        return ImageLoader.Builder(this)
            .callFactory { container.networkClient.httpClient }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(if (lowRam) 0.10 else 0.15)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(if (lowRam) 16L * 1024L * 1024L else 24L * 1024L * 1024L)
                    .build()
            }
            .bitmapConfig(if (lowRam) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888)
            .bitmapFactoryMaxParallelism(if (lowRam) 2 else 4)
            .allowHardware(true)
            .crossfade(if (lowRam) 0 else 150)
            .respectCacheHeaders(false)
            .build()
            .also { cachedImageLoader = it }
    }

    /**
     * Proactively trims Coil bitmap cache and releases native TFLite XNNPACK memory
     * (~45–60 MB) when the OS reports backgrounding or memory pressure — preventing
     * LMK kills on 2 GB RAM phones.
     */
    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        val isCritical = level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL ||
            level >= ComponentCallbacks2.TRIM_MEMORY_COMPLETE
        val shouldTrim = isCritical ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN ||
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND

        if (shouldTrim) {
            cachedImageLoader?.memoryCache?.let { cache ->
                if (isCritical) {
                    cache.clear()
                } else {
                    cache.trimMemory(level)
                }
            }
            if (::container.isInitialized && container.engineAccessed) {
                appScope.launch {
                    runCatching { container.inferenceEngine.releaseMemory() }
                }
            }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        cachedImageLoader?.memoryCache?.clear()
        if (::container.isInitialized && container.engineAccessed) {
            appScope.launch {
                runCatching { container.inferenceEngine.releaseMemory() }
            }
        }
    }
}
