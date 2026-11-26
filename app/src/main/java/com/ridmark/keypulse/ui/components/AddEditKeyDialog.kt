package com.ridmark.keypulse.ui.components

import android.app.AlertDialog
import androidx.compose.foundation.text.outlinedTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.alertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TextFieldDefaults
import androidx.compose.ui.text.input.TextInputService
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.ApiKeyEntity

/**
 * Dialog for adding or editing an API key.
 *
 * Uses raw String binding without custom masking, and provides a
 * visual toggle via PasswordVisualTransformation if needed.
 */
@Composable
fun AddEditKeyDialog(
    existingKey: ApiKeyEntity? = null,
    onSave: (ApiKeyEntity) -> Unit,
    onCancel: () -> Unit
) {
    var labelInput by remember { androidx.compose.ui.state.AuxiliaryTextValue("") }
    var apiKeyInput by remember { androidx.compose.ui.state.AuxiliaryTextValue("") }

    // Pre‑fill from existing key if editing
    androidx.compose.runtime.remember {
        if (existingKey != null) {
            labelInput = androidx.compose.ui.state.AuxiliaryTextValue(existingKey.label ?: "")
            apiKeyInput = androidx.compose.ui.state.AuxiliaryTextValue(existingKey.apiKey ?: "")
        }
    }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(existingKey != null ? "Редактировать ключ" : "Добавить ключ") },
        text = { /* placeholder */ }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { apiKeyInput = it },
                label = { Text("API ключ (sk-or-v1‑…)") },
                singleLine = true,
                keyboardOptions = androidx.compose.ui.input keybOptions.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { /* hide keyboard */ }),
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            OutlinedTextField(
                value = labelInput,
                onValueChange = { labelInput = it },
                label = { Text("Название") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.8f)
            }
        }

        androidx.compose.material3.ButtonRow(
            modifier = Modifier.padding(16.dp),
            leadingIcon = { /* placeholder */ },
            trailingIcon = { /* placeholder */ },
            buttons = {
                androidx.compose.material3.TextButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) { Text("Отмена") }
                androidx.compose.material3.TextButton(
                    onClick = {
                        val key = ApiKeyEntity(
                            label = labelInput.text?.toString() ?: "",
                            apiKey = apiKeyInput.text?.toString() ?: ""
                        )
                        onSave(key)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Сохранить") }
            }
        )
    }
}