package com.ridmark.keypulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomNavigation
import androidx.compose.material3.BottomNavigationItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.ridmark.keypulse.ui.screens.DashboardScreen
import com.ridmark.keypulse.ui.screens.SettingsScreen
import com.ridmark.keypulse.ui.screens.DashboardViewModel
import com.ridmark.keypulse.ui.screens.SettingsViewModel

class MainActivity : ComponentActivity() {

    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var settingsViewModel: SettingsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dashboardViewModel = ViewModelProvider(this)[DashboardViewModel::class.java].get()
        settingsViewModel = ViewModelProvider(this)[SettingsViewModel::class.java].get()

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
            BottomNavigation {
                BottomNavigationItem(
                    selected = currentTab == "keys",
                    onClick = { currentTab = "keys" },
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Ключи") },
                    label = { Text("Ключи") }
                )
                BottomNavigationItem(
                    selected = false,
                    onClick = { addRequest += 1 },
                    icon = { Icon(Icons.Filled.Add, contentDescription = "Добавить") },
                    label = { Text("+") }
                )
                BottomNavigationItem(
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
                    viewModel = settingsViewModel
                )
                else -> DashboardScreen(
                    viewModel = dashboardViewModel,
                    addRequest = addRequest
                )
            }
        }
    }
}
