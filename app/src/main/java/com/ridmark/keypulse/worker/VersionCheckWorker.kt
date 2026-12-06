package com.ridmark.keypulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.ui.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class VersionCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): ListenableWorker.Result = withContext(Dispatchers.IO) {
        val enabled = SettingsDataStore.autoUpdateCheck.first()
        if (!enabled) return@withContext ListenableWorker.Result.success()

        val result = checkLatestVersion()
        if (result != null && result.versionCode > SettingsDataStore.lastCheckedVersionCode.first()) {
            SettingsDataStore.setLastCheckedVersionCode(result.versionCode)
            SettingsDataStore.setLastCheckResult("Доступна новая версия v${result.versionName}")
            SettingsDataStore.setLastUpdateApkUrl(result.apkUrl)
            NotificationHelper.sendUpdateAvailableNotification(applicationContext,
                result.versionName, result.apkUrl)
        } else if (result == null) {
            SettingsDataStore.setLastCheckResult("Ошибка сети — проверьте подключение")
        } else {
            SettingsDataStore.setLastCheckResult("У вас установлена актуальная версия приложения")
        }
        ListenableWorker.Result.success()
    }

    private suspend fun checkLatestVersion(): VersionInfo? {
        return try {
            val url = java.net.URL("https://api.github.com/repos/Startuz777/KeyPulse/releases/latest")
            val conn = url.openConnection() as java.net.HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            if (conn.responseCode != 200) return null
            val response = conn.inputStream.bufferedReader().use { it.readText() }
            val tagPattern = java.util.regex.Pattern.compile("\"tag_name\":\\s*\"v(\\d+)\\.(\\d+)\\.(\\d+)\"")
            val tagMatcher = tagPattern.matcher(response)
            if (!tagMatcher.find()) return null
            val major = tagMatcher.group(1).toInt()
            val minor = tagMatcher.group(2).toInt()
            val patch = tagMatcher.group(3).toInt()
            val versionCode = major * 10000 + minor * 100 + patch
            val assetPattern = java.util.regex.Pattern.compile("\"browser_download_url\":\\s*\"([^\"]+\\.apk)\"")
            val assetMatcher = assetPattern.matcher(response)
            val apkUrl = if (assetMatcher.find()) assetMatcher.group(1)!! else ""
            VersionInfo(versionCode, "$major.$minor.$patch", apkUrl)
        } catch (e: Exception) {
            null
        }
    }

    private data class VersionInfo(val versionCode: Int, val versionName: String, val apkUrl: String)
}
