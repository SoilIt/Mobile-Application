package com.github.user.soilitouraplication

import android.app.Application
import com.github.user.soilitouraplication.ai.ModelUpdateManager
import com.github.user.soilitouraplication.ai.SoilInferenceEngine
import com.github.user.soilitouraplication.data.local.SettingsStore
import com.github.user.soilitouraplication.data.local.SoilItDatabase
import com.github.user.soilitouraplication.data.remote.SoilItNetworkClient
import com.github.user.soilitouraplication.data.repository.SoilItRepository

class AppContainer(app: Application) {
    val database: SoilItDatabase = SoilItDatabase.create(app)
    val settingsStore: SettingsStore = SettingsStore(app)
    val networkClient: SoilItNetworkClient = SoilItNetworkClient()
    val inferenceEngine: SoilInferenceEngine = SoilInferenceEngine(
        context = app,
        settingsStore = settingsStore,
        networkClient = networkClient
    )
    val modelUpdateManager: ModelUpdateManager = ModelUpdateManager(
        context = app,
        settingsStore = settingsStore,
        networkClient = networkClient,
        inferenceEngine = inferenceEngine
    )
    val repository: SoilItRepository = SoilItRepository(
        context = app,
        scanDao = database.scanRecordDao(),
        settingsStore = settingsStore,
        networkClient = networkClient,
        inferenceEngine = inferenceEngine,
        modelUpdateManager = modelUpdateManager
    )
}

class SoilItApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
