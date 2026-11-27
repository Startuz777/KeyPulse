package com.ridmark.keypulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.ui.screens.DashboardScreen
import com.ridmark.keypulse.ui.screens.SettingsScreen
import com.ridmark.keypulse.ui.screens.DashboardViewModel
import com.ridmark.keypulse.ui.screens.SettingsViewModel
import com.ridmark.keypulse.ui.theme.KeyPulseTheme





class DashboardViewModelFactory(
    private val repository: KeyRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            DashboardViewModel(repository) as T
        } else {
            super.create(modelClass)
        }
    }
}

class MainActivity : ComponentActivity() {

    private val dashboardViewModel: DashboardViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            KeyPulseTheme {
                KeyPulseApp(
                    dashboardViewModel = dashboardViewModel,
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}

@Composable
fun KeyPulseApp(
    dashboardViewModel: DashboardViewModel,
    settingsViewModel: SettingsViewModel
) {
    var currentTab by remember { mutableStateOf("keys") }
    var addRequest by remember { mutableStateOf(0) }

    @OptIn(ExperimentalMaterial3Api::class)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("KeyPulse") },
                actions = {
                    IconButton(onClick = { dashboardViewModel.refreshAllSequential() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Обновить всё")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == "keys",
                    onClick = { currentTab = "keys" },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Ключи") },
                    label = { Text("Ключи") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { addRequest += 1 },
                    icon = { Icon(Icons.Filled.Add, contentDescription = "Добавить") },
                    label = { Text("+") }
                )
                NavigationBarItem(
                    selected = currentTab == "settings",
                    onClick = { currentTab = "settings" },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Настройки") },
                    label = { Text("Настройки") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "keys" -> DashboardScreen(
                    viewModel = dashboardViewModel,
                    addRequest = addRequest,
                    onOpenSettings = { currentTab = "settings" }
                )
                "settings" -> SettingsScreen(
                    viewModel = settingsViewModel,
                    onBack = { currentTab = "keys" }
                )
                else -> DashboardScreen(
                    viewModel = dashboardViewModel,
                    addRequest = addRequest
                )
            }
        }
    }
}
