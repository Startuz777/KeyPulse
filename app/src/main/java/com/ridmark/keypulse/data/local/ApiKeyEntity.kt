package com.ridmark.keypulse.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing an OpenRouter API key with its quota metadata.
 *
 * Fields correspond to OpenRouter response schema:
 * - [id]        auto-generated primary key
 * - [label]     user-friendly name (e.g., "Main Production Key")
 * - [apiKey]    trimmed raw OpenRouter key (e.g., "sk-or-v1-...")
 * - [usage]     total credits used (from OpenRouter `usage`)
 * - [limit]     credit limit (null = unlimited, from OpenRouter `limit`)
 * - [limitRemaining] remaining credits (from OpenRouter `limit_remaining`)
 * - [isFreeTier] free tier flag (from OpenRouter `is_free_tier`)
 * - [rateLimitRequests] rate limit requests per interval (from OpenRouter `rate_limit.requests`)
 * - [rateLimitInterval] rate limit interval string (e.g., "1m", "1h") (from OpenRouter `rate_limit.interval`)
 * - [freeDailyUsed / freeDailyLimit / freeDailyRemaining] free-model daily request counter
 *   (from OpenRouter `free_model_daily_requests`; null if not a free-tier key)
 * - [lastCheckedAt] epoch millis of last successful/failed check
 * - [lastError]  last error message if check failed (null when healthy)
 * - [createdAt] epoch millis when key was added
 */
@Entity(tableName = "api_keys")
data class ApiKeyEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    var id: Long = 0,

    @ColumnInfo(name = "label")
    var label: String = "",

    @ColumnInfo(name = "api_key")
    var apiKey: String = "",

    @ColumnInfo(name = "usage")
    var usage: Double? = null,

    @ColumnInfo(name = "quota_limit")
    var limit: Double? = null,

    @ColumnInfo(name = "limit_remaining")
    var limitRemaining: Double? = null,

    @ColumnInfo(name = "is_free_tier")
    var isFreeTier: Boolean = false,

    @ColumnInfo(name = "rate_limit_requests")
    var rateLimitRequests: Int? = null,

    @ColumnInfo(name = "rate_limit_interval")
    var rateLimitInterval: String? = null,

    @ColumnInfo(name = "free_daily_used")
    var freeDailyUsed: Long? = null,

    @ColumnInfo(name = "free_daily_limit")
    var freeDailyLimit: Long? = null,

    @ColumnInfo(name = "free_daily_remaining")
    var freeDailyRemaining: Long? = null,

    @ColumnInfo(name = "last_checked_at")
    var lastCheckedAt: Long? = null,

    @ColumnInfo(name = "last_error")
    var lastError: String? = null,

    @ColumnInfo(name = "http_code")
    var httpCode: Int? = null,

    @ColumnInfo(name = "balance_usd")
    var balanceUsd: Double? = null,

    @ColumnInfo(name = "created_at")
    var createdAt: Long = System.currentTimeMillis()
)
