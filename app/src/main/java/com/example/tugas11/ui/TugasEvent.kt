package com.example.tugas11.ui

import com.example.tugas11.data.Tugas

/**
 * Event dari UI yang akan diolah oleh TugasViewModel.
 */
sealed interface TugasEvent {
    data class NamaTugasBerubah(val nilai: String) : TugasEvent
    data class MataKuliahBerubah(val nilai: String) : TugasEvent
    data object Simpan : TugasEvent
    data class ToggleSelesai(val tugas: Tugas) : TugasEvent
    data class Hapus(val id: Long) : TugasEvent
    data class MulaiUbah(val tugas: Tugas) : TugasEvent
    data object BatalUbah : TugasEvent
    data class NamaMahasiswaBerubah(val nilai: String) : TugasEvent
    data object SimpanNamaMahasiswa : TugasEvent
    data class HanyaBelumSelesaiBerubah(val nilai: Boolean) : TugasEvent
}
