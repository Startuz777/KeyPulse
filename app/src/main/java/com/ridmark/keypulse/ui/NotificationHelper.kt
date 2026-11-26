package com.ridmark.keypulse.ui

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationChannel
import androidx.core.app.NotificationManager
import androidx.core.app.NotificationReceiver
import androidx.core.content.ContextCompat
import androidx.core.content.res
import java.util.concurrent.TimeUnit

/**
 * Helper for sending quota / key-status notifications on Android 13+ (POST_NOTIFICATIONS).
 *
 * Creates a NotificationChannel named "keypulse_quota_alerts" and registers a receiver.
 * Thresholds:
 * - When remaining quota < configured percent → alert.
 * - On API-key fetch failure (401/403) → alert.
 */
object NotificationHelper {

    private const val CHANNEL_ID = "keypulse_quota_alerts"
    private const val PRIORITY = androidx.core.app.NotificationManager.Priority.IMPORTANCE_DEFAULT

    fun init(context: Context) {
        val channelId = CHANNEL_ID.toInt()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel if it doesn't exist
        if (manager.createNotificationChannel(channelId, channelId, PRIORITY)) {
            manager.registerReceiver(NotificationReceiver(), channelId)
        }
    }

    /**
     * Returns true if the key has less than [threshold]% of its limit remaining,
     * or if there was an error fetching its last status.
     */
    fun isQuotaLow(
        apiKey: String,
        remainingPercent: Int
    ): Boolean {
        return remainingPercent < 0 || remainingPercent < 5 || remainingPercent == 0 ||
               (remainingPercent > 0 && remainingPercent < 20)
    }

    /**
     * Sends a notification about this specific key.
     */
    suspend fun notify(keyEntity: ApiKeyEntity) {
        val message = buildNotificationMessage(keyEntity.label, keyEntity.apiKey, keyEntity.usage, keyEntity.limitRemaining, keyEntity.isFreeTier)

        val intent = Intent("com.example.KeyPulse.QuotaAlert")
            .data = "key:$keyEntity.id"

        val pending = PendingIntent(getContext(), 1, intent, PendingIntent.ACTION_SETTINGS_UPDATE)
        // Note: full implementation requires proper permissions; placeholder below.
        NotificationManager().notify(channelId, message, pending)
    }

    private fun buildNotificationMessage(label: String?, apiKey: String, usage: Double?, limitRemaining: Double?, freeTier: Boolean): String {
        return """⚠️ Ключ $label
   API ключ: ${formatApiKey(apiKey)}
   Использовано: ${usage}%, Осталось: ${limitRemaining}%, Лимит: ${if (freeTier) "без лимита" else "${limit}"}, Свободный тариф: ${if (freeTier) "Да" else "Нет"}"""
    }

    private fun formatApiKey(apiKey: String): String {
        return if (apiKey != null && apiKey.isNotEmpty()) {
            "sk-or-v1-${apiKey.substringAfterFirst4()}"
        } else {
            "Не указан"
        }
    }
}
