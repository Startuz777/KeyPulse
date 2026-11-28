package com.ridmark.keypulse.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for OpenRouter API keys.
 * All database calls are designed to run on Dispatchers.IO (callers suspend).
 */
@Dao
interface ApiKeyDao {

    /**
     * Observe all keys ordered by creation time (newest first).
     * Returns a cold Flow that emits on any change — ideal for
     * collectAsStateWithLifecycle() on the DashboardScreen.
     */
    @Query("SELECT * FROM api_keys ORDER BY created_at DESC")
    fun observeAllKeys(): Flow<List<ApiKeyEntity>>

    @Query("SELECT * FROM api_keys ORDER BY created_at DESC")
    suspend fun getAllKeysOnce(): List<ApiKeyEntity>

    @Query("SELECT * FROM api_keys WHERE id = :id")
    suspend fun getKeyById(id: Long): ApiKeyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKey(key: ApiKeyEntity): Long

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateKey(key: ApiKeyEntity): Int

    @Delete
    suspend fun deleteKey(key: ApiKeyEntity): Int

    /**
     * Atomically update quota result fields for a key after a network check.
     * Per-key isolation: this only touches the single entity passed in.
     */
    @Query("""
        UPDATE api_keys
        SET usage = :usage,
            quota_limit = :quotaLimit,
            limit_remaining = :limitRemaining,
            is_free_tier = :isFreeTier,
            rate_limit_requests = :rateLimitRequests,
            rate_limit_interval = :rateLimitInterval,
            free_daily_used = :freeDailyUsed,
            free_daily_limit = :freeDailyLimit,
            free_daily_remaining = :freeDailyRemaining,
            last_checked_at = :lastCheckedAt,
            last_error = :lastError,
            http_code = :httpCode,
            balance_usd = :balanceUsd
        WHERE id = :id
    """)
    suspend fun updateQuotaResult(
        id: Long,
        usage: Double?,
        quotaLimit: Double?,
        limitRemaining: Double?,
        isFreeTier: Boolean,
        rateLimitRequests: Int?,
        rateLimitInterval: String?,
        freeDailyUsed: Long?,
        freeDailyLimit: Long?,
        freeDailyRemaining: Long?,
        lastCheckedAt: Long,
        lastError: String?,
        httpCode: Int?,
        balanceUsd: Double?
    ): Int
}
