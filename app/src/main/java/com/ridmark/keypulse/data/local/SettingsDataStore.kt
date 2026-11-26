package com.ridmark.keypulse.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.keypulseStore: DataStore<Preferences> by preferencesDataStore(name = "keypulse_settings")

private val KEY_INTERVAL = longPreferencesKey("interval_minutes")
private val KEY_THRESHOLD = intPreferencesKey("threshold_percent")
private val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")

object SettingsDataStore {
    private var storeRef: DataStore<Preferences>? = null

    fun init(context: Context) {
        storeRef = context.keypulseStore
    }

    private val dataStore: DataStore<Preferences>
        get() = storeRef ?: error("SettingsDataStore not initialized — call init(context) first")

    val intervalMinutes: Flow<Long> by lazy { dataStore.data.map { it[KEY_INTERVAL] ?: 15L } }
    val thresholdPercent: Flow<Int> by lazy { dataStore.data.map { it[KEY_THRESHOLD] ?: 20 } }
    val notificationsEnabled: Flow<Boolean> by lazy { dataStore.data.map { it[KEY_NOTIFICATIONS] ?: true } }

    suspend fun setIntervalMinutes(value: Long) {
        dataStore.edit { it[KEY_INTERVAL] = value.coerceIn(1L, 24 * 60L) }
    }

    suspend fun setThresholdPercent(value: Int) {
        dataStore.edit { it[KEY_THRESHOLD] = value.coerceIn(1, 100) }
    }

    suspend fun setNotificationsEnabled(value: Boolean) {
        dataStore.edit { it[KEY_NOTIFICATIONS] = value }
    }
}
