package com.example.pertemuan11.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pertemuan11.data.CatatanDatabase
import com.example.pertemuan11.data.CatatanRepository
import com.example.pertemuan11.data.PengaturanDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pemilik state layar. Database dibuat di sini karena butuh Context aplikasi,
 * bukan karena UI boleh mengenal Room.
 *
 * AndroidViewModel memberi Application. Jangan menyimpan Activity di ViewModel.
 */
class CatatanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CatatanRepository(
        dao = CatatanDatabase.getInstance(application).catatanDao(),
        pengaturan = PengaturanDataStore(application)
    )

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    private var namaInputSudahDisiapkan = false

    init {
        viewModelScope.launch {
            combine(
                repository.catatan,
                repository.namaPengguna,
                repository.tampilkanIsi
            ) { daftar, nama, tampilkan ->
                Triple(daftar, nama, tampilkan)
            }.collect { (daftar, nama, tampilkan) ->
                _uiState.update { state ->
                    val namaInput = if (namaInputSudahDisiapkan) state.namaInput else nama
                    namaInputSudahDisiapkan = true
                    state.copy(
                        daftar = daftar,
                        namaTersimpan = nama,
                        namaInput = namaInput,
                        tampilkanIsi = tampilkan,
                        sedangMemuat = false
                    )
                }
            }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.JudulBerubah ->
                _uiState.update { it.copy(judulInput = event.nilai, pesan = null) }
            is CatatanEvent.IsiBerubah ->
                _uiState.update { it.copy(isiInput = event.nilai, pesan = null) }
            CatatanEvent.Simpan -> simpan()
            is CatatanEvent.Hapus -> hapus(event.id)
            is CatatanEvent.MulaiUbah -> _uiState.update {
                it.copy(
                    catatanYangDiedit = event.catatan,
                    judulInput = event.catatan.judul,
                    isiInput = event.catatan.isi,
                    pesan = null
                )
            }
            CatatanEvent.BatalUbah -> bersihkanForm()
            is CatatanEvent.NamaBerubah ->
                _uiState.update { it.copy(namaInput = event.nilai) }
            CatatanEvent.SimpanNama -> simpanNama()
            is CatatanEvent.TampilkanIsiBerubah -> ubahTampilanIsi(event.nilai)
        }
    }

    private fun simpan() {
        val sekarang = _uiState.value
        if (sekarang.judulInput.isBlank()) {
            _uiState.update { it.copy(pesan = "Judul tidak boleh kosong") }
            return
        }
        val judul = sekarang.judulInput.trim()
        val isi = sekarang.isiInput.trim()
        val yangDiedit = sekarang.catatanYangDiedit

        viewModelScope.launch {
            if (yangDiedit == null) {
                repository.tambah(judul, isi)
                _uiState.update {
                    it.copy(judulInput = "", isiInput = "", pesan = "Catatan tersimpan di perangkat")
                }
            } else {
                repository.ubah(yangDiedit.copy(judul = judul, isi = isi))
                _uiState.update {
                    it.copy(
                        judulInput = "",
                        isiInput = "",
                        catatanYangDiedit = null,
                        pesan = "Catatan diperbarui"
                    )
                }
            }
        }
    }

    private fun hapus(id: Long) {
        viewModelScope.launch {
            repository.hapus(id)
            _uiState.update { state ->
                val sedangMengeditIni = state.catatanYangDiedit?.id == id
                if (sedangMengeditIni) {
                    state.copy(
                        catatanYangDiedit = null,
                        judulInput = "",
                        isiInput = "",
                        pesan = "Catatan dihapus"
                    )
                } else {
                    state.copy(pesan = "Catatan dihapus")
                }
            }
        }
    }

    private fun simpanNama() {
        val nama = _uiState.value.namaInput
        viewModelScope.launch {
            repository.simpanNama(nama)
        }
    }

    private fun ubahTampilanIsi(tampilkan: Boolean) {
        viewModelScope.launch {
            repository.simpanTampilkanIsi(tampilkan)
        }
    }

    private fun bersihkanForm() {
        _uiState.update {
            it.copy(judulInput = "", isiInput = "", catatanYangDiedit = null, pesan = null)
        }
    }
}