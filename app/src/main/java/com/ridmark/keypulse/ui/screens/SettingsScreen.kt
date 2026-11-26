package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Slider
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridmark.keypulse.data.local.SettingsDataStore

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val interval by viewModel.intervalMinutes.collectAsState()
    val threshold by viewModel.thresholdPercent.collectAsState()
    val monitoring by viewModel.notificationsEnabled.collectAsState()

    var intervalExpanded by remember { mutableStateOf(false) }

    val intervalLabels = mapOf(15L to "15 мин", 30L to "30 мин", 60L to "1 час", 180L to "3 часа", 360L to "6 часов")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TopAppBar(
            title = { Text("Настройки") },
            navigationIcon = {
                androidx.compose.material3.IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
            },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
        Spacer(Modifier.height(16.dp))

        // Интервал проверки
        SectionTitle("Интервал проверки квоты")
        IntervalRow(
            label = intervalLabels[interval] ?: interval.toString() + " мин",
            expanded = intervalExpanded,
            onToggle = { intervalExpanded = !intervalExpanded }
        )
        if (intervalExpanded) {
            Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp)) {
                intervalLabels.entries.forEach { (minutes, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = { viewModel.setIntervalMinutes(minutes); intervalExpanded = false }),
                        verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
                    ) {
                        Text(text = label, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.weight(1f))
                        if (minutes == interval) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    DividerLight()
                }
            }
        }

        // Порог уведомлений
        SectionTitle("Порог уведомлений (% остатка квоты)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = threshold.toString() + "%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Slider(
                value = threshold.toFloat(),
                onValueChange = { viewModel.setThresholdPercent(it.toInt()) },
                valueRange = 5f..50f,
                steps = 45,
                modifier = Modifier.weight(1f)
            )
            Text(text = "50%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LinearProgressIndicator(
            progress = threshold / 100f,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.primary
        )

        // Мониторинг
        SectionTitle("Фоновый мониторинг")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Включить автоматические проверки", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Проверять ключи каждые $interval мин в фоне", style = MaterialTheme.typography.caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = monitoring,
                onCheckedChange = viewModel::setNotificationsEnabled
            )
        }

        DividerLight(verticalPadding = 16.dp)

        // Информация
        SectionTitle("О приложении")
        InfoRow("Версия", "1.1.0")
        InfoRow("Пакет", "com.ridmark.keypulse")

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SectionTitle(text: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DividerLight(verticalPadding: Dp = 4.dp) {
    androidx.compose.foundation.layout.Spacer(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(vertical = verticalPadding)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    )
}

@Composable
fun IntervalRow(label: String, expanded: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = if (expanded) androidx.compose.material.icons.filled.ArrowDropUp else androidx.compose.material.icons.filled.ArrowDropDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    DividerLight()
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.foundation.layout.Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}
