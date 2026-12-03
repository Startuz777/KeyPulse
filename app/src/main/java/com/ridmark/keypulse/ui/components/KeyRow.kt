package com.ridmark.keypulse.ui.components

import androidx.compose.animation.Animatable
import androidx.compose.animation.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.clip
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
 * зона касания >= 44.dp, чёткий изумрудный цвет. DropdownMenu открывается
 * аккуратно рядом с кнопкой и содержит только действия: Копировать ключ, Редактировать ключ.
 * Клик в любое другое место экрана закрывает меню.
 *
 * Кнопка «Обновить» выровнена строго по оси чекбокса первой строки (оба в фиксированных
 * контейнерах 44.dp с центрированием).
 *
 * Прогресс-бар: капсула (pill), плавная анимация через animateFloatAsState,
 * полупрозрачный трек, плавный цветовой переход в зависимости от остатка квоты.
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
    val density = LocalDensity.current
    val status = statusOf(key)
    val frac = quotaFractionOf(key)
    var menuOpen by remember { mutableStateOf(false) }

    // Плавная анимация прогресса при изменении квоты
    val animatedProgress by animateFloatAsState(
        targetValue = if (frac < 0f) 0f else frac.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300)
    )

    // Цвет прогресс-бара с плавным переходом в зависимости от остатка квоты
    val progressColor: UiColor = if (animatedProgress <= 0.30f) {
        Color.quotaGood
    } else if (animatedProgress <= 0.40f) {
        Color.quotaLightGood
    } else if (animatedProgress <= 0.70f) {
        Color.quotaWarning
    } else {
        Color.quotaCritical
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 1.dp)
            .border(0.5.dp, Color.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // ── Строка 1: чекбокс · метка + бейдж · квота + прогресс-бар · три точки ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Чекбокс в фиксированном контейнере 44.dp для выравнивания с кнопкой «Обновить»
                Box(
                    modifier = Modifier.width(44.dp),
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
                // Метка ключа: не сжимается в ноль, предсказуемый вес и ограничения ширины
                Text(
                    text = key.label.ifBlank { "Ключ #$index" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                        .widthIn(min = 60.dp)
                )
                StatusBadge(status.text, status.color)
                // Квота + адаптивный прогресс-бар (единый вид для всех состояний)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = quotaLabel(key),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.widthIn(min = 36.dp)
                    )
                    // Прогресс-бар в современном стиле: капсула, анимация, полупрозрачный трек
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .widthIn(min = 48.dp, max = 140.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        // Расчёт ширины заполнения в зависимости от анимированного прогресса
                        val minWidthPx = 48f * density.density
                        val maxWidthPx = 140f * density.density
                        val fillWidthPx = minWidthPx + (maxWidthPx - minWidthPx) * animatedProgress
                        Box(
                            modifier = Modifier
                                .width(fillWidthPx / density.density)
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (frac < 0f) Color.outline else progressColor)
                        )
                    }
                }
                // Три точки меню в конце верхней строки: заметная кнопка, зона 44.dp.
                Box(
                    modifier = Modifier.width(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { menuOpen = !menuOpen },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Text(
                            text = "⋮",
                            style = MaterialTheme.typography.titleLarge,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.primary
                        )
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false }
                    ) {
                        // Действия в строгом порядке: Копировать ключ → Редактировать ключ
                        DropdownMenuItem(
                            onClick = {
                                clipboard.setText(AnnotatedString(key.apiKey))
                                onCopied()
                                menuOpen = false
                            },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.width(160.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        tint = Color.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Копировать ключ",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        )
                        DropdownMenuItem(
                            onClick = {
                                onEdit()
                                menuOpen = false
                            },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.width(160.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Редактировать ключ",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // ── Строка 2: кнопка «Обновить» · время · код ответа + баланс (справа) ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Кнопка «Обновить» — строго под чекбоксом первой строки (44.dp контейнер)
                Box(
                    modifier = Modifier.width(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onRefresh, modifier = Modifier.size(44.dp)) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Обновить",
                            tint = Color.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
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