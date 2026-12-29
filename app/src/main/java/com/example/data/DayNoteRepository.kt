package com.example.data

import kotlinx.coroutines.flow.Flow

class DayNoteRepository(private val dayNoteDao: DayNoteDao) {
    val allNotes: Flow<List<DayNoteEntity>> = dayNoteDao.observeAllNotes()

    suspend fun saveNote(dateKey: String, content: String) {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) {
            dayNoteDao.deleteByDateKey(dateKey)
        } else {
            dayNoteDao.upsert(
                DayNoteEntity(
                    dateKey = dateKey,
                    content = trimmed,
                    updatedAtMillis = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun deleteNote(dateKey: String) {
        dayNoteDao.deleteByDateKey(dateKey)
    }

    suspend fun restoreNote(note: DayNoteEntity) {
        dayNoteDao.upsert(note)
    }
}
