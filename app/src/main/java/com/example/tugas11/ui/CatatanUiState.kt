package com.example.pertemuan11.ui

import com.example.pertemuan11.data.Catatan

/**
 * Foto seluruh layar pada satu waktu.
 * Daftar berasal dari Room. Nama dan saklar tampilkan isi berasal dari DataStore.
 * Keduanya sampai ke UI hanya lewat objek ini.
 */
data class CatatanUiState(
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val catatanYangDiedit: Catatan? = null,
    val namaInput: String = "",
    val namaTersimpan: String = "",
    val tampilkanIsi: Boolean = true
) {
    val sedangMengedit: Boolean get() = catatanYangDiedit != null
}