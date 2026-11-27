package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.repository.KeyRepository

class DashboardViewModel(private val repository: KeyRepository) : ViewModel() {
    private val _keys = MutableStateFlow<List<ApiKeyEntity>>(emptyList())
    val keys: StateFlow<List<ApiKeyEntity>> = _keys.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _lastRefreshMessage = MutableStateFlow<String?>(null)
    val lastRefreshMessage: StateFlow<String?> = _lastRefreshMessage.asStateFlow()

    fun clearRefreshMessage() {
        _lastRefreshMessage.value = null
    }

    fun refreshKey(key: ApiKeyEntity) = viewModelScope.launch {
        repository.refreshKey(key.id)
    }

    fun refreshAllSequential() = viewModelScope.launch {
        _isRefreshing.value = true
        val currentKeys = keys.value.toList()
        if (currentKeys.isEmpty()) {
            _isRefreshing.value = false
            _lastRefreshMessage.value = "Ключи не добавлены"
            return@launch
        }
        for (key in currentKeys) {
            repository.refreshKey(key.id)
            delay(2000)
        }
        _isRefreshing.value = false
        _lastRefreshMessage.value = "Все ключи проверены"
    }

    fun saveKey(apiKey: String, label: String? = null) = viewModelScope.launch {
        repository.saveKey(apiKey, label)
    }

    fun updateKey(key: ApiKeyEntity) = viewModelScope.launch {
        repository.updateKey(key)
    }

    fun deleteKey(key: ApiKeyEntity) = viewModelScope.launch {
        repository.deleteKey(key.id)
    }
}
