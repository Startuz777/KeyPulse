package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.theme.Color as KPColor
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
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = onToggleSelect,
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )

        Column(
            modifier = Modifier.weight(1f).padding(start = 8.dp, end = 8.dp)
        ) {
            Text(
                text = key.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = key.lastCheckedAt?.let {
                    SimpleDateFormat("HH:mm dd.MM", Locale.getDefault()).format(Date(it))
                } ?: "—",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        // Last 4 chars only, no dots
        Text(
            text = key.apiKey.takeLast(4),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(end = 8.dp),
            maxLines = 1
        )

        // Status badge
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = status.color,
            modifier = Modifier.padding(end = 8.dp),
            maxLines = 1
        )

        Column(
            modifier = Modifier.padding(end = 8.dp)
        ) {
            Text(
                text = quota.text,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            LinearProgressIndicator(
                progress = quota.progress,
                color = quota.color,
                trackColor = KPColor(0xFF22262E),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .padding(top = 4.dp)
            )
        }

        // Balance
        Text(
            text = key.usage?.let { String.format("%.2f", it) } ?: "—",
            style = MaterialTheme.typography.labelMedium,
            color = KPColor.balancePositive,
            modifier = Modifier.padding(end = 8.dp),
            maxLines = 1
        )

        // Per-key refresh button
        IconButton(onClick = onRefresh) {
            Icon(Icons.Filled.Refresh, contentDescription = "Обновить ключ", modifier = Modifier.size(20.dp))
        }

        // Copy button
        IconButton(onClick = onCopy) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Копировать", modifier = Modifier.size(20.dp))
        }
    }
}

private data class QuotaInfo(
    val text: String,
    val progress: Float,
    val color: Color
)

private fun quotaOf(key: ApiKeyEntity): QuotaInfo {
    val freeDailyLimit = key.freeDailyLimit ?: 0L
    val freeDailyRemaining = key.freeDailyRemaining ?: 0L

    if (freeDailyLimit > 0) {
        val used = freeDailyLimit - freeDailyRemaining
        val pct = if (freeDailyLimit == 0) 0f else (used.toFloat() / freeDailyLimit.toFloat()).coerceIn(0f, 1f)
        val color = if (pct > 0.5f) KPColor.quotaGood else if (pct > 0.2f) KPColor.quotaWarning else KPColor.quotaCritical
        return QuotaInfo("$used / $freeDailyLimit", pct, color)
    }

    val limitRemaining = key.limitRemaining ?: 0.0
    val limit = key.limit ?: 0.0
    if (limit > 0) {
        val pct = 1f - (limitRemaining / limit).coerceIn(0.0, 1.0).toFloat()
        val color = if (pct > 0.5f) KPColor.quotaGood else if (pct > 0.2f) KPColor.quotaWarning else KPColor.quotaCritical
        return QuotaInfo(String.format("%.2f / %.2f", limit - limitRemaining, limit), pct, color)
    }

    return QuotaInfo("∞", 0f, KPColor.Color(0xFF6B7280))
}

private data class StatusInfo(
    val label: String,
    val color: Color
)

private fun statusOf(key: ApiKeyEntity): StatusInfo {
    if (key.freeDailyRemaining != null && key.freeDailyRemaining!! == 0L) {
        return StatusInfo("лимит", KPColor.Color(0xFFF59E0B))
    }
    if (key.limitRemaining != null && key.limitRemaining!! <= 0.0) {
        return StatusInfo("лимит", KPColor.Color(0xFFF59E0B))
    }
    if (key.lastError != null) {
        return StatusInfo("ошибка", KPColor.Color(0xFFEF4444))
    }
    if (key.isFreeTier) {
        return StatusInfo("free", KPColor.Color(0xFF8B5CF6))
    }
    return StatusInfo("активен", KPColor.statusActive)
}
