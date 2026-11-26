package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.SettingsDataStore

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.titleLarge
        )
        Text(text = "Check interval: ${SettingsDataStore.intervalMinutes} min")
        Text(text = "Notification threshold: ${SettingsDataStore.thresholdPercent}%")
        Text(
            text = "Notifications: ${if (SettingsDataStore.notificationsEnabled) "Enabled" else "Disabled"}"
        )
    }
}