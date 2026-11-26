package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun QuotaProgressBar(
    remainingFraction: Float,
    modifier: Modifier = Modifier
) {
    val frac = remainingFraction.coerceIn(0f, 1f)
    val color = when {
        frac > 0.2f -> Color(0xFF4CAF50)   // зелёный (>20%)
        frac > 0.05f -> Color(0xFFFFA000) // янтарный (5%–20%)
        else -> Color(0xFFF44336)         // красный (<5% или неизвестно)
    }
    LinearProgressIndicator(
        progress = frac,
        modifier = modifier.fillMaxWidth(),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
}