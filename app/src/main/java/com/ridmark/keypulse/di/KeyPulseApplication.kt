package com.ridmark.keypulse.di

import android.app.Application
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.worker.QuotaCheckWorker
import com.ridmark.keypulse.worker.VersionCheckWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

class KeyPulseApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        SettingsDataStore.init(this)
        container = AppContainer(this)
        KeyPulseDatabase.getInstance(this)
        scheduleQuotaCheck()
        scheduleVersionCheck()
        Log.d("KeyPulse", "KeyPulseApplication created — container initialized")
    }

    private fun scheduleQuotaCheck() {
        try {
            val intervalMinutes = runBlocking { SettingsDataStore.intervalMinutes.first() }
            val monitoringEnabled = runBlocking { SettingsDataStore.monitoringEnabled.first() }
            val wm = WorkManager.getInstance(this)

            if (!monitoringEnabled) {
                wm.cancelUniqueWork("quota-check")
                return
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

    private fun scheduleVersionCheck() {
        try {
            val autoUpdate = runBlocking { SettingsDataStore.autoUpdateCheck.first() }
            if (!autoUpdate) return
            val wm = WorkManager.getInstance(this)
            val request = OneTimeWorkRequestBuilder<VersionCheckWorker>().build()
            wm.enqueueUniqueWork(
                "version-check-cold",
                androidx.work.ExistingWorkPolicy.REPLACE,
                request
            )
        } catch (e: Exception) {
            Log.e("KeyPulse", "Failed to schedule version check", e)
        }
    }
}
