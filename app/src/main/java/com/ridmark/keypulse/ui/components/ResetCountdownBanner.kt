package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime

@Composable
fun ResetCountdownBanner(modifier: Modifier = Modifier) {
    val remainingState = remember { mutableStateOf(Duration.ZERO) }
    val displayText = remember { mutableStateOf("00:00:00") }

    // Compute remaining time to next UTC midnight
    fun updateCountdown() {
        val now = Instant.now()
        val utc = ZoneOffset.UTC
        val todayMidnight = ZonedDateTime.ofInstant(now, utc).toLocalDate().atStartOfDay(utc).toInstant()
        val nextMidnight = if (now.isAfter(todayMidnight)) todayMidnight.plusSeconds(86400) else todayMidnight
        val diff = Duration.between(now, nextMidnight)
        remainingState.value = diff
        val hours = diff.toHoursPart()
        val minutes = diff.toMinutesPart()
        val seconds = diff.toSecondsPart()
        displayText.value = String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    // Start a timer to update every second
    androidx.compose.runtime.LaunchedEffect(key1 = true) {
        while (true) {
            updateCountdown()
            try {
                Thread.sleep(1000)
            } catch (e: InterruptedException) {
                break
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        color = Color.LightGray,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Обновление квот через: ${displayText.value}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray
            )
        }
    }
}
