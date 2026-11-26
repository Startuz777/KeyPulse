package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.data.local.KeyPulseDatabase
import com.ridmark.keypulse.data.remote.OpenRouterApiClient
import com.ridmark.keypulse.data.repository.KeyRepository
import com.ridmark.keypulse.ui.components.AddEditKeyDialog
import com.ridmark.keypulse.ui.components.KeyCard
import com.ridmark.keypulse.ui.components.ResetCountdownBanner

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val repository = KeyRepository(
        KeyPulseDatabase.getInstance(context).apiKeyDao(),
        OpenRouterApiClient()
    )
    val viewModel = remember { DashboardViewModel(repository) }
    val keys by viewModel.keys.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editingKey by remember { mutableStateOf<ApiKeyEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("KeyPulse", fontSize = 20.sp) })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            horizontalAlignment = Alignment.Start
        ) {
            ResetCountdownBanner()
            if (keys.isEmpty()) {
                Text(
                    "Нет ключей. Нажмите + чтобы добавить.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            } else {
                LazyColumn(
                    state = rememberLazyListState(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(keys, key = { it.id ?: it.apiKey }) { key ->
                        KeyCard(
                            key = key,
                            onRefresh = { viewModel.refreshAll() },
                            onEdit = { editingKey = key; showDialog = true },
                            onDelete = { viewModel.deleteKey(key) }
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
                viewModel.saveKey(apiKey, label)
                showDialog = false
                editingKey = null
            }
        )
    }
}
