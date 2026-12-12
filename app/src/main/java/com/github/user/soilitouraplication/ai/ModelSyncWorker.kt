package com.github.user.soilitouraplication.ai

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.github.user.soilitouraplication.SoilItApp
import com.github.user.soilitouraplication.data.model.ModelUpdateStatus
import com.github.user.soilitouraplication.data.model.UpdateFrequency
import kotlinx.coroutines.CancellationException

/**
 * Background WorkManager worker that periodically checks the SoilIt Model Registry
 * and silently downloads + verifies + activates newer TFLite soil models while
 * respecting battery, network, and 2 GB RAM constraints without leaking references.
 */
class ModelSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        private const val CRITICAL_BATTERY_PERCENT = 15
        private const val MAX_RETRY_ATTEMPTS = 3
    }

    override suspend fun doWork(): Result {
        val app = applicationContext as? SoilItApp ?: return Result.failure()

        return try {
            val settings = app.container.settingsStore.current()

            // Skip gracefully if background sync is manual or manifest URL is blank
            if (settings.updateFrequency == UpdateFrequency.MANUAL ||
                settings.modelManifestUrl.isBlank()
            ) {
                return Result.success()
            }

            // Skip gracefully on critically low battery (when not charging)
            if (isBatteryCriticallyLow(applicationContext)) {
                return Result.success()
            }

            // Respect active network & Wi-Fi-only constraints before opening any connection
            if (!hasEligibleNetwork(applicationContext, wifiOnly = settings.updateWifiOnly)) {
                return if (runAttemptCount < MAX_RETRY_ATTEMPTS) Result.retry() else Result.success()
            }

            val manager = app.container.modelUpdateManager
            when (val state = manager.checkForUpdate()) {
                is ModelUpdateStatus.UpdateAvailable -> {
                    val installed = try {
                        manager.downloadAndActivate(state.manifest)
                    } finally {
                        // Avoid pinning ~50 MB native TFLite XNNPACK memory while running in background
                        if (!isAppInForeground() && app.container.engineAccessed) {
                            runCatching { app.container.inferenceEngine.releaseMemory() }
                        }
                    }
                    if (installed.isSuccess) Result.success() else retryOrFail()
                }
                is ModelUpdateStatus.UpToDate -> Result.success()
                else -> retryOrFail()
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            retryOrFail()
        }
    }

    private fun retryOrFail(): Result =
        if (runAttemptCount < MAX_RETRY_ATTEMPTS) Result.retry() else Result.failure()

    private fun isBatteryCriticallyLow(context: Context): Boolean {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()

        if (intent != null) {
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            if (isCharging) return false

            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) {
                val pct = (level * 100) / scale
                return pct <= CRITICAL_BATTERY_PERCENT
            }
        }

        val batteryManager = context.getSystemService(BatteryManager::class.java)
        val capacity = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?: return false
        return capacity in 0..CRITICAL_BATTERY_PERCENT
    }

    private fun hasEligibleNetwork(context: Context, wifiOnly: Boolean): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return false
        if (wifiOnly && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)) {
            return false
        }
        return true
    }

    private fun isAppInForeground(): Boolean {
        val processInfo = ActivityManager.RunningAppProcessInfo()
        ActivityManager.getMyMemoryState(processInfo)
        return processInfo.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
    }
}
