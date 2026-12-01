package com.ridmark.keypulse.di

import android.app.Application
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.worker.QuotaCheckWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class KeyPulseApplication : Application(), CoroutineScope {
    lateinit var container: AppContainer
    override val coroutineContext = Dispatchers.IO

    override fun onCreate() {
        super.onCreate()
        SettingsDataStore.init(this)
        container = AppContainer(this)
        KeyPulseDatabase.getInstance(this)
        scheduleQuotaCheck()
        Log.d("KeyPulse", "KeyPulseApplication created — container initialized")
    }

    private fun scheduleQuotaCheck() = launch {
        try {
            val intervalMinutes = SettingsDataStore.intervalMinutes.first()
            val monitoringEnabled = SettingsDataStore.monitoringEnabled.first()
            val wm = WorkManager.getInstance(this@KeyPulseApplication)

            if (!monitoringEnabled) {
                wm.cancelUniqueWork("quota-check")
                return@launch
            }

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<QuotaCheckWorker>(intervalMinutes, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(
                "quota-check",
                ExistingPeriodicWorkPolicy.REPLACE,
                request
            )
        } catch (e: Exception) {
            Log.e("KeyPulse", "Failed to schedule quota check", e)
        }
    }
}
