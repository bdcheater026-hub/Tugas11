package com.example.tugas11.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room untuk menyimpan data Tugas Kuliah ke tabel SQLite `tugas`.
 */
@Entity(tableName = "tugas")
data class Tugas(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nama: String,
    @ColumnInfo(name = "mata_kuliah")
    val mataKuliah: String,
    val selesai: Boolean = false,
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: Long = System.currentTimeMillis()
)
