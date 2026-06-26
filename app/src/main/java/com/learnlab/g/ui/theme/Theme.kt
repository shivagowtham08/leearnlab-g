package com.learnlab.g.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary            = Violet500,
    onPrimary          = Color.White,
    primaryContainer   = SurfHigh,
    onPrimaryContainer = OffWhite,
    secondary          = Cyan500,
    onSecondary        = Color.Black,
    background         = BgDeep,
    onBackground       = OffWhite,
    surface            = SurfMid,
    onSurface          = OffWhite,
    surfaceVariant     = SurfBase,
    onSurfaceVariant   = LavGray,
)

private val LightColors = lightColorScheme(
    primary            = Color(0xFF0066CC),
    onPrimary          = Color.White,
    primaryContainer   = Color(0xFFBBDEFB),
    onPrimaryContainer = Color(0xFF0A1A2E),
    secondary          = Color(0xFF00A896),
    onSecondary        = Color.White,
    background         = Color(0xFFF0F7FF),
    onBackground       = Color(0xFF0A1A2E),
    surface            = Color(0xFFF5F9FF),
    onSurface          = Color(0xFF0A1A2E),
    surfaceVariant     = Color(0xFFE1F0FA),
    onSurfaceVariant   = Color(0xFF3A5A7A),
)

@Composable
fun LearnLabTheme(isDark: Boolean = true, content: @Composable () -> Unit) {
    val appColors = if (isDark) DarkAppColors else LightAppColors
    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = if (isDark) DarkColors else LightColors,
            typography  = LearnLabTypography,
            content     = content
        )
    }
}
