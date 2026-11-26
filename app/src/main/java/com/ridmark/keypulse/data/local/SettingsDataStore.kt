package com.ridmark.keypulse.data.local

import android.content.Context
import androidx.datastore.preferences.Preferences
import androidx.datastore.preferences.core.PreferencesKeys
import androidx.datastore.preferences.rxjava3.RxDataStore
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.schedulers.Schedulers

/**
 * DataStore Preferences — minimal settings per spec:
 * - Background monitoring enabled (boolean, default false)
 * - Check interval in minutes (int, default 15, WorkManager min >= 15)
 * - Low-quota alert threshold (int %, 5..50, default 20)
 * - Notification permission requested (boolean, default false)
 */
class SettingsDataStore private constructor(
    private val dataStore: RxDataStore<Preferences>
) {
    companion object {
        @Volatile
        private var INSTANCE: SettingsDataStore? = null

        fun getInstance(context: Context): SettingsDataStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsDataStore(
                    context.createDataStore("keypulse_prefs", SettingsDataStore.serializer)
                ).also { INSTANCE = it }
            }
        }

        private val serializer = object : androidx.datastore.preferences.serialization.Serializer<Preferences> {
            override fun readFrom(input: java.io.InputStream): Preferences =
                androidx.datastore.preferences.Preferences.EMPTY
            override fun writeTo(output: java.io.OutputStream, t: Preferences) = Unit
        }
    }

    private val KEY_BACKGROUND_MONITORING = PreferencesKeys.boolean("background_monitoring_enabled")
    private val KEY_CHECK_INTERVAL = PreferencesKeys.int("check_interval_minutes")
    private val KEY_LOW_QUOTA_THRESHOLD = PreferencesKeys.int("low_quota_alert_threshold_percent")
    private val KEY_NOTIFY_PERMISSION_REQUESTED = PreferencesKeys.boolean("notify_permission_requested")

    val settingsFlow: Flowable<Preferences> = dataStore.data.observeOn(Schedulers.io())

    suspend fun setBackgroundMonitoring(enabled: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit().putBoolean(KEY_BACKGROUND_MONITORING, enabled).build()
        }
    }

    suspend fun setCheckInterval(minutes: Int) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit().putInt(KEY_CHECK_INTERVAL, minutes).build()
        }
    }

    suspend fun setLowQuotaThreshold(percent: Int) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit().putInt(KEY_LOW_QUOTA_THRESHOLD, percent.coerceIn(5, 50)).build()
        }
    }

    suspend fun setNotifyPermissionRequested(requested: Boolean) {
        dataStore.updateDataAsync { prefs ->
            prefs.edit().putBoolean(KEY_NOTIFY_PERMISSION_REQUESTED, requested).build()
        }
    }
}