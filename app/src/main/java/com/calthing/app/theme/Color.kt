package com.calthing.app.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val NothingRed = Color(0xFFD71921)

@Immutable
data class CalthingColors(
    val background: Color,
    val card: Color,
    val surface: Color,
    val numberKey: Color,
    val functionKey: Color,
    val operatorBackground: Color,
    val operatorContent: Color,
    val equalsBackground: Color,
    val equalsContent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val dotGrid: Color,
    val accentRed: Color,
    val statusReadyDot: Color,
    val isDark: Boolean
)

val DarkCalthingColors = CalthingColors(
    background = Color(0xFF000000),
    card = Color(0xFF0A0A0A),
    surface = Color(0xFF141414),
    numberKey = Color(0xFF1C1C1C),
    functionKey = Color(0xFF262626),
    operatorBackground = Color(0xFFFFFFFF),
    operatorContent = Color(0xFF000000),
    equalsBackground = NothingRed,
    equalsContent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF8E8E93),
    dotGrid = Color(0x18FFFFFF),
    accentRed = NothingRed,
    statusReadyDot = Color(0xFF5C5C60),
    isDark = true
)

val LightCalthingColors = CalthingColors(
    background = Color(0xFFEAEAEA),
    card = Color(0xFFF7F7F7),
    surface = Color(0xFFE2E2E2),
    numberKey = Color(0xFFE5E5E5),
    functionKey = Color(0xFFD4D4D4),
    operatorBackground = Color(0xFF111111),
    operatorContent = Color(0xFFFFFFFF),
    equalsBackground = NothingRed,
    equalsContent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF111111),
    textSecondary = Color(0xFF5C5C60),
    dotGrid = Color(0x1A111111),
    accentRed = NothingRed,
    statusReadyDot = Color(0xFF8E8E93),
    isDark = false
)

val LocalCalthingColors = staticCompositionLocalOf { DarkCalthingColors }
