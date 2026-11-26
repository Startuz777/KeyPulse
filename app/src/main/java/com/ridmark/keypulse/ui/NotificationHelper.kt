package com.ridmark.keypulse.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

const val CHANNEL_ID = "keypulse_quota_alerts"
const val NOTIFICATION_ID = 1000
private const val DEDUP_WINDOW_MS = 15 * 60 * 1000L // 15 минут между повторными уведомлениями

object NotificationHelper {
    private var channelCreated = false
    private val lastAlertAt = mutableMapOf<String, Long>()

    fun createChannelIfNeeded(context: Context) {
        if (channelCreated) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "KeyPulse Quota Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Показывает предупреждения о низкой квоте ключей"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
        channelCreated = true
    }

    fun sendQuotaAlert(context: Context, message: String) {
        // Дедупликация: не чаще одного раза в 15 минут по одному и тому же тексту
        val now = System.currentTimeMillis()
        val last = lastAlertAt[message] ?: 0L
        if (now - last < DEDUP_WINDOW_MS) return
        lastAlertAt[message] = now

        createChannelIfNeeded(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID).apply {
            setSmallIcon(android.R.drawable.ic_dialog_alert)
            setContentTitle("KeyPulse — низкая квота")
            setContentText(message)
            setStyle(NotificationCompat.BigTextStyle().bigText(message))
            setPriority(NotificationCompat.PRIORITY_DEFAULT)
            setAutoCancel(true)
        }.build()
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID + lastAlertAt.size, notification)
    }
}
