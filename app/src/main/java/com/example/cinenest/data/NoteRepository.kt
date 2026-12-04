package com.example.cinenest.data

import com.example.cinenest.data.local.NoteDao
import com.example.cinenest.data.local.NoteEntity
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {

    val notes: Flow<List<NoteEntity>> = noteDao.observeAll()

    // An empty text means the user removed the note
    suspend fun saveNote(movieId: Int, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            noteDao.deleteByMovieId(movieId)
        } else {
            noteDao.upsert(NoteEntity(movieId, trimmed, System.currentTimeMillis()))
        }
    }

    suspend fun deleteNote(movieId: Int) {
        noteDao.deleteByMovieId(movieId)
    }
}
