package com.ridmark.keypulse.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ridmark.keypulse.data.local.NoteEntity
import com.ridmark.keypulse.ui.components.NoteEditDialog

/**
 * Экран заметок: полный CRUD — создание, редактирование, удаление.
 */
@Composable
fun NotesScreen(
    viewModel: NotesViewModel,
    onBack: () -> Unit
) {
    val notes by viewModel.notes.collectAsState()
    var addDialogOpen by remember { mutableStateOf(false) }
    var editNote by remember { mutableStateOf<NoteEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Шапка
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Text(
                text = "Заметки",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { addDialogOpen = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить заметку")
            }
        }

        // Список заметок
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (notes.isEmpty()) {
                Text(
                    text = "Заметок пока нет",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            notes.forEach { note ->
                NoteCard(
                    note = note,
                    onEdit = { editNote = note },
                    onDelete = { viewModel.deleteNote(note) }
                )
            }
        }
    }

    if (addDialogOpen) {
        NoteEditDialog(
            onDismiss = { addDialogOpen = false },
            onSave = { title, content ->
                viewModel.addNote(title, content)
                addDialogOpen = false
            }
        )
    }

    editNote?.let { note ->
        NoteEditDialog(
            noteToEdit = note,
            onDismiss = { editNote = null },
            onSave = { title, content ->
                viewModel.updateNote(note, title, content)
                editNote = null
            }
        )
    }
}

@Composable
private fun NoteCard(
    note: NoteEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                softWrap = false
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Изменить")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Удалить")
            }
        }
        Text(
            text = note.content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
