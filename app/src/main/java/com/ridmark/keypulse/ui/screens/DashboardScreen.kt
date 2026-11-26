package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.ui.components.AddEditKeyDialog
import com.ridmark.keypulse.ui.components.KeyCard
import com.ridmark.keypulse.ui.components.ResetCountdownBanner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel()) {
    val context = LocalContext.current
    val repository = KeyRepository(KeyPulseDatabase.getInstance(context).apiKeyDao(), OpenRouterApiClient())
    val vm = DashboardViewModel(repository)
    val keys by vm.keys.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editingKey by remember { mutableStateOf<ApiKeyEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("KeyPulse") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            horizontalAlignment = Alignment.Start
        ) {
            ResetCountdownBanner()
            if (keys.isEmpty()) {
                Text("Нет ключей. Нажмите + чтобы добавить.", style = MaterialTheme.typography.bodyMedium, fontSize = 16.sp, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(state = rememberLazyListState()) {
                    items(keys, key = { it.id }) { key ->
                        KeyCard(
                            key = key,
                            onRefresh = { vm.refreshAll() },
                            onEdit = { editingKey = key; showDialog = true },
                            onDelete = { vm.deleteKey(key) }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddEditKeyDialog(
            keyToEdit = editingKey,
            onDismiss = { showDialog = false; editingKey = null },
            onSave = { apiKey, label ->
                vm.saveKey(apiKey, label)
                showDialog = false; editingKey = null
            }
        )
    }
}
EOF
echo OK