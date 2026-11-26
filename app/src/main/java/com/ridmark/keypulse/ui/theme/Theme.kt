package com.ridmark.keypulse.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * KeyPulse Material theme.
 *
 * Uses a light/dark Material 3 style palette and the [Typography] defined in Type.kt.
 * Apply this with MaterialTheme { ... } around your Compose screen.
 */
private val LightColors = lightColors(
    primary = Color(0xFF4F46E5),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF585B71),
    background = Color(0xFFFDFBFF),
    onBackground = Color(0xFF1B1B1F),
    surface = Color(0xFFFDFBFF),
    onSurface = Color(0xFF1B1B1F),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColors(
    primary = Color(0xFFB3261E),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF585B71),
    background = Color(0xFF1B1B1F),
    onBackground = Color(0xFFE3E1E9),
    surface = Color(0xFF1B1B1F),
    onSurface = Color(0xFFE3E1E9),
    error = Color(0xFFCF6679)
)

@Composable
fun KeyPulseTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colors = colors,
        typography = com.ridmark.keypulse.ui.theme.Typography,
        content = content
    )
}