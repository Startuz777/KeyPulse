package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.theme.Color

/**
 * Компактная строка ключа (высота ~56dp).
 * Показывает: чекбокс, метку (клик = проверить), маску ключа + показать/копировать,
 * статус-бейдж, квоту (дневные запросы free-модели или кредиты), действия.
 */
@Composable
fun KeyRow(
    key: ApiKeyEntity,
    index: Int,
    isSelected: Boolean,
    onCheckboxChange: (Boolean) -> Unit,
    onLabelClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopied: () -> Unit
) {
    var isKeyVisible by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    val status = statusOf(key)
    val quotaFraction = quotaFractionOf(key)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onCheckboxChange,
                colors = CheckboxDefaults.colors(
                    uncheckedColor = MaterialTheme.colorScheme.outline,
                    checkedColor = Color.primary
                )
            )

            // Метка + маска ключа
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onLabelClick)
                    .padding(end = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = key.label.ifBlank { "Ключ #$index" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusBadge(status.text, status.color)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isKeyVisible) key.apiKey else maskKey(key.apiKey),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    IconButton(
                        onClick = { isKeyVisible = !isKeyVisible },
                        modifier = Modifier.width(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isKeyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (isKeyVisible) "Скрыть" else "Показать",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(key.apiKey))
                            onCopied()
                        },
                        modifier = Modifier.width(36.dp)
                    ) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = "Копировать",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Квота: дневные запросы (free) или остаток кредитов
            Column(
                modifier = Modifier.width(78.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = quotaLabel(key),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = quotaSubLabel(key),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                if (quotaFraction >= 0f) {
                    LinearProgressIndicator(
                        progress = { quotaFraction.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(3.dp).padding(top = 2.dp),
                        color = quotaColor(quotaFraction),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // Действия
            IconButton(onClick = onEdit, modifier = Modifier.width(36.dp)) {
                Icon(Icons.Filled.Edit, contentDescription = "Редактировать", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete, modifier = Modifier.width(36.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Удалить", tint = Color.error)
            }
        }
    }
}

private data class Status(val text: String, val color: UiColor)

@Composable
private fun StatusBadge(text: String, color: UiColor) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = UiColor.White,
        modifier = Modifier
            .padding(start = 6.dp)
            .background(color, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    )
}

@Composable
private fun statusOf(key: ApiKeyEntity): Status = when {
    key.lastError != null -> Status("ошибка", Color.error)
    key.freeDailyRemaining != null && key.freeDailyLimit != null && key.freeDailyRemaining!! == 0L -> Status("лимит исчерпан", Color.quotaCritical)
    key.limitRemaining != null && key.limitRemaining!! <= 0.0 -> Status("лимит исчерпан", Color.quotaCritical)
    key.isFreeTier -> Status("free", Color.quotaGood)
    else -> Status("активен", Color.quotaGood)
}

/** Доля остатка 0..1 для прогресс-бара, или -1 если неизвестно. */
private fun quotaFractionOf(key: ApiKeyEntity): Float {
    // Приоритет: дневные free-запросы (если пришли)
    val dl = key.freeDailyLimit
    val dr = key.freeDailyRemaining
    if (dl != null && dl > 0 && dr != null) return (dr.toFloat() / dl.toFloat())
    // Иначе кредиты
    val limit = key.limit
    val rem = key.limitRemaining
    if (limit != null && limit > 0 && rem != null) return (rem / limit).toFloat()
    return -1f
}

/** Верхняя строка квоты: "45/50" (запросы) или "10.5" (кредиты). */
private fun quotaLabel(key: ApiKeyEntity): String {
    val dl = key.freeDailyLimit
    val dr = key.freeDailyRemaining
    val du = key.freeDailyUsed
    if (dl != null && dl > 0) {
        val left = dr ?: (dl - (du ?: 0L))
        return "$left/$dl"
    }
    return key.limitRemaining?.let { String.format("%.2f", it) } ?: "—"
}

/** Нижняя строка: "сутки" для запросов или "USD" для кредитов + время проверки. */
private fun quotaSubLabel(key: ApiKeyEntity): String {
    val timeStr = key.lastCheckedAt?.let { java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(it)) } ?: ""
    val base = if (key.freeDailyLimit != null && key.freeDailyLimit!! > 0) "в сутки"
        else if (key.limitRemaining != null) "USD"
        else "без лимита"
    return if (timeStr.isNotEmpty()) "$base, $timeStr" else base
}

private fun quotaColor(frac: Float): UiColor = when {
    frac > 0.5f -> Color.quotaGood
    frac >= 0.2f -> Color.quotaWarning
    else -> Color.quotaCritical
}

private fun maskKey(key: String): String {
    if (key.length <= 12) return "••••••••••••"
    return key.take(8) + "••••••••" + key.takeLast(4)
}
