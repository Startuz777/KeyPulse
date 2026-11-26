package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.ridmark.keypulse.data.local.SettingsDataStore

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text(
            text = "Настройки",
            style = MaterialTheme.typography.h6
        )
        Text(
            text = "Интервал проверки: ${SettingsDataStore.intervalMinutes} мин"
        )
        Text(
            text = "Порог уведомлений: ${SettingsDataStore.thresholdPercent}%"
        )
        Text(
            text = "Уведомления: ${if (SettingsDataStore.notificationsEnabled) "Включены" else "Отключены"}"
        )
    }
}