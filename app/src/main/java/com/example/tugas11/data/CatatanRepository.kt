package com.example.pertemuan11.data

import kotlinx.coroutines.flow.Flow

/**
 * Satu-satunya pintu data bagi ViewModel.
 *
 * ViewModel tidak tahu catatan berasal dari Room dan pengaturan berasal dari DataStore.
 * Kalau sumbernya berganti, fungsi di kelas ini yang tetap dikenali lapisan atas.
 */
class CatatanRepository(
    private val dao: CatatanDao,
    private val pengaturan: PengaturanDataStore
) {
    val catatan: Flow<List<Catatan>> = dao.amatiSemua()
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val tampilkanIsi: Flow<Boolean> = pengaturan.tampilkanIsi

    suspend fun tambah(judul: String, isi: String) {
        dao.sisipkan(Catatan(judul = judul, isi = isi))
    }

    suspend fun ubah(catatan: Catatan) {
        dao.perbarui(catatan)
    }

    suspend fun hapus(id: Long) {
        dao.hapusById(id)
    }

    suspend fun simpanNama(nama: String) {
        pengaturan.simpanNama(nama)
    }

    suspend fun simpanTampilkanIsi(tampilkan: Boolean) {
        pengaturan.simpanTampilkanIsi(tampilkan)
    }
}