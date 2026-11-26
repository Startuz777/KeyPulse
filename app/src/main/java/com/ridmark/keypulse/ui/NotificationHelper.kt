package com.ridmark.keypulse.ui

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.flow.launch

const val CHANNEL_ID = "keypulse_quota_alerts"
const val NOTIFICATION_ID_BASE = 1000

object NotificationHelper {
    private var channelCreated = false

    init {
        createChannelIfNeeded()
    }

    fun createChannelIfNeeded(context: Context) {
        if (channelCreated) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "KeyPulse Quota Alerts", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Shows quota threshold alerts"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
        channelCreated = true
    }

    fun sendQuotaAlert(context: Context, message: String) {
        createChannelIfNeeded(context)
        val intent = Intent(context, ActivityCompat.getActivity(context, null)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_BASE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID).apply {
            setSmallIcon(R.drawable.ic_launcher_foreground)
            setContentTitle("KeyPulse")
            setContentText(message)
            setContentIntent(pendingIntent)
            setPriority(NotificationCompat.PRIORITY_DEFAULT)
            setAutoCancel(true)
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID_BASE, notification)
    }
}
