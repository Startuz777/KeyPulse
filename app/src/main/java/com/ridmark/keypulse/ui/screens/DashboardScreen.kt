package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.components.AddEditKeyDialog
import com.ridmark.keypulse.ui.components.KeyRow
import com.ridmark.keypulse.ui.theme.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    addRequest: Int = 0,
    onOpenSettings: () -> Unit = {}
) {
    val keys by viewModel.keys.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val lastRefreshMessage by viewModel.lastRefreshMessage.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
    var filter by remember { mutableStateOf("all") }

    val filtered = keys.filter { k ->
        val matchesQuery = searchQuery.isBlank() ||
            k.label.contains(searchQuery, ignoreCase = true) ||
            k.apiKey.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (filter) {
            "active" -> k.lastError == null
            "limit" -> k.freeDailyRemaining == 0L || (k.limitRemaining ?: 1.0) <= 0.0
            "error" -> k.lastError != null
            else -> true
        }
        matchesQuery && matchesFilter
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingKey by remember { mutableStateOf<ApiKeyEntity?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(lastRefreshMessage) {
        val msg = lastRefreshMessage
        if (msg?.isNotBlank() == true) {
            toastMessage = msg
            viewModel.clearRefreshMessage()
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            kotlinx.coroutines.delay(3000)
            toastMessage = null
        }
    }

    LaunchedEffect(addRequest) {
        if (addRequest > 0) {
            showAddDialog = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "KeyPulse",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                },
                actions = {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = Color.onSurfaceVariant
                        )
                    } else {
                        IconButton(onClick = { viewModel.refreshAllSequential() }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Обновить всё")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 8.dp)
        ) {
            // Filter chips row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    label = "Все",
                    selected = filter == "all",
                    onClick = { filter = "all" },
                    count = keys.size
                )
                FilterChip(
                    label = "Актив.",
                    selected = filter == "active",
                    onClick = { filter = "active" },
                    count = keys.count { it.lastError == null }
                )
                FilterChip(
                    label = "Лимит",
                    selected = filter == "limit",
                    onClick = { filter = "limit" },
                    count = keys.count {
                        it.freeDailyRemaining == 0L || (it.limitRemaining ?: 1.0) <= 0.0
                    }
                )
                FilterChip(
                    label = "Ошибка",
                    selected = filter == "error",
                    onClick = { filter = "error" },
                    count = keys.count { it.lastError != null }
                )
            }

            // Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск по метке или ключу") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                singleLine = true
            )

            // Key list
            if (filtered.isEmpty()) {
                if (searchQuery.isNotBlank() || filter != "all") {
                    Text(
                        "Ключи не найдены",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        "Добавьте ключ кнопкой «+»",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filtered, key = { it.id }) { key ->
                        KeyRow(
                            key = key,
                            selected = key.id in selectedIds,
                            onToggleSelect = {
                                selectedIds = if (it) selectedIds + key.id else selectedIds - key.id
                            },
                            onRefresh = { viewModel.refreshKey(key) },
                            onEdit = { editingKey = key },
                            onDelete = { viewModel.deleteKey(key) },
                            onCopy = {
                                val clipboard = android.content.ClipboardManager
                                toastMessage = "Скопировано"
                            }
                        )
                    }
                }
            }

            // Mass actions bar
            if (selectedIds.isNotEmpty()) {
                MassActionsBar(
                    selectedCount = selectedIds.size,
                    totalCount = keys.size,
                    onSelectAll = { selectedIds = keys.map { it.id }.toSet() },
                    onClearAll = { selectedIds = emptySet() },
                    onRefreshSelected = {
                        viewModel.refreshAllSequential()
                        selectedIds = emptySet()
                    },
                    onDeleteSelected = {
                        selectedIds.forEach { id ->
                            keys.firstOrNull { it.id == id }?.let { viewModel.deleteKey(it) }
                        }
                        selectedIds = emptySet()
                    }
                )
            }

            // Show toast if message present
            if (toastMessage != null) {
                Text(
                    toastMessage ?: "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    // Add/Edit dialog
    if (showAddDialog || editingKey != null) {
        AddEditKeyDialog(
            keyToEdit = editingKey,
            onDismiss = {
                showAddDialog = false
                editingKey = null
            },
            onSave = { apiKey, label ->
                if (editingKey != null) {
                    viewModel.updateKey(editingKey!!, apiKey, label)
                } else {
                    viewModel.saveKey(apiKey, label)
                }
                showAddDialog = false
                editingKey = null
            }
        )
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    count: Int
) {
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text("$label ($count)") },
        modifier = Modifier.padding(end = 4.dp)
    )
}

@Composable
private fun MassActionsBar(
    selectedCount: Int,
    totalCount: Int,
    onSelectAll: () -> void,
    onClearAll: () -> void,
    onRefreshSelected: () -> void,
    onDeleteSelected: () -> void
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Выбрано: $selectedCount / $totalCount",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelMedium
            )
            androidx.compose.material3.TextButton(onClick = onSelectAll) {
                Text("Выбрать всё")
            }
            androidx.compose.material3.TextButton(onClick = onClearAll) {
                Text("Снять всё")
            }
            androidx.compose.material3.TextButton(onClick = onRefreshSelected) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            androidx.compose.material3.TextButton(onClick = onDeleteSelected) {
                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}
