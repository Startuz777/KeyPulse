package com.ridmark.keypulse.ui.components

import android.os.CountDownTimer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Banner showing real-time countdown to daily 00:00 UTC reset.
 *
 * Uses java.time and updates every second via CountDownTimer.
 */
@Composable
fun ResetCountdownBanner() {
    var remainingSeconds by remember { androidx.compose.ui.state.AuxiliaryIntState(0) }

    androidx.compose.runtime.remember {
        CountDownTimer(Long.MAX_VALUE, 1000L).apply {
            onTick { millisUntilFinished ->
                val now = ZonedDateTime.now(ZoneOffset.UTC)
                val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(ZoneOffset.UTC)
                val duration = Duration.between(now.toInstant(), nextMidnight.toInstant())
                remainingSeconds = duration.seconds.toInt()
            }
        }.start()
    }

    Text(
        text = "Сброс через ${formatDuration(remainingSeconds)}",
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium
    )
}

private fun formatDuration(seconds: Int): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}