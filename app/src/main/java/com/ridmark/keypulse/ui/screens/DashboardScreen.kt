package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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
import com.ridmark.keypulse.NetworkIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenSettings: () -> Unit,
    searchFocus: Boolean = false,
    onSearchFocusHandled: () -> Unit = {},
    isConnected: Boolean = false
) {
    val keys by viewModel.keys.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val lastRefreshMessage by viewModel.lastRefreshMessage.collectAsState()

    var query by remember { mutableStateOf("") }
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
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

    val listState = rememberLazyListState()

    LaunchedEffect(lastRefreshMessage) {
        lastRefreshMessage?.let {
            toast = it
            viewModel.clearRefreshMessage()
        }
    }

    val activeCount = keys.count { it.lastError == null }
    val inactiveCount = keys.count { it.lastError != null }
    val errorCount = keys.count { it.lastError != null && it.lastError!!.contains("401", ignoreCase = true) }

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
            "active" -> k.lastError == null
            "inactive" -> k.lastError != null
            "error" -> k.lastError != null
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
        Surface(
            color = MaterialTheme.colorScheme.surface,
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
                    color = com.ridmark.keypulse.ui.theme.Color.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Free",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = com.ridmark.keypulse.ui.theme.Color.success
                )
                Spacer(modifier = Modifier.weight(1f))
                NetworkIndicator(connected = isConnected, showLabel = true)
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
                        selectedIds = emptySet()
                    },
                    onClear = { focusManager.clearFocus(); selectedIds = emptySet() }
                )
        }
        OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Поиск по метке или ключу…", fontSize = 13.sp) },
                singleLine = true,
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

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Checkbox(
                        checked = filtered.isNotEmpty() && selectedIds.size == filtered.size,
                        onCheckedChange = { checked ->
                            if (checked) {
                                selectedIds = filtered.map { it.id }.toSet()
                            } else {
                                selectedIds = emptySet()
                            }
                        }
                    )
                    FilterChipEx("Все", keys.size, filter == "all", com.ridmark.keypulse.ui.theme.Color.primary) { focusManager.clearFocus(); filter = "all" }
                    FilterChipEx("Актив.", activeCount, filter == "active", com.ridmark.keypulse.ui.theme.Color.success) { focusManager.clearFocus(); filter = "active" }
                    FilterChipEx("Лимит", inactiveCount, filter == "inactive", com.ridmark.keypulse.ui.theme.Color.error) { focusManager.clearFocus(); filter = "inactive" }
                    FilterChipEx("Ошибка", errorCount, filter == "error", com.ridmark.keypulse.ui.theme.Color.warning) { focusManager.clearFocus(); filter = "error" }
                }
            }

            if (filtered.isEmpty()) {
                EmptyState(hasKeys = keys.isNotEmpty(), onAddClick = { focusManager.clearFocus(); showAddDialog = true })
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
                                selectedIds = if (checked) selectedIds + key.id
                                else selectedIds - key.id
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
            title = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(text = if (deleteTargets.size == 1) "Удалить ключ?" else "Удалить ключи (" + deleteTargets.size + ")?")
                }
            },
            text = {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(text = "Действие нельзя отменить.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    deleteTargets.forEach { viewModel.deleteKey(it) }
                    deleteTargets = emptyList()
                    selectedIds = emptySet()
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargets = emptyList() }) { Text("Отмена") }
            }
        )
    }

    if (isRefreshing) {
        LoadingOverlay {
            SliderLoadingBar(
                modifier = Modifier.width(180.dp),
                height = 7.dp
            )
        }
    }

    toast?.let { msg ->
        KeyPulseDialog(
            onDismissRequest = { toast = null },
            confirmButton = {
                TextButton(onClick = { toast = null }) { Text("OK") }
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        )
    }
}

@Composable
fun SliderLoadingBar(
    modifier: Modifier = Modifier,
    trackColor: Color = Color(0xFF22C55E).copy(alpha = 0.14f),
    barColor: Color = Color(0xFF22C55E),
    height: Dp = 7.dp,
    durationMillis: Int = 900
) {
    val transition = rememberInfiniteTransition(label = "slider")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sliderProgress"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(4.dp, 4.dp))
    ) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(radius, radius)
        )
        val segWidth = size.width * 0.45f
        val start = -segWidth + (size.width + segWidth) * progress
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, barColor, Color.Transparent),
                startX = start,
                endX = start + segWidth
            ),
            topLeft = Offset(start, 0f),
            size = Size(segWidth, size.height),
            cornerRadius = CornerRadius(radius, radius)
        )
    }
}
