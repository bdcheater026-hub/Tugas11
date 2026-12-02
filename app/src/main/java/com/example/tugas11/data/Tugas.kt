package com.example.tugas11.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Entity Room untuk menyimpan data Tugas Kuliah ke tabel SQLite `tugas`.
 * [dibuatPada] menyimpan teks tanggal & waktu langsung (contoh: "02 Des 2026, 18:41").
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
    val dibuatPada: String = formatWaktuSekarang()
)

fun formatWaktuSekarang(): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date())
}
