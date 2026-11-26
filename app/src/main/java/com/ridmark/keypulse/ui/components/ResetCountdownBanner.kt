package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * Banner showing real-time countdown to daily 00:00 UTC reset.
 */
@Composable
fun ResetCountdownBanner() {
    val remainingState = remember { mutableStateOf(0L) }
    var remainingSeconds: Int
        get() = remainingState.value
        set(value) { remainingState.value = value }

    val now = ZonedDateTime.now(ZoneOffset.UTC)
    val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(ZoneOffset.UTC)
    val duration = Duration.between(now.toInstant(), nextMidnight.toInstant())
    remainingSeconds = duration.seconds.toInt()

    Text(
        text = "Сброс через ${formatDuration(remainingSeconds)}",
        modifier = Modifier.fillMaxWidth(),
        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
    )
}

private fun formatDuration(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}