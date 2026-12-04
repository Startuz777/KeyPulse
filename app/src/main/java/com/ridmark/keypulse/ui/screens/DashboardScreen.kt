package com.ridmark.keypulse.ui.screens
import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import android.net.Uri
import android.content.ContentResolver
import com.ridmark.keypulse.data.local.ApiKeyEntity
import com.ridmark.keypulse.ui.components.AddEditKeyDialog
import com.ridmark.keypulse.ui.components.KeyPulseDialog
import com.ridmark.keypulse.ui.components.KeyRow
import com.ridmark.keypulse.ui.components.LoadingOverlay
import com.ridmark.keypulse.ui.components.Status
import com.ridmark.keypulse.ui.components.statusOf
import com.ridmark.keypulse.ui.screens.MassActionsBar
import com.ridmark.keypulse.NetworkIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenSettings: () -> Unit,
    searchFocus: Boolean = false,
    onSearchFocusHandled: () -> Unit = {},
    isConnected: Boolean = false,
    selectedIds: Set<Long> = emptySet(),
    onSelectedIdsChange: (Set<Long>) -> Unit = {},
    onSelectionActiveChange: (Boolean) -> Unit = {}
) {
    val keys by viewModel.keys.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val lastRefreshMessage by viewModel.lastRefreshMessage.collectAsState()

    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingKey by remember { mutableStateOf<ApiKeyEntity?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    var filter by remember { mutableStateOf("all") }
    var deleteTargets by remember { mutableStateOf<List<ApiKeyEntity>>(emptyList()) }

    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var pendingExportContent by remember { mutableStateOf<String?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(CreateDocument("text/plain")) { uri ->
        uri?.let { saveUri ->
            pendingExportContent?.let { content ->
                context.contentResolver.openOutputStream(saveUri)?.use { os ->
                    os.write(content.toByteArray())
                }
                toast = "Ключи сохранены в файл"
            }
            pendingExportContent = null
        }
    }

    LaunchedEffect(searchFocus) {
        if (searchFocus) {
            searchFocusRequester.requestFocus()
            keyboardController?.show()
            onSearchFocusHandled()
        }
    }

    LaunchedEffect(selectedIds.isNotEmpty()) {
        onSelectionActiveChange(selectedIds.isNotEmpty())
    }

    val listState = rememberLazyListState()

    LaunchedEffect(lastRefreshMessage) {
        lastRefreshMessage?.let {
            toast = it
            viewModel.clearRefreshMessage()
        }
    }

    val activeCount = keys.count { statusOf(it).text == "Активен" }
    val limitCount = keys.count { statusOf(it).text == "Лимит" }
    val errorCount = keys.count { statusOf(it).text == "Ошибка" }

    val filtered = keys.sortedBy { k ->
        val digits = k.label.filter { d -> d.isDigit() }
        digits.toIntOrNull() ?: Int.MAX_VALUE
    }.filter { k ->
        val q = query.trim()
        val matchesQuery = q.isBlank() ||
            k.label.contains(q, ignoreCase = true) ||
            k.apiKey.contains(q, ignoreCase = true) ||
            k.apiKey.equals(q, ignoreCase = true)
        val matchesFilter = when (filter) {
            "active" -> statusOf(k).text == "Активен"
            "limit" -> statusOf(k).text == "Лимит"
            "error" -> statusOf(k).text == "Ошибка"
            else -> true
        }
        matchesQuery && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectTapGestures { focusManager.clearFocus() }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF23272F))
        ) {
        Surface(
            color = androidx.compose.ui.graphics.Color(0xFF23272F),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .height(30.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KeyPulse",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = androidx.compose.ui.graphics.Color(0xFFE8EAED)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Free",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = androidx.compose.ui.graphics.Color(0xFF10B981)
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.padding(start = 9.dp)) {
                    NetworkIndicator(connected = isConnected, showLabel = true)
                }
            }
        }

        OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Поиск по метке или ключу…", fontSize = 13.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = androidx.compose.ui.graphics.Color(0xFF23272F),
                    unfocusedContainerColor = androidx.compose.ui.graphics.Color(0xFF23272F),
                    focusedBorderColor = androidx.compose.ui.graphics.Color(0xFF3B82F6),
                    unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFF3A4150)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .focusRequester(searchFocusRequester),
                trailingIcon = {
                    Row(
                        modifier = Modifier,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Очистить")
                            }
                        }
                        IconButton(onClick = {
                            val pasted = clipboard.getText()?.text?.trim().orEmpty()
                            if (pasted.isNotEmpty()) {
                                query = pasted
                                keyboardController?.show()
                            }
                        }) {
                            Icon(Icons.Filled.ContentPaste, contentDescription = "Вставить")
                        }
                    }
                }
            )

            val filterOrder = listOf("all", "active", "limit", "error")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .background(Color(0xFF23272F))
                    .pointerInput(filter) {
                        val order = listOf("all", "active", "limit", "error")
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            var totalX = 0f
                            var totalY = 0f
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                val d = change.position - change.previousPosition
                                totalX += d.x
                                totalY += d.y
                                if (!change.pressed) break
                                if (kotlin.math.abs(totalX) > 40f && kotlin.math.abs(totalX) > kotlin.math.abs(totalY)) {
                                    change.consume()
                                }
                            }
                            if (kotlin.math.abs(totalX) > 60f && kotlin.math.abs(totalX) > kotlin.math.abs(totalY)) {
                                if (totalX < 0f) {
                                    val i = order.indexOf(filter)
                                    if (i in 0 until order.lastIndex) filter = order[i + 1]
                                } else {
                                    val i = order.indexOf(filter)
                                    if (i > 0) filter = order[i - 1]
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Checkbox(
                        checked = filtered.isNotEmpty() && selectedIds.size == filtered.size,
                        onCheckedChange = { checked ->
                            if (checked) {
                                onSelectedIdsChange(filtered.map { it.id }.toSet())
                            } else {
                                onSelectedIdsChange(emptySet())
                            }
                        }
                    )
                    FilterChipEx("Все", keys.size, filter == "all", androidx.compose.ui.graphics.Color(0xFFA855F7)) { focusManager.clearFocus(); filter = "all" }
                    FilterChipEx("Актив.", activeCount, filter == "active", androidx.compose.ui.graphics.Color(0xFF10B981)) { focusManager.clearFocus(); filter = "active" }
                    FilterChipEx("Лимит", limitCount, filter == "limit", androidx.compose.ui.graphics.Color(0xFFDC2626)) { focusManager.clearFocus(); filter = "limit" }
                    FilterChipEx("Ошибка", errorCount, filter == "error", androidx.compose.ui.graphics.Color(0xFFF59E0B)) { focusManager.clearFocus(); filter = "error" }
                }
            }
        } // end top section wrapper (#23272F)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .pointerInput(filter) {
                        val order = listOf("all", "active", "limit", "error")
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            var totalX = 0f
                            var totalY = 0f
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                val d = change.position - change.previousPosition
                                totalX += d.x
                                totalY += d.y
                                if (!change.pressed) break
                                if (kotlin.math.abs(totalX) > 40f && kotlin.math.abs(totalX) > kotlin.math.abs(totalY)) {
                                    change.consume()
                                }
                            }
                            if (kotlin.math.abs(totalX) > 60f && kotlin.math.abs(totalX) > kotlin.math.abs(totalY)) {
                                if (totalX < 0f) {
                                    val i = order.indexOf(filter)
                                    if (i in 0 until order.lastIndex) filter = order[i + 1]
                                } else {
                                    val i = order.indexOf(filter)
                                    if (i > 0) filter = order[i - 1]
                                }
                            }
                        }
                    },
            ) {
                if (filtered.isEmpty()) {
                    EmptyState(hasKeys = keys.isNotEmpty(), filter = filter, onAddClick = { focusManager.clearFocus(); showAddDialog = true })
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { key ->
                            KeyRow(
                                key = key,
                                index = (keys.indexOf(key) + 1),
                                isSelected = key.id in selectedIds,
                                onCheckboxChange = { checked ->
                                    val newIds = if (checked) selectedIds + key.id else selectedIds - key.id
                                    onSelectedIdsChange(newIds)
                                },
                                onRefresh = { viewModel.refreshKey(key) },
                                onEdit = { editingKey = key },
                                onDelete = { deleteTargets = listOf(key) },
                                onCopied = { toast = "Ключ скопирован" }
                            )
                        }
                    }
                }
            }

        if (selectedIds.isNotEmpty()) {
            MassActionsBar(
                count = selectedIds.size,
                onRefreshSelected = { focusManager.clearFocus();
                    selectedIds.forEach { id -> keys.find { it.id == id }?.let { viewModel.refreshKey(it) } }
                },
                onDownloadSelected = { focusManager.clearFocus();
                    val content = keys.filter { it.id in selectedIds }
                        .joinToString(separator = "\n") { "${it.label} ${it.apiKey}" }
                    if (content.isNotEmpty()) {
                        pendingExportContent = content
                        saveLauncher.launch("keypulse_keys.txt")
                    }
                },
                onDeleteSelected = { focusManager.clearFocus();
                    deleteTargets = keys.filter { it.id in selectedIds }
                    onSelectedIdsChange(emptySet())
                },
                onClear = { focusManager.clearFocus(); onSelectedIdsChange(emptySet()) }
            )
        }
    }

    if (showAddDialog) {
        AddEditKeyDialog(
            keyToEdit = null,
            existingKeys = keys,
            onDismiss = { showAddDialog = false },
            onSave = { apiKey, label ->
                viewModel.saveKey(apiKey, label)
                showAddDialog = false
            }
        )
    }

    editingKey?.let { k ->
        AddEditKeyDialog(
            keyToEdit = k,
            existingKeys = keys,
            onDismiss = { editingKey = null },
            onSave = { apiKey, label ->
                viewModel.updateKey(k, apiKey, label); editingKey = null
            }
        )
    }

    if (deleteTargets.isNotEmpty()) {
        KeyPulseDialog(
            onDismissRequest = { deleteTargets = emptyList() },
            title = if (deleteTargets.size == 1) "Удалить ключ?" else "Удалить ключи (" + deleteTargets.size + ")?",
            message = "Действие нельзя отменить.",
            confirmText = "Удалить",
            destructive = true,
            onConfirm = {
                deleteTargets.forEach { viewModel.deleteKey(it) }
                deleteTargets = emptyList()
                onSelectedIdsChange(emptySet())
            },
            dismissText = "Отмена",
            onDismiss = { deleteTargets = emptyList() }
        )
    }

    if (isRefreshing) {
        LoadingOverlay()
    }

    toast?.let { msg ->
        KeyPulseDialog(
            onDismissRequest = { toast = null },
            message = msg,
            confirmText = "OK",
            onConfirm = { toast = null }
        )
    }
}
