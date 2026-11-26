package com.ridmark.keypulse.data.local

import android.content.Context
import androidx.datastore.preferences.Preferences
import androidx.datastore.preferences.PreferencesDataStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsDataStore(private val context: Context) {
    private val dataStore by context.preferencesDataStore(name = "keypulse_settings")

    private val KEY_BACKGROUND_MONITORING = booleanPreferencesKey("background_monitoring_enabled")
    private val KEY_CHECK_INTERVAL = intPreferencesKey("check_interval")
    private val KEY_LOW_QUOTA_THRESHOLD = intPreferencesKey("low_quota_alert_threshold_percent")
    private val KEY_NOTIFY_REQUESTED = booleanPreferencesKey("notify_permission_requested")
    private val KEY_THEME = stringPreferencesKey("theme")
    private val KEY_DISPLAY_OPTION = stringPreferencesKey("display_option")

    val backgroundMonitoringEnabled: Flow<Boolean> = dataStore.data.map {
        it[KEY_BACKGROUND_MONITORING] ?: false
    }

    suspend fun saveBackgroundMonitoring(value: Boolean) {
        dataStore.edit { it[KEY_BACKGROUND_MONITORING] = value }
    }

    val checkInterval: Flow<Int> = dataStore.data.map {
        it[KEY_CHECK_INTERVAL] ?: 15
    }

    suspend fun saveCheckInterval(value: Int) {
        dataStore.edit { it[KEY_CHECK_INTERVAL] = value }
    }

    val lowQuotaThreshold: Flow<Int> = dataStore.data.map {
        it[KEY_LOW_QUOTA_THRESHOLD] ?: 20
    }

    suspend fun saveLowQuotaThreshold(value: Int) {
        dataStore.edit { it[KEY_LOW_QUOTA_THRESHOLD] = value }
    }

    val notifyPermissionRequested: Flow<Boolean> = dataStore.data.map {
        it[KEY_NOTIFY_REQUESTED] ?: false
    }

    suspend fun saveNotifyPermissionRequested(value: Boolean) {
        dataStore.edit { it[KEY_NOTIFY_REQUESTED] = value }
    }

    val theme: Flow<String> = dataStore.data.map {
        it[KEY_THEME] ?: "material_light"
    }

    suspend fun saveTheme(value: String) {
        dataStore.edit { it[KEY_THEME] = value }
    }

    val displayOption: Flow<String> = dataStore.data.map {
        it[KEY_DISPLAY_OPTION] ?: "default"
    }

    suspend fun saveDisplayOption(value: String) {
        dataStore.edit { it[KEY_DISPLAY_OPTION] = value }
    }
}