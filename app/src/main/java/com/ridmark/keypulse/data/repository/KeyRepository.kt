package com.ridmark.keypulse.data.repository

import com.ridmark.keypulse.data.local.ApiKeyDao
import com.ridmark.keypulse.data.local.ApiKeyEntity
import kotlinx.coroutines.flow.Flow

/**
 * Key repository — single source of truth for API key persistence.
 * All operations are off the main thread (Dispatchers.IO) via the DAO.
 */
class KeyRepository(
    private val dao: ApiKeyDao
) {
    suspend fun getAllKeys(): List<ApiKeyEntity> = dao.getAllKeysOnce()
    fun observeAllKeys(): Flow<List<ApiKeyEntity>> = dao.observeAllKeys()
    suspend fun getKey(id: Long): ApiKeyEntity? = dao.getKeyById(id)
    suspend fun insertKey(key: ApiKeyEntity): Long = dao.insertKey(key)
    suspend fun updateKey(key: ApiKeyEntity): Int = dao.updateKey(key)
    suspend fun deleteKey(key: ApiKeyEntity): Int = dao.deleteKey(key)
    suspend fun updateQuota(
        id: Long,
        usage: Double?,
        limit: Double?,
        limitRemaining: Double?,
        isFreeTier: Boolean,
        rateLimitRequests: Int?,
        rateLimitInterval: String?,
        lastCheckedAt: Long,
        lastError: String?
    ): Int = dao.updateQuotaResult(
        id = id,
        usage = usage,
        quotaLimit = limit,
        limitRemaining = limitRemaining,
        isFreeTier = isFreeTier,
        rateLimitRequests = rateLimitRequests,
        rateLimitInterval = rateLimitInterval,
        lastCheckedAt = lastCheckedAt,
        lastError = lastError
    )
}