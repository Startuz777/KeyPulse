package com.ridmark.keypulse.di

import android.content.Context
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.repository.KeyRepository

class AppContainer(context: Context) {
    val apiClient = OpenRouterApiClient()
    val repository = KeyRepository(KeyPulseDatabase.getInstance(context).apiKeyDao(), apiClient)
    val preferences = SettingsDataStore
}
