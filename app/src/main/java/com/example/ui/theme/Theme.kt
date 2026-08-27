package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CortexColorScheme = darkColorScheme(
    primary = BluePrimary,
    onPrimary = CortexDark,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueLight,
    secondary = BlueCyan,
    onSecondary = CortexDark,
    tertiary = IndigoAccent,
    background = CortexDark,
    onBackground = TextPrimary,
    surface = CortexCard,
    onSurface = TextPrimary,
    surfaceVariant = CortexCardHover,
    onSurfaceVariant = TextSecondary,
    outline = CortexBorder,
    outlineVariant = CortexBorderActive
)

@Composable
fun CortexAITheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CortexColorScheme,
        typography = Typography,
        content = content
    )
}
