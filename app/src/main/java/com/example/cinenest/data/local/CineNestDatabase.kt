package com.example.cinenest.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [MovieEntity::class, NoteEntity::class], version = 2, exportSchema = false)
abstract class CineNestDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao

    abstract fun noteDao(): NoteDao
}

// Version 2 added notes. The saved movies and favorites stay as they are.
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `movie_notes` (`movieId` INTEGER NOT NULL, " +
                "`text` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`movieId`))"
        )
    }
}
