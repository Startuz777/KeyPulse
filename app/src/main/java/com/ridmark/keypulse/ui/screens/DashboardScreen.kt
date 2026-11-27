package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.components.AddEditKeyDialog
import com.ridmark.keypulse.ui.components.KeyRow
import com.ridmark.keypulse.ui.theme.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenSettings: () -> Unit = {}
) {
    val keys by viewModel.keys.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val lastRefreshMessage by viewModel.lastRefreshMessage.collectAsState()
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingKey by remember { mutableStateOf<ApiKeyEntity?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(lastRefreshMessage) {
        if (lastRefreshMessage.isNotBlank()) {
            toast = lastRefreshMessage
            viewModel.clearRefreshMessage()
        }
    }
    LaunchedEffect(lastRefreshMessage) {
        if (lastRefreshMessage.isNotBlank()) {
            toast = lastRefreshMessage
            viewModel.clearRefreshMessage()
        }
    }

    val activeCount = keys.count { it.lastError == null }
    val inactiveCount = keys.count { it.lastError != null }
    val errorCount = keys.count { it.lastError != null && it.lastError!!.contains("401", ignoreCase = true) }

    val filtered = keys.filter { k ->
        val matchesQuery = query.isBlank() ||
            k.label.contains(query, ignoreCase = true) ||
            k.apiKey.contains(query, ignoreCase = true)
        val matchesFilter = when (filter) {
            "active" -> k.lastError == null
            "inactive" -> k.lastError != null
            "error" -> k.lastError != null
            "duplicates" -> keys.count { it.apiKey == k.apiKey } > 1
            else -> true
        }
        matchesQuery && matchesFilter
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("KeyPulse", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "Добавить ключ")
                    }
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = Color.onSurfaceVariant
                        )
                    } else {
                        IconButton(onClick = { viewModel.refreshAll() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Проверить ключи")
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Настройки")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = Color.onSurface,
                    actionIconContentColor = Color.onSurfaceVariant
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            SummaryBar(keys = keys, active = activeCount, inactive = inactiveCount)

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Поиск по метке или ключу…", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChipEx("Все", keys.size, filter == "all") { filter = "all" }
                FilterChipEx("Актив.", activeCount, filter == "active") { filter = "active" }
                FilterChipEx("Неактив.", inactiveCount, filter == "inactive") { filter = "inactive" }
                FilterChipEx("Ошибка", inactiveCount, filter == "error") { filter = "error" }
            }

            if (filtered.isEmpty()) {
                EmptyState(hasKeys = keys.isNotEmpty())
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filtered, key = { it.id }) { key ->
                        KeyRow(
                            key = key,
                            index = (keys.indexOf(key) + 1),
                            isSelected = key.id in selectedIds,
                            onCheckboxChange = { checked ->
                                selectedIds = if (checked) selectedIds + key.id
                                else selectedIds - key.id
                            },
                            onLabelClick = { viewModel.refreshKey(key) },
                            onEdit = { editingKey = key },
                            onDelete = { viewModel.deleteKey(key) },
                            onCopied = { toast = "Ключ скопирован" }
                        )
                    }
                }
            }

            if (selectedIds.isNotEmpty()) {
                MassActionsBar(
                    count = selectedIds.size,
                    onRefreshSelected = {
                        selectedIds.forEach { id -> keys.find { it.id == id }?.let { viewModel.refreshKey(it) } }
                    },
                    onDeleteSelected = {
                        selectedIds.forEach { id -> keys.find { it.id == id }?.let { viewModel.deleteKey(it) } }
                        selectedIds = emptySet()
                    },
                    onClear = { selectedIds = emptySet() }
                )
            }
        }
    }

    if (showAddDialog) {
        AddEditKeyDialog(
            keyToEdit = null,
            onDismiss = { showAddDialog = false },
            onSave = { apiKey, label ->
                viewModel.saveKey(apiKey, label); showAddDialog = false
            }
        )
    }
    editingKey?.let { k ->
        AddEditKeyDialog(
            keyToEdit = k,
            onDismiss = { editingKey = null },
            onSave = { apiKey, label ->
                viewModel.updateKey(k, apiKey, label); editingKey = null
            }
        )
    }

    toast?.let { msg ->
        AlertDialog(
            onDismissRequest = { toast = null },
            confirmButton = { TextButton(onClick = { toast = null }) { Text("OK") } },
            text = { Text(msg) }
        )
    }
}
