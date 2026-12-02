package com.example.tugas11.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Database Room untuk mengelola database SQLite `tugas_kuliah.db`.
 */
@Database(
    entities = [Tugas::class],
    version = 1,
    exportSchema = false
)
abstract class TugasDatabase : RoomDatabase() {
    abstract fun tugasDao(): TugasDao

    companion object {
        @Volatile
        private var INSTANCE: TugasDatabase? = null

        fun getInstance(context: Context): TugasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TugasDatabase::class.java,
                    "tugas_kuliah.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
