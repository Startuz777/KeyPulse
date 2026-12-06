package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridmark.keypulse.BuildConfig
import com.ridmark.keypulse.data.local.SettingsDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

    // Авто-проверка обновлений
    val autoUpdateCheckEnabled: StateFlow<Boolean> = SettingsDataStore.autoUpdateCheckEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val lastCheckResult: StateFlow<String> = SettingsDataStore.lastCheckResult
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    fun setIntervalMinutes(value: Long) = viewModelScope.launch { SettingsDataStore.setIntervalMinutes(value) }
    fun setThresholdPercent(value: Int) = viewModelScope.launch { SettingsDataStore.setThresholdPercent(value) }
    fun setMonitoringEnabled(value: Boolean) = viewModelScope.launch { SettingsDataStore.setMonitoringEnabled(value) }
    fun setAutoUpdateCheckEnabled(value: Boolean) = viewModelScope.launch { SettingsDataStore.setAutoUpdateCheckEnabled(value) }

    /** Ручная проверка наличия новой версии на GitHub. Показывает progress bar. */
    fun manualCheckForUpdates() {
        if (_isCheckingUpdates.value) return
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            try {
                val result = withContext(Dispatchers.IO) { fetchLatestVersion() }
                val message = when {
                    result == null -> "Ошибка сети — проверьте подключение"
                    result.versionCode > BuildConfig.VERSION_CODE ->
                        "Доступна новая версия v${result.versionName}"
                    else -> "У вас последняя версия"
                }
                SettingsDataStore.setLastCheckResult(message)
            } catch (e: Exception) {
                SettingsDataStore.setLastCheckResult("Ошибка проверки")
            } finally {
                _isCheckingUpdates.value = false
            }
        }
    }

    private data class VersionInfo(val versionCode: Int, val versionName: String)

    /** HTTP GET к GitHub API: /repos/Startuz777/KeyPulse/tags → последний тег vX.Y.Z. */
    private fun fetchLatestVersion(): VersionInfo? {
        return try {
            val url = URL("https://api.github.com/repos/Startuz777/KeyPulse/tags?per_page=10")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            val responseCode = conn.responseCode
            if (responseCode != 200) return null
            val response = conn.inputStream.bufferedReader().use { it.readText() }
            val pattern = Pattern.compile("\"name\":\\s*\"v(\\d+)\\.(\\d+)\\.(\\d+)\"")
            val matcher = pattern.matcher(response)
            var best: VersionInfo? = null
            while (matcher.find()) {
                val major = matcher.group(1).toInt()
                val minor = matcher.group(2).toInt()
                val patch = matcher.group(3).toInt()
                val code = major * 10000 + minor * 100 + patch
                val info = VersionInfo(code, "$major.$minor.$patch")
                if (best == null || code > best.versionCode) best = info
            }
            best
        } catch (e: Exception) {
            null
        }
    }
}