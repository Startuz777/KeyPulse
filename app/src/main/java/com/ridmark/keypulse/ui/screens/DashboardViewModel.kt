package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ridmark.keypulse.data.local.ApiKeyEntity

class DashboardViewModel : ViewModel() {
    private val _keyList = MutableLiveData<List<ApiKeyEntity>>()
    val keyList: LiveData<List<ApiKeyEntity>> get() = _keyList

    init {
        _keyList.value = emptyList()
    }

    fun refreshKey() {}
    fun editKey(key: ApiKeyEntity) {}
    fun deleteKey(key: ApiKeyEntity) {}
}