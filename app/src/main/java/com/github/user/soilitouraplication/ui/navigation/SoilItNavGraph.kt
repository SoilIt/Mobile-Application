package com.github.user.soilitouraplication.ui.navigation

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.github.user.soilitouraplication.ui.components.IosIcons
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
import com.github.user.soilitouraplication.ui.theme.LocalIosColors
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

/**
 * Performance-engineered Navigation Root:
 * - StateFlows are collected SCOPED per destination (eliminating root recomposition storms!)
 * - Clean Apple iOS Docked Translucent Tab Bar (zero overhanging FAB obstructing content)
 * - Automatic status-bar contrast adaptation for full-black Camera screen
 */
@Composable
fun SoilItRoot(viewModel: SoilItViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val ios = LocalIosColors.current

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
    val showTabBar = currentRoute in setOf(
        Routes.HOME,
        Routes.ATLAS,
        Routes.CALCULATOR,
        Routes.SETTINGS
    )

    // White status-bar icons on pure-black Camera screen, adaptive elsewhere
    val isCameraScreen = currentRoute == Routes.SCAN
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !ios.isDark && !isCameraScreen
                    isAppearanceLightNavigationBars = !ios.isDark && !isCameraScreen
                }
            }
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ios.groupedBackground,
        bottomBar = {
            if (showTabBar) {
                IosDockedTabBar(
                    currentRoute = currentRoute,
                    onSelectRoute = ::navigateTopLevel,
                    onScanClick = { navController.navigate(Routes.SCAN) }
                )
            }
        }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.HOME) {
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val latestScan by viewModel.latestScan.collectAsStateWithLifecycle()
                val scans by viewModel.scans.collectAsStateWithLifecycle()
                val iotReading by viewModel.iotReading.collectAsStateWithLifecycle()
                val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()

                HomeScreen(
                    settings = settings,
                    latestScan = latestScan,
                    totalScansCount = scans.size,
                    iotReading = iotReading,
                    campaigns = campaigns,
                    onToggleLanguage = viewModel::toggleLanguage,
                    onCycleTheme = {
                        val next = if (ios.isDark) ThemePreference.LIGHT else ThemePreference.DARK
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
                val calcSoilKey by viewModel.calculatorSoilKey.collectAsStateWithLifecycle()
                val iotReading by viewModel.iotReading.collectAsStateWithLifecycle()
                CalculatorScreen(
                    preselectedSoilKey = calcSoilKey,
                    latestIot = iotReading
                )
            }

            composable(Routes.SETTINGS) {
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                SettingsScreen(
                    settings = settings,
                    isLowRamDevice = viewModel.isLowRamDevice,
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
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
                val livePrediction by viewModel.livePrediction.collectAsStateWithLifecycle()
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
                    onDisposeScanner = viewModel::onScannerClosed
                )
            }

            composable(
                route = Routes.RESULT,
                arguments = listOf(navArgument("scanId") { type = NavType.StringType })
            ) { entry ->
                val scanId = entry.arguments?.getString("scanId").orEmpty()
                val scans by viewModel.scans.collectAsStateWithLifecycle()
                val latestScan by viewModel.latestScan.collectAsStateWithLifecycle()
                val record = remember(scans, latestScan, scanId) {
                    scans.firstOrNull { it.id == scanId } ?: latestScan
                }
                val predictions = remember(record?.topPredictionsJson) {
                    record?.let { viewModel.parsePredictions(it.topPredictionsJson) }.orEmpty()
                }
                SoilResultScreen(
                    record = record,
                    predictions = predictions,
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
                val iotMode by viewModel.iotMode.collectAsStateWithLifecycle()
                val iotReading by viewModel.iotReading.collectAsStateWithLifecycle()
                val iotHistory by viewModel.iotHistory.collectAsStateWithLifecycle()
                val iotPolling by viewModel.iotPolling.collectAsStateWithLifecycle()
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                IotMonitorScreen(
                    iotMode = iotMode,
                    currentReading = iotReading,
                    history = iotHistory,
                    sensorUrl = settings.iotSensorUrl,
                    isPolling = iotPolling,
                    onBack = { navController.popBackStack() },
                    onSetStreamActive = viewModel::setIotStreamActive,
                    onModeChange = viewModel::setIotMode,
                    onSelectPreset = viewModel::applyIotPreset,
                    onUpdateSimValues = viewModel::updateSimulatorValues,
                    onUpdateSensorUrl = viewModel::updateIotUrl,
                    onPollNow = viewModel::pollLiveIotNow
                )
            }

            composable(Routes.HISTORY) {
                val scans by viewModel.scans.collectAsStateWithLifecycle()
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
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val updateStatus by viewModel.modelUpdateStatus.collectAsStateWithLifecycle()
                ModelHubScreen(
                    settings = settings,
                    updateStatus = updateStatus,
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
                val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
                val article = remember(campaigns, id) { campaigns.firstOrNull { it.id == id } }
                ArticleDetailScreen(
                    article = article,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

/**
 * Authentic Apple iOS Docked Translucent Tab Bar.
 * Crisp 0.5dp top separator, refined SF-style icons, compact centered emerald Scan capsule
 * cleanly aligned INSIDE the bar so zero scrolling content is ever blocked.
 */
@Composable
private fun IosDockedTabBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    onScanClick: () -> Unit
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ios.tabBarBackground)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = ios.hairline.copy(alpha = 0.7f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            IosTabItem(
                icon = IosIcons.Home,
                label = strings.navHome,
                selected = currentRoute == Routes.HOME,
                onClick = { onSelectRoute(Routes.HOME) },
                modifier = Modifier.weight(1f)
            )
            IosTabItem(
                icon = IosIcons.Leaf,
                label = strings.navAtlas,
                selected = currentRoute == Routes.ATLAS,
                onClick = { onSelectRoute(Routes.ATLAS) },
                modifier = Modifier.weight(1f)
            )
            // Sleek integrated iOS Scan pill button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 52.dp, height = 36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(ios.accent)
                        .clickable(onClick = onScanClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IosIcons.Camera,
                        contentDescription = strings.navScan,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IosTabItem(
                icon = IosIcons.Calculator,
                label = strings.navTools,
                selected = currentRoute == Routes.CALCULATOR,
                onClick = { onSelectRoute(Routes.CALCULATOR) },
                modifier = Modifier.weight(1f)
            )
            IosTabItem(
                icon = IosIcons.Gear,
                label = strings.navSettings,
                selected = currentRoute == Routes.SETTINGS,
                onClick = { onSelectRoute(Routes.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun IosTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ios = LocalIosColors.current
    val tint = if (selected) ios.accent else ios.tertiaryLabel
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = tint,
            maxLines = 1
        )
    }
}
