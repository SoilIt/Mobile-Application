package com.github.user.soilitouraplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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

class MainActivity : ComponentActivity() {

    private val viewModel: SoilItViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            CompositionLocalProvider(
                LocalLanguage provides settings.language,
                LocalStrings provides stringsFor(settings.language)
            ) {
                SoilItTheme(themePreference = settings.theme) {
                    SoilItRoot(viewModel = viewModel)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "SoilIt Home Light (ID)")
@Composable
fun SoilItHomePreviewLight() {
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
