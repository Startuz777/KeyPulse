package com.ridmark.keypulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuotaCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val repository: KeyRepository = KeyRepository(apiKeyDao())
    private val apiClient = OpenRouterApiClient()

    override suspend fun doWork(): Worker.Result = withContext(Dispatchers.IO) {
        val keys = repository.getAllKeys()
        keys.forEach { key ->
            val info = apiClient.getKeyInfo(key.apiKey)
            repository.updateQuota(
                id = key.id,
                usage = info.usage,
                quotaLimit = info.limit,
                limitRemaining = info.limitRemaining,
                isFreeTier = info.isFreeTier,
                rateLimitRequests = info.rateLimitRequests,
                rateLimitInterval = info.rateLimitInterval,
                lastCheckedAt = info.lastCheckedAt ?: System.currentTimeMillis(),
                lastError = info.lastError
            )
        }
        Worker.Result.success()
    }
}