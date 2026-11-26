package com.ridmark.keypulse.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ridmark.keypulse.data.local.ApiKeyEntity

/**
 * Helper for sending quota / key-status notifications on Android 13+ (POST_NOTIFICATIONS).
 *
 * Creates a NotificationChannel named "keypulse_quota_alerts".
 * Thresholds: remaining quota < configured percent → alert.
 * On API-key fetch failure → alert.
 */
object NotificationHelper {

    private const val CHANNEL_ID = "keypulse_quota_alerts"
    private const val NOTIFICATION_ID_BASE = 1000

    fun init(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "KeyPulse Quota Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.description = "Alerts when OpenRouter API key quota is low or fetch fails"
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Checks if quota is below threshold or there was an error.
     */
    fun isQuotaLow(remainingPercent: Int, lastError: String?): Boolean {
        return remainingPercent < 20 || lastError != null
    }

    /**
     * Sends a notification about this specific key.
     */
    fun notify(context: Context, keyEntity: ApiKeyEntity) {
        val message = buildNotificationMessage(keyEntity)

        val intent = Intent(context, com.ridmark.keypulse.ui.screens.DashboardScreen::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        val pendingIntent = PendingIntent.getActivity(
            context,
            keyEntity.id.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("KeyPulse: Low Quota")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            NOTIFICATION_ID_BASE + keyEntity.id.toInt(),
            notification
        )
    }

    private fun buildNotificationMessage(keyEntity: ApiKeyEntity): String {
        val label = keyEntity.label.ifBlank { "Ключ #${keyEntity.id}" }
        val maskedKey = maskApiKey(keyEntity.apiKey)
        val usage = keyEntity.usage?.toString() ?: "N/A"
        val remaining = keyEntity.limitRemaining?.toString() ?: "N/A"
        val freeTier = if (keyEntity.isFreeTier) "Да" else "Нет"
        val error = keyEntity.lastError?.let { " (Error: $it)" } ?: ""

        return "⚠️ $label$error\n$maskedKey\nUsed: $usage%, Remaining: $remaining%, Free: $freeTier"
    }

    private fun maskApiKey(apiKey: String?): String {
        apiKey?.let {
            if (it.startsWith("sk-or-v1-")) {
                val suffix = it.substring(it.length.coerceAtMost(8))
                return "sk-or-v1-****$suffix"
            }
            return "****"
        }
        return "N/A"
    }
}