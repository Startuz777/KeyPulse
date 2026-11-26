package com.ridmark.keypulse.di

import android.app.Application
import android.util.Log
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.data.local.SettingsDataStore

/**
 * Main Application class for KeyPulse.
 *
 * Initializes dependencies after super.onCreate() so that Room, Repository
 * and DataStore are ready before any UI binds to them.
 */
class KeyPulseApplication : Application() {

    private lateinit var appContainer: AppContainer

    override fun onCreate() {
        super.onCreate()

        // Initialize the dependency injection container
        appContainer = AppContainer()

        // Initialize Room database
        appContainer.database = KeyPulseDatabase.getInstance(applicationContext)

        // Initialize repository (offers DAO operations)
        appContainer.repository = KeyRepository(appContainer.database.apiKeyDao())

        // Initialize DataStore preferences
        appContainer.preferences = SettingsDataStore.getInstance(applicationContext)

        Log.d("KeyPulse", "KeyPulseApplication created — container initialized")
    }
}