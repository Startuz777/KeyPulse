package com.ridmark.keypulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.ui.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class QuotaCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): ListenableWorker.Result = withContext(Dispatchers.IO) {
        val db = KeyPulseDatabase.getInstance(applicationContext)
        val repo = KeyRepository(db.apiKeyDao(), OpenRouterApiClient())
        repo.refreshAll()

        val monitoringEnabled = SettingsDataStore.monitoringEnabled.first()
        val thresholdPercent = SettingsDataStore.thresholdPercent.first()

        val keys = db.apiKeyDao().getAllKeysOnce()
        if (monitoringEnabled) {
            for (key in keys) {
                val remaining = key.limitRemaining
                val limit = key.limit
                if (remaining != null && limit != null && limit > 0 && remaining / limit * 100 <= thresholdPercent) {
                    NotificationHelper.sendQuotaAlert(
                        applicationContext,
                        "Ключ ${key.label.ifEmpty { "Без названия" }}: осталось " +
                            "${String.format("%.4f", remaining)} из ${String.format("%.2f", limit)} " +
                            "$((remaining / limit * 100).toInt())%"
                    )
                }
                val freeRemaining = key.freeDailyRemaining
                val freeLimit = key.freeDailyLimit
                if (freeRemaining != null && freeLimit != null && freeLimit > 0 && freeRemaining * 100 / freeLimit <= thresholdPercent) {
                    NotificationHelper.sendQuotaAlert(
                        applicationContext,
                        "Ключ ${key.label.ifEmpty { "Без названия" }} (free): " +
                            "осталось $freeRemaining из $freeLimit " +
                            "$((freeRemaining * 100 / freeLimit))%"
                    )
                }
            }
        }

        ListenableWorker.Result.success()
    }
}
