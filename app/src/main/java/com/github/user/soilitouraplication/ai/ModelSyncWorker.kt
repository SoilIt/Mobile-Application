package com.github.user.soilitouraplication.ai

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.github.user.soilitouraplication.SoilItApp
import com.github.user.soilitouraplication.data.model.ModelUpdateStatus

/**
 * Background WorkManager worker that periodically checks the SoilIt Model Registry
 * and silently downloads + verifies + activates newer TFLite soil models.
 */
class ModelSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? SoilItApp ?: return Result.failure()
        val manager = app.container.modelUpdateManager
        return when (val state = manager.checkForUpdate()) {
            is ModelUpdateStatus.UpdateAvailable -> {
                val installed = manager.downloadAndActivate(state.manifest)
                if (installed.isSuccess) Result.success() else Result.retry()
            }
            is ModelUpdateStatus.UpToDate -> Result.success()
            else -> Result.retry()
        }
    }
}
