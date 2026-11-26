package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity

/**
 * Dialog for adding or editing an API key.
 *
 * Uses a raw String binding — no custom masking on the TextField value —
 * so the user can type/paste any API key. Masking is applied only in the
 * dashboard card display, not in the edit field (per spec).
 */
@Composable
fun AddEditKeyDialog(
    existingKey: ApiKeyEntity? = null,
    onSave: (ApiKeyEntity) -> Unit,
    onCancel: () -> Unit
) {
    val labelState = remember { mutableStateOf(existingKey?.label ?: "") }
    val apiKeyState = remember { mutableStateOf(existingKey?.apiKey ?: "") }
    var labelInput: String
        get() = labelState.value
        set(value) { labelState.value = value }
    var apiKeyInput: String
        get() = apiKeyState.value
        set(value) { apiKeyState.value = value }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (existingKey != null) "Редактировать ключ" else "Добавить ключ") },
        text = {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = { Text("API ключ (sk-or-v1-...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = { labelInput = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val key = ApiKeyEntity(
                    label = labelInput,
                    apiKey = apiKeyInput.trim()
                )
                onSave(key)
            }) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Отмена") }
        }
    )
}