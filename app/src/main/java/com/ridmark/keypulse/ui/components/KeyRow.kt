package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.border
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
 * Компактная строка ключа (высота ~56dp, две строки).
 *
 * Строка 1: чекбокс · метка + бейдж · квота/код/баланс (справа).
 * Строка 2: кружочек с 4 символами · Обновить · Копировать · прогресс-бар · Редактировать · Удалить · время.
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // ── Строка 1: чекбокс · метка + бейдж · метрики справа ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                // Метрики справа в одну компактную строку
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = quotaLabel(key),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = codeText(key),
                        style = MaterialTheme.typography.labelSmall,
                        color = status.color,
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
                }
            }

            // ── Строка 2: кружочек · Обновить · Копировать · прогресс · Редактировать · Удалить ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Левая группа: кружочек + Обновить + Копировать
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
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
                    IconButton(onClick = onRefresh, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "Обновить",
                            tint = Color.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(key.apiKey))
                            onCopied()
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Filled.ContentCopy,
                            contentDescription = "Копировать",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                // По центру: прогресс-бар расхода
                if (frac >= 0f) {
                    LinearProgressIndicator(
                        progress = { frac.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp),
                        color = quotaColor(frac),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                } else {
                    Spacer(Modifier.weight(1f).height(5.dp))
                }
                // Правая группа: Редактировать + Удалить
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Редактировать ключ",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Удалить ключ",
                            tint = Color.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // ── Относительное время (компактно, в одну строку) ──
            Text(
                text = relativeTime(key.lastCheckedAt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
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
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    )
}

/**
 * Статус ключа:
 *  - «Ошибка» (жёлтый)  — ошибка сети/соединения, ошибка ответа OpenRouter или невалидный ключ.
 *  - «Лимит» (красный)  — исчерпан суточный лимит запросов (или кредитный лимит).
 *  - «Активен» (зелёный) — ключ валиден, лимит не исчерпан, ошибок нет.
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
private fun isQuotaExhausted(key: ApiKeyEntity): Boolean {
    val dl = key.freeDailyLimit
    val dr = key.freeDailyRemaining
    val du = key.freeDailyUsed
    if (dl != null && dl > 0) {
        // Если remaining явно 0 или null, но used >= limit — лимит исчерпан
        return (dr != null && dr <= 0L) || (dr == null && du != null && du >= dl)
    }
    val lim = key.limit
    val rem = key.limitRemaining
    if (lim != null && lim > 0) return rem != null && rem <= 0.0
    return false
}

/** Доля расхода 0..1 (progress-бар), или -1 если неизвестно. */
private fun quotaFractionOf(key: ApiKeyEntity): Float {
    val dl = key.freeDailyLimit
    if (dl != null && dl > 0) {
        val used = key.freeDailyUsed ?: (dl - (key.freeDailyRemaining ?: 0L))
        return used.toFloat() / dl.toFloat()
    }
    val lim = key.limit
    if (lim != null && lim > 0) {
        val rem = key.limitRemaining ?: lim
        return ((lim - rem) / lim).toFloat()
    }
    return -1f
}

/** Квота в формате `used/limit` без слов «в сутки», напр. `0/50` или `0/1000`. */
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

/**
 * Цвет прогресс-бара по доле расхода.
 * Для лимита 50: 1–15 зелёный (≤30%), 16–20 светло-зелёный (≤40%),
 * 21–35 жёлтый (≤70%), 36–50 красный (>70%). При ином лимите — пропорционально проценту.
 */
private fun quotaColor(frac: Float): UiColor = when {
    frac <= 0.30f -> Color.quotaGood
    frac <= 0.40f -> Color.quotaLightGood
    frac <= 0.70f -> Color.quotaWarning
    else -> Color.quotaCritical
}

/** Код ответа OpenRouter (200/401/402/429) или пометка об отсутствии ответа.
 *  Если дневной лимит free-тарифа исчерпан — показываем 429 вместо HTTP 200. */
private fun codeText(key: ApiKeyEntity): String {
    if (isQuotaExhausted(key)) return "HTTP 429"
    key.httpCode?.let { return "HTTP $it" }
    return if (key.lastError != null) "нет ответа" else "—"
}

/** Баланс аккаунта (общий для всех ключей аккаунта), если доступен. */
private fun balanceText(key: ApiKeyEntity): Pair<String, UiColor>? {
    val b = key.balanceUsd
    if (b != null) {
        val color = when {
            b > 0.0 -> Color.balancePositive
            b < 0.0 -> Color.balanceNegative
            else -> Color.onSurfaceVariant
        }
        val prefix = if (b > 0.0) "+" else ""
        return String.format("%s%.2f USD", prefix, b) to color
    }
    // fallback: если аккаунт-баланс не известен — показываем остаток по ключу
    val lim = key.limitRemaining
    if (lim != null && lim > 0.0) {
        val color = when {
            lim > 0.0 -> Color.balancePositive
            lim < 0.0 -> Color.balanceNegative
            else -> Color.onSurfaceVariant
        }
        return String.format("%.2f USD", lim) to color
    }
    return null
}

/**
 * Относительное время последней проверки:
 * `01 сек. назад`, `1 мин. назад`, `10 мин. назад`, `1 час назад`,
 * `1 день назад`, `1 год назад`.
 */
private fun relativeTime(lastCheckedAt: Long?): String {
    if (lastCheckedAt == null) return "—"
    val totalSeconds = ((System.currentTimeMillis() - lastCheckedAt) / 1000L).coerceAtLeast(0L)
    return when {
        totalSeconds < 60 ->
            String.format("%02d сек. назад", (totalSeconds % 60).toInt().coerceAtLeast(1))
        totalSeconds < 3600 -> "${totalSeconds / 60} мин. назад"
        totalSeconds < 86400 -> "${totalSeconds / 3600} час назад"
        totalSeconds < 86400L * 365L -> "${totalSeconds / 86400} день назад"
        else -> "${totalSeconds / (86400L * 365L)} год назад"
    }
}