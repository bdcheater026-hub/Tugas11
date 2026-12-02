package com.example.tugas11.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pengaturanDataStore by preferencesDataStore(name = "pengaturan_tugas")

private object KunciPengaturan {
    val NAMA_PENGGUNA = stringPreferencesKey("nama_pengguna")
    val HANYA_BELUM_SELESAI = booleanPreferencesKey("hanya_belum_selesai")
}

/**
 * Menyimpan preferensi nama mahasiswa dan saklar filter "Hanya Belum Selesai".
 */
class PengaturanDataStore(private val context: Context) {
    val namaPengguna: Flow<String> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.NAMA_PENGGUNA] ?: ""
    }

    val hanyaBelumSelesai: Flow<Boolean> = context.pengaturanDataStore.data.map { preferensi ->
        preferensi[KunciPengaturan.HANYA_BELUM_SELESAI] ?: false
    }

    suspend fun simpanNama(nama: String) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.NAMA_PENGGUNA] = nama.trim()
        }
    }

    suspend fun simpanHanyaBelumSelesai(hanyaBelumSelesai: Boolean) {
        context.pengaturanDataStore.edit { preferensi ->
            preferensi[KunciPengaturan.HANYA_BELUM_SELESAI] = hanyaBelumSelesai
        }
    }
}
