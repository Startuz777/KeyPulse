package com.ridmark.keypulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Periodic worker that checks all stored API keys via OpenRouter
 * and updates their quota information in the Room database.
 */
class QuotaCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val repository = KeyRepository(AppContainer().database.apiKeyDao())
    private val apiClient = OpenRouterApiClient()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val keys = repository.getAllKeys()
        keys.forEach { key ->
            val info = apiClient.getKeyInfo(key.apiKey)
            // Update quota fields
            repository.updateQuota(
                id = key.id,
                usage = info.usage,
                limit = info.limit,
                limitRemaining = info.limitRemaining,
                isFreeTier = info.isFreeTier,
                rateLimitRequests = info.rateLimitRequests,
                rateLimitInterval = info.rateLimitInterval,
                lastCheckedAt = info.lastCheckedAt ?: System.currentTimeMillis(),
                lastError = info.lastError
            )
        }
        Result.success()
    }
}