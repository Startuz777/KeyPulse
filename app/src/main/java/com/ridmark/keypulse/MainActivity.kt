package com.ridmark.keypulse

import android.content.Context
import android.net.Uri
import android.net.ConnectivityManager
import android.net.Network
import android.net.ConnectivityManager.NetworkCallback
import android.net.NetworkRequest
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Output
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.di.AppContainer
import com.ridmark.keypulse.di.KeyPulseApplication
import com.ridmark.keypulse.ui.components.AddEditKeyDialog
import com.ridmark.keypulse.ui.components.KeyPulseDialog
import com.ridmark.keypulse.ui.screens.DashboardScreen
import com.ridmark.keypulse.ui.screens.DashboardViewModel
import com.ridmark.keypulse.ui.screens.NotesScreen
import com.ridmark.keypulse.ui.screens.NotesViewModel
import com.ridmark.keypulse.ui.screens.ResponseReferenceScreen
import com.ridmark.keypulse.ui.screens.SettingsScreen
import com.ridmark.keypulse.ui.theme.KeyPulseTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.regex.Pattern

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
private fun dashboardViewModelFactory(container: AppContainer): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(container.repository) as T
        }
    }

@Composable
private fun notesViewModelFactory(container: AppContainer): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotesViewModel(container.noteRepository) as T
        }
    }

@Composable
fun KeyPulseApp(container: AppContainer) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var drawerOpen by remember { mutableStateOf(false) }
    var isConnected by remember { mutableStateOf(true) }
    var aboutDialogOpen by remember { mutableStateOf(false) }
    var importMessage by remember { mutableStateOf<String?>(null) }
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var searchFocus by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var hasSelection by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun updateFromCapabilities(network: Network?) {
            val capabilities = network?.let { cm.getNetworkCapabilities(it) }
            isConnected = capabilities != null &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            // NET_CAPABILITY_VALIDATED arrives a bit later, so treat INTERNET as sufficient
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { updateFromCapabilities(network) }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                isConnected = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            }
            override fun onUnavailable() { isConnected = false }
            override fun onLost(network: Network) { isConnected = false }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)

        // Initial state check
        updateFromCapabilities(cm.activeNetwork)

        onDispose {
            cm.unregisterNetworkCallback(callback)
        }
    }

    val factory = dashboardViewModelFactory(container)
    val dashboardViewModel: DashboardViewModel = viewModel(factory = factory)
    val notesFactory = notesViewModelFactory(container)
    val notesViewModel: NotesViewModel = viewModel(factory = notesFactory)
    val keys by dashboardViewModel.keys.collectAsState()
    val repository: KeyRepository = container.repository
    val openRouterApiClient = com.ridmark.keypulse.data.remote.OpenRouterApiClient()

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        scope.launch { importKeysFromUri(context, uri, repository, openRouterApiClient, { importMessage = it }) }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        scope.launch { exportKeysToUri(context, uri, repository, openRouterApiClient, { exportMessage = it }) }
    }


    Scaffold(
        bottomBar = {
            val isMainScreen = selectedIndex == 0
            if (!hasSelection) CompactBottomBar(
                onMenu = { drawerOpen = !drawerOpen },
                isMainScreen = isMainScreen,
                onBack = { selectedIndex = 0 },
                onAdd = { if (isMainScreen) { selectedIndex = 0; showAddDialog = true } else {} },
                onSearch = { if (isMainScreen) { searchFocus = true } else {} },
                onRefresh = { if (isMainScreen) { dashboardViewModel.refreshAll() } else {} },

            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (selectedIndex) {
                0 -> DashboardScreen(
                    viewModel = dashboardViewModel,
                    onOpenSettings = { selectedIndex = 1 },
                    searchFocus = searchFocus,
                    onSearchFocusHandled = { searchFocus = false },
                    isConnected = isConnected,
                    selectedIds = selectedIds,
                    onSelectedIdsChange = { selectedIds = it },
                    onSelectionActiveChange = { hasSelection = it }
                )
                1 -> SettingsScreen(onBack = { selectedIndex = 0 })
                2 -> ResponseReferenceScreen(onBack = { selectedIndex = 0 })
                3 -> NotesScreen(viewModel = notesViewModel, onBack = { selectedIndex = 0 })
                else -> SettingsScreen(onBack = { selectedIndex = 0 })
            }

            if (showAddDialog) {
                AddEditKeyDialog(
                    keyToEdit = null,
                    existingKeys = keys,
                    onDismiss = { showAddDialog = false },
                    onSave = { apiKey, label -> dashboardViewModel.saveKey(apiKey, label); showAddDialog = false }
                )
            }

            if (drawerOpen) {
                RightDrawer(
                    onClose = { drawerOpen = false },
                    onSettingsClick = { drawerOpen = false; selectedIndex = 1 },
                    onImportClick = { drawerOpen = false; importLauncher.launch(arrayOf("text/plain")) },
                    onExportClick = { drawerOpen = false; exportLauncher.launch("KeyPulse_export_${System.currentTimeMillis()}.txt") },
                    onNotesClick = { drawerOpen = false; selectedIndex = 3 },
                    onCodesClick = { drawerOpen = false; selectedIndex = 2 },
                    onAboutClick = { drawerOpen = false; aboutDialogOpen = true },
                )
            }

            if (aboutDialogOpen) {
                AboutDialog(onDismiss = { aboutDialogOpen = false })
            }

            if (importMessage != null) {
                MessageDialog(title = "Импорт", message = importMessage ?: "", onDismiss = { importMessage = null })
            }
            if (exportMessage != null) {
                MessageDialog(title = "Экспорт", message = exportMessage ?: "", onDismiss = { exportMessage = null })
            }
        }
    }
}

private suspend fun checkOpenRouterConnectivity(context: Context, client: com.ridmark.keypulse.data.remote.OpenRouterApiClient): Boolean {
    return try {
        val url = URL("https://openrouter.ai/api/v1/auth/key")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        val code = conn.responseCode
        conn.disconnect()
        code in 200..299
    } catch (e: Exception) {
        false
    }
}

private suspend fun importKeysFromUri(
    context: Context,
    uri: Uri?,
    repository: KeyRepository,
    client: com.ridmark.keypulse.data.remote.OpenRouterApiClient,
    onResult: (String) -> Unit
) {
    uri?.let { uri ->
        val inputStream = context.contentResolver.openInputStream(uri) ?: return
        val reader = BufferedReader(InputStreamReader(inputStream, java.nio.charset.StandardCharsets.UTF_8))
        val added = mutableListOf<String>()
        val errors = mutableListOf<String>()
        val keyPattern = Pattern.compile("^sk-or-[A-Za-z0-9_-]{16,}$")
        val existingKeys = repository.getAllKeys()
        val existingLabels = existingKeys.map { it.label }
        val existingApiKeys = existingKeys.map { it.apiKey }
        reader.use { reader ->
            reader.lineSequence().forEach { line ->
                val parts = line.trim().split(" ", limit = 2)
                if (parts.size == 2) {
                    val label = parts[0].trim()
                    val key = parts[1].trim()
                    if (keyPattern.matcher(key).matches()) {
                        if (key !in existingApiKeys && label !in existingLabels) {
                            repository.saveKey(apiKey = key, label = label)
                            added.add(key)
                        } else {
                            errors.add("Дубль: $label")
                        }
                    } else {
                        errors.add("Неверный формат: $key")
                    }
                }
            }
        }
        val msg = if (added.isNotEmpty()) {
            "Импортировано ${added.size} ключ(ей)" + if (errors.isNotEmpty()) "\nОшибки: ${errors.take(3).joinToString(", ")}" else ""
        } else if (errors.isNotEmpty()) {
            "Не импортировано: ${errors.joinToString(", ")}"
        } else {
            "Файл пуст или формат неверен"
        }
        onResult(msg)
    }
}

private suspend fun exportKeysToUri(
    context: Context,
    uri: Uri?,
    repository: KeyRepository,
    client: com.ridmark.keypulse.data.remote.OpenRouterApiClient,
    onResult: (String) -> Unit
) {
    uri?.let { uri ->
        val keys = repository.getAllKeys()
        val outputStream = context.contentResolver.openOutputStream(uri, "w") ?: return
        OutputStreamWriter(outputStream, java.nio.charset.StandardCharsets.UTF_8).use { writer ->
            keys.forEach { key ->
                writer.write("${key.label} ${key.apiKey}\n")
            }
        }
        onResult("Экспортировано ${keys.size} ключ(ей)")
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun CompactBottomBar(
    onMenu: () -> Unit,
    onAdd: () -> Unit,
    onSearch: () -> Unit,
    onRefresh: () -> Unit,
    isMainScreen: Boolean = true,
    onBack: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF23272F))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = if (isMainScreen) onMenu else onBack,
            modifier = Modifier.size(48.dp, 48.dp)
        ) {
            Icon(
                imageVector = if (isMainScreen) Icons.Default.Menu else Icons.Filled.ArrowBack,
                contentDescription = if (isMainScreen) "Меню" else "Назад"
            )
        }
        IconButton(onClick = onAdd, enabled = isMainScreen, modifier = Modifier.size(48.dp, 48.dp)) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Добавить ключ")
        }
        IconButton(onClick = onSearch, enabled = isMainScreen, modifier = Modifier.size(48.dp, 48.dp)) {
            Icon(imageVector = Icons.Default.Search, contentDescription = "Поиск")
        }
        IconButton(onClick = onRefresh, enabled = isMainScreen, modifier = Modifier.size(48.dp, 48.dp)) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Обновить")
        }
    }
}

@Composable
fun NetworkIndicator(connected: Boolean, showLabel: Boolean = false) {
    Row(
        modifier = Modifier.padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showLabel) {
            Text(
                text = "индикатор сети",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(if (connected) Color.Green else Color.Red, shape = CircleShape)
        )
    }
}

@Composable
fun RightDrawer(
    onClose: () -> Unit,
    onSettingsClick: () -> Unit,
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    onNotesClick: () -> Unit,
    onCodesClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x80000000))
            .clickable { onClose() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .width(280.dp)
                .background(Color(0xFF23272F))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* клики внутри панели меню не закрывают её */ }
        ) {
            Box(modifier = Modifier.fillMaxHeight()) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Меню", style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = onClose) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = null)
                        }
                    }
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    MenuItem(
                        icon = Icons.Default.Settings,
                        label = "Настройки",
                        onClick = onSettingsClick
                    )
                    MenuItem(
                        icon = Icons.Default.Input,
                        label = "Импорт ключей",
                        onClick = onImportClick
                    )
                    MenuItem(
                        icon = Icons.Default.Output,
                        label = "Экспорт ключей",
                        onClick = onExportClick
                    )
                    MenuItem(
                        icon = Icons.Default.Note,
                        label = "Заметки",
                        onClick = onNotesClick
                    )
                    MenuItem(
                        icon = Icons.Default.Help,
                        label = "Справочник ответов HTTP",
                        onClick = onCodesClick
                    )
                    MenuItem(
                        icon = Icons.Default.Info,
                        label = "О приложении",
                        onClick = onAboutClick
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "KeyPulse v1.1.88",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (enabled) MaterialTheme.colorScheme.onSurface else Color.Gray
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = icon, contentDescription = null)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    KeyPulseDialog(
        onDismissRequest = onDismiss,
        title = "KeyPulse",
        message = "Приложение бесплатное.\nПолитика конфиденциальности: приложение не собирает личные данные.",
        confirmText = "OK",
        onConfirm = onDismiss
    )
}

@Composable
private fun MessageDialog(title: String, message: String, onDismiss: () -> Unit) {
    KeyPulseDialog(
        onDismissRequest = onDismiss,
        title = title,
        message = message,
        confirmText = "OK",
        onConfirm = onDismiss
    )
}