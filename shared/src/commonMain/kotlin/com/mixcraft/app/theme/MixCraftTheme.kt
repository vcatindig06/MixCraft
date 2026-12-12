package com.mixcraft.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MixCraftColors {
    val Canvas = Color(0xFF141619)
    val Surface = Color(0xFF1E2228)
    val Raised = Color(0xFF272C33)
    val Divider = Color(0xFF3A414B)
    val TextPrimary = Color(0xFFF2F4F6)
    val TextSecondary = Color(0xFFAAB2BC)
    val MeterTrack = Color(0xFF343B44)
    val Amber = Color(0xFFFF8A00)
    val Danger = Color(0xFFFF3B30)
}

private val MixCraftDarkScheme = darkColorScheme(
    primary = MixCraftColors.Amber,
    onPrimary = MixCraftColors.Canvas,
    secondary = MixCraftColors.TextSecondary,
    onSecondary = MixCraftColors.Canvas,
    background = MixCraftColors.Canvas,
    onBackground = MixCraftColors.TextPrimary,
    surface = MixCraftColors.Surface,
    onSurface = MixCraftColors.TextPrimary,
    surfaceVariant = MixCraftColors.Raised,
    onSurfaceVariant = MixCraftColors.TextSecondary,
    outline = MixCraftColors.Divider,
    error = MixCraftColors.Danger
)

@Composable
fun MixCraftTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MixCraftDarkScheme,
        content = content
    )
}
