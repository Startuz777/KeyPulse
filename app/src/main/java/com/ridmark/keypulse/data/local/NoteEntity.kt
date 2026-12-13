package com.ridmark.keypulse.data.local

/**
 * Модель заметки (заметки).
 *
 * Поля:
 * - [id]        уникальный идентификатор (сгенерируется при добавлении)
 * - [title]     заголовок заметки
 * - [content]   текст заметки
 * - [createdAt] время создания (epoch millis)
 * - [updatedAt] время последнего обновления (epoch millis)
 */
data class NoteEntity(
    var id: Long = 0,
    var title: String = "",
    var content: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
)
