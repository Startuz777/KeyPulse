#!/usr/bin/env python3
import re

# ---------- AddEditKeyDialog.kt ----------
p1 = 'app/src/main/java/com/ridmark/keypulse/ui/components/AddEditKeyDialog.kt'
s = open(p1).read()

# 1) add Box + Alignment imports
s = s.replace(
    "import androidx.compose.foundation.layout.Column",
    "import androidx.compose.foundation.layout.Box\nimport androidx.compose.foundation.layout.Column"
)
s = s.replace(
    "import androidx.compose.ui.Modifier",
    "import androidx.compose.ui.Alignment\nimport androidx.compose.ui.Modifier"
)

# 2) label required validation
s = s.replace(
    '''        val keyRegex = Regex("^sk-or-[A-Za-z0-9_-]{16,}$")''',
    '''        if (trimmedLabel.isEmpty()) {
            errorMessage = "Укажите метку (название) ключа"
            return false
        }
        val keyRegex = Regex("^sk-or-[A-Za-z0-9_-]{16,}$")'''
)

# 3) centered dialog title
s = s.replace(
    '''        title = { Text(text = if (keyToEdit == null) "Добавить ключ" else "Изменить ключ") },''',
    '''        title = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = if (keyToEdit == null) "Добавить ключ" else "Изменить ключ")
            }
        },'''
)

open(p1, 'w').write(s)
print("AddEditKeyDialog updated")

# ---------- DashboardScreen.kt ----------
p2 = 'app/src/main/java/com/ridmark/keypulse/ui/screens/DashboardScreen.kt'
d = open(p2).read()

# 1) imports: ContentPaste icon, ClipboardManager
d = d.replace(
    "import androidx.compose.material.icons.filled.Add",
    "import androidx.compose.material.icons.filled.Add\nimport androidx.compose.material.icons.filled.ContentPaste"
)
d = d.replace(
    "import androidx.compose.ui.platform.LocalFocusManager",
    "import androidx.compose.ui.platform.LocalFocusManager\nimport androidx.compose.ui.platform.LocalClipboardManager\nimport androidx.compose.ui.text.AnnotatedString"
)

# 2) delete confirmation state
d = d.replace(
    '    var filter by remember { mutableStateOf("all") }',
    '    var filter by remember { mutableStateOf("all") }\n    var deleteTargets by remember { mutableStateOf<List<ApiKeyEntity>>(emptyList()) }'
)

# 3) mass delete -> ask for confirmation
d = d.replace(
    '''                    onDeleteSelected = { focusManager.clearFocus();
                        selectedIds.forEach { id -> keys.find { it.id == id }?.let { viewModel.deleteKey(it) } }
                        selectedIds = emptySet()
                    },''',
    '''                    onDeleteSelected = { focusManager.clearFocus();
                        deleteTargets = keys.filter { it.id in selectedIds }
                    },'''
)

# 4) search field: add paste button + trim-based full/label matching
d = d.replace(
    '''        OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Поиск по метке или ключу…", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .focusRequester(searchFocusRequester)
            )''',
    '''        OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Поиск по метке или ключу…", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .focusRequester(searchFocusRequester),
                trailingIcon = {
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
            )'''
)

# 5) search matching: full key or label (trim + ignoreCase), support partial
d = d.replace(
    '''        val matchesQuery = query.isBlank() ||
            k.label.contains(query, ignoreCase = true) ||
            k.apiKey.contains(query, ignoreCase = true)''',
    '''        val q = query.trim()
        val matchesQuery = q.isBlank() ||
            k.label.contains(q, ignoreCase = true) ||
            k.apiKey.contains(q, ignoreCase = true) ||
            k.apiKey.equals(q, ignoreCase = true)'''
)

# 6) clipboard definition (near focusManager)
d = d.replace(
    '    val focusManager = LocalFocusManager.current',
    '    val focusManager = LocalFocusManager.current\n    val clipboard = LocalClipboardManager.current'
)

# 7) single delete -> confirmation
d = d.replace(
    '                            onDelete = { viewModel.deleteKey(key) },',
    '                            onDelete = { deleteTargets = listOf(key) },'
)

# 8) confirmation dialog before toast block
confirm_dialog = '''    if (deleteTargets.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { deleteTargets = emptyList() },
            title = { Text(text = if (deleteTargets.size == 1) "Удалить ключ?" else "Удалить ключи (" + deleteTargets.size + ")?") },
            text = { Text(text = "Действие нельзя отменить.") },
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

'''
d = d.replace('    toast?.let { msg ->', confirm_dialog + '    toast?.let { msg ->', 1)

open(p2, 'w').write(d)
print("DashboardScreen updated")