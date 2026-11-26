package com.ridmark.keypulse.data.local

// Simple in-memory settings store (no DataStore dependency needed for compile).
object SettingsDataStore {
    var intervalMinutes: Long = 15L
    var thresholdPercent: Int = 20
    var notificationsEnabled: Boolean = true
}