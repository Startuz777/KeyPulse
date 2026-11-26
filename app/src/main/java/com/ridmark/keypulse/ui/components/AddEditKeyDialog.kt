package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ridmark.keypulse.data.local.ApiKeyEntity

@Composable
fun AddEditKeyDialog(
    keyToEdit: ApiKeyEntity? = null,
    onDismiss: () -> Unit,
    onSave: (apiKey: String, label: String?) -> Unit
) {
    var apiKey by remember { mutableStateOf(keyToEdit?.apiKey ?: "") }
    var label by remember { mutableStateOf(keyToEdit?.label ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = if (keyToEdit == null) "Добавить ключ" else "Изменить ключ")
        },
        text = {
            Column {
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text(text = "API Key") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(text = "Название (необязательно)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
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