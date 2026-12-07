package com.ridmark.keypulse.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.ridmark.keypulse.R
import com.ridmark.keypulse.data.local.SettingsDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.regex.Pattern

class VersionCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): ListenableWorker.Result = withContext(Dispatchers.IO) {
        checkVersion()
        ListenableWorker.Result.success()
    }

    private fun checkVersion() {
        try {
            val url = URL("https://api.github.com/repos/Startuz777/KeyPulse/releases/latest")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            if (conn.responseCode != 200) return
            val response = conn.inputStream.bufferedReader().use { it.readText() }
            val tagPattern = Pattern.compile("\"tag_name\":\\s*\"v(\\d+)\\.(\\d+)\\.(\\d+)\"")
            val tagMatcher = tagPattern.matcher(response)
            if (!tagMatcher.find()) return
            val major = tagMatcher.group(1).toInt()
            val minor = tagMatcher.group(2).toInt()
            val patch = tagMatcher.group(3).toInt()
            val remoteVersionName = "$major.$minor.$patch"

            val appVersion = try {
                applicationContext.packageManager.getPackageInfo(applicationContext.packageName, 0).versionName ?: ""
            } catch (e: Exception) { "" }

            val partsA = remoteVersionName.split(".")
            val partsB = appVersion.split(".")
            val n = maxOf(partsA.size, partsB.size)
            for (i in 0 until n) {
                val av = if (i < partsA.size) partsA[i].toIntOrNull() ?: 0 else 0
                val bv = if (i < partsB.size) partsB[i].toIntOrNull() ?: 0 else 0
                if (av != bv) {
                    if (av > bv) {
                        notifyNewVersion(remoteVersionName)
                    }
                    return
                }
            }
        } catch (e: Exception) {
        }
    }

    private fun notifyNewVersion(versionName: String) {
        val channelId = "keypulse_updates"
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notificationManager.getNotificationChannel(channelId) == null) {
            val channel = NotificationChannel(channelId, "Обновления KeyPulse", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Доступна новая версия v$versionName")
            .setContentText("KeyPulse: новая версия $versionName доступна")
            .setStyle(NotificationCompat.BigTextStyle().bigText("KeyPulse: новая версия $versionName доступна"))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(1001, notification)
    }
}