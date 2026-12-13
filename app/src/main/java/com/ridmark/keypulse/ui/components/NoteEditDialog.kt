package com.ridmark.keypulse.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ridmark.keypulse.data.local.NoteEntity

/**
 * Диалог создания или редактирования заметки.
 * Поля: «Заголовок» (обязательно) и «Содержание» (необязательно).
 */
@Composable
fun NoteEditDialog(
    noteToEdit: NoteEntity? = null,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String) -> Unit
) {
    var title by remember(noteToEdit?.id) { mutableStateOf(noteToEdit?.title ?: "") }
    var content by remember(noteToEdit?.id) { mutableStateOf(noteToEdit?.content ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        if (title.trim().isEmpty()) {
            errorMessage = "Укажите заголовок заметки"
            return false
        }
        errorMessage = null
        return true
    }

    KeyPulseDialogSurface(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = if (noteToEdit == null) "Добавить заметку" else "Изменить заметку",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                if (errorMessage != null) errorMessage = null
            },
            label = { Text("Заголовок") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = content,
            onValueChange = {
                content = it
                if (errorMessage != null) errorMessage = null
            },
            label = { Text("Содержание") },
            modifier = Modifier.fillMaxWidth()
        )
        errorMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        // Кнопки внизу через Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
            TextButton(onClick = {
                if (validate()) onSave(title, content)
            }) {
                Text("Сохранить")
            }
        }
    }
}
