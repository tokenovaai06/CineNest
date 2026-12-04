package com.example.cinenest.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// A personal note about one movie. One movie has at most one note.
@Entity(tableName = "movie_notes")
data class NoteEntity(
    @PrimaryKey val movieId: Int,
    val text: String,
    val updatedAt: Long
)
