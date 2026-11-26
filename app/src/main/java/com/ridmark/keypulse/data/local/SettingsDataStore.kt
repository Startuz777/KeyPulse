package com.ridmark.keypulse.data.local

/**
 * Simple preferences container using defaults.
 * No DataStore/runtime SharedPreferences for MVP — values are initialized once
 * and can be overridden via UI or hard-coded defaults.
 */
object SettingsDataStore {
    /** Background monitoring enabled (true/false) */
    var backgroundMonitoringEnabled: Boolean = false
    /** Check interval in minutes (>=15 per spec) */
    var checkInterval: Int = 15
    /** Low-quota alert threshold in percent (5..50, default 20) */
    var lowQuotaAlertThresholdPercent: Int = 20
    /** Currently selected theme */
    var theme: String = "material_light"
    /** Display option */
    var displayOption: String = "default"
}