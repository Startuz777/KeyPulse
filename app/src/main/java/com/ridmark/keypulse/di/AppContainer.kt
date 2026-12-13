package com.ridmark.keypulse.di

import android.content.Context
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.local.NotesDataStore
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.data.repository.NoteRepository

class AppContainer(context: Context) {
    init {
        NotesDataStore.init(context)
    }
    val apiClient = OpenRouterApiClient()
    val repository = KeyRepository(KeyPulseDatabase.getInstance(context).apiKeyDao(), apiClient)
    val noteRepository = NoteRepository()
    val preferences = SettingsDataStore
}
