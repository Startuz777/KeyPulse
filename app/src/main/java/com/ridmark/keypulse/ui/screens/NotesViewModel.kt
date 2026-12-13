package com.ridmark.keypulse.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ridmark.keypulse.data.local.NoteEntity
import com.ridmark.keypulse.data.repository.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    val notes: StateFlow<List<NoteEntity>> = repository.observeAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addNote(title: String, content: String) = viewModelScope.launch {
        val note = NoteEntity(
            title = title.trim(),
            content = content
        )
        repository.insertNote(note)
    }

    fun updateNote(note: NoteEntity, title: String, content: String) = viewModelScope.launch {
        val updated = note.copy(
            title = title.trim(),
            content = content,
            updatedAt = System.currentTimeMillis()
        )
        repository.updateNote(updated)
    }

    fun deleteNote(note: NoteEntity) = viewModelScope.launch {
        repository.deleteNote(note)
    }
}
