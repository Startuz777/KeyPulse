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
private val KEY_MONITORING = booleanPreferencesKey("monitoring_enabled")

object SettingsDataStore {
    private var storeRef: DataStore<Preferences>? = null

    fun init(context: Context) {
        storeRef = context.keypulseStore
    }

    private val dataStore: DataStore<Preferences>
        get() = storeRef ?: error("SettingsDataStore not initialized — call init(context) first")

    /** Интервал проверки в минутах (15, 30, 60, 180, 360). */
    val intervalMinutes: Flow<Long> by lazy { dataStore.data.map { it[KEY_INTERVAL] ?: 15L } }

    /** Порог уведомлений в процентах (5..50, по умолчанию 20). */
    val thresholdPercent: Flow<Int> by lazy { dataStore.data.map { it[KEY_THRESHOLD] ?: 20 } }

    /** Фоновый мониторинг включён/выключен. */
    val monitoringEnabled: Flow<Boolean> by lazy { dataStore.data.map { it[KEY_MONITORING] ?: true } }

    suspend fun setIntervalMinutes(value: Long) {
        dataStore.edit { it[KEY_INTERVAL] = value.coerceIn(15L, 360L) }
    }

    suspend fun setThresholdPercent(value: Int) {
        dataStore.edit { it[KEY_THRESHOLD] = value.coerceIn(5, 50) }
    }

    suspend fun setMonitoringEnabled(value: Boolean) {
        dataStore.edit { it[KEY_MONITORING] = value }
    }
}
