package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.repository.KeyRepository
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

    fun refreshAll() = viewModelScope.launch { repository.refreshAll() }

    /** Принудительно проверить один ключ (нажатие на метку). */
    fun refreshKey(key: ApiKeyEntity) = viewModelScope.launch { repository.refreshKey(key.id) }

    fun deleteKey(key: ApiKeyEntity) = viewModelScope.launch { repository.deleteKey(key) }

    fun saveKey(apiKey: String, label: String?) = viewModelScope.launch { repository.saveKey(apiKey, label) }

    fun updateKey(key: ApiKeyEntity, apiKey: String, label: String?) =
        viewModelScope.launch {
            val updated = key.copy(apiKey = apiKey, label = label ?: "")
            repository.updateKey(updated)
        }
}
