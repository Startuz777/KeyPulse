package com.ridmark.keypulse.ui.components

import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun QuotaProgressBar(
    remainingPercent: Int,
    modifier: Modifier = Modifier
) {
    val color = when {
        remainingPercent > 50 -> Color(0xFF4CAF50)
        remainingPercent in 20..50 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }

    LinearProgressIndicator(
        progress = remainingPercent / 100f,
        modifier = modifier,
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
    )
}