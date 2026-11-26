package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.ridmark.keypulse.data.local.SettingsDataStore

class SettingsViewModel : ViewModel() {
    val intervalMinutes: StateFlow<Long> = SettingsDataStore.intervalMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 15L)
    val thresholdPercent: StateFlow<Int> = SettingsDataStore.thresholdPercent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)
    val notificationsEnabled: StateFlow<Boolean> = SettingsDataStore.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setIntervalMinutes(value: Long) = viewModelScope.launch { SettingsDataStore.setIntervalMinutes(value) }
    fun setThresholdPercent(value: Int) = viewModelScope.launch { SettingsDataStore.setThresholdPercent(value) }
    fun setNotificationsEnabled(value: Boolean) = viewModelScope.launch { SettingsDataStore.setNotificationsEnabled(value) }
}
