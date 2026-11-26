package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GREEN = Color(0xFF22C55E)
private val AMBER = Color(0xFFF59E0B)
private val RED = Color(0xFFEF4444)

/**
 * Цветной индикатор остатка квоты.
 * remainingFraction < 0 = неизвестно (безлимит или нет данных) → серый.
 * Пороги по спецификации: >50% остатка — зелёный, 20..50% — янтарный, <20% — красный.
 */
@Composable
fun QuotaProgressBar(
    remainingFraction: Float,
    modifier: Modifier = Modifier
) {
    val unknown = remainingFraction < 0f
    val frac = if (unknown) 0f else remainingFraction.coerceIn(0f, 1f)
    val color = when {
        unknown -> MaterialTheme.colorScheme.outline
        frac > 0.5f -> GREEN
        frac >= 0.2f -> AMBER
        else -> RED
    }
    val track = if (unknown) MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    else MaterialTheme.colorScheme.surface

    LinearProgressIndicator(
        progress = { if (unknown) 0f else frac },
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(6.dp)),
        color = color,
        trackColor = track
    )
}
