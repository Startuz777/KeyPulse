package com.ridmark.keypulse.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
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
        try {
            val url = URL("https://api.github.com/repos/Startuz777/KeyPulse/releases/latest")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            if (conn.responseCode != 200) return@withContext ListenableWorker.Result.success()

            val response = conn.inputStream.bufferedReader().use { it.readText() }
            val tagPattern = Pattern.compile("\"tag_name\":\\s*\"v(\\d+)\\.(\\d+)\\.(\\d+)\"")
            val tagMatcher = tagPattern.matcher(response)
            if (!tagMatcher.find()) return@withContext ListenableWorker.Result.success()

            val major = tagMatcher.group(1).toInt()
            val minor = tagMatcher.group(2).toInt()
            val patch = tagMatcher.group(3).toInt()
            val remoteVersionName = "$major.$minor.$patch"

            val appVersion = try {
                android.content.ContextCompat.getPackageManager(context)
                    .getPackageInfo(context.packageName, 0).versionName ?: ""
            } catch (_: Exception) {
                ""
            }

            val partsA = remoteVersionName.split(".")
            val partsB = appVersion.split(".")
            val n = maxOf(partsA.size, partsB.size)
            for (i in 0 until n) {
                val av = if (i < partsA.size) partsA[i].toIntOrNull() ?: 0 else 0
                val bv = if (i < partsB.size) partsB[i].toIntOrNull() ?: 0 else 0
                if (av != bv) {
                    if (av > bv) {
                        val assetPattern = Pattern.compile("\"browser_download_url\":\\s*\"([^\"]+\\.apk)\"")
                        val assetMatcher = assetPattern.matcher(response)
                        val apkUrl = if (assetMatcher.find()) assetMatcher.group(1)!! else ""
                        SettingsDataStore.setLastUpdateApkUrl(apkUrl)
                    }
                    return@withContext ListenableWorker.Result.success()
                }
            }
        } catch (_: Exception) {
        }
        ListenableWorker.Result.success()
    }
}