package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity

@Composable
fun AddEditKeyDialog(
    keyToEdit: ApiKeyEntity? = null,
    existingKeys: List<ApiKeyEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (apiKey: String, label: String?) -> Unit
) {
    var apiKey by remember { mutableStateOf(keyToEdit?.apiKey ?: "") }
    var label by remember { mutableStateOf(keyToEdit?.label ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val clipboard = LocalClipboardManager.current

    fun validate(): Boolean {
        val trimmedKey = apiKey.trim()
        val trimmedLabel = label.trim()
        if (trimmedLabel.isEmpty()) {
            errorMessage = "Укажите метку (название) ключа"
            return false
        }
        val keyRegex = Regex("^sk-or-[A-Za-z0-9_-]{16,}$")
        if (!keyRegex.matches(trimmedKey)) {
            errorMessage = "Неверный формат ключа OpenRouter (ожидается префикс sk-or- и длину ≥ 20 символов: ^sk-or-[A-Za-z0-9_-]{16,}$)"
            return false
        }
        val duplicateKey = existingKeys.any { k ->
            k.id != keyToEdit?.id && k.apiKey == trimmedKey
        }
        val duplicateLabel = existingKeys.any { k ->
            k.id != keyToEdit?.id && k.label.equals(trimmedLabel, ignoreCase = true) && trimmedLabel.isNotEmpty()
        }
        if (duplicateKey) {
            errorMessage = "Ключ уже добавлен"
            return false
        }
        if (duplicateLabel) {
            errorMessage = "Метка уже существует"
            return false
        }
        errorMessage = null
        return true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = if (keyToEdit == null) "Добавить ключ" else "Изменить ключ")
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it
                        errorMessage = null
                    },
                    label = { Text("Метка (название)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Row(
                            modifier = Modifier,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (label.isNotEmpty()) {
                                IconButton(onClick = {
                                    label = ""
                                    errorMessage = null
                                }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Очистить")
                                }
                            }
                            IconButton(onClick = {
                                val pasted = clipboard.getText()?.text?.trim().orEmpty()
                                if (pasted.isNotEmpty()) {
                                    label = pasted
                                    errorMessage = null
                                }
                            }) {
                                Icon(Icons.Filled.ContentPaste, contentDescription = "Вставить")
                            }
                        }
                    }
                )
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(4.dp)
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        errorMessage = null
                    },
                    label = { Text("API Key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Row(
                            modifier = Modifier,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (apiKey.isNotEmpty()) {
                                IconButton(onClick = {
                                    apiKey = ""
                                    errorMessage = null
                                }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Очистить")
                                }
                            }
                            IconButton(onClick = {
                                val pasted = clipboard.getText()?.text?.trim().orEmpty()
                                if (pasted.isNotEmpty()) {
                                    apiKey = pasted
                                    errorMessage = null
                                }
                            }) {
                                Icon(Icons.Filled.ContentPaste, contentDescription = "Вставить")
                            }
                        }
                    }
                )
                errorMessage?.let { error ->
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(text = error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (validate()) {
                        onSave(apiKey.trim(), label.trim().takeIf { it.isNotEmpty() })
                    }
                }
            ) {
                Text(text = "Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Отмена")
            }
        }
    )
}
