package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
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
import androidx.compose.ui.text.annotated.AnnotatedString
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.theme.Color
import java.util.Locale

/**
 * Компактная адаптивная карточка ключа.
 *
 * Карточка не содержит раскрываемых секций внутри — только две строки.
 * Кнопка меню (⋮) размещена в конце верхней строки как обычный элемент ряда:
 * зона касания >= 36.dp, чёткий изумрудный цвет. DropdownMenu открывается
 * аккуратно рядом с кнопкой и содержит только действия: Копировать, Редактировать.
 * Клик в любое другое место экрана закрывает меню.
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .border(0.5.dp, Color.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // ── Строка 1: чекбокс · метка + бейдж · квота + прогресс-бар · три точки ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.widthIn(min = 32.dp, max = 34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = onCheckboxChange,
                        colors = CheckboxDefaults.colors(
                            uncheckedColor = MaterialTheme.colorScheme.outline,
                            checkedColor = Color.primary
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = key.label.ifBlank { "Ключ #$index" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusBadge(status.text, status.color)
                // Квота + прогресс-бар: остаток перед полосой, полоса, потрачено после полосы
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Остаток перед полосой
                    Text(
                        text = quotaRemaining(key),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.widthIn(min = 36.dp)
                    )
                    // Полоса прогресса (толще 12.dp, шире 72.dp, без внешней обрезки)
                    Box(
                        modifier = Modifier.widthIn(min = 32.dp, max = 72.dp)
                            .height(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.matchParentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .border(0.5.dp, Color.outline.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        )
                        LinearProgressIndicator(
                            progress = frac.coerceIn(0f, 1f),
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)),
                            color = if (frac < 0f) Color.outline else quotaColor(frac),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    }
                    // Потрачено после полосы, через разделитель
                    Text(
                        text = "| ${quotaUsed(key)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.widthIn(min = 36.dp)
                    )
                }
            }

            // ── Строка 2: кнопка «Обновить» · время · код ответа + баланс + Copy/Edit ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Кнопка «Обновить»
                IconButton(onClick = onRefresh, modifier = Modifier.widthIn(min = 32.dp, max = 34.dp)) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Обновить",
                        tint = Color.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                // Относительное время проверки
                Text(
                    text = relativeTime(key.lastCheckedAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                // Код ответа и баланс (справа)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = codeText(key),
                        style = MaterialTheme.typography.bodyMedium,
                        color = status.color,
                        maxLines = 1,
                        softWrap = false
                    )
                    balanceText(key)?.let { (txt, col) ->
                        Text(
                            text = txt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = col,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
                // Кнопки «Копировать ключ» и «Редактировать ключ» (размер как в меню)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Копировать ключ
                    Box(modifier = Modifier.padding(start = 4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(key.apiKey))
                                    onCopied()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = Color.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Копировать ключ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    // Редактировать ключ
                    Box(modifier = Modifier.padding(start = 4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { onEdit() }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Редактировать ключ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

internal data class Status(val text: String, val color: UiColor)

@Composable
private fun StatusBadge(text: String, color: UiColor) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = UiColor.White,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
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
        return String.format(Locale.US, "%.2f/%.2f", used, lim)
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

/** Возвращает остаток квоты (первое число, перед полосой). */
private fun quotaRemaining(key: ApiKeyEntity): String {
    val dl = key.freeDailyLimit
    if (dl != null && dl > 0) {
        val rem = key.freeDailyRemaining ?: dl
        return rem.toString()
    }
    val lim = key.limit
    if (lim != null && lim > 0) {
        val rem = key.limitRemaining ?: lim
        return String.format(Locale.US, "%.2f", rem)
    }
    return "—"
}

/** Возвращает только потраченную часть квоты (второе число, после полосы). */
private fun quotaUsed(key: ApiKeyEntity): String {
    val dl = key.freeDailyLimit
    if (dl != null && dl > 0) {
        val used = key.freeDailyUsed ?: (dl - (key.freeDailyRemaining ?: 0L))
        return used.toString()
    }
    val lim = key.limit
    if (lim != null && lim > 0) {
        val used = key.usage ?: (lim - (key.limitRemaining ?: lim))
        return String.format(Locale.US, "%.2f", used)
    }
    return "—"
}

/** Код ответа OpenRouter (200/401/402/429) или пометка об отсутствии ответа. */
private fun codeText(key: ApiKeyEntity): String {
    if (isQuotaExhausted(key)) return "HTTP 429"
    key.httpCode?.let { return "HTTP $it" }
    return if (key.lastError != null) "нет ответа" else "—"
}

/** Баланс аккаунта (общий для всех ключей аккаунта). Точка как разделитель, «USD» суффикс. */
private fun balanceText(key: ApiKeyEntity): Pair<String, UiColor>? {
    val b = key.balanceUsd
    if (b != null) {
        val color = when {
            b > 0.0 -> Color.balancePositive
            b < 0.0 -> Color.balanceNegative
            else -> Color.onSurfaceVariant
        }
        return String.format(Locale.US, "%.2f USD", b) to color
    }
    return "0.00 USD" to Color.onSurfaceVariant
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
