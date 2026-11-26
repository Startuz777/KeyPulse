package com.ridmark.keypulse.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * KeyPulse Material 3 color palette — modern, readable, professional.
 */
object Color {
    // Brand
    val primary: Color = Color(0xFF6366F1)      // indigo-500
    val onPrimary: Color = Color(0xFFFFFFFF)
    val primaryContainer: Color = Color(0xFFE0E7FF)
    val onPrimaryContainer: Color = Color(0xFF1E1E4A)

    // Secondary
    val secondary: Color = Color(0xFF818CF8)   // indigo-400
    val onSecondary: Color = Color(0xFFFFFFFF)
    val secondaryContainer: Color = Color(0xFF4338CA)
    val onSecondaryContainer: Color = Color(0xFFFFFFFF)

    // Background / surface
    val background: Color = Color(0xFF0F172A)  // slate-900
    val onBackground: Color = Color(0xFFF1F5F9) // slate-100
    val surface: Color = Color(0xFF1E293B)     // slate-800
    val onSurface: Color = Color(0xFFF8FAFC)   // slate-50
    val surfaceVariant: Color = Color(0xFF334155) // slate-700
    val onSurfaceVariant: Color = Color(0xFFCBD5E1) // slate-300

    // Quota states
    val quotaGood: Color = Color(0xFF22C55E)   // green-500
    val quotaWarning: Color = Color(0xFFEAB308) // yellow-500
    val quotaCritical: Color = Color(0xFFEF4444) // red-500

    // Error
    val error: Color = Color(0xFFF87171)       // red-400
    val onError: Color = Color(0xFFFFFFFF)

    // Outline / divider
    val outline: Color = Color(0xFF475569)     // slate-600
    val inverseSurface: Color = Color(0xFFF1F5F9)
    val inverseOnSurface: Color = Color(0xFF0F172A)
    val inversePrimary: Color = Color(0xFF818CF8)
}
