package com.ridmark.keypulse.ui.screens

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridmark.keypulse.data.local.SettingsDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.regex.Pattern

class SettingsViewModel : ViewModel() {
    val intervalMinutes: StateFlow<Long> = SettingsDataStore.intervalMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 15L)
    val thresholdPercent: StateFlow<Int> = SettingsDataStore.thresholdPercent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)
    val monitoringEnabled: StateFlow<Boolean> = SettingsDataStore.monitoringEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // Главный переключатель: авто-проверка обновлений
    val autoUpdateCheckEnabled: StateFlow<Boolean> = SettingsDataStore.autoUpdateCheck
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val lastCheckResult: StateFlow<String> = SettingsDataStore.lastCheckResult
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val lastUpdateApkUrl: StateFlow<String> = SettingsDataStore.lastUpdateApkUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()

    companion object {
        /** Текущая версия приложения (синхронизировать с build.gradle.kts). */
        private const val CURRENT_VERSION = "1.1.78"
    }

    fun setIntervalMinutes(value: Long) = viewModelScope.launch { SettingsDataStore.setIntervalMinutes(value) }
    fun setThresholdPercent(value: Int) = viewModelScope.launch { SettingsDataStore.setThresholdPercent(value) }
    fun setMonitoringEnabled(value: Boolean) = viewModelScope.launch { SettingsDataStore.setMonitoringEnabled(value) }
    fun setAutoUpdateCheck(value: Boolean) = viewModelScope.launch { SettingsDataStore.setAutoUpdateCheck(value) }

    /** Переключатель ползунка проверки обновлений (MAIN). */
    fun setAutoUpdateCheckEnabled(value: Boolean) = viewModelScope.launch { SettingsDataStore.setAutoUpdateCheck(value) }

    /** Диалог обновления: сообщение + флаг наличия новой версии. */
    private val _updateDialog = MutableStateFlow<UpdateDialogState?>(null)
    val updateDialog: StateFlow<UpdateDialogState?> = _updateDialog.asStateFlow()

    data class UpdateDialogState(val message: String, val hasUpdate: Boolean)

    /** Показать диалог с результатом проверки (вызывается при нажатии "Обновить"). */
    fun showUpdateDialog(context: Context) {
        viewModelScope.launch {
            val result = SettingsDataStore.lastCheckResult.first()
            val hasUpdate = result.startsWith("Доступна")
            val msg = if (result.isEmpty()) "У вас установлена актуальная версия приложения" else result
            _updateDialog.value = UpdateDialogState(msg, hasUpdate)
        }
    }

    /** Закрыть диалог обновления. */
    fun dismissUpdateDialog() { _updateDialog.value = null }

    /** Подтвердить обновление — скачать и установить APK. */
    fun confirmUpdate(context: Context) {
        _updateDialog.value = null
        installUpdate(context)
    }

    /** Ручная/авто проверка версии. */
    fun checkForUpdates(context: Context) {
        if (_isCheckingUpdates.value) return
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            try {
                val result = withContext(Dispatchers.IO) { fetchLatestVersion() }
                val message = when {
                    result == null -> "Ошибка сети — проверьте подключение"
                    compareVersions(result.versionName, CURRENT_VERSION) > 0 ->
                        "Доступна новая версия v${result.versionName}"
                    else -> "У вас установлена актуальная версия приложения"
                }
                SettingsDataStore.setLastCheckResult(message)
                if (result != null && compareVersions(result.versionName, CURRENT_VERSION) > 0) {
                    SettingsDataStore.setLastUpdateApkUrl(result.apkUrl)
                } else {
                    SettingsDataStore.setLastUpdateApkUrl("")
                }
            } catch (e: Exception) {
                SettingsDataStore.setLastCheckResult("Ошибка проверки")
            } finally {
                _isCheckingUpdates.value = false
            }
        }
    }

    /** Скачивание APK во внутреннее хранилище и запуск системного установщика. */
    fun installUpdate(context: Context) {
        viewModelScope.launch {
            _isDownloading.value = true
            try {
                val apkUrl = SettingsDataStore.lastUpdateApkUrl.first()
                if (apkUrl.isBlank()) {
                    _isDownloading.value = false
                    return@launch
                }
                val apkFile = withContext(Dispatchers.IO) { downloadApk(context, apkUrl) }
                if (apkFile == null) {
                    SettingsDataStore.setLastCheckResult("Ошибка скачивания обновления")
                    _isDownloading.value = false
                    return@launch
                }
                withContext(Dispatchers.Main) {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        apkFile
                    )
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/vnd.android.package-archive")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
            } catch (e: Exception) {
                SettingsDataStore.setLastCheckResult("Ошибка установки: ${e.message}")
            } finally {
                _isDownloading.value = false
            }
        }
    }

    private fun downloadApk(context: Context, url: String): File? {
        return try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.instanceFollowRedirects = true
            if (conn.responseCode != 200) return null
            val dir = File(context.cacheDir, "updates")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "keypulse_update.apk")
            conn.inputStream.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file
        } catch (e: Exception) {
            null
        }
    }

    private data class VersionInfo(val versionCode: Int, val versionName: String, val apkUrl: String)

    /** Сравнение версий по формату X.Y.Z. Возвращает >0 если a новее b. */
    private fun compareVersions(a: String, b: String): Int {
        val aParts = a.split(".").map { it.toIntOrNull() ?: 0 }
        val bParts = b.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(aParts.size, bParts.size)
        for (i in 0 until maxLen) {
            val av = if (i < aParts.size) aParts[i] else 0
            val bv = if (i < bParts.size) bParts[i] else 0
            if (av != bv) return av.compareTo(bv)
        }
        return 0
    }

    /** GET latest release: tag_name + первый .apk asset. */
    private fun fetchLatestVersion(): VersionInfo? {
        return try {
            val url = URL("https://api.github.com/repos/Startuz777/KeyPulse/releases/latest")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            if (conn.responseCode != 200) return null
            val response = conn.inputStream.bufferedReader().use { it.readText() }
            val tagPattern = Pattern.compile("\"tag_name\":\\s*\"v(\\d+)\\.(\\d+)\\.(\\d+)\"")
            val tagMatcher = tagPattern.matcher(response)
            if (!tagMatcher.find()) return null
            val major = tagMatcher.group(1).toInt()
            val minor = tagMatcher.group(2).toInt()
            val patch = tagMatcher.group(3).toInt()
            val versionCode = major * 10000 + minor * 100 + patch
            val assetPattern = Pattern.compile(
                "\"browser_download_url\":\\s*\"([^\"]+\\.apk)\""
            )
            val assetMatcher = assetPattern.matcher(response)
            val apkUrl = if (assetMatcher.find()) assetMatcher.group(1)!! else ""
            VersionInfo(versionCode, "$major.$minor.$patch", apkUrl)
        } catch (e: Exception) {
            null
        }
    }
}
