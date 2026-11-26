package com.ridmark.keypulse.data.local

import android.content.Context
import androidx.datastore.preferences.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.edit
import kotlinx.coroutines.flow.Flow

/**
 * DataStore Preferences — minimal settings per spec:
 * - Background monitoring enabled (boolean, default false)
 * - Check interval in minutes (int, default 15, WorkManager min >= 15)
 * - Low-quota alert threshold (int %, 5..50, default 20)
 * - Notification permission requested (boolean, default false)
 */
class SettingsDataStore private constructor(private val dataStore: DataStore<Preferences>) {

    companion object {
        private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "keypulse_prefs")

        @Volatile
        private var INSTANCE: SettingsDataStore? = null

        fun getInstance(context: Context): SettingsDataStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsDataStore(context.appDataStore).also { INSTANCE = it }
            }
        }
    }

    private val KEY_BACKGROUND_MONITORING = booleanPreferencesKey("background_monitoring_enabled")
    private val KEY_CHECK_INTERVAL = intPreferencesKey("check_interval_minutes")
    private val KEY_LOW_QUOTA_THRESHOLD = intPreferencesKey("low_quota_alert_threshold_percent")
    private val KEY_NOTIFY_PERMISSION_REQUESTED = booleanPreferencesKey("notify_permission_requested")

    val settingsFlow: Flow<Preferences> = dataStore.data

    suspend fun setBackgroundMonitoring(enabled: Boolean) = dataStore.edit { prefs ->
        prefs[KEY_BACKGROUND_MONITORING] = enabled
    }

    suspend fun setCheckInterval(minutes: Int) = dataStore.edit { prefs ->
        prefs[KEY_CHECK_INTERVAL] = minutes
    }

    suspend fun setLowQuotaThreshold(percent: Int) = dataStore.edit { prefs ->
        prefs[KEY_LOW_QUOTA_THRESHOLD] = percent.coerceIn(5, 50)
    }

    suspend fun setNotifyPermissionRequested(requested: Boolean) = dataStore.edit { prefs ->
        prefs[KEY_NOTIFY_PERMISSION_REQUESTED] = requested
    }
}