package com.ridmark.keypulse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Color.primary,
    onPrimary = Color.onPrimary,
    primaryContainer = Color.statusActive,
    onPrimaryContainer = Color.onSurface,
    secondary = Color.primary,
    onSecondary = Color.onPrimary,
    background = Color.background,
    onBackground = Color.onSurface,
    surface = Color.surface,
    onSurface = Color.onSurface,
    surfaceVariant = Color.surfaceVariant,
    onSurfaceVariant = Color.onSurfaceVariant,
    outline = Color.outline,
    error = Color.error,
    onError = Color.onPrimary
)

@Composable
fun KeyPulseTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    // Тема по спецификации — всегда тёмная (фон #0b0c10).
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        content = content
    )
}
