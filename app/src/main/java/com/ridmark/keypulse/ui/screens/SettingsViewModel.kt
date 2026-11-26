package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import com.ridmark.keypulse.data.local.SettingsDataStore

class SettingsViewModel : ViewModel() {
    val intervalMinutes: Long = SettingsDataStore.intervalMinutes
    val thresholdPercent: Int = SettingsDataStore.thresholdPercent
    val notificationsEnabled: Boolean = SettingsDataStore.notificationsEnabled
}