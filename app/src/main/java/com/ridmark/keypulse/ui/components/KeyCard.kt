package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.components.QuotaProgressBar

@Composable
fun KeyCard(
    key: ApiKeyEntity,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var isKeyVisible by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = key.label ?: "Без названия",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isKeyVisible) key.apiKey else maskKey(key.apiKey),
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = { isKeyVisible = !isKeyVisible }) {
                    Text(if (isKeyVisible) "Скрыть" else "Показать")
                }
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(key.apiKey))
                }) {
                    Text("Копировать")
                }
            }
            QuotaProgressBar(
                remainingFraction = if (key.limit != null && key.limitRemaining != null) {
                    (key.limitRemaining!! / key.limit!!).toFloat()
                } else 0f
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(onClick = onRefresh) { Text("Обновить") }
                TextButton(onClick = onEdit) { Text("Изменить") }
                TextButton(onClick = onDelete) { Text("Удалить") }
            }
            key.lastError?.let {
                Text(text = "Ошибка: $it", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

private fun maskKey(key: String): String {
    if (key.length <= 12) return "••••••••••••"
    return key.take(8) + "••••••••••" + key.takeLast(4)
}