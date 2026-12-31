package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    DARK("Dark Mode"),
    LIGHT("Light Mode"),
    SYSTEM("System Default")
}

private val AurexDarkColorScheme = darkColorScheme(
    primary = AurexGold,
    onPrimary = ObsidianBlack,
    primaryContainer = AurexGoldDarkSurface,
    onPrimaryContainer = AurexGoldBright,
    secondary = AurexGoldDeep,
    onSecondary = ObsidianBlack,
    secondaryContainer = ObsidianSurfaceHighest,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = MarketGreenDark,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondaryDark,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1F2028),
    error = MarketRedDark,
    onError = PureWhite,
    errorContainer = MarketRedBgDark,
    onErrorContainer = MarketRedDark
)

private val AurexLightColorScheme = lightColorScheme(
    primary = AurexGold,
    onPrimary = ObsidianBlack,
    primaryContainer = AurexGoldLightSurface,
    onPrimaryContainer = ObsidianBlack,
    secondary = Color(0xFF181920),
    onSecondary = PureWhite,
    secondaryContainer = LightSurfaceHigh,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = MarketGreenLight,
    onTertiary = PureWhite,
    background = LightCanvas,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder,
    outlineVariant = Color(0xFFEAECEF),
    error = MarketRedLight,
    onError = PureWhite,
    errorContainer = MarketRedBgLight,
    onErrorContainer = MarketRedLight
)

val AurexShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun AurexTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) AurexDarkColorScheme else AurexLightColorScheme
    val extendedColors = if (isDark) DarkAurexExtendedColors else LightAurexExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalAurexColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AurexTypography,
            shapes = AurexShapes,
            content = content
        )
    }
}

object AurexThemeTokens {
    val colors: AurexExtendedColors
        @Composable get() = LocalAurexColors.current
}
