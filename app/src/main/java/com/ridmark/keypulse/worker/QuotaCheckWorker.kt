package com.ridmark.keypulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import androidx.work.Constraints
import androidx.work.NetworkType
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.ui.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuotaCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): ListenableWorker.Result = withContext(Dispatchers.IO) {
        val db = KeyPulseDatabase.getInstance(applicationContext)
        val repo = KeyRepository(db.apiKeyDao(), OpenRouterApiClient())
        repo.refreshAll()

        // Порог по умолчанию 20%. Уведомления отправляются, если квота < порога.
        val thresholdPercent = 20
        val keys = db.apiKeyDao().getAllKeysOnce()
        for (key in keys) {
            val remaining = key.limitRemaining ?: continue
            val limit = key.limit ?: continue
            if (limit > 0 && remaining / limit * 100 <= thresholdPercent) {
                NotificationHelper.sendQuotaAlert(
                    applicationContext,
                    "Ключ ${key.label.ifEmpty { "Без названия" }}: осталось " +
                        "${String.format("%.4f", remaining)} из ${String.format("%.2f", limit)} " +
                        "(${(remaining / limit * 100).toInt()}%)"
                )
            }
        }

        ListenableWorker.Result.success()
    }
}

val QuotaCheckWorker.constraints: Constraints = Constraints.Builder()
    .setRequiredNetworkType(NetworkType.CONNECTED)
    .build()
