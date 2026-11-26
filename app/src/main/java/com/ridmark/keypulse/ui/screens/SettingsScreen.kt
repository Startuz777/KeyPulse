package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val interval by viewModel.intervalMinutes.collectAsState()
    val threshold by viewModel.thresholdPercent.collectAsState()
    val notifications by viewModel.notificationsEnabled.collectAsState()

    var intervalInput by remember { mutableStateOf(interval.toString()) }
    var thresholdInput by remember { mutableStateOf(threshold.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopAppBar(
            title = { Text("Настройки") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
            },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
            Text(
                text = "Проверка квоты",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            OutlinedTextField(
                value = intervalInput,
                onValueChange = { intervalInput = it },
                label = { Text("Интервал проверки (мин)") },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = {
                viewModel.setIntervalMinutes(intervalInput.toLongOrNull() ?: 15)
            }) {
                Text("Применить интервал")
            }

            Spacer(Modifier.padding(vertical = 8.dp))

            OutlinedTextField(
                value = thresholdInput,
                onValueChange = { thresholdInput = it },
                label = { Text("Порог уведомлений (%)") },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = {
                viewModel.setThresholdPercent(thresholdInput.toIntOrNull() ?: 20)
            }) {
                Text("Применить порог")
            }

            Spacer(Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Уведомления", style = MaterialTheme.typography.bodyLarge)
                Switch(
                    checked = notifications,
                    onCheckedChange = viewModel::setNotificationsEnabled
                )
            }

            Spacer(Modifier.padding(vertical = 16.dp))

            val statusText = if (notifications) "вкл" else "выкл"
            Text(
                text = "Текущие:
Интервал: $interval мин
Порог: $threshold%
Уведомления: $statusText",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}
