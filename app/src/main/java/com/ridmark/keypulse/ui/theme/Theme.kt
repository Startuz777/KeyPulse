package com.ridmark.keypulse.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = com.ridmark.keypulse.ui.theme.Color.primary,
    onPrimary = com.ridmark.keypulse.ui.theme.Color.onPrimary,
    primaryContainer = com.ridmark.keypulse.ui.theme.Color.secondaryContainer,
    onPrimaryContainer = com.ridmark.keypulse.ui.theme.Color.onSecondaryContainer,
    secondary = com.ridmark.keypulse.ui.theme.Color.secondary,
    onSecondary = com.ridmark.keypulse.ui.theme.Color.onSecondary,
    background = com.ridmark.keypulse.ui.theme.Color.background,
    onBackground = com.ridmark.keypulse.ui.theme.Color.onBackground,
    surface = com.ridmark.keypulse.ui.theme.Color.surface,
    onSurface = com.ridmark.keypulse.ui.theme.Color.onSurface,
    surfaceVariant = com.ridmark.keypulse.ui.theme.Color.surfaceVariant,
    onSurfaceVariant = com.ridmark.keypulse.ui.theme.Color.onSurfaceVariant,
    outline = com.ridmark.keypulse.ui.theme.Color.outline,
    error = com.ridmark.keypulse.ui.theme.Color.error,
    onError = com.ridmark.keypulse.ui.theme.Color.onError
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1E4A),
    secondary = Color(0xFF6366F1),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun KeyPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content
    )
}
