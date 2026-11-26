package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KeyCard(
    key: ApiKeyEntity,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var isKeyVisible by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val hasLimit = key.limit != null && key.limit!! > 0.0
    val remainingFraction = if (hasLimit && key.limitRemaining != null) {
        (key.limitRemaining!! / key.limit!!).toFloat()
    } else if (hasLimit && key.usage != null) {
        ((key.limit!! - key.usage!!) / key.limit!!).toFloat().coerceIn(0f, 1f)
    } else {
        -1f // unlimited / unknown
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: label + free tier badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = key.label.ifBlank { "Без названия" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (key.isFreeTier) {
                    AssistChip(
                        onClick = {},
                        label = { Text("FREE", fontSize = 11.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Masked key + show/copy
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isKeyVisible) key.apiKey else maskKey(key.apiKey),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(0.5f)
                )
                TextButton(onClick = { isKeyVisible = !isKeyVisible }) {
                    Text(if (isKeyVisible) "Скрыть" else "Показать", fontSize = 13.sp)
                }
                TextButton(onClick = { clipboard.setText(AnnotatedString(key.apiKey)) }) {
                    Text("Копировать", fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(4.dp))

            // Quota numbers
            if (key.lastError != null) {
                Text(
                    text = "Ошибка: ${key.lastError}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                Text(
                    text = quotaText(key),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(6.dp))

            QuotaProgressBar(remainingFraction = remainingFraction)

            Spacer(Modifier.height(6.dp))

            // Rate limit + last checked
            val meta = buildString {
                key.rateLimitRequests?.let {
                    append("Лимит запросов: $it")
                    key.rateLimitInterval?.let { iv -> append(" / $iv") }
                }
                if (key.lastCheckedAt != null) {
                    if (isNotEmpty()) append("  •  ")
                    append("Обновлено: ${formatTime(key.lastCheckedAt!!)}")
                }
            }
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onRefresh) { Text("Обновить") }
                TextButton(onClick = onEdit) { Text("Изменить") }
                TextButton(onClick = onDelete) { Text("Удалить") }
            }
        }
    }
}

private fun quotaText(key: ApiKeyEntity): String {
    val usage = key.usage
    val limit = key.limit
    val remaining = key.limitRemaining
    return when {
        limit != null && limit > 0.0 -> {
            val used = usage ?: (limit - (remaining ?: limit))
            val rem = remaining ?: (limit - used)
            String.format(Locale.US, "Использовано %.4f из %.2f  •  Осталось %.4f", used, limit, rem)
        }
        usage != null -> String.format(Locale.US, "Использовано: %.4f (лимит не задан)", usage)
        else -> "Нажмите «Обновить», чтобы загрузить квоту"
    }
}

private fun formatTime(millis: Long): String {
    val fmt = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
    return fmt.format(Date(millis))
}

private fun maskKey(key: String): String {
    if (key.length <= 12) return "••••••••••••"
    return key.take(8) + "••••••••••" + key.takeLast(4)
}
