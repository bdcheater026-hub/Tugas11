package com.example.tugas11.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) untuk eksekusi query SQL pada tabel `tugas`.
 */
@Dao
interface TugasDao {
    // 1. Amati semua tugas
    @Query("SELECT * FROM tugas ORDER BY dibuat_pada DESC")
    fun amatiSemua(): Flow<List<Tugas>>

    // 2. Filter "belum selesai" ditulis di SQL
    @Query("SELECT * FROM tugas WHERE selesai = 0 ORDER BY dibuat_pada DESC")
    fun amatiBelumSelesai(): Flow<List<Tugas>>

    // 3. Hitung jumlah tugas yang belum selesai
    @Query("SELECT COUNT(*) FROM tugas WHERE selesai = 0")
    fun amatiJumlahBelumSelesai(): Flow<Int>

    @Query("SELECT * FROM tugas WHERE id = :id")
    suspend fun cariById(id: Long): Tugas?

    @Insert
    suspend fun sisipkan(tugas: Tugas): Long

    @Update
    suspend fun perbarui(tugas: Tugas)

    @Delete
    suspend fun hapus(tugas: Tugas)

    @Query("DELETE FROM tugas WHERE id = :id")
    suspend fun hapusById(id: Long)
}
