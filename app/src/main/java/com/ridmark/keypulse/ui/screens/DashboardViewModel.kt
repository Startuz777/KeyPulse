package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.repository.KeyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: KeyRepository
) : ViewModel() {

    val keys: StateFlow<List<ApiKeyEntity>> = repository.observeAllKeys()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val intervalMinutes: StateFlow<Long> = SettingsDataStore.intervalMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 15L)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _lastRefreshMessage = MutableStateFlow<String?>(null)
    val lastRefreshMessage: StateFlow<String?> = _lastRefreshMessage.asStateFlow()

    fun refreshAll() = viewModelScope.launch {
        _isRefreshing.value = true
        try {
            repository.refreshAll()
            _lastRefreshMessage.value = "Проверка ключей через Open Router API..."
        } finally {
            _isRefreshing.value = false
        }
    }

    /** Принудительно проверить один ключ (нажатие на метку). */
    fun refreshKey(key: ApiKeyEntity) = viewModelScope.launch {
        _isRefreshing.value = true
        try {
            repository.refreshKey(key.id)
            _lastRefreshMessage.value = "Обновлено"
        } finally {
            _isRefreshing.value = false
        }
    }

    fun deleteKey(key: ApiKeyEntity) = viewModelScope.launch { repository.deleteKey(key) }

    fun saveKey(apiKey: String, label: String?) = viewModelScope.launch { repository.saveKey(apiKey, label) }

    fun updateKey(key: ApiKeyEntity, apiKey: String, label: String?) =
        viewModelScope.launch {
            val updated = key.copy(apiKey = apiKey, label = label ?: "")
            repository.updateKey(updated)
        }

    /** Сбросить сообщение после показа тоста. */
    fun clearRefreshMessage() { _lastRefreshMessage.value = null }
}