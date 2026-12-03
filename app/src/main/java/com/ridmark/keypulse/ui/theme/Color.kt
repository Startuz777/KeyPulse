package com.ridmark.keypulse.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * KeyPulse color palette — compact dark theme per openrouter_key_monitor_app_spec.md.
 * Фон экрана: #0b0c10 (почти чёрный)
 */
object Color {
    // Surface / background
    val background: Color = Color(0xFF0E1116)   // экран
    val surface: Color = Color(0xFF111318)      // карточки, панели
    val surfaceVariant: Color = Color(0xFF22262E) // границы
    val outline: Color = Color(0xFF333A45)      // разделители

    // Text
    val onSurface: Color = Color(0xFFE8EAED)    // основной текст
    val onSurfaceVariant: Color = Color(0xFF94A3B8) // вторичный / подсказки

    // Accent
    val primary: Color = Color(0xFF10B981)      // изумрудный акцент
    val onPrimary: Color = Color(0xFFFFFFFF)

    // Semantic
    val success: Color = Color(0xFF10B981)      // активные / успех
    val error: Color = Color(0xFFDC2626)        // удаление / неактивные / ошибка
    val warning: Color = Color(0xFFF59E0B)      // дубликаты / предупреждение

    // Quota progress
    val quotaGood: Color = Color(0xFF10B981)    // >50%
    val quotaLightGood: Color = Color(0xFF34D399) // ≤40% (светло-зелёный)
    val quotaWarning: Color = Color(0xFFF59E0B) // 20-50%
    val quotaCritical: Color = Color(0xFFDC2626)// <20%
    val quotaUnknown: Color = Color(0xFF333A45) // безлимит

    // Balance
    val balancePositive: Color = Color(0xFF6EE7B7)
    val balanceNegative: Color = Color(0xFFFCA5A5)

    // Status badges (per spec)
    val statusActive: Color = Color(0xFF064E3B)
    val statusInactive: Color = Color(0xFF7F1D1D)
    val statusRateLimited: Color = Color(0xFF713F12)
    val statusNetworkError: Color = Color(0xFF45412B)
    val statusUnknown: Color = Color(0xFF22262E)
}
