package com.ridmark.keypulse.data.repository

import com.ridmark.keypulse.data.local.ApiKeyDao
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KeyRepository(private val dao: ApiKeyDao, private val apiClient: OpenRouterApiClient) {

    // -------- UI read ----------

    fun getAllKeys(): Flow<List<ApiKeyEntity>> = dao.getAllKeys()

    // -------- Write ----------

    suspend fun saveKey(apiKey: String, label: String?): Long =
        withContext(Dispatchers.IO) {
            val entity = ApiKeyEntity(
                id = null,
                apiKey = apiKey.trim(),
                label = label?.trim(),
                usage = null,
                quotaLimit = null,
                limitRemaining = null,
                isFreeTier = null,
                rateLimitRequests = null,
                rateLimitInterval = null,
                lastCheckedAt = null,
                lastError = null
            )
            dao.insert(entity)
        }

    suspend fun deleteKey(id: Long): Int = withContext(Dispatchers.IO) { dao.deleteById(id) }

    // -------- Quota refresh (called by worker / manual) ----------

    suspend fun refreshAll() {
        val keys = dao.getAllKeysSnapshot()
        keys.forEach { key ->
            val info = apiClient.getKeyInfo(key.apiKey)
            updateQuota(
                id = key.id ?: -1,
                usage = info.usage,
                quotaLimit = info.limit,
                limitRemaining = info.limitRemaining,
                isFreeTier = info.isFreeTier ?: false,
                rateLimitRequests = info.rateLimitRequests,
                rateLimitInterval = info.rateLimitInterval,
                lastCheckedAt = info.lastCheckedAt ?: System.currentTimeMillis(),
                lastError = info.lastError
            )
        }
    }

    suspend fun updateQuota(
        id: Long,
        usage: Double?,
        quotaLimit: Double?,
        limitRemaining: Double?,
        isFreeTier: Boolean,
        rateLimitRequests: Int?,
        rateLimitInterval: String?,
        lastCheckedAt: Long,
        lastError: String?
    ): Int = withContext(Dispatchers.IO) {
        dao.updateQuota(
            id = id,
            usage = usage,
            quotaLimit = quotaLimit,
            limitRemaining = limitRemaining,
            isFreeTier = isFreeTier,
            rateLimitRequests = rateLimitRequests,
            rateLimitInterval = rateLimitInterval,
            lastCheckedAt = lastCheckedAt,
            lastError = lastError
        )
    }

    companion object {
        fun create(scope: CoroutineScope): KeyRepository {
            // The database instance is created lazily here; we keep scope available for future async use if needed.
            val db = KeyPulseDatabase.getInstance(
                // context placeholder — real callers pass via AppContainer
                throw IllegalStateException("Use AppContainer to create KeyRepository")
            )
            return KeyRepository(db.apiKeyDao(), OpenRouterApiClient())
        }
    }
}