package com.example.pertemuan11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pertemuan11.data.Catatan
import com.example.pertemuan11.ui.theme.Pertemuan11Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Layar hanya membaca state dan mengirim event.
 * Preview yang aman adalah [CatatanContent], karena [CatatanScreen] membuka database.
 */
@Composable
fun CatatanScreen(viewModel: CatatanViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CatatanContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Catatan Kuliah", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Catatan disimpan di Room. Nama dan saklar disimpan di DataStore. Keduanya tetap ada setelah aplikasi ditutup.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        KartuPengaturan(state = state, onEvent = onEvent)
        FormCatatan(state = state, onEvent = onEvent)

        state.pesan?.let { pesan ->
            val gagal = pesan.contains("kosong", ignoreCase = true)
            Text(
                text = pesan,
                color = if (gagal) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider()
        Text(
            if (state.sedangMemuat) "Memuat..." else "${state.daftar.size} catatan di perangkat",
            style = MaterialTheme.typography.titleMedium
        )
        DaftarCatatan(state = state, onEvent = onEvent)
    }
}

@Composable
private fun KartuPengaturan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val nama = state.namaTersimpan.ifBlank { "belum diatur" }
            Text("Nama tersimpan: $nama", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = state.namaInput,
                onValueChange = { onEvent(CatatanEvent.NamaBerubah(it)) },
                label = { Text("Nama mahasiswa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onEvent(CatatanEvent.SimpanNama) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan nama")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tampilkan isi catatan", modifier = Modifier.weight(1f))
                Switch(
                    checked = state.tampilkanIsi,
                    onCheckedChange = { onEvent(CatatanEvent.TampilkanIsiBerubah(it)) }
                )
            }
        }
    }
}

@Composable
private fun FormCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (state.sedangMengedit) "Mengubah catatan" else "Catatan baru",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = state.judulInput,
            onValueChange = { onEvent(CatatanEvent.JudulBerubah(it)) },
            label = { Text("Judul") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = state.isiInput,
            onValueChange = { onEvent(CatatanEvent.IsiBerubah(it)) },
            label = { Text("Isi catatan") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onEvent(CatatanEvent.Simpan) },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (state.sedangMengedit) "Perbarui" else "Simpan")
            }
            if (state.sedangMengedit) {
                TextButton(onClick = { onEvent(CatatanEvent.BatalUbah) }) {
                    Text("Batal")
                }
            }
        }
    }
}

@Composable
private fun DaftarCatatan(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator()
        state.daftar.isEmpty() -> Text("Belum ada catatan. Simpan satu, lalu tutup aplikasinya.")
        else -> state.daftar.forEach { catatan ->
            KartuCatatan(
                catatan = catatan,
                tampilkanIsi = state.tampilkanIsi,
                onEvent = onEvent
            )
        }
    }
}

@Composable
private fun KartuCatatan(
    catatan: Catatan,
    tampilkanIsi: Boolean,
    onEvent: (CatatanEvent) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(catatan.judul, fontWeight = FontWeight.SemiBold)
            Text(
                formatWaktu(catatan.dibuatPada),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (tampilkanIsi && catatan.isi.isNotBlank()) {
                Text(catatan.isi, modifier = Modifier.padding(top = 4.dp))
            }
            Row {
                TextButton(onClick = { onEvent(CatatanEvent.MulaiUbah(catatan)) }) {
                    Text("Ubah")
                }
                TextButton(onClick = { onEvent(CatatanEvent.Hapus(catatan.id)) }) {
                    Text("Hapus")
                }
            }
        }
    }
}

private fun formatWaktu(epochMillis: Long): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date(epochMillis))
}

@Preview(showBackground = true, name = "Ada catatan")
@Composable
private fun CatatanContentPreview() {
    Pertemuan11Theme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                namaTersimpan = "Fauzan",
                namaInput = "Fauzan",
                daftar = listOf(
                    Catatan(
                        id = 1,
                        judul = "Room",
                        isi = "Entity, DAO, dan Database",
                        dibuatPada = 1_764_000_000_000
                    )
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Sedang mengubah")
@Composable
private fun CatatanEditPreview() {
    val catatan = Catatan(id = 2, judul = "DataStore", isi = "Preferensi nama", dibuatPada = 1_764_000_000_000)
    Pertemuan11Theme {
        CatatanContent(
            state = CatatanUiState(
                sedangMemuat = false,
                catatanYangDiedit = catatan,
                judulInput = catatan.judul,
                isiInput = catatan.isi,
                daftar = listOf(catatan)
            ),
            onEvent = {}
        )
    }
}