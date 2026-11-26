package com.ridmark.keypulse.di

import android.app.Application
import android.util.Log
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.repository.KeyRepository

/**
 * Main Application class for KeyPulse.
 *
 * Initializes [AppContainer] strictly AFTER super.onCreate()
 * so that Room, Repository and DataStore are ready before any UI binds to them.
 */
class KeyPulseApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()

        // Initialize all dependencies after the app is fully constructed
        container = AppContainer()
        container.database = KeyPulseDatabase.getInstance(applicationContext)
        container.repository = KeyRepository.getInstance(applicationContext)
        container.preferences = com.ridmark.keypulse.data.local.SettingsDataStore.getInstance(applicationContext)

        Log.d("KeyPulse", "KeyPulseApplication created — container initialized")
    }
}