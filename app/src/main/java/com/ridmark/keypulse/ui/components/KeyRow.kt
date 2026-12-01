package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridmark.keypulse.data.local.ApiKeyEntity


@Composable
fun KeyRow(
    key: ApiKeyEntity,
    index: Int,
    onClick: () -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopied: () -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDialog.value = true },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${index + 1}. ${key.label}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(100.dp)
            )
            Spacer(Modifier.width(6.dp))
            StatusBadge(
                text = statusOf(key),
                color = statusColorOf(key)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                LinearProgressIndicator(
                    progress = { quotaFractionOf(key) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp)),
                    color = quotaColorOf(key),
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = quotaTextOf(key),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            key.httpCode?.let { code ->
                Text(
                    text = code.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        code == 200 -> com.ridmark.keypulse.ui.theme.Color.success
                        code == 429 -> com.ridmark.keypulse.ui.theme.Color.warning
                        code >= 500 -> com.ridmark.keypulse.ui.theme.Color.error
                        else -> com.ridmark.keypulse.ui.theme.Color.onSurfaceVariant
                    },
                    maxLines = 1
                )
                Spacer(Modifier.width(8.dp))
            }
        }
    }

    if (showDialog.value) {
        KeyActionsDialog(
            key = key,
            onDismiss = { showDialog.value = false },
            onRefresh = { showDialog.value = false; onRefresh() },
            onEdit = { showDialog.value = false; onEdit() },
            onDelete = { showDialog.value = false; onDelete() },
            onCopied = { showDialog.value = false; onCopied() }
        )
    }
}

@Composable
fun StatusBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
fun KeyActionsDialog(
    key: ApiKeyEntity,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopied: () -> Unit
) {
    val revealed = remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = key.label, style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "ID: ${key.id.toString().take(8)}…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (revealed.value) key.apiKey
                        else "sk-or-…${key.apiKey.takeLast(4)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = if (revealed.value) Icons.Default.VisibilityOff
                        else Icons.Default.Visibility,
                        contentDescription = if (revealed.value) "Скрыть" else "Показать",
                        modifier = Modifier
                            .size(28.dp)
                            .clickable { revealed.value = !revealed.value }
                    )
                }
                Text(
                    text = "Статус: ${statusOf(key)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Квота: ${quotaTextOf(key)}",
                    style = MaterialTheme.typography.bodySmall
                )
                key.balanceUsd?.let {
                    Text(
                        text = "Баланс: $${it} USD",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                key.httpCode?.let {
                    Text(
                        text = "HTTP: $it",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                key.lastCheckedAt?.let {
                    Text(
                        text = "Проверено: ${formatTimestamp(it)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onRefresh) { Text("Обновить") }
            TextButton(onClick = onEdit) { Text("Изменить") }
            TextButton(onClick = onCopied) { Text("Копировать") }
        },
        dismissButton = {
            TextButton(onClick = onDelete) { Text("Удалить") }
        }
    )
}

internal fun statusOf(key: ApiKeyEntity): String {
    val lastCheckedAt = key.lastCheckedAt
    val usage = key.usage
    val limit = key.limit
    return when {
        lastCheckedAt == null -> "new"
        usage != null && limit != null && usage >= limit -> "exhausted"
        else -> "active"
    }
}

internal fun statusColorOf(key: ApiKeyEntity): Color {
    val lastCheckedAt = key.lastCheckedAt
    val usage = key.usage
    val limit = key.limit
    return when {
        lastCheckedAt == null -> com.ridmark.keypulse.ui.theme.Color.onSurfaceVariant
        usage != null && limit != null && usage >= limit -> com.ridmark.keypulse.ui.theme.Color.error
        usage != null && limit != null && usage * 2 <= limit -> com.ridmark.keypulse.ui.theme.Color.warning
        else -> com.ridmark.keypulse.ui.theme.Color.success
    }
}

internal fun quotaFractionOf(key: ApiKeyEntity): Float {
    val limit = key.limit
    val usage = key.usage
    if (limit != null && limit > 0.0 && usage != null) {
        return (usage.toFloat() / limit.toFloat()).coerceIn(0.0f, 1.0f)
    }
    return 0.0f
}

internal fun quotaColorOf(key: ApiKeyEntity): Color {
    val fraction = quotaFractionOf(key)
    return when {
        fraction > 0.8f -> com.ridmark.keypulse.ui.theme.Color.error
        fraction > 0.5f -> com.ridmark.keypulse.ui.theme.Color.warning
        else -> com.ridmark.keypulse.ui.theme.Color.success
    }
}

internal fun quotaTextOf(key: ApiKeyEntity): String {
    val limit = key.limit
    val usage = key.usage
    return if (limit != null && limit > 0 && usage != null) "${usage.toString().take(5)}/${limit.toString()}" else "—"
}

internal fun formatTimestamp(ts: Long): String {
    val sdf = java.text.SimpleDateFormat("dd.MM.yy HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(ts))
}