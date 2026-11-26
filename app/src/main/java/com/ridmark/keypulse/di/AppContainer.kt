package com.ridmark.keypulse.di

import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.local.SettingsDataStore
import com.ridmark.keypulse.data.repository.KeyRepository

/**
 * Manual dependency injection container for KeyPulse.
 * No Hilt/Dagger/Koin — dependencies are wired here and initialized
 * from [KeyPulseApplication.onCreate] after super.onCreate().
 */
class AppContainer {
    lateinit var database: KeyPulseDatabase
    lateinit var repository: KeyRepository
    lateinit var preferences: SettingsDataStore
}