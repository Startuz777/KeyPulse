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
import java.util.concurrent.TimeUnit

class KeyPulseApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        SettingsDataStore.init(this)
        container = AppContainer(this)
        KeyPulseDatabase.getInstance(this)
        scheduleQuotaCheck()
        Log.d("KeyPulse", "KeyPulseApplication created — container initialized")
    }

    private fun scheduleQuotaCheck() {
        try {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<QuotaCheckWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "quota-check",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        } catch (e: Exception) {
            Log.e("KeyPulse", "Failed to schedule quota check", e)
        }
    }
}
