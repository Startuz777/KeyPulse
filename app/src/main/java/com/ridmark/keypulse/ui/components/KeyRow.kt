package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
 * Компактная адаптивная карточка ключа с выпадающим меню по трём точкам на нижнем краю.
 *
 * Карточка не содержит раскрываемых секций внутри — только две строки и три точки снизу.
 * Нажатие на три точки открывает DropdownMenu; клик в другое место экрана закрывает его.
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
    var menuOpen by remember { mutableStateOf(false) }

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
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            // ── Основное содержимое карточки (две строки) ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // ── Строка 1: чекбокс · метка + бейдж · квота + прогресс-бар ──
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
                    // Квота + адаптивный прогресс-бар в той же строке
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
                        LinearProgressIndicator(
                            progress = { frac.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .widthIn(min = 36.dp, max = 72.dp)
                                .height(5.dp),
                            color = quotaColor(frac),
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }

                // ── Строка 2: кнопка «Обновить» · время · код ответа + баланс (справа) ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Кнопка «Обновить»
                    IconButton(onClick = onRefresh, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Обновить",
                            tint = Color.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    // Относительное время проверки
                    Text(
                        text = relativeTime(key.lastCheckedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    // Код ответа и баланс (справа)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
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
                                softWrap = false,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }

            // ── Три точки по центру нижнего края карточки ──
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⋮",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.primary,
                    modifier = Modifier
                        .clickable(onClick = { menuOpen = !menuOpen })
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // ── Выпадающее меню (DropdownMenu) ──
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            // Кружок с последними 4 символами ключа
            DropdownMenuItem(
                onClick = { menuOpen = false },
                text = {
                    Box(
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                            .align(Alignment.CenterHorizontally)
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
                }
            )

            // Действия в строгом порядке: Обновить, Копировать, Редактировать, Удалить
            DropdownMenuItem(
                onClick = {
                    onRefresh()
                    menuOpen = false
                },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Обновить",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
            DropdownMenuItem(
                onClick = {
                    clipboard.setText(AnnotatedString(key.apiKey))
                    onCopied()
                    menuOpen = false
                },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Копировать",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Редактировать",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
            DropdownMenuItem(
                onClick = {
                    onDelete()
                    menuOpen = false
                },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Удалить",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.error
                        )
                    }
                }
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

/** Код ответа OpenRouter (200/401/402/429) или пометка об отсутствии ответа. */
private fun codeText(key: ApiKeyEntity): String {
    if (isQuotaExhausted(key)) return "HTTP 429"
    key.httpCode?.let { return "HTTP $it" }
    return if (key.lastError != null) "нет ответа" else "—"
}

/** Баланс аккаунта (общий для всех ключей аккаунта). */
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
