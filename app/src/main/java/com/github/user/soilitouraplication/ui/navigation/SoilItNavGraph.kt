package com.github.user.soilitouraplication.ui.navigation

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.ui.screens.ArticleDetailScreen
import com.github.user.soilitouraplication.ui.screens.CalculatorScreen
import com.github.user.soilitouraplication.ui.screens.EncyclopediaScreen
import com.github.user.soilitouraplication.ui.screens.FaqScreen
import com.github.user.soilitouraplication.ui.screens.HistoryScreen
import com.github.user.soilitouraplication.ui.screens.HomeScreen
import com.github.user.soilitouraplication.ui.screens.IotMonitorScreen
import com.github.user.soilitouraplication.ui.screens.ModelHubScreen
import com.github.user.soilitouraplication.ui.screens.ScannerScreen
import com.github.user.soilitouraplication.ui.screens.SettingsScreen
import com.github.user.soilitouraplication.ui.screens.SoilDetailScreen
import com.github.user.soilitouraplication.ui.screens.SoilResultScreen
import com.github.user.soilitouraplication.ui.viewmodel.SoilItViewModel
import com.github.user.soilitouraplication.util.LocalStrings

object Routes {
    const val HOME = "home"
    const val ATLAS = "atlas"
    const val SCAN = "scan"
    const val CALCULATOR = "calculator"
    const val SETTINGS = "settings"
    const val IOT = "iot"
    const val HISTORY = "history"
    const val MODEL_HUB = "model_hub"
    const val FAQ = "faq"
    const val RESULT = "result/{scanId}"
    const val SOIL_DETAIL = "soil/{soilKey}"
    const val ARTICLE = "article/{articleId}"

    fun result(scanId: String) = "result/$scanId"
    fun soilDetail(soilKey: String) = "soil/$soilKey"
    fun article(articleId: String) = "article/$articleId"
}

@Composable
fun SoilItRoot(viewModel: SoilItViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val scans by viewModel.scans.collectAsStateWithLifecycle()
    val latestScan by viewModel.latestScan.collectAsStateWithLifecycle()
    val iotMode by viewModel.iotMode.collectAsStateWithLifecycle()
    val iotReading by viewModel.iotReading.collectAsStateWithLifecycle()
    val iotHistory by viewModel.iotHistory.collectAsStateWithLifecycle()
    val iotPolling by viewModel.iotPolling.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val livePrediction by viewModel.livePrediction.collectAsStateWithLifecycle()
    val modelUpdateStatus by viewModel.modelUpdateStatus.collectAsStateWithLifecycle()
    val calcSoilKey by viewModel.calculatorSoilKey.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in setOf(
        Routes.HOME,
        Routes.ATLAS,
        Routes.CALCULATOR,
        Routes.SETTINGS
    )

    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (settings.theme) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> systemDark
    }
    val hasDarkTopHero = currentRoute in setOf(Routes.HOME, Routes.SCAN, Routes.RESULT, Routes.ARTICLE)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDarkTheme && !hasDarkTopHero
                    isAppearanceLightNavigationBars = !isDarkTheme
                }
            }
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.HOME
            ) {
                composable(Routes.HOME) {
                    HomeScreen(
                        settings = settings,
                        latestScan = latestScan,
                        totalScansCount = scans.size,
                        iotReading = iotReading,
                        campaigns = campaigns,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onCycleTheme = {
                            val next = when (settings.theme) {
                                ThemePreference.DARK -> ThemePreference.LIGHT
                                else -> ThemePreference.DARK
                            }
                            viewModel.setTheme(next)
                        },
                        onOpenScanner = { navController.navigate(Routes.SCAN) },
                        onOpenAtlas = { navigateTopLevel(Routes.ATLAS) },
                        onOpenCalculator = { preKey ->
                            if (preKey != null) viewModel.selectSoilForCalculator(preKey)
                            navigateTopLevel(Routes.CALCULATOR)
                        },
                        onOpenIot = { navController.navigate(Routes.IOT) },
                        onOpenModelHub = { navController.navigate(Routes.MODEL_HUB) },
                        onOpenHistory = { navController.navigate(Routes.HISTORY) },
                        onOpenFaq = { navController.navigate(Routes.FAQ) },
                        onOpenScanResult = { id -> navController.navigate(Routes.result(id)) },
                        onOpenArticle = { id -> navController.navigate(Routes.article(id)) }
                    )
                }

                composable(Routes.ATLAS) {
                    EncyclopediaScreen(
                        onOpenSoilDetail = { key -> navController.navigate(Routes.soilDetail(key)) }
                    )
                }

                composable(Routes.CALCULATOR) {
                    CalculatorScreen(
                        preselectedSoilKey = calcSoilKey,
                        latestIot = iotReading
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        onSetLanguage = viewModel::setLanguage,
                        onSetTheme = viewModel::setTheme,
                        onUpdateProfile = viewModel::updateUserProfile,
                        onOpenModelHub = { navController.navigate(Routes.MODEL_HUB) },
                        onOpenIot = { navController.navigate(Routes.IOT) },
                        onOpenHistory = { navController.navigate(Routes.HISTORY) },
                        onOpenFaq = { navController.navigate(Routes.FAQ) }
                    )
                }

                composable(Routes.SCAN) {
                    ScannerScreen(
                        settings = settings,
                        isAnalyzing = isAnalyzing,
                        livePrediction = livePrediction,
                        onBack = { navController.popBackStack() },
                        onChangeInferenceMode = viewModel::setInferenceMode,
                        onCaptureBitmap = { bmp ->
                            viewModel.analyzeBitmap(bmp) { record ->
                                navController.navigate(Routes.result(record.id)) {
                                    popUpTo(Routes.SCAN) { inclusive = true }
                                }
                            }
                        },
                        onGalleryUriSelected = { uri ->
                            viewModel.analyzeGalleryUri(uri) { record ->
                                navController.navigate(Routes.result(record.id)) {
                                    popUpTo(Routes.SCAN) { inclusive = true }
                                }
                            }
                        },
                        onDemoSampleSelected = { sample ->
                            viewModel.analyzeDemoSample(sample) { record ->
                                navController.navigate(Routes.result(record.id)) {
                                    popUpTo(Routes.SCAN) { inclusive = true }
                                }
                            }
                        },
                        onLiveFrame = viewModel::runLivePreviewFrame,
                        onClearLivePrediction = viewModel::clearLivePrediction
                    )
                }

                composable(
                    route = Routes.RESULT,
                    arguments = listOf(navArgument("scanId") { type = NavType.StringType })
                ) { entry ->
                    val scanId = entry.arguments?.getString("scanId").orEmpty()
                    val record = scans.firstOrNull { it.id == scanId } ?: latestScan
                    SoilResultScreen(
                        record = record,
                        onBack = { navController.popBackStack() },
                        onOpenCalculator = { soilKey ->
                            viewModel.selectSoilForCalculator(soilKey)
                            navigateTopLevel(Routes.CALCULATOR)
                        },
                        onAttachIot = viewModel::attachCurrentIotToScan,
                        onExportPdf = viewModel::exportScanPdf,
                        onSyncCloud = viewModel::syncScanToCloud
                    )
                }

                composable(
                    route = Routes.SOIL_DETAIL,
                    arguments = listOf(navArgument("soilKey") { type = NavType.StringType })
                ) { entry ->
                    val key = entry.arguments?.getString("soilKey").orEmpty()
                    SoilDetailScreen(
                        soilKey = key,
                        onBack = { navController.popBackStack() },
                        onOpenCalculator = { soilKey ->
                            viewModel.selectSoilForCalculator(soilKey)
                            navigateTopLevel(Routes.CALCULATOR)
                        }
                    )
                }

                composable(Routes.IOT) {
                    IotMonitorScreen(
                        iotMode = iotMode,
                        currentReading = iotReading,
                        history = iotHistory,
                        sensorUrl = settings.iotSensorUrl,
                        isPolling = iotPolling,
                        onBack = { navController.popBackStack() },
                        onModeChange = viewModel::setIotMode,
                        onSelectPreset = viewModel::applyIotPreset,
                        onUpdateSimValues = viewModel::updateSimulatorValues,
                        onUpdateSensorUrl = viewModel::updateIotUrl,
                        onPollNow = viewModel::pollLiveIotNow
                    )
                }

                composable(Routes.HISTORY) {
                    HistoryScreen(
                        scans = scans,
                        onBack = { navController.popBackStack() },
                        onOpenScan = { id -> navController.navigate(Routes.result(id)) },
                        onExportPdf = viewModel::exportScanPdf,
                        onDeleteScan = viewModel::deleteScan,
                        onOpenScanner = { navController.navigate(Routes.SCAN) }
                    )
                }

                composable(Routes.MODEL_HUB) {
                    ModelHubScreen(
                        settings = settings,
                        updateStatus = modelUpdateStatus,
                        onBack = { navController.popBackStack() },
                        onSetInferenceMode = viewModel::setInferenceMode,
                        onSetHybridThreshold = viewModel::setHybridThreshold,
                        onCheckUpdate = viewModel::checkForModelUpdate,
                        onInstallUpdate = viewModel::installModelUpdate,
                        onImportLocalModel = viewModel::importLocalModel,
                        onRollbackBundled = viewModel::rollbackToBundledModel,
                        onUpdateSchedule = viewModel::updatePeriodicSyncSchedule,
                        onSaveEndpoints = viewModel::saveEndpointConfig
                    )
                }

                composable(Routes.FAQ) {
                    FaqScreen(onBack = { navController.popBackStack() })
                }

                composable(
                    route = Routes.ARTICLE,
                    arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                ) { entry ->
                    val id = entry.arguments?.getString("articleId").orEmpty()
                    val article = campaigns.firstOrNull { it.id == id }
                    ArticleDetailScreen(
                        article = article,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // Floating Dock Navigation Bar with Elevated Center AI Scan Orb
            if (showBottomBar) {
                SoilItFloatingBottomBar(
                    currentRoute = currentRoute,
                    onSelectRoute = { route -> navigateTopLevel(route) },
                    onScanClick = { navController.navigate(Routes.SCAN) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}

@Composable
private fun SoilItFloatingBottomBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        bgColor.copy(alpha = 0.92f),
                        bgColor
                    )
                )
            )
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(26.dp)),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(
                    icon = Icons.Rounded.Home,
                    label = strings.navHome,
                    selected = currentRoute == Routes.HOME,
                    onClick = { onSelectRoute(Routes.HOME) }
                )
                BottomNavItem(
                    icon = Icons.Rounded.Eco,
                    label = strings.navAtlas,
                    selected = currentRoute == Routes.ATLAS,
                    onClick = { onSelectRoute(Routes.ATLAS) }
                )
                // Center spacer for floating Scan orb
                Spacer(modifier = Modifier.size(64.dp, 40.dp))
                BottomNavItem(
                    icon = Icons.Rounded.Calculate,
                    label = strings.navTools,
                    selected = currentRoute == Routes.CALCULATOR,
                    onClick = { onSelectRoute(Routes.CALCULATOR) }
                )
                BottomNavItem(
                    icon = Icons.Rounded.Tune,
                    label = strings.navSettings,
                    selected = currentRoute == Routes.SETTINGS,
                    onClick = { onSelectRoute(Routes.SETTINGS) }
                )
            }
        }

        // Elevated Center AI Scan Button
        Box(
            modifier = Modifier
                .offset(y = (-16).dp)
                .size(62.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClick = onScanClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = strings.navScan,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) activeColor else inactiveColor
        )
    }
}
