package com.ridmark.keypulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridmark.keypulse.di.AppContainer
import com.ridmark.keypulse.di.KeyPulseApplication
import com.ridmark.keypulse.ui.screens.DashboardScreen
import com.ridmark.keypulse.ui.screens.DashboardViewModel
import com.ridmark.keypulse.ui.screens.SettingsScreen
import com.ridmark.keypulse.ui.theme.KeyPulseTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as KeyPulseApplication).container
        setContent {
            KeyPulseTheme {
                KeyPulseApp(container = container)
            }
        }
    }
}

@Composable
fun KeyPulseApp(container: AppContainer) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var drawerOpen by remember { mutableStateOf(false) }
    var isConnected by remember { mutableStateOf(true) }

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DashboardViewModel(container.repository) as T
            }
        }
    )

    LaunchedEffect(Unit) {
        checkConnectivity()
    }

    fun checkConnectivity() {
        isConnected = true
    }

    fun importKeysFromUri(uri: android.net.Uri) {
        scope.launch {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: return@launch
            val lines = text.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
            var imported = 0
            var failed = 0
            for (line in lines) {
                val parts = line.split(" ")
                if (parts.size < 2) { failed++; continue }
                val label = parts[0]
                val key = parts.subList(1, parts.size).joinToString(" ")
                if (!Regex("^sk-or-[A-Za-z0-9_-]{16,}$").matches(key)) { failed++; continue }
                val exists = dashboardViewModel.keys.value.any { it.apiKey == key }
                if (exists) { failed++; continue }
                dashboardViewModel.saveKey(key, label)
                imported++
            }
            importMessage = if (imported > 0) "Импортировано: $imported ключей, невалидных: $failed"
            else "Импортировано: 0 ключей, невалидных: $failed"
        }
    }

    fun exportKeysToUri(uri: android.net.Uri) {
        scope.launch {
            val lines = dashboardViewModel.keys.value.map { "${it.label ?: ""} ${it.apiKey}" }
            val content = lines.joinToString("\n") { if (it.trim().isEmpty()) it else it.trim() }
            val out = context.contentResolver.openOutputStream(uri) ?: return@launch
            out.use { it.write(content.toByteArray(Charsets.UTF_8)) }
            exportMessage = "Экспортировано: ${dashboardViewModel.keys.value.size} ключей"
        }
    }

    Scaffold(
        bottomBar = {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .verticalAlignment(Alignment.CenterVertically),
                horizontalArrangement = Arrangement.spread
            ) {
                IconButton(onClick = { drawerOpen = true }) {
                    Icon(Icons.Default.Menu, contentDescription = "Меню")
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить ключ")
                }
                IconButton(onClick = { searchFocus = true }) {
                    Icon(Icons.Default.Search, contentDescription = "Поиск")
                }
                IconButton(onClick = { checkConnectivity() }, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff, contentDescription = "Сеть")
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (selectedIndex) {
                0 -> DashboardScreen(
                    viewModel = dashboardViewModel,
                    onOpenSettings = { drawerOpen = true; selectedIndex = 1 }
                )
                else -> SettingsScreen(onBack = { selectedIndex = 0 })
            }
        }
    }

    if (drawerOpen) {
        RightDrawer(
            onClose = { drawerOpen = false },
            onSettingsClick = { drawerOpen = false; selectedIndex = 1 },
            onImportClick = { drawerOpen = false; importLauncher.launch(arrayOf("text/plain")) },
            onExportClick = { drawerOpen = false; exportLauncher.launch("keypulse_export.txt") },
            onAboutClick = { drawerOpen = false }
        )
    }

    if (drawerOpen) {
        RightDrawer(
            onClose = { drawerOpen = false },
            onSettingsClick = { drawerOpen = false; selectedIndex = 1 },
            onImportClick = { drawerOpen = false; importLauncher.launch(arrayOf("text/plain")) },
            onExportClick = { drawerOpen = false; exportLauncher.launch("keypulse_export.txt") },
            onAboutClick = { drawerOpen = false }
        )
    }
}

private var importLauncher: ActivityResultLauncher<Intent>? = null
private var exportLauncher: ActivityResultLauncher<String>? = null

private fun Context.findViewModelStoreOwner(): ViewModelStoreOwner {
    return this as androidx.fragment.app.FragmentActivity
}

@Composable
fun RightDrawer(
    onClose: () -> Unit,
    onSettingsClick: () -> Unit,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(android.graphics.Color.Black.copy(alpha = 0.5f)),
        horizontalAlignment = Alignment.CenterEnd,
        verticalArrangement = Arrangement.Top
    ) {
        Text("Меню", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Divider()
        androidx.compose.material3.TextButton(
            onClick = onSettingsClick,
            enabled = true
        ) { Text("Настройки") }
        androidx.compose.material3.TextButton(
            onClick = onImportClick,
            enabled = true
        ) { Text("Импорт ключей") }
        androidx.compose.material3.TextButton(
            onClick = onExportClick,
            enabled = true
        ) { Text("Экспорт ключей") }
        androidx.compose.material3.TextButton(
            onClick = {},
            enabled = false
        ) { Text("Заметки") }
        androidx.compose.material3.TextButton(
            onClick = {},
            enabled = false
        ) { Text("FAQ") }
        androidx.compose.material3.TextButton(
            onClick = onAboutClick,
            enabled = true
        ) { Text("О приложении") }
    }
}

private fun Context.findViewModelStoreOwner(): ViewModelStoreOwner {
    return this as androidx.fragment.app.FragmentActivity
}