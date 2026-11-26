package com.ridmark.keypulse.ui

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

const val CHANNEL_ID = "keypulse_quota_alerts"
const val NOTIFICATION_ID_BASE = 1000

object NotificationHelper {
    private var channelCreated = false

    fun createChannelIfNeeded(context: Context) {
        if (channelCreated) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "KeyPulse Quota Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Shows quota threshold alerts"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
        channelCreated = true
    }

    fun sendQuotaAlert(context: Context, message: String) {
        createChannelIfNeeded(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID).apply {
            setSmallIcon(android.R.drawable.ic_dialog_info)
            setContentTitle("KeyPulse")
            setContentText(message)
            setPriority(NotificationCompat.PRIORITY_DEFAULT)
            setAutoCancel(true)
        }.build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID_BASE, notification)
    }
}
