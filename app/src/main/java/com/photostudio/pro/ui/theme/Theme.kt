package com.photostudio.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object StudioColors {
    val CanvasBg = Color(0xFF0D0F14)
    val SurfaceDark = Color(0xFF151821)
    val SurfaceElevated = Color(0xFF1E222E)
    val CardBorder = Color(0xFF2A2F3F)
    val Primary = Color(0xFF7C5CFF)
    val PrimaryGlow = Color(0xFF9B82FF)
    val AccentCyan = Color(0xFF00D2D3)
    val AccentPink = Color(0xFFFF5E7E)
    val AccentGold = Color(0xFFFFC312)
    val TextPrimary = Color(0xFFF4F6FB)
    val TextSecondary = Color(0xFF9AA3B8)
    val TextMuted = Color(0xFF636B80)
    val Danger = Color(0xFFFF4757)
    val Success = Color(0xFF2ED573)
}

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioColors.Primary,
    secondary = StudioColors.AccentCyan,
    tertiary = StudioColors.AccentPink,
    background = StudioColors.CanvasBg,
    surface = StudioColors.SurfaceDark,
    surfaceVariant = StudioColors.SurfaceElevated,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = StudioColors.TextPrimary,
    onSurface = StudioColors.TextPrimary,
    onSurfaceVariant = StudioColors.TextSecondary,
    outline = StudioColors.CardBorder
)

@Composable
fun PhotoStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        content = content
    )
}
