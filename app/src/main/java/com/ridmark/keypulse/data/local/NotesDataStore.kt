package com.ridmark.keypulse.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Хранилище заметок (DataStore, как настройки).
 * Список заметок хранится одним JSON-строкой.
 */
private val Context.keypulseNotesStore: DataStore<Preferences> by preferencesDataStore(name = "keypulse_notes")

private val KEY_NOTES = stringPreferencesKey("notes")

/** DTO для (де)сериализации списка заметок. */
@Serializable
data class NoteDto(
    val id: Long,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long
)

private fun NoteDto.toEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun NoteEntity.toDto(): NoteDto = NoteDto(
    id = id,
    title = title,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun decodeNotes(json: String): List<NoteEntity> =
    runCatching { Json.decodeFromString<List<NoteDto>>(json) }.getOrDefault(emptyList())
        .map { it.toEntity() }
        .sortedWith(compareByDescending<NoteEntity> { it.createdAt }.thenByDescending { it.id })

private fun encodeNotes(notes: List<NoteEntity>): String =
    Json.encodeToString(ListSerializer(NoteDto.serializer()), notes.map { it.toDto() })

object NotesDataStore {
    private var storeRef: DataStore<Preferences>? = null

    fun init(context: Context) {
        storeRef = context.keypulseNotesStore
    }

    private val dataStore: DataStore<Preferences>
        get() = storeRef ?: error("NotesDataStore not initialized — call init(context) first")

    /** Список заметок, отсортированный: новые сверху (created_at DESC, id DESC). */
    val notes: Flow<List<NoteEntity>>
        get() = dataStore.data.map { prefs ->
            decodeNotes(prefs[KEY_NOTES] ?: "[]")
        }

    private suspend fun getAll(): List<NoteEntity> {
        val prefs = dataStore.data.first()
        return decodeNotes(prefs[KEY_NOTES] ?: "[]")
    }

    suspend fun addNote(title: String, content: String): NoteEntity {
        val all = getAll()
        val id = (all.maxOfOrNull { it.id } ?: 0L) + 1L
        val entity = NoteEntity(
            id = id,
            title = title.trim(),
            content = content
        )
        set(listOf(entity) + all)
        return entity
    }

    suspend fun updateNote(note: NoteEntity): Int {
        val all = getAll()
        val index = all.indexOfFirst { it.id == note.id }
        if (index < 0) return 0
        val updated = note.copy(updatedAt = System.currentTimeMillis())
        val newList = all.toMutableList()
        newList[index] = updated
        set(newList)
        return 1
    }

    suspend fun deleteNote(id: Long): Int {
        val all = getAll()
        val newList = all.filter { it.id != id }
        if (newList.size == all.size) return 0
        set(newList)
        return 1
    }

    private suspend fun set(notes: List<NoteEntity>) {
        dataStore.edit { it[KEY_NOTES] = encodeNotes(notes) }
    }
}
