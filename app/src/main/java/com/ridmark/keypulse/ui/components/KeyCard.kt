package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity

/**
 * Single key card displayed in the DashboardScreen list.
 */
@Composable
fun KeyCard(
    keyEntity: ApiKeyEntity? = null,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val entity by keyEntity?.let { it } ?: return

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = entity.label ?: "Ключ #${entity.id + 1}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (entity.apiKey.isNotEmpty()) {
                    "API: ${entity.apiKey.take(8)}..."
                } else {
                    "API не указан"
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Использовано: ${entity.usage ?: 0.0}, Лимит: ${entity.limit ?: "без лимита"}, Осталось: ${entity.limitRemaining ?: 0.0}%",
                style = MaterialTheme.typography.bodySmall
            )
            if (entity.lastError != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ошибка: ${entity.lastError}",
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.Red
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
            ) {
                TextButton(onClick = onRefresh) { Text("Обновить") }
                TextButton(onClick = onEdit) { Text("Изменить") }
                TextButton(onClick = onDelete) { Text("Удалить") }
            }
        }
    }
}