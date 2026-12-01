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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.theme.Color

/**
 * Компактная строка ключа (~52dp collapsed / ~104dp expanded).
 *
 * Структура:
 *   Строка 1: чекбокс · метка · бейдж статуса · квота · баланс · код ответа
 *   Строка 2: современная полоса прогресса (высота 4dp, закруглённая)
 *   Строка 3: последнии 4 символа ключа · HTTP код · баланс · время · chevron
 *   Строка 4 (только при развёртывании): действия — обновить / скопировать / редактировать / удалить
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
    val expanded = remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 3.dp)
            .clickable { expanded.value = !expanded.value },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // ── Строка 1: чекбокс · метка · бейдж · квота · баланс · код ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = onCheckboxChange,
                    colors = CheckboxDefaults.colors(
                        uncheckedColor = MaterialTheme.colorScheme.outline,
                        checkedColor = Color.primary
                    )
                )
                Text(
                    text = key.label.ifBlank { "Ключ #$index" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                StatusBadge(status.text, status.color)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = quotaLabel(key),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                    balanceText(key)?.let { (txt, col) ->
                        Text(
                            text = txt,
                            style = MaterialTheme.typography.labelSmall,
                            color = col,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = codeText(key),
                        style = MaterialTheme.typography.labelSmall,
                        color = status.color,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // ── Строка 2: полоса прогресса (современная, 4dp) ──
            if (frac >= 0f) {
                LinearProgressIndicator(
                    progress = { frac },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = quotaColor(frac),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                )
            }

            // ── Строка 3: ключ · код · баланс · время · chevron ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = last4,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(text = "·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 4.dp, end = 4.dp))
                Text(
                    text = codeText(key),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
                Text(text = "·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 4.dp, end = 4.dp))
                balanceText(key)?.let { (txt, col) ->
                    Text(
                        text = txt,
                        style = MaterialTheme.typography.labelSmall,
                        color = col,
                        maxLines = 1,
                        softWrap = false
                    )
                } ?: run {
                    Text(
                        text = "0.00 USD",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(text = "·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 4.dp, end = 4.dp))
                Text(
                    text = relativeTime(key.lastCheckedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (expanded.value) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            // ── Строка 4 (только при развёртывании): действия ──
            if (expanded.value) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Обновить",
                            tint = Color.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { clipboard.setText(AnnotatedString(key.apiKey)); onCopied() }) {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Копировать",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Редактировать",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Удалить",
                            tint = Color.error,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Статус ключа:
 *  - «Активен» (зелёный)  — ключ валиден, лимит не исчерпан, ошибок нет.
 *  - «Лимит» (красный)  — исчерпан суточный лимит запросов (или кредитный лимит).
 *  - «Ошибка» (жёлтый)  — ошибка сети/соединения, ошибка ответа OpenRouter или невалидный ключ.
 *  - «Не проверен» (серый) — ключ ещё ни разу не проверялся.
 */
internal fun statusOf(key: ApiKeyEntity): Status = when {
    key.lastCheckedAt == null -> Status("Не проверен", Color.outline)
    isQuotaExhausted(key) -> Status("Лимит", Color.error)
    key.lastError != null || (key.httpCode != null && key.httpCode != 200) ->
        Status("Ошибка", Color.warning)
    else -> Status("Активен", Color.success)
}

/** Исчерпан ли лимит (суточные запросы free-моделей или кредитный лимит). */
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

/** Метка квоты: "53/50" для free, "0.00/100.00" для платного. */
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

/** Баланс аккаунта (общий для всех ключей аккаунта), всегда показывается. */
private fun balanceText(key: ApiKeyEntity): Pair<String, UiColor>? {
    val b = key.balanceUsd
    if (b != null) {
        val color = when {
            b > 0.0 -> Color.balancePositive
            b < 0.0 -> Color.balanceNegative
            else -> Color.onSurfaceVariant
        }
        return String.format("%.2f USD", b) to color
    }
    return "0.00 USD" to Color.onSurfaceVariant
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

/** Цвет полосы прогресса по доле расхода. */
private fun quotaColor(frac: Float): UiColor = when {
    frac <= 0.30f -> Color.quotaGood
    frac <= 0.40f -> Color.quotaLightGood
    frac <= 0.70f -> Color.quotaWarning
    else -> Color.quotaCritical
}

/** Код ответа OpenRouter (HTTP 200/401/402/429/403) или пометка об отсутствии ответа. */
private fun codeText(key: ApiKeyEntity): String {
    if (isQuotaExhausted(key)) return "HTTP 429"
    key.httpCode?.let { return "HTTP $it" }
    return if (key.lastError != null) "нет ответа" else "—"
}

/** Относительное время последней проверки. */
private fun relativeTime(lastCheckedAt: Long?): String {
    if (lastCheckedAt == null) return "—"
    val totalSeconds = ((System.currentTimeMillis() - lastCheckedAt) / 1000L).coerceAtLeast(0L)
    return when {
        totalSeconds < 60 ->
            String.format("%02d сек. назад", (totalSeconds % 60).toInt().coerceAtLeast(1))
        totalSeconds < 3600 -> "${totalSeconds / 60} мин. назад"
        totalSeconds < 86400 -> "${totalSeconds / 3600} час назад"
        else -> "${totalSeconds / 86400} дн. назад"
    }
}

internal data class Status(val text: String, val color: UiColor)

@Composable
private fun StatusBadge(text: String, color: UiColor) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = UiColor.White,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .border(1.dp, color, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp)
    )
}

@Composable
private fun Text(text = "·", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(start = 4.dp, end = 4.dp)) =
    Box(
        modifier = Modifier.size(1.dp, 10.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
    )
