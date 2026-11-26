package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.ui.theme.Color as ThemeColor

@Composable
fun QuotaProgressBar(
    remainingFraction: Float,
    modifier: Modifier = Modifier
) {
    val unknown = remainingFraction < 0f
    val frac = if (unknown) 1f else remainingFraction.coerceIn(0f, 1f)
    val color = when {
        unknown -> MaterialTheme.colorScheme.outline
        frac > 0.2f -> ThemeColor.quotaGood
        frac > 0.05f -> ThemeColor.quotaWarning
        else -> ThemeColor.quotaCritical
    }
    LinearProgressIndicator(
        progress = { frac },
        modifier = modifier.fillMaxWidth().height(8.dp),
        color = color,
        trackColor = MaterialTheme.colorScheme.surface
    )
}
