package com.github.user.soilitouraplication.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.github.user.soilitouraplication.data.model.ThemePreference

@Immutable
data class IosColors(
    val isDark: Boolean,
    val groupedBackground: Color,
    val card: Color,
    val fill: Color,
    val secondaryFill: Color,
    val hairline: Color,
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val accent: Color,
    val accentSoft: Color,
    val earth: Color,
    val earthSoft: Color,
    val tabBarBackground: Color
)

private val LightIosPalette = IosColors(
    isDark = false,
    groupedBackground = IosLightGroupedBg,
    card = IosLightCard,
    fill = IosLightFill,
    secondaryFill = IosLightSecondaryFill,
    hairline = IosLightHairline,
    label = IosLightLabel,
    secondaryLabel = IosLightSecondaryLabel,
    tertiaryLabel = IosLightTertiaryLabel,
    accent = IosEmeraldLight,
    accentSoft = IosEmeraldSoftLight,
    earth = IosEarthLight,
    earthSoft = IosEarthSoftLight,
    tabBarBackground = Color(0xFFFBFBFD)
)

private val DarkIosPalette = IosColors(
    isDark = true,
    groupedBackground = IosDarkGroupedBg,
    card = IosDarkCard,
    fill = IosDarkElevated,
    secondaryFill = Color(0xFF242426),
    hairline = IosDarkHairline,
    label = IosDarkLabel,
    secondaryLabel = IosDarkSecondaryLabel,
    tertiaryLabel = IosDarkTertiaryLabel,
    accent = IosEmeraldDark,
    accentSoft = IosEmeraldSoftDark,
    earth = IosEarthDark,
    earthSoft = IosEarthSoftDark,
    tabBarBackground = Color(0xFF121214)
)

val LocalIosColors = staticCompositionLocalOf { LightIosPalette }

private val LightMaterialColors = lightColorScheme(
    primary = IosEmeraldLight,
    onPrimary = Color.White,
    primaryContainer = IosEmeraldSoftLight,
    onPrimaryContainer = Color(0xFF0A3621),
    secondary = IosEarthLight,
    onSecondary = Color.White,
    secondaryContainer = IosEarthSoftLight,
    onSecondaryContainer = Color(0xFF3A1E08),
    tertiary = IosSystemBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE5F1FF),
    onTertiaryContainer = Color(0xFF002B5C),
    background = IosLightGroupedBg,
    onBackground = IosLightLabel,
    surface = IosLightCard,
    onSurface = IosLightLabel,
    surfaceVariant = IosLightFill,
    onSurfaceVariant = IosLightSecondaryLabel,
    outline = IosLightHairline,
    outlineVariant = IosLightHairline,
    error = IosSystemRed,
    onError = Color.White,
    errorContainer = StatusBadBg,
    onErrorContainer = StatusBad
)

private val DarkMaterialColors = darkColorScheme(
    primary = IosEmeraldDark,
    onPrimary = Color(0xFF042613),
    primaryContainer = IosEmeraldSoftDark,
    onPrimaryContainer = Color(0xFFA7F3C5),
    secondary = IosEarthDark,
    onSecondary = Color(0xFF2A1606),
    secondaryContainer = IosEarthSoftDark,
    onSecondaryContainer = Color(0xFFF5CFA9),
    tertiary = Color(0xFF0A84FF),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF0A2442),
    onTertiaryContainer = Color(0xFFB3D7FF),
    background = IosDarkGroupedBg,
    onBackground = IosDarkLabel,
    surface = IosDarkCard,
    onSurface = IosDarkLabel,
    surfaceVariant = IosDarkElevated,
    onSurfaceVariant = IosDarkSecondaryLabel,
    outline = IosDarkHairline,
    outlineVariant = IosDarkHairline,
    error = Color(0xFFFF453A),
    onError = Color.White,
    errorContainer = Color(0xFF3A1214),
    onErrorContainer = Color(0xFFFFB3B8)
)

@Composable
fun SoilItTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val iosColors = if (useDark) DarkIosPalette else LightIosPalette
    val colorScheme = if (useDark) DarkMaterialColors else LightMaterialColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalIosColors provides iosColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SoilItTypography,
            content = content
        )
    }
}
