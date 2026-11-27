package com.ridmark.keypulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridmark.keypulse.di.AppContainer
import com.ridmark.keypulse.di.KeyPulseApplication
import com.ridmark.keypulse.ui.screens.DashboardScreen
import com.ridmark.keypulse.ui.screens.DashboardViewModel
import com.ridmark.keypulse.ui.screens.SettingsScreen
import com.ridmark.keypulse.ui.theme.KeyPulseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as KeyPulseApplication).container
        setContent {
            KeyPulseTheme {
                KeyPulseApp(container)
            }
        }
    }
}

@Composable
private fun KeyPulseApp(container: AppContainer) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var addRequest by remember { mutableIntStateOf(0) }

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(container.repository) as T
            }
        }
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Ключи") },
                    label = { Text("Ключи") },
                    selected = selectedIndex == 0,
                    onClick = { selectedIndex = 0 }
                )
                // Центральная кнопка "+" между Ключи и Настройки
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingActionButton(
                        onClick = {
                            selectedIndex = 0
                            addRequest++
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Добавить ключ")
                    }
                }
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Settings, contentDescription = "Настройки") },
                    label = { Text("Настройки") },
                    selected = selectedIndex == 1,
                    onClick = { selectedIndex = 1 }
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (selectedIndex) {
                0 -> DashboardScreen(
                    viewModel = dashboardViewModel,
                    addRequest = addRequest
                )
                else -> SettingsScreen(onBack = { selectedIndex = 0 })
            }
        }
    }
}
