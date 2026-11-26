package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.repository.KeyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: KeyRepository) : ViewModel() {

    private val _keys = MutableStateFlow<List<ApiKeyEntity>>(emptyList())
    val keys: StateFlow<List<ApiKeyEntity>> = _keys.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllKeys().collect { list ->
                _keys.value = list
            }
        }
    }

    fun refreshAll() = viewModelScope.launch { repository.refreshAll() }

    fun deleteKey(id: Long) = viewModelScope.launch { repository.deleteKey(id) }

    fun saveKey(apiKey: String, label: String?) = viewModelScope.launch { repository.saveKey(apiKey, label) }
}