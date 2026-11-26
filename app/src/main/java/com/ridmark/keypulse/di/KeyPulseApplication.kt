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
        container = AppContainer(this)
        KeyPulseDatabase.getInstance(this)
        SettingsDataStore // init if needed
        Log.d("KeyPulse", "KeyPulseApplication created — container initialized")
    }
}