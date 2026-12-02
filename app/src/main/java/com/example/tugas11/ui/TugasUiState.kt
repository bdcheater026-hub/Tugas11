package com.example.tugas11.ui

import com.example.tugas11.data.Tugas

/**
 * State layar yang merepresentasikan kondisi terkini UI Tugas.
 */
data class TugasUiState(
    val daftar: List<Tugas> = emptyList(),
    val jumlahBelumSelesai: Int = 0,
    val namaTugasInput: String = "",
    val mataKuliahInput: String = "",
    val sedangMemuat: Boolean = true,
    val pesan: String? = null,
    val tugasYangDiedit: Tugas? = null,
    val namaMahasiswaInput: String = "",
    val namaMahasiswaTersimpan: String = "",
    val hanyaBelumSelesai: Boolean = false
) {
    val sedangMengedit: Boolean get() = tugasYangDiedit != null
}
