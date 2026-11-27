package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.theme.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun KeyRow(
    key: ApiKeyEntity,
    selected: Boolean,
    onToggleSelect: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit
) {
    val quota = quotaOf(key)
    val status = statusOf(key)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = onToggleSelect,
            colors = CheckboxDefaults.colors(
                uncheckedColor = MaterialTheme.colorScheme.outline,
                checkedColor = Color.primary
            )
        )

        Column(modifier = Modifier.weight(1f)) {
            // Строка 1: метка + статус
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = key.label.ifBlank { "Без метки" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(status.label, status.color)
            }

            Spacer(Modifier.height(2.dp))

            // Строка 2: последние 4 символа + баланс + квота
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = maskKey(key.apiKey),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = balanceLabel(key),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = quota.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = quota.color,
                    fontWeight = FontWeight.Medium
                )
            }

            // Прогресс-бар (толще)
            if (quota.fraction != null) {
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { quota.fraction ?: 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                    color = quota.color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }

            // Ошибка, если есть
            if (key.lastError != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = key.lastError!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Кнопки действий: обновить / изменить / удалить
        IconButton(onClick = onRefresh, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Filled.Refresh,
                contentDescription = "Обновить ключ",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Filled.Edit,
                contentDescription = "Изменить",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = "Удалить",
                tint = Color.error,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private data class Status(val label: String, val color: androidx.compose.ui.graphics.Color)

@Composable
private fun statusOf(key: ApiKeyEntity): Status = when {
    key.lastError != null -> Status("ошибка", Color.error)
    key.freeDailyRemaining != null && key.freeDailyRemaining!! == 0L -> Status("лимит", Color.quotaCritical)
    key.limitRemaining != null && key.limitRemaining!! <= 0.0 -> Status("лимит", Color.quotaCritical)
    key.isFreeTier -> Status("free", Color.quotaGood)
    else -> Status("активен", Color.quotaGood)
}

private data class Quota(
    val label: String,
    val fraction: Float?,
    val color: androidx.compose.ui.graphics.Color
)

@Composable
private fun quotaOf(key: ApiKeyEntity): Quota {
    // Приоритет: free-дневные запросы
    if (key.freeDailyLimit != null && key.freeDailyLimit!! > 0) {
        val used = key.freeDailyUsed ?: 0L
        val limit = key.freeDailyLimit!!
        val remaining = key.freeDailyRemaining ?: (limit - used)
        val fraction = (remaining.toFloat() / limit).coerceIn(0f, 1f)
        return Quota(
            label = "$remaining/$limit",
            fraction = fraction,
            color = colorForFraction(fraction)
        )
    }
    // Кредиты (USD)
    if (key.limitRemaining != null) {
        val remaining = key.limitRemaining!!
        val limit = key.quotaLimit
        val fraction = if (limit != null && limit > 0) (remaining / limit).toFloat().coerceIn(0f, 1f) else null
        val label = if (limit != null && limit > 0) "$%.2f".format(remaining) + " / $%.2f".format(limit)
                    else "$%.2f".format(remaining)
        return Quota(label = label, fraction = fraction, color = fraction?.let { colorForFraction(it) } ?: Color.primary)
    }
    return Quota(label = "без лимита", fraction = null, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun colorForFraction(f: Float): androidx.compose.ui.graphics.Color = when {
    f > 0.5f -> Color.quotaGood
    f > 0.2f -> Color.quotaWarn
    else -> Color.quotaCritical
}

private fun maskKey(key: String): String =
    if (key.length <= 4) key else key.takeLast(4)

private fun balanceLabel(key: ApiKeyEntity): String {
    // Баланс: остаток кредитов (USD) для платных, для free показываем "-"
    val usd = key.limitRemaining
    return if (usd != null) String.format("$%.2f", usd) else ""
}

@Composable
private fun StatusBadge(label: String, color: androidx.compose.ui.graphics.Color) {
    Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = color,
        fontSize = 9.sp,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    )
}
