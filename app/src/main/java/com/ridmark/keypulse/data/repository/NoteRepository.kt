package com.ridmark.keypulse.data.repository

import com.ridmark.keypulse.data.local.NoteEntity
import com.ridmark.keypulse.data.local.NotesDataStore
import kotlinx.coroutines.flow.Flow

class NoteRepository {
    fun observeAllNotes(): Flow<List<NoteEntity>> = NotesDataStore.notes

    suspend fun insertNote(note: NoteEntity): NoteEntity {
        return NotesDataStore.addNote(note.title, note.content)
    }

    suspend fun updateNote(note: NoteEntity): Int {
        return NotesDataStore.updateNote(note)
    }

    suspend fun deleteNote(note: NoteEntity): Int {
        return NotesDataStore.deleteNote(note.id)
    }
}
