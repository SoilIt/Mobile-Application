package com.github.user.soilitouraplication

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.ReportDrawn
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.user.soilitouraplication.data.catalog.AgronomyContent
import com.github.user.soilitouraplication.data.model.AppLanguage
import com.github.user.soilitouraplication.data.model.AppSettings
import com.github.user.soilitouraplication.data.model.IotReading
import com.github.user.soilitouraplication.data.model.IotSourceMode
import com.github.user.soilitouraplication.data.model.SoilConditionStatus
import com.github.user.soilitouraplication.data.model.ThemePreference
import com.github.user.soilitouraplication.ui.navigation.SoilItRoot
import com.github.user.soilitouraplication.ui.screens.HomeScreen
import com.github.user.soilitouraplication.ui.theme.SoilItTheme
import com.github.user.soilitouraplication.ui.viewmodel.SoilItViewModel
import com.github.user.soilitouraplication.util.LocalLanguage
import com.github.user.soilitouraplication.util.LocalStrings
import com.github.user.soilitouraplication.util.stringsFor
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {

    private val viewModel: SoilItViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            // Observe strictly language & theme at root so profile/model/endpoint edits
            // never cause full-tree recompositions.
            val language by remember(viewModel) {
                viewModel.settings.map { it.language }.distinctUntilChanged()
            }.collectAsStateWithLifecycle(initialValue = viewModel.settings.value.language)
            val theme by remember(viewModel) {
                viewModel.settings.map { it.theme }.distinctUntilChanged()
            }.collectAsStateWithLifecycle(initialValue = viewModel.settings.value.theme)
            val strings = remember(language) { stringsFor(language) }

            CompositionLocalProvider(
                LocalLanguage provides language,
                LocalStrings provides strings
            ) {
                SoilItTheme(themePreference = theme) {
                    ReportDrawn()
                    SoilItRoot(viewModel = viewModel)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "SoilIt iOS Light")
@Composable
fun SoilItIosHomePreview() {
    CompositionLocalProvider(
        LocalLanguage provides AppLanguage.INDONESIAN,
        LocalStrings provides stringsFor(AppLanguage.INDONESIAN)
    ) {
        SoilItTheme(themePreference = ThemePreference.LIGHT) {
            HomeScreen(
                settings = AppSettings(userDisplayName = "Aisy"),
                latestScan = null,
                totalScansCount = 0,
                iotReading = IotReading(25.4f, 48f, SoilConditionStatus.GOOD, IotSourceMode.SIMULATOR),
                campaigns = AgronomyContent.campaigns,
                onToggleLanguage = {},
                onCycleTheme = {},
                onOpenScanner = {},
                onOpenAtlas = {},
                onOpenCalculator = {},
                onOpenIot = {},
                onOpenModelHub = {},
                onOpenHistory = {},
                onOpenFaq = {},
                onOpenScanResult = {},
                onOpenArticle = {}
            )
        }
    }
}
