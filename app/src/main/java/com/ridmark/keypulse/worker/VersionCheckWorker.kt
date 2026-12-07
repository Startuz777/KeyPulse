package com.ridmark.keypulse.worker

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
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

    private fun checkVersion() {
        // Публичный API, без токена (безопасность)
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

            // Текущая версия приложения
            val appVersion = try {
                ContextCompat.getPackageManager(context).getPackageInfo(context.packageName, 0).versionName
            } catch (e: Exception) { "" }

            // Сравнение строк
            val partsA = remoteVersionName.split(".")
            val partsB = appVersion.split(".")
            val n = maxOf(partsA.size, partsB.size)
            for (i in 0 until n) {
                val av = if (i < partsA.size) partsA[i].toIntOrNull() ?: 0 else 0
                val bv = if (i < partsB.size) partsB[i].toIntOrNull() ?: 0 else 0
                if (av != bv) {
                    if (av > bv) {
                        // НОВАЯ версия
                        val channel = android.content.Context.CONTEXT_APPLICATION
                        val manager = appContext
                        val notificationManager = appContext.getSystemService(android.content.pm.PackageManager.PM_SERVICE) as android.app.NotificationManager
                        val channelId = "keypulse_updates"
                        notificationManager.createNotificationChannel(android.app.NotificationChannel(channelId, "Обновления KeyPulse", android.app.NotificationManager.IMPORTANCE_HIGH))
                        val notification = android.app.Notification.Builder(context, channelId)
                            .setSmallIcon(R.drawable.ic_launcher_foreground)
                            .setContentTitle("Доступна новая версия v$remoteVersionName")
                            .setStyle(NotificationCompat.BigTextStyle().bigText("KeyPulse: новая версия $remoteVersionName доступна"))
                            .setAutoCancel(true)
                            .build()
                        notificationManager.notify(1001, notification)
                        return
                    }
                    return
                }
            }
        } catch (e: Exception) {
        }
    }

    override suspend fun doWork(): ListenableWorker.Result {
        withContext(Dispatchers.IO) {
            checkVersion()
        }
        return ListenableWorker.Result.success()
    }
}
