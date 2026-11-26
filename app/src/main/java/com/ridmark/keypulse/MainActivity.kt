package com.ridmark.keypulse

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import com.ridmark.keypulse.di.AppContainer
import com.ridmark.keypulse.ui.screens.DashboardScreen
import com.ridmark.keypulse.ui.screens.DashboardViewModel
import com.ridmark.keypulse.ui.theme.KeyPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = AppContainer(applicationContext)
        defaultViewModelProviderFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass == DashboardViewModel::class.java) {
                    return DashboardViewModel(container.repository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel: $modelClass")
            }
        }
        setContent {
            MaterialTheme {
                DashboardScreen()
            }
        }
    }
}