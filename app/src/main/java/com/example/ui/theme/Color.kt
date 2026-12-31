package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Brand Palette
val ObsidianBlack = Color(0xFF0B0B0D)
val ObsidianSurface = Color(0xFF141418)
val ObsidianSurfaceHigh = Color(0xFF1C1D24)
val ObsidianSurfaceHighest = Color(0xFF252630)
val ObsidianBorder = Color(0xFF2A2C36)

val AurexGold = Color(0xFFF5C518)
val AurexGoldBright = Color(0xFFFFD84D)
val AurexGoldDeep = Color(0xFFD49B0B)
val AurexGoldDarkSurface = Color(0xFF26200D)
val AurexGoldLightSurface = Color(0xFFFFF8DF)

val PureWhite = Color(0xFFFFFFFF)
val LightCanvas = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFF6F7F9)
val LightSurfaceHigh = Color(0xFFECEEF3)
val LightBorder = Color(0xFFE1E4EC)

// Text Hierarchy
val TextPrimaryDark = Color(0xFFFFFFFF)
val TextSecondaryDark = Color(0xFF9499A6)
val TextMutedDark = Color(0xFF636877)

val TextPrimaryLight = Color(0xFF0B0B0D)
val TextSecondaryLight = Color(0xFF5E6673)
val TextMutedLight = Color(0xFF8B93A1)

// Market Semantic Colors
val MarketGreenDark = Color(0xFF0ECB81)
val MarketGreenLight = Color(0xFF0A9D63)
val MarketGreenBgDark = Color(0x1F0ECB81)
val MarketGreenBgLight = Color(0x1A0A9D63)

val MarketRedDark = Color(0xFFF6465D)
val MarketRedLight = Color(0xFFDC263F)
val MarketRedBgDark = Color(0x1FF6465D)
val MarketRedBgLight = Color(0x1ADC263F)

val InfoBlue = Color(0xFF3B82F6)
val WarningAmber = Color(0xFFF59E0B)

@Immutable
data class AurexExtendedColors(
    val isDark: Boolean,
    val gold: Color,
    val goldDeep: Color,
    val goldContainer: Color,
    val onGold: Color,
    val positive: Color,
    val positiveContainer: Color,
    val negative: Color,
    val negativeContainer: Color,
    val cardBorder: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val elevatedSurface: Color,
    val goldGradient: Brush,
    val obsidianGoldGradient: Brush,
    val positiveDepth: Color,
    val negativeDepth: Color
)

val DarkAurexExtendedColors = AurexExtendedColors(
    isDark = true,
    gold = AurexGold,
    goldDeep = AurexGoldDeep,
    goldContainer = AurexGoldDarkSurface,
    onGold = ObsidianBlack,
    positive = MarketGreenDark,
    positiveContainer = MarketGreenBgDark,
    negative = MarketRedDark,
    negativeContainer = MarketRedBgDark,
    cardBorder = ObsidianBorder,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    elevatedSurface = ObsidianSurfaceHigh,
    goldGradient = Brush.horizontalGradient(listOf(AurexGoldBright, AurexGold, AurexGoldDeep)),
    obsidianGoldGradient = Brush.linearGradient(
        listOf(Color(0xFF1A170D), ObsidianSurface, Color(0xFF121216))
    ),
    positiveDepth = Color(0x280ECB81),
    negativeDepth = Color(0x28F6465D)
)

val LightAurexExtendedColors = AurexExtendedColors(
    isDark = false,
    gold = AurexGold,
    goldDeep = Color(0xFFB88300),
    goldContainer = AurexGoldLightSurface,
    onGold = ObsidianBlack,
    positive = MarketGreenLight,
    positiveContainer = MarketGreenBgLight,
    negative = MarketRedLight,
    negativeContainer = MarketRedBgLight,
    cardBorder = LightBorder,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    elevatedSurface = LightSurfaceHigh,
    goldGradient = Brush.horizontalGradient(listOf(AurexGold, AurexGoldDeep)),
    obsidianGoldGradient = Brush.linearGradient(
        listOf(Color(0xFFFFFBF0), PureWhite, Color(0xFFF9F6EB))
    ),
    positiveDepth = Color(0x220A9D63),
    negativeDepth = Color(0x22DC263F)
)

val LocalAurexColors = staticCompositionLocalOf { DarkAurexExtendedColors }
