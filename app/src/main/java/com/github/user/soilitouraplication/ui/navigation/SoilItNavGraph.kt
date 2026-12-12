package com.github.user.soilitouraplication.ui.navigation

import android.app.Activity
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.github.user.soilitouraplication.util.SoilDemoSample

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

private val TopLevelTabRoutes = setOf(
    Routes.HOME,
    Routes.ATLAS,
    Routes.CALCULATOR,
    Routes.SETTINGS
)

private val ScanPillShape = RoundedCornerShape(19.dp)
private val TabIndicatorShape = RoundedCornerShape(14.dp)

private fun detailEnterTransition(): EnterTransition =
    fadeIn(animationSpec = tween(180)) +
        slideInHorizontally(animationSpec = tween(190, easing = FastOutSlowInEasing)) { it / 14 }

private fun detailPopExitTransition(): ExitTransition =
    fadeOut(animationSpec = tween(140)) +
        slideOutHorizontally(animationSpec = tween(160, easing = FastOutSlowInEasing)) { it / 14 }

/**
 * Performance-engineered Navigation Root:
 * - StateFlows are collected SCOPED per destination (eliminating root recomposition storms!)
 * - Stabilized NavController callbacks keep IosDockedTabBar skipped during inner state updates
 * - Fast 180ms/140ms iOS-style crossfade & subtle push transitions for silky 60 FPS on 2 GB RAM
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
    val showTabBar = currentRoute in TopLevelTabRoutes

    // White status-bar icons on pure-black Camera screen, adaptive elsewhere
    val isCameraScreen = currentRoute == Routes.SCAN
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val lightIcons = !ios.isDark && !isCameraScreen
                val controller = WindowCompat.getInsetsController(window, view)
                if (controller.isAppearanceLightStatusBars != lightIcons) {
                    controller.isAppearanceLightStatusBars = lightIcons
                }
                if (controller.isAppearanceLightNavigationBars != lightIcons) {
                    controller.isAppearanceLightNavigationBars = lightIcons
                }
            }
        }
    }

    // Stabilized navigation callbacks — zero lambda churn across recompositions
    val navigateTopLevel: (String) -> Unit = remember(navController) {
        { route ->
            if (navController.currentDestination?.route != route) {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }
    val openScanner: () -> Unit = remember(navController) {
        {
            if (navController.currentDestination?.route != Routes.SCAN) {
                navController.navigate(Routes.SCAN) { launchSingleTop = true }
            }
        }
    }
    val navigateBack: () -> Unit = remember(navController) {
        { navController.popBackStack() }
    }
    val openAtlas: () -> Unit = remember(navigateTopLevel) {
        { navigateTopLevel(Routes.ATLAS) }
    }
    val openIot: () -> Unit = remember(navController) {
        { navController.navigate(Routes.IOT) { launchSingleTop = true } }
    }
    val openModelHub: () -> Unit = remember(navController) {
        { navController.navigate(Routes.MODEL_HUB) { launchSingleTop = true } }
    }
    val openHistory: () -> Unit = remember(navController) {
        { navController.navigate(Routes.HISTORY) { launchSingleTop = true } }
    }
    val openFaq: () -> Unit = remember(navController) {
        { navController.navigate(Routes.FAQ) { launchSingleTop = true } }
    }
    val openScanResult: (String) -> Unit = remember(navController) {
        { id -> navController.navigate(Routes.result(id)) { launchSingleTop = true } }
    }
    val openArticle: (String) -> Unit = remember(navController) {
        { id -> navController.navigate(Routes.article(id)) { launchSingleTop = true } }
    }
    val openSoilDetail: (String) -> Unit = remember(navController) {
        { key -> navController.navigate(Routes.soilDetail(key)) { launchSingleTop = true } }
    }
    val openCalculatorOptional: (String?) -> Unit = remember(viewModel, navigateTopLevel) {
        { preKey ->
            if (preKey != null) viewModel.selectSoilForCalculator(preKey)
            navigateTopLevel(Routes.CALCULATOR)
        }
    }
    val openCalculatorForSoil: (String) -> Unit = remember(viewModel, navigateTopLevel) {
        { soilKey ->
            viewModel.selectSoilForCalculator(soilKey)
            navigateTopLevel(Routes.CALCULATOR)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ios.groupedBackground,
        bottomBar = {
            if (showTabBar) {
                IosDockedTabBar(
                    currentRoute = currentRoute,
                    onSelectRoute = navigateTopLevel,
                    onScanClick = openScanner
                )
            }
        }
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(140)) },
            popEnterTransition = { fadeIn(animationSpec = tween(180)) },
            popExitTransition = { fadeOut(animationSpec = tween(140)) }
        ) {
            composable(Routes.HOME) {
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val latestScan by viewModel.latestScan.collectAsStateWithLifecycle()
                val scans by viewModel.scans.collectAsStateWithLifecycle()
                val iotReading by viewModel.iotReading.collectAsStateWithLifecycle()
                val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
                val onCycleTheme = remember(viewModel, ios.isDark) {
                    {
                        val next = if (ios.isDark) ThemePreference.LIGHT else ThemePreference.DARK
                        viewModel.setTheme(next)
                    }
                }

                HomeScreen(
                    settings = settings,
                    latestScan = latestScan,
                    totalScansCount = scans.size,
                    iotReading = iotReading,
                    campaigns = campaigns,
                    onToggleLanguage = viewModel::toggleLanguage,
                    onCycleTheme = onCycleTheme,
                    onOpenScanner = openScanner,
                    onOpenAtlas = openAtlas,
                    onOpenCalculator = openCalculatorOptional,
                    onOpenIot = openIot,
                    onOpenModelHub = openModelHub,
                    onOpenHistory = openHistory,
                    onOpenFaq = openFaq,
                    onOpenScanResult = openScanResult,
                    onOpenArticle = openArticle
                )
            }

            composable(Routes.ATLAS) {
                EncyclopediaScreen(onOpenSoilDetail = openSoilDetail)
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
                    onOpenModelHub = openModelHub,
                    onOpenIot = openIot,
                    onOpenHistory = openHistory,
                    onOpenFaq = openFaq
                )
            }

            composable(Routes.SCAN) {
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
                val livePrediction by viewModel.livePrediction.collectAsStateWithLifecycle()
                val onCaptureBitmap = remember(viewModel, navController) {
                    { bmp: Bitmap ->
                        viewModel.analyzeBitmap(bmp) { record ->
                            navController.navigate(Routes.result(record.id)) {
                                popUpTo(Routes.SCAN) { inclusive = true }
                            }
                        }
                    }
                }
                val onGalleryUriSelected = remember(viewModel, navController) {
                    { uri: Uri ->
                        viewModel.analyzeGalleryUri(uri) { record ->
                            navController.navigate(Routes.result(record.id)) {
                                popUpTo(Routes.SCAN) { inclusive = true }
                            }
                        }
                    }
                }
                val onDemoSampleSelected = remember(viewModel, navController) {
                    { sample: SoilDemoSample ->
                        viewModel.analyzeDemoSample(sample) { record ->
                            navController.navigate(Routes.result(record.id)) {
                                popUpTo(Routes.SCAN) { inclusive = true }
                            }
                        }
                    }
                }

                ScannerScreen(
                    settings = settings,
                    isAnalyzing = isAnalyzing,
                    livePrediction = livePrediction,
                    onBack = navigateBack,
                    onChangeInferenceMode = viewModel::setInferenceMode,
                    onCaptureBitmap = onCaptureBitmap,
                    onGalleryUriSelected = onGalleryUriSelected,
                    onDemoSampleSelected = onDemoSampleSelected,
                    onLiveFrame = viewModel::runLivePreviewFrame,
                    onDisposeScanner = viewModel::onScannerClosed
                )
            }

            composable(
                route = Routes.RESULT,
                arguments = listOf(navArgument("scanId") { type = NavType.StringType }),
                enterTransition = { detailEnterTransition() },
                popExitTransition = { detailPopExitTransition() }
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
                    onBack = navigateBack,
                    onOpenCalculator = openCalculatorForSoil,
                    onAttachIot = viewModel::attachCurrentIotToScan,
                    onExportPdf = viewModel::exportScanPdf,
                    onSyncCloud = viewModel::syncScanToCloud
                )
            }

            composable(
                route = Routes.SOIL_DETAIL,
                arguments = listOf(navArgument("soilKey") { type = NavType.StringType }),
                enterTransition = { detailEnterTransition() },
                popExitTransition = { detailPopExitTransition() }
            ) { entry ->
                val key = entry.arguments?.getString("soilKey").orEmpty()
                SoilDetailScreen(
                    soilKey = key,
                    onBack = navigateBack,
                    onOpenCalculator = openCalculatorForSoil
                )
            }

            composable(
                route = Routes.IOT,
                enterTransition = { detailEnterTransition() },
                popExitTransition = { detailPopExitTransition() }
            ) {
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
                    onBack = navigateBack,
                    onSetStreamActive = viewModel::setIotStreamActive,
                    onModeChange = viewModel::setIotMode,
                    onSelectPreset = viewModel::applyIotPreset,
                    onUpdateSimValues = viewModel::updateSimulatorValues,
                    onUpdateSensorUrl = viewModel::updateIotUrl,
                    onPollNow = viewModel::pollLiveIotNow
                )
            }

            composable(
                route = Routes.HISTORY,
                enterTransition = { detailEnterTransition() },
                popExitTransition = { detailPopExitTransition() }
            ) {
                val scans by viewModel.scans.collectAsStateWithLifecycle()
                HistoryScreen(
                    scans = scans,
                    onBack = navigateBack,
                    onOpenScan = openScanResult,
                    onExportPdf = viewModel::exportScanPdf,
                    onDeleteScan = viewModel::deleteScan,
                    onOpenScanner = openScanner
                )
            }

            composable(
                route = Routes.MODEL_HUB,
                enterTransition = { detailEnterTransition() },
                popExitTransition = { detailPopExitTransition() }
            ) {
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val updateStatus by viewModel.modelUpdateStatus.collectAsStateWithLifecycle()
                ModelHubScreen(
                    settings = settings,
                    updateStatus = updateStatus,
                    onBack = navigateBack,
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

            composable(
                route = Routes.FAQ,
                enterTransition = { detailEnterTransition() },
                popExitTransition = { detailPopExitTransition() }
            ) {
                FaqScreen(onBack = navigateBack)
            }

            composable(
                route = Routes.ARTICLE,
                arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
                enterTransition = { detailEnterTransition() },
                popExitTransition = { detailPopExitTransition() }
            ) { entry ->
                val id = entry.arguments?.getString("articleId").orEmpty()
                val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
                val article = remember(campaigns, id) { campaigns.firstOrNull { it.id == id } }
                ArticleDetailScreen(
                    article = article,
                    onBack = navigateBack
                )
            }
        }
    }
}

/**
 * Authentic Apple iOS Docked Translucent Tab Bar.
 * Crisp 0.5dp top separator, subtle active indicator pill, tactile haptics, and refined
 * 54dp x 38dp centered emerald Scan capsule aligned cleanly inside the 58dp bar.
 */
@Composable
private fun IosDockedTabBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    onScanClick: () -> Unit
) {
    val strings = LocalStrings.current
    val ios = LocalIosColors.current
    val haptics = LocalHapticFeedback.current

    val onSelectHome = remember(onSelectRoute, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectRoute(Routes.HOME)
        }
    }
    val onSelectAtlas = remember(onSelectRoute, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectRoute(Routes.ATLAS)
        }
    }
    val onSelectCalculator = remember(onSelectRoute, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectRoute(Routes.CALCULATOR)
        }
    }
    val onSelectSettings = remember(onSelectRoute, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectRoute(Routes.SETTINGS)
        }
    }
    val onScanPress = remember(onScanClick, haptics) {
        {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onScanClick()
        }
    }

    val scanBorderColor = remember(ios.isDark) {
        Color.White.copy(alpha = if (ios.isDark) 0.22f else 0.30f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ios.tabBarBackground)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = ios.hairline.copy(alpha = 0.72f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            IosTabItem(
                icon = IosIcons.Home,
                label = strings.navHome,
                selected = currentRoute == Routes.HOME,
                onClick = onSelectHome,
                modifier = Modifier.weight(1f)
            )
            IosTabItem(
                icon = IosIcons.Leaf,
                label = strings.navAtlas,
                selected = currentRoute == Routes.ATLAS,
                onClick = onSelectAtlas,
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
                        .size(width = 54.dp, height = 38.dp)
                        .clip(ScanPillShape)
                        .background(ios.accent)
                        .border(0.5.dp, scanBorderColor, ScanPillShape)
                        .clickable(onClick = onScanPress),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = IosIcons.Camera,
                        contentDescription = strings.navScan,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IosTabItem(
                icon = IosIcons.Calculator,
                label = strings.navTools,
                selected = currentRoute == Routes.CALCULATOR,
                onClick = onSelectCalculator,
                modifier = Modifier.weight(1f)
            )
            IosTabItem(
                icon = IosIcons.Gear,
                label = strings.navSettings,
                selected = currentRoute == Routes.SETTINGS,
                onClick = onSelectSettings,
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
    val tint by animateColorAsState(
        targetValue = if (selected) ios.accent else ios.tertiaryLabel,
        animationSpec = tween(150),
        label = "iosTabTint"
    )
    val pillBackground by animateColorAsState(
        targetValue = if (selected) ios.accentSoft else Color.Transparent,
        animationSpec = tween(150),
        label = "iosTabPill"
    )
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 28.dp)
                .clip(TabIndicatorShape)
                .background(pillBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = tint,
            maxLines = 1
        )
    }
}
