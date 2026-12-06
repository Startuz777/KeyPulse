package com.ridmark.keypulse.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import java.io.File

const val CHANNEL_ID = "keypulse_quota_alerts"
const val CHANNEL_UPDATES_ID = "keypulse_updates"
const val NOTIFICATION_ID = 1000
const val NOTIFICATION_UPDATE_ID = 2000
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

            val updateChannel = NotificationChannel(
                CHANNEL_UPDATES_ID,
                "KeyPulse Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о доступных обновлениях приложения"
            }
            manager?.createNotificationChannel(updateChannel)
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

    fun sendUpdateAvailableNotification(
        context: Context,
        newVersion: String,
        apkUrl: String
    ) {
        createChannelIfNeeded(context)
        val intent = Intent(context, com.ridmark.keypulse.MainActivity::class.java)
        intent.action = "android.intent.action.MAIN"
        intent.addCategory(Intent.CATEGORY_LAUNCHER)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_UPDATE_ID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_UPDATES_ID).apply {
            setSmallIcon(android.R.drawable.stat_notify_sync)
            setContentTitle("KeyPulse — новая версия доступна")
            setContentText("Версия $newVersion готова к установке")
            setStyle(NotificationCompat.BigTextStyle().bigText(
                "Доступна новая версия KeyPulse v$newVersion. Нажмите, чтобы открыть настройки и установить обновление."
            ))
            setPriority(NotificationCompat.PRIORITY_HIGH)
            setAutoCancel(true)
            setContentIntent(pendingIntent)
        }.build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_UPDATE_ID, notification)
    }
}
