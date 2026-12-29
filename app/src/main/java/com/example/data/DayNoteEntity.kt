package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "day_notes")
data class DayNoteEntity(
    @PrimaryKey val dateKey: String,
    val content: String,
    val updatedAtMillis: Long,
)
