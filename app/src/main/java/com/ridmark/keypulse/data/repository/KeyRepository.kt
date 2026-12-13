package com.ridmark.keypulse.data.repository

import com.ridmark.keypulse.data.local.ApiKeyDao
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.remote.OpenRouterKeyInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class KeyRepository(
    private val dao: ApiKeyDao,
    private val apiClient: OpenRouterApiClient
) {
    fun observeAllKeys(): Flow<List<ApiKeyEntity>> = dao.observeAllKeys()

    suspend fun getAllKeys(): List<ApiKeyEntity> = withContext(Dispatchers.IO) {
        dao.getAllKeysOnce()
    }

    suspend fun getKeyById(id: Long): ApiKeyEntity? = withContext(Dispatchers.IO) {
        dao.getKeyById(id)
    }

    suspend fun saveKey(apiKey: String, label: String? = null): Long = withContext(Dispatchers.IO) {
        val trimmed = apiKey.trim()
        val existing = dao.getAllKeysOnce().firstOrNull { it.apiKey == trimmed }
        if (existing != null) {
            existing.id
        } else {
            dao.insertKey(
                ApiKeyEntity(
                    apiKey = trimmed,
                    label = label ?: ""
                )
            )
        }
    }

    suspend fun updateKey(key: ApiKeyEntity): Int = withContext(Dispatchers.IO) {
        dao.updateKey(key)
    }

    suspend fun deleteKey(key: ApiKeyEntity): Int = withContext(Dispatchers.IO) {
        dao.deleteKey(key)
    }

    suspend fun refreshAll() = withContext(Dispatchers.IO) {
        val keys = dao.getAllKeysOnce()
        val balanceCache = mutableMapOf<String, Double?>()
        keys.forEach { key ->
            val info = apiClient.getKeyInfo(key.apiKey)
            val accountBalance = balanceCache.getOrPut(key.apiKey) {
                apiClient.getAccountBalance(key.apiKey)?.balanceUsd
            }
            updateQuotaResultFromInfo(key.id, info, accountBalance)
        }
    }

    suspend fun updateQuotaResultFromInfo(
        id: Long,
        info: OpenRouterKeyInfo,
        accountBalance: Double? = null
    ) = withContext(Dispatchers.IO) {
        dao.updateQuotaResult(
            id = id,
            usage = info.usage,
            quotaLimit = info.limit,
            limitRemaining = info.limitRemaining,
            isFreeTier = info.isFreeTier,
            rateLimitRequests = info.rateLimitRequests,
            rateLimitInterval = info.rateLimitInterval,
            freeDailyUsed = info.freeDailyUsed,
            freeDailyLimit = info.freeDailyLimit,
            freeDailyRemaining = info.freeDailyRemaining,
            lastCheckedAt = info.lastCheckedAt ?: System.currentTimeMillis(),
            lastError = info.lastError,
            httpCode = info.httpCode,
            balanceUsd = accountBalance ?: info.balanceUsd
        )
    }

    suspend fun refreshKey(id: Long) = withContext(Dispatchers.IO) {
        val key = dao.getKeyById(id) ?: return@withContext
        val info = apiClient.getKeyInfo(key.apiKey)
        val accountBalance = apiClient.getAccountBalance(key.apiKey)?.balanceUsd
        updateQuotaResultFromInfo(id, info, accountBalance)
    }
}