package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity

@Composable
fun AddEditKeyDialog(
    existingKey: ApiKeyEntity? = null,
    onSave: (ApiKeyEntity) -> Unit,
    onCancel: () -> Unit
) {
    val labelState = remember { mutableStateOf(existingKey?.label ?: "") }
    val apiKeyState = remember { mutableStateOf(existingKey?.apiKey ?: "") }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(if (existingKey != null) "Редактировать ключ" else "Добавить ключ") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = apiKeyState.value,
                    onValueChange = { apiKeyState.value = it },
                    label = { Text("API ключ (sk-or-v1-...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = labelState.value,
                    onValueChange = { labelState.value = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val key = ApiKeyEntity(label = labelState.value, apiKey = apiKeyState.value.trim())
                onSave(key)
            }) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Отмена") }
        }
    )
}