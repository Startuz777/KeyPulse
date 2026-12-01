package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color as UiColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.theme.Color

/**
 * Компактная карточка ключа — одна строка, всё на виду.
 *
 * Структура:
 *   чекбокс · метка · бейдж статуса · полоса прогресса · квота · HTTP код · actions
 *
 * Нет разворачивающего подраздела, нет дублей balance/HTTP кода.
 */
@Composable
fun KeyRow(
    key: ApiKeyEntity,
    index: Int,
    isSelected: Boolean,
    onCheckboxChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopied: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val status = statusOf(key)
    val frac = quotaFractionOf(key)
    val last4 = key.apiKey.takeLast(4)
    val hasLimit = frac >= 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { /* карточка не разворачивается, клик réservé */ },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ── Чекбокс ──
            Checkbox(
                checked = isSelected,
                onCheckedChange = onCheckboxChange,
                colors = CheckboxDefaults.colors(
                    uncheckedColor = MaterialTheme.colorScheme.outline,
                    checkedColor = Color.primary
                )
            )

            // ── Метка + статус ──
            Column(
                modifier = Modifier.weight(1f, fill = false),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = key.label.ifBlank { "Ключ #$index" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge(status.text, status.color)
                    if (hasLimit) {
                        quotaChip(key)
                    }
                }
            }

            // ── Полоса прогресса (тонкая, 2dp) ──
            if (hasLimit) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier.fillMaxWidth().height(2.dp),
                        color = quotaColor(frac),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                    )
                }
            }

            // ── HTTP код ──
            Text(
                text = codeText(key),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = status.color,
                maxLines = 1
            )

            // ── Действия ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onRefresh) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Обновить",
                        tint = Color.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = { clipboard.setText(AnnotatedString(key.apiKey)); onCopied() }) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = "Копировать",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Редактировать",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = Color.error,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/** Бейдж статуса ключа. */
@Composable
private fun StatusBadge(text: String, color: UiColor) {
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .background(color.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1
        )
    }
}

/** Чип квоты "used/limit". */
@Composable
private fun quotaChip(key: ApiKeyEntity) {
    val label = quotaLabel(key)
    Box(
        modifier = Modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/** Статус ключа. */
internal fun statusOf(key: ApiKeyEntity): Status = when {
    key.lastCheckedAt == null -> Status("Не проверен", Color.outline)
    isQuotaExhausted(key) -> Status("Лимит", Color.error)
    key.lastError != null || (key.httpCode != null && key.httpCode != 200) ->
        Status("Ошибка", Color.warning)
    else -> Status("Активен", Color.success)
}

/** Исчерпан ли лимит. */
internal fun isQuotaExhausted(key: ApiKeyEntity): Boolean {
    val dl = key.freeDailyLimit
    val dr = key.freeDailyRemaining
    val du = key.freeDailyUsed
    if (dl != null && dl > 0) {
        return (dr != null && dr <= 0L) || (dr == null && du != null && du >= dl)
    }
    val lim = key.limit
    val rem = key.limitRemaining
    if (lim != null && lim > 0) return rem != null && rem <= 0.0
    return false
}

/** Метка квоты. */
private fun quotaLabel(key: ApiKeyEntity): String {
    val dl = key.freeDailyLimit
    if (dl != null && dl > 0) {
        val used = key.freeDailyUsed ?: (dl - (key.freeDailyRemaining ?: 0L))
        return "$used/$dl"
    }
    val lim = key.limit
    if (lim != null && lim > 0) {
        val used = key.usage ?: (lim - (key.limitRemaining ?: lim))
        return String.format("%.2f/%.2f", used, lim)
    }
    return "—"
}

/** Доля расхода квоты для прогресс-бара. */
private fun quotaFractionOf(key: ApiKeyEntity): Float {
    val dl = key.freeDailyLimit
    if (dl != null && dl > 0) {
        val used = key.freeDailyUsed ?: 0L
        return (used.coerceAtMost(dl).toFloat() / dl.toFloat())
    }
    val lim = key.limit
    if (lim != null && lim > 0) {
        val used = key.usage ?: 0.0
        return (used.coerceAtMost(lim).toFloat() / lim.toFloat())
    }
    return -1f
}

/** Цвет полосы прогресса. */
private fun quotaColor(frac: Float): UiColor = when {
    frac <= 0.30f -> Color.quotaGood
    frac <= 0.40f -> Color.quotaLightGood
    frac <= 0.70f -> Color.quotaWarning
    else -> Color.quotaCritical
}

/** Код ответа OpenRouter. */
private fun codeText(key: ApiKeyEntity): String {
    if (isQuotaExhausted(key)) return "HTTP 429"
    key.httpCode?.let { return "HTTP $it" }
    return if (key.lastError != null) "нет ответа" else "—"
}

/** Данные статуса. */
private data class Status(val text: String, val color: UiColor)
