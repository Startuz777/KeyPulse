package com.ridmark.keypulse.data.remote

import com.ridmark.keypulse.data.local.ApiKeyEntity
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.timeout.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.coroutines.EmptyCoroutineContext

/**
 * OpenRouter API client for fetching key quota metadata.
 *
 * Endpoint: GET https://openrouter.ai/api/v1/auth/key
 * Authorization: Bearer <trimmed_api_key>
 *
 * Uses Ktor OkHttp with lenient JSON (ignoreUnknownKeys, isLenient, coerceInputValues).
 * Per-key error isolation: one failing key updates only its own lastError and lastCheckedAt.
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
        // Configure timeouts
        timeout {
            requestTimeoutMillis = 15000L
            connectTimeoutMillis = 15000L
            socketTimeoutMillis = 15000L
        }
    }

    suspend fun getKeyInfo(apiKey: String): OpenRouterKeyInfo {
        return try {
            val response = client.get("https://openrouter.ai/api/v1/auth/key") {
                header("Authorization", "Bearer ${apiKey.trim()}")
            }
            val parsed = response.body<OpenRouterKeyResponse>()
            val data = parsed.data
            OpenRouterKeyInfo(
                label = data?.label,
                usage = data?.usage,
                limit = data?.limit,
                limitRemaining = data?.limit_remaining,
                isFreeTier = data?.is_free_tier ?: false,
                rateLimitRequests = data?.rate_limit?.requests,
                rateLimitInterval = data?.rate_limit?.interval,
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
    @SerialName("rate_limit")
    val rateLimit: OpenRouterRateLimit? = null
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
    val lastCheckedAt: Long?,
    val lastError: String?
)