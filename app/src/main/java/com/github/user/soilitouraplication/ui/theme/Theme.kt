package com.github.user.soilitouraplication.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.github.user.soilitouraplication.data.model.ThemePreference

private val LightColors = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestPrimaryContainer,
    onPrimaryContainer = ForestOnPrimaryContainer,
    secondary = EarthSecondary,
    onSecondary = Color.White,
    secondaryContainer = EarthSecondaryContainer,
    onSecondaryContainer = EarthOnSecondaryContainer,
    tertiary = MoistureTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MoistureTertiaryContainer,
    onTertiaryContainer = MoistureOnTertiaryContainer,
    background = MineralCreamBg,
    onBackground = MineralOnSurface,
    surface = MineralSurface,
    onSurface = MineralOnSurface,
    surfaceVariant = MineralSurfaceVariant,
    onSurfaceVariant = MineralOnSurfaceVariant,
    outline = MineralOutline,
    outlineVariant = Color(0xFFE3E9DA),
    error = StatusBad,
    onError = Color.White,
    errorContainer = StatusBadBg,
    onErrorContainer = Color(0xFF4A0F0A)
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = Color(0xFF2D1605),
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = Color(0xFFFFDCC2),
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF05242E),
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = Color(0xFFC5EBF7),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF243029),
    error = Color(0xFFFF897D),
    onError = Color(0xFF56120B),
    errorContainer = Color(0xFF4A1814),
    onErrorContainer = Color(0xFFFFDAD6)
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

    val colorScheme = if (useDark) DarkColors else LightColors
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SoilItTypography,
        content = content
    )
}
