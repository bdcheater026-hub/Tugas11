package com.example.tugas11.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas11.data.PengaturanDataStore
import com.example.tugas11.data.Tugas
import com.example.tugas11.data.TugasDatabase
import com.example.tugas11.data.TugasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel mengelola state dan komunikasi antara Repository dan UI.
 */
class TugasViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TugasRepository(
        dao = TugasDatabase.getInstance(application).tugasDao(),
        pengaturan = PengaturanDataStore(application)
    )

    private val _uiState = MutableStateFlow(TugasUiState())
    val uiState: StateFlow<TugasUiState> = _uiState.asStateFlow()

    private var namaInputDisiapkan = false

    init {
        viewModelScope.launch {
            combine(
                repository.tugas,
                repository.jumlahBelumSelesai,
                repository.namaPengguna,
                repository.hanyaBelumSelesai
            ) { daftar, jumlahBelum, nama, hanyaBelum ->
                Triple(Triple(daftar, jumlahBelum, nama), hanyaBelum, null)
            }.collect { (dataUtama, hanyaBelum) ->
                val (daftar, jumlahBelum, nama) = dataUtama
                _uiState.update { state ->
                    val namaInput = if (namaInputDisiapkan) state.namaMahasiswaInput else nama
                    namaInputDisiapkan = true
                    state.copy(
                        daftar = daftar,
                        jumlahBelumSelesai = jumlahBelum,
                        namaMahasiswaTersimpan = nama,
                        namaMahasiswaInput = namaInput,
                        hanyaBelumSelesai = hanyaBelum,
                        sedangMemuat = false
                    )
                }
            }
        }
    }

    fun onEvent(event: TugasEvent) {
        when (event) {
            is TugasEvent.NamaTugasBerubah ->
                _uiState.update { it.copy(namaTugasInput = event.nilai, pesan = null) }
            is TugasEvent.MataKuliahBerubah ->
                _uiState.update { it.copy(mataKuliahInput = event.nilai, pesan = null) }
            TugasEvent.Simpan -> simpan()
            is TugasEvent.ToggleSelesai -> toggleSelesai(event.tugas)
            is TugasEvent.Hapus -> hapus(event.id)
            is TugasEvent.MulaiUbah -> _uiState.update {
                it.copy(
                    tugasYangDiedit = event.tugas,
                    namaTugasInput = event.tugas.nama,
                    mataKuliahInput = event.tugas.mataKuliah,
                    pesan = null
                )
            }
            TugasEvent.BatalUbah -> bersihkanForm()
            is TugasEvent.NamaMahasiswaBerubah ->
                _uiState.update { it.copy(namaMahasiswaInput = event.nilai) }
            TugasEvent.SimpanNamaMahasiswa -> simpanNama()
            is TugasEvent.HanyaBelumSelesaiBerubah -> ubahFilter(event.nilai)
        }
    }

    private fun simpan() {
        val sekarang = _uiState.value
        if (sekarang.namaTugasInput.isBlank() || sekarang.mataKuliahInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Nama tugas dan Mata Kuliah wajib diisi!") }
            return
        }
        val nama = sekarang.namaTugasInput.trim()
        val mataKuliah = sekarang.mataKuliahInput.trim()
        val yangDiedit = sekarang.tugasYangDiedit

        viewModelScope.launch {
            if (yangDiedit == null) {
                repository.tambah(nama, mataKuliah)
                _uiState.update {
                    it.copy(namaTugasInput = "", mataKuliahInput = "", pesan = "Tugas berhasil ditambahkan")
                }
            } else {
                repository.ubah(yangDiedit.copy(nama = nama, mataKuliah = mataKuliah))
                _uiState.update {
                    it.copy(
                        namaTugasInput = "",
                        mataKuliahInput = "",
                        tugasYangDiedit = null,
                        pesan = "Tugas berhasil diperbarui"
                    )
                }
            }
        }
    }

    private fun toggleSelesai(tugas: Tugas) {
        viewModelScope.launch {
            repository.toggleSelesai(tugas)
        }
    }

    private fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapus(id)
            _uiState.update { state ->
                val sedangEditThis = state.tugasYangDiedit?.id == id
                if (sedangEditThis) {
                    state.copy(tugasYangDiedit = null, namaTugasInput = "", mataKuliahInput = "", pesan = "Tugas dihapus")
                } else {
                    state.copy(pesan = "Tugas dihapus")
                }
            }
        }
    }

    private fun simpanNama() {
        viewModelScope.launch {
            repository.simpanNama(_uiState.value.namaMahasiswaInput)
        }
    }

    private fun ubahFilter(hanyaBelum: Boolean) {
        viewModelScope.launch {
            repository.simpanHanyaBelumSelesai(hanyaBelum)
        }
    }

    private fun bersihkanForm() {
        _uiState.update {
            it.copy(namaTugasInput = "", mataKuliahInput = "", tugasYangDiedit = null, pesan = null)
        }
    }
}
