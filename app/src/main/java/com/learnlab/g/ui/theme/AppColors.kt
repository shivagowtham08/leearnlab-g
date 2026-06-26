package com.learnlab.g.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColors(
    val bgTop: Color,
    val bgBottom: Color,
    val surface: Color,
    val surfaceCard: Color,
    val cardBorder: Color,
    val accent: Color,
    val accentAlt: Color,
    val accentContainer: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val successGreen: Color,
    val railFade: Color,
    val isDark: Boolean,
)

val DarkAppColors = AppColors(
    bgTop           = BgDeep,
    bgBottom        = BgUpper,
    surface         = SurfBase,
    surfaceCard     = SurfMid,
    cardBorder      = BorderFaint,
    accent          = Violet500,
    accentAlt       = Cyan500,
    accentContainer = SurfHigh,
    onSurface       = OffWhite,
    onSurfaceMuted  = LavGray,
    successGreen    = VerdGreen,
    railFade        = BgDeep,
    isDark          = true,
)

val LightAppColors = AppColors(
    bgTop           = Color(0xFFF0F7FF),
    bgBottom        = Color(0xFFC5E0F5),
    surface         = Color(0xFFF5F9FF),
    surfaceCard     = Color(0xFFE1F0FA),
    cardBorder      = Color(0xFF72B8E8),
    accent          = Color(0xFF0066CC),
    accentAlt       = Color(0xFF00A896),
    accentContainer = Color(0xFFBBDEFB),
    onSurface       = Color(0xFF0A1A2E),
    onSurfaceMuted  = Color(0xFF3A5A7A),
    successGreen    = Color(0xFF2E7D32),
    railFade        = Color(0xFFF0F7FF),
    isDark          = false,
)

val LocalAppColors = compositionLocalOf<AppColors> { DarkAppColors }
