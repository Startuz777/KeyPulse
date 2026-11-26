package com.ridmark.keypulse.ui.components

import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color as ComposeColor

/**
 * Progress bar for quota consumption.
 *
 * Colors: green (>50% remaining), amber (20..50%), red (<20% or error).
 */
@Composable
fun QuotaProgressBar(
    remainingPercent: Int,
    modifier: Modifier = Modifier
) {
    val color: ComposeColor = when {
        remainingPercent > 50 -> Color(0xFF4CAF50) // Green
        remainingPercent in 20..50 -> Color(0xFFFFC107) // Amber
        else -> Color(0xFFF44336) // Red
    }

    LinearProgressIndicator(
        progress = remainingPercent / 100f,
        modifier = modifier,
        color = color,
        trackColor = androidx.compose.material.MaterialTheme.colors.surfaceVariant
    )
}