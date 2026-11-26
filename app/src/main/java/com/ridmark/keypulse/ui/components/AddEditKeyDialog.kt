package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity

@Composable
fun AddEditKeyDialog(
    keyToEdit: ApiKeyEntity? = null,
    onDismiss: () -> Unit,
    onSave: (apiKey: String, label: String?) -> Unit
) {
    var apiKey by remember { mutableStateOf(keyToEdit?.apiKey ?: "") }
    var label by remember { mutableStateOf(keyToEdit?.label ?: "") }
    var showKey by remember { mutableStateOf(keyToEdit == null) } // при редактировании — скрыто
    val clipboard = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (keyToEdit == null) "Добавить ключ" else "Изменить ключ") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (showKey) null
                    else androidx.compose.material3.TextFieldDefaults.PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                imageVector = if (showKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showKey) "Скрыть" else "Показать"
                            )
                        }
                    }
                )
                TextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Название (необязательно)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (apiKey.trim().startsWith("sk-")) {
                    onSave(apiKey.trim(), label.trim().takeIf { it.isNotEmpty() })
                }
            }) {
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
