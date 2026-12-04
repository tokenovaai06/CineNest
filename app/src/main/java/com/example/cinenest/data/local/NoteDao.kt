package com.example.cinenest.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    // Read: newest notes first
    @Query("SELECT * FROM movie_notes ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    // Create and update
    @Upsert
    suspend fun upsert(note: NoteEntity)

    // Delete
    @Query("DELETE FROM movie_notes WHERE movieId = :movieId")
    suspend fun deleteByMovieId(movieId: Int)
}
