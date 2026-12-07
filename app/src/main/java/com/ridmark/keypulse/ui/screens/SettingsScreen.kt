package com.ridmark.keypulse.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.worker.QuotaCheckWorker
import com.ridmark.keypulse.worker.VersionCheckWorker
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val interval by viewModel.intervalMinutes.collectAsState()
    val threshold by viewModel.thresholdPercent.collectAsState()
    val monitoring by viewModel.monitoringEnabled.collectAsState()
    val autoUpdateEnabled by viewModel.autoUpdateCheckEnabled.collectAsState()
    val lastCheckResult by viewModel.lastCheckResult.collectAsState()
    val isDownloading by viewModel.isDownloading.collectAsState()
    val lastUpdateApkUrl by viewModel.lastUpdateApkUrl.collectAsState()
    val updateDialog by viewModel.updateDialog.collectAsState()
    val appVersion by viewModel.appVersion.collectAsState()
    val context = LocalContext.current

    // Автоматическая проверка при открытии экрана настроек (если включена автопроверка)
    LaunchedEffect(autoUpdateEnabled) {
        if (autoUpdateEnabled) {
            viewModel.checkForUpdates(context)
        }
    }

    // Загрузить версию приложения при входе на экран
    LaunchedEffect(Unit) {
        viewModel.loadVersion(context)
    }

    LaunchedEffect(interval, monitoring) {
        val wm = WorkManager.getInstance(context)
        if (!monitoring) {
            wm.cancelUniqueWork("quota-check")
        } else {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<QuotaCheckWorker>(interval, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(
                "quota-check",
                ExistingPeriodicWorkPolicy.REPLACE,
                request
            )
        }
    }

    // Фоновый воркер проверки обновлений
    LaunchedEffect(autoUpdateEnabled) {
        val wm = WorkManager.getInstance(context)
        if (autoUpdateEnabled) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<VersionCheckWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(
                "version-check",
                ExistingPeriodicWorkPolicy.REPLACE,
                request
            )
        } else {
            wm.cancelUniqueWork("version-check")
        }
    }

    val intervalExpanded = remember { mutableStateOf(false) }
    val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsState(false)

    val intervalLabels = mapOf(15L to "15 мин", 30L to "30 мин", 60L to "1 час", 180L to "3 часа", 360L to "6 часов")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        TopAppBar(
            title = { Text("Настройки") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.ui.graphics.Color(0xFF23272F))
        )
        Spacer(Modifier.height(16.dp))

        // Интервал проверки
        SectionTitle("Интервал проверки квоты")
        IntervalRow(
            label = intervalLabels[interval] ?: interval.toString() + " мин",
            expanded = intervalExpanded.value,
            onToggle = { intervalExpanded.value = !intervalExpanded.value }
        )
        if (intervalExpanded.value) {
            Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp)) {
                intervalLabels.forEach { (mins, label) ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(label, style = MaterialTheme.typography.bodyLarge)
                                if (mins == interval) {
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        },
                        onClick = {
                            viewModel.setIntervalMinutes(mins)
                            intervalExpanded.value = false
                        }
                    )
                }
            }
        }

        DividerLight()

        // Порог уведомлений
        SectionTitle("Порог уведомлений о низкой квоте")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Slider(
                value = threshold.toFloat(),
                onValueChange = { viewModel.setThresholdPercent(it.toInt()) },
                valueRange = 5f..50f,
                steps = 44,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$threshold%",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        LinearProgressIndicator(
            progress = { threshold / 100f },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Text(
            "Уведомление, когда остаток квоты ≤ $threshold%",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        DividerLight()

        // Мониторинг
        SectionTitle("Фоновый мониторинг")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Периодическая проверка", style = MaterialTheme.typography.bodyLarge)
                Text("WorkManager каждые $interval мин", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = monitoring, onCheckedChange = viewModel::setMonitoringEnabled)
        }

        DividerLight()

        // Автоматическая проверка обновлений
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Автоматически проверять обновления", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
            }
            Switch(
                checked = autoUpdateEnabled,
                onCheckedChange = { viewModel.setAutoUpdateCheckEnabled(it) }
            )
        }
        Spacer(Modifier.height(8.dp))

        // Статический текст "Проверка обновления" (кликабельный) + иконка обновления
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Проверка обновления",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(onClick = { viewModel.checkForUpdates(context) }) {
                Icon(Icons.Filled.Refresh, contentDescription = "Проверить обновления")
            }
        }
        Spacer(Modifier.height(8.dp))

        // Результат проверки (кроме случая "Доступна новая версия" — для него отдельный UI ниже)
        if (lastCheckResult.isNotEmpty() && !lastCheckResult.startsWith("Доступна")) {
            Text(lastCheckResult,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp))
        }

        // UI для "Доступна новая версия" — кнопка "Обновить" + прогресс скачивания
        if (lastCheckResult.startsWith("Доступна") && lastUpdateApkUrl.isNotEmpty() && !isDownloading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(onClick = { viewModel.installUpdate(context) }) {
                    Text("Обновить")
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        if (lastCheckResult.startsWith("Доступна") && lastUpdateApkUrl.isNotEmpty() && isDownloading) {
            Column {
                LinearProgressIndicator(
                    modifier = Modifier.height(4.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Скачивание обновления...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (!autoUpdateEnabled) {
            Text("Автоматическая проверка выключена. Ручная проверка доступна кнопкой выше.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp))
        }

        DividerLight()
        Spacer(Modifier.height(8.dp))
        // Динамическая версия из PackageManager
        InfoRow("Версия", "KeyPulse v$appVersion")
        Spacer(Modifier.height(8.dp))

        // Диалог результата проверки обновления
        if (updateDialog != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { viewModel.dismissUpdateDialog() },
                title = { Text("Обновление приложения") },
                text = { Text(updateDialog!!.message) },
                confirmButton = {
                    if (updateDialog!!.hasUpdate) {
                        TextButton(onClick = { viewModel.confirmUpdate(context) }) {
                            Text("Обновить")
                        }
                    } else {
                        TextButton(onClick = { viewModel.dismissUpdateDialog() }) {
                            Text("ОК")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissUpdateDialog() }) {
                        Text("Позже")
                    }
                }
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun DividerLight(verticalPadding: androidx.compose.ui.unit.Dp = 4.dp) {
    Spacer(Modifier.height(verticalPadding))
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.surfaceVariant)
    )
    Spacer(Modifier.height(verticalPadding))
}

@Composable
private fun IntervalRow(label: String, expanded: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(
            imageVector = if (expanded) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
            contentDescription = if (expanded) "Свернуть" else "Развернуть",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}