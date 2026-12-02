package com.example.tugas11.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

/**
 * Repository yang menyatukan data dari Room dan DataStore.
 * Memakai `flatMapLatest` untuk mengalirkan data sesuai filter dari DataStore.
 */
class TugasRepository(
    private val dao: TugasDao,
    private val pengaturan: PengaturanDataStore
) {
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val hanyaBelumSelesai: Flow<Boolean> = pengaturan.hanyaBelumSelesai
    val jumlahBelumSelesai: Flow<Int> = dao.amatiJumlahBelumSelesai()

    // Menggunakan flatMapLatest untuk memilih alur data berdasarkan status saklar filter di DataStore
    @OptIn(ExperimentalCoroutinesApi::class)
    val tugas: Flow<List<Tugas>> = pengaturan.hanyaBelumSelesai.flatMapLatest { hanyaBelum ->
        if (hanyaBelum) {
            dao.amatiBelumSelesai()
        } else {
            dao.amatiSemua()
        }
    }

    suspend fun tambah(nama: String, mataKuliah: String) {
        dao.sisipkan(Tugas(nama = nama, mataKuliah = mataKuliah))
    }

    suspend fun ubah(tugas: Tugas) {
        dao.perbarui(tugas)
    }

    suspend fun toggleSelesai(tugas: Tugas) {
        dao.perbarui(tugas.copy(selesai = !tugas.selesai))
    }

    suspend fun hapus(id: Long) {
        dao.hapusById(id)
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanHanyaBelumSelesai(hanyaBelum: Boolean) {
        pengaturan.simpanHanyaBelumSelesai(hanyaBelum)
    }
}
