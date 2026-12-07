package com.ridmark.keypulse.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DismissDirection
import androidx.compose.material3.DismissValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

val bgColor = Color(0xFF0B0C10)
val surfaceColor = Color(0xFF12141D)
val outlineColor = Color(0xFF2A303D)
val textPrimary = Color(0xFFFFFFFF)
val textSecondary = Color(0xFFA6AEB9)
val accentColor = Color(0xFF4CAF50)

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        color = textSecondary,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp, start = 16.dp)
    )
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Text(text = label, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = textSecondary)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = value, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, color = textPrimary)
    }
}

@Composable
fun DividerLight(modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Divider(
        color = outlineColor,
        thickness = 1.dp,
        modifier = modifier.padding(horizontal = 16.dp)
    )
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel, context: Context) {
    val autoUpdateEnabled by viewModel.autoUpdateCheckEnabled.collectAsState()
    val lastCheckResult by viewModel.lastCheckResult.collectAsState()
    val lastUpdateApkUrl by viewModel.lastUpdateApkUrl.collectAsState()
    val isDownloading by viewModel.isDownloading.collectAsState()
    val appVersion by viewModel.appVersion.collectAsState()
    val updateDialog by viewModel.updateDialog.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.loadVersion(context)
        if (autoUpdateEnabled) {
            viewModel.checkForUpdates(context)
        }
    }

    Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text(text = "Настройки", style = androidx.compose.material3.MaterialTheme.typography.titleLarge, color = textPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor),
                modifier = Modifier.fillMaxWidth()
            )
        },
        backgroundColor = bgColor,
        content = {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
            ) {
                SectionTitle("Интервал проверки квоты")
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("30 мин", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = textPrimary)
                    Spacer(modifier = Modifier.weight(1f))
                    androidx.compose.material3.DropdownMenu(
                        expanded = true,
                        onDismissRequest = {},
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        androidx.compose.material3.DropdownMenuItem(
                            onClick = {},
                            content = { Text("15 мин", color = textPrimary) }
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            onClick = {},
                            content = { Text("30 мин", color = textPrimary) }
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            onClick = {},
                            content = { Text("1 час", color = textPrimary) }
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            onClick = {},
                            content = { Text("3 часа", color = textPrimary) }
                        )
                        androidx.compose.material3.DropdownMenuItem(
                            onClick = {},
                            content = { Text("6 часов", color = textPrimary) }
                        )
                    }
                }
                DividerLight()

                SectionTitle("Порог уведомлений о низкой квоте")
                Slider(
                    value = 40f,
                    onValueChange = {},
                    valueRange = 0f..100f,
                    steps = 20,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                DividerLight()

                SectionTitle("Фоновый мониторинг")
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Switch(
                        checked = true,
                        onCheckedChange = {},
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedColor = accentColor,
                            uncheckedColor = outlineColor,
                            thumbColor = textPrimary,
                            trackColor = surfaceColor
                        )
                    )
                    Text(text = "Периодическая проверка", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = textPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                DividerLight()

                SectionTitle("Проверить обновление приложения")
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Switch(
                        checked = autoUpdateEnabled,
                        onCheckedChange = { viewModel.setAutoUpdateCheckEnabled(it) },
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedColor = accentColor,
                            uncheckedColor = outlineColor,
                            thumbColor = textPrimary,
                            trackColor = surfaceColor
                        )
                    )
                    Text(
                        text = "Автоматически проверять обновления",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Статический текст вместо кнопки "Проверить обновления сейчас"
                Text(
                    text = "Проверка обновления",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = accentColor,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = {
                            viewModel.checkForUpdates(context)
                        })
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Кнопка "Обновить" только когда есть новая версия и нет скачивания
                if (lastCheckResult.startsWith("Доступна") && lastUpdateApkUrl.isNotEmpty() && !isDownloading) {
                    androidx.compose.material3.Button(
                        onClick = { viewModel.confirmUpdate(context) },
                        modifier = Modifier.padding(horizontal = 16.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = accentColor)
                    ) {
                        Icon(imageVector = Refresh, contentDescription = null)
                        Text(text = "Обновить", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                DividerLight()

                SectionTitle("О приложении")
                InfoRow("Версия", if (appVersion.isNotEmpty()) "KeyPulse v$appVersion" else "KeyPulse v1.1.78")
                Spacer(modifier = Modifier.height(16.dp))

                Spacer(modifier = Modifier.height(24.dp))
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = remember { SnackbarHostState() }) { data ->
                if (data == SnackbarResult.Success) {
                    Snackbar(
                        snackbarResult = data,
                        content = { Text(text = lastCheckResult) },
                        backgroundColor = surfaceColor,
                        contentColor = textPrimary
                    )
                }
            }
        },
        snackbarHostState = remember { SnackbarHostState() },
    )

    // Диалог результата проверки обновлений
    if (updateDialog != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissUpdateDialog() },
            title = { Text(text = "Проверка обновлений", color = textPrimary) },
            text = { Text(text = updateDialog.message, color = textPrimary) },
            confirmButton = {
                if (updateDialog.hasUpdate) {
                    Button(onClick = { viewModel.confirmUpdate(context) }) {
                        Text(text = "Обновить", color = Color(0xFF0B0C10))
                    }
                } else {
                    Button(onClick = { viewModel.dismissUpdateDialog() }) {
                        Text(text = "ОК", color = Color(0xFF0B0C10))
                    }
                }
            },
            dismissButton = {
                Button(onClick = { viewModel.dismissUpdateDialog() }) {
                    Text(text = "Закрыть", color = Color(0xFF0B0C10))
                }
            }
        )
    }
}