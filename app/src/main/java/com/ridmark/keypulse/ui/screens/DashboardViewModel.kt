package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.repository.KeyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Main dashboard screen showing total monitored keys and individual cards.
 *
 * Uses [DashboardViewModel] reactive key list (`collectAsStateWithLifecycle()`).
 */
class DashboardViewModel : ViewModel() {

    private val _keyList = MutableLiveData<List<ApiKeyEntity>>()
    val keyList: LiveData<List<ApiKeyEntity>> get() = _keyList

    init {
        // Observe repository keys as they change; keep the list alive via collectAsStateWithLifecycle
        launch(Dispatchers.IO) {
            repository.observeAllKeys().collect { keys ->
                _keyList.value = keys
            }
        }
    }

    fun refreshKey() {
        // TODO: call repository.updateQuota for each key via OpenRouterApiClient
    }

    fun editKey(key: ApiKeyEntity) {
        // TODO: open AddEditKeyDialog with prefilled key
    }

    fun deleteKey(key: ApiKeyEntity) {
        // TODO: delete from repository
    }
}
