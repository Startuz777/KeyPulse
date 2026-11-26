package com.ridmark.keypulse.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import timber.log.Timber

/**
 * OpenRouter API client for fetching key quota metadata.
 *
 * Endpoint: GET https://openrouter.ai/api/v1/auth/key
 * Authorization: Bearer <trimmed_api_key>
 *
 * Uses Ktor OkHttp with lenient JSON (ignoreUnknownKeys, isLenient, coerceInputValues).
 * Per-key error isolation: one failing key updates only its own lastError and lastCheckedAt.
 *
 * Rate limits (per openrouter.ai/docs/api_reference/limits):
 *   - Free models (slug ending in :free): 20 req/min + 50 req/day if <10 credits purchased,
 *     else 20 req/min + 1000 req/day. The per-minute cap is NOT reported by the API;
 *     only free_model_daily_requests ({used, limit, remaining}) comes back.
 *   - Paid model usage: governed by credit balance (limit / limit_remaining).
 */
class OpenRouterApiClient {

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                coerceInputValues = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }
    }

    suspend fun getKeyInfo(apiKey: String): OpenRouterKeyInfo {
        return try {
            val response: OpenRouterKeyResponse = client.get("https://openrouter.ai/api/v1/auth/key") {
                header("Authorization", "Bearer ${apiKey.trim()}")
            }.body()
            val data = response.data
            val daily = data?.freeModelDailyRequests
            OpenRouterKeyInfo(
                label = data?.label,
                usage = data?.usage,
                limit = data?.limit,
                limitRemaining = data?.limitRemaining,
                isFreeTier = data?.isFreeTier ?: false,
                rateLimitRequests = data?.rateLimit?.requests,
                rateLimitInterval = data?.rateLimit?.interval,
                freeDailyUsed = daily?.used,
                freeDailyLimit = daily?.limit,
                freeDailyRemaining = daily?.remaining,
                lastCheckedAt = System.currentTimeMillis(),
                lastError = null
            )
        } catch (e: Exception) {
            Timber.e("Failed to fetch key info: ${e.message}")
            OpenRouterKeyInfo(
                label = null,
                usage = null,
                limit = null,
                limitRemaining = null,
                isFreeTier = false,
                rateLimitRequests = null,
                rateLimitInterval = null,
                freeDailyUsed = null,
                freeDailyLimit = null,
                freeDailyRemaining = null,
                lastCheckedAt = System.currentTimeMillis(),
                lastError = "Error ${e.message}"
            )
        }
    }
}

@Serializable
data class OpenRouterKeyResponse(
    val data: OpenRouterKeyData? = null
)

@Serializable
data class OpenRouterKeyData(
    val label: String? = null,
    val usage: Double? = null,
    val limit: Double? = null,
    @SerialName("limit_remaining")
    val limitRemaining: Double? = null,
    @SerialName("is_free_tier")
    val isFreeTier: Boolean = false,
    @SerialName("free_model_daily_requests")
    val freeModelDailyRequests: OpenRouterFreeDailyRequests? = null,
    @SerialName("rate_limit")
    val rateLimit: OpenRouterRateLimit? = null
)

@Serializable
data class OpenRouterFreeDailyRequests(
    val used: Long? = null,
    val limit: Long? = null,
    val remaining: Long? = null
)

@Serializable
data class OpenRouterRateLimit(
    val requests: Int? = null,
    val interval: String? = null
)

data class OpenRouterKeyInfo(
    val label: String?,
    val usage: Double?,
    val limit: Double?,
    val limitRemaining: Double?,
    val isFreeTier: Boolean,
    val rateLimitRequests: Int?,
    val rateLimitInterval: String?,
    val freeDailyUsed: Long?,
    val freeDailyLimit: Long?,
    val freeDailyRemaining: Long?,
    val lastCheckedAt: Long?,
    val lastError: String?
)
