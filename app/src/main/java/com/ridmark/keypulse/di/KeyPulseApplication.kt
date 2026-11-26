package com.ridmark.keypulse.di

import android.app.Application
import android.util.Log
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.repository.KeyRepository

class KeyPulseApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        container = AppContainer()
        container.database = KeyPulseDatabase.getInstance(applicationContext)
        container.repository = KeyRepository(container.database.apiKeyDao())
        container.preferences = SettingsDataStore(applicationContext)

        Log.d("KeyPulse", "KeyPulseApplication created — container initialized")
    }
}