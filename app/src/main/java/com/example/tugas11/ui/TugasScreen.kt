package com.example.tugas11.ui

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
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tugas11.data.Tugas
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TugasScreen(viewModel: TugasViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TugasContent(state = state, onEvent = viewModel::onEvent)
}

@Composable
fun TugasContent(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Daftar Tugas Kuliah", style = MaterialTheme.typography.headlineSmall)

        KartuPengaturan(state = state, onEvent = onEvent)
        FormTugas(state = state, onEvent = onEvent)

        state.pesan?.let { pesan ->
            val error = pesan.contains("wajib", ignoreCase = true)
            Text(
                text = pesan,
                color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider()
        Text(
            if (state.sedangMemuat) "Memuat..."
            else "Jumlah Tugas Belum Selesai: ${state.jumlahBelumSelesai}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        DaftarTugas(state = state, onEvent = onEvent)
    }
}

@Composable
private fun KartuPengaturan(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val nama = state.namaMahasiswaTersimpan.ifBlank { "belum diatur" }
            Text("Nama Mahasiswa: $nama", fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = state.namaMahasiswaInput,
                onValueChange = { onEvent(TugasEvent.NamaMahasiswaBerubah(it)) },
                label = { Text("Nama Mahasiswa") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onEvent(TugasEvent.SimpanNamaMahasiswa) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Nama Mahasiswa")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filter: Hanya Belum Selesai", modifier = Modifier.weight(1f))
                Switch(
                    checked = state.hanyaBelumSelesai,
                    onCheckedChange = { onEvent(TugasEvent.HanyaBelumSelesaiBerubah(it)) }
                )
            }
        }
    }
}

@Composable
private fun FormTugas(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (state.sedangMengedit) "Ubah Tugas Kuliah" else "Tambah Tugas Baru",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = state.namaTugasInput,
            onValueChange = { onEvent(TugasEvent.NamaTugasBerubah(it)) },
            label = { Text("Nama Tugas") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = state.mataKuliahInput,
            onValueChange = { onEvent(TugasEvent.MataKuliahBerubah(it)) },
            label = { Text("Mata Kuliah") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onEvent(TugasEvent.Simpan) },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (state.sedangMengedit) "Perbarui" else "Simpan")
            }
            if (state.sedangMengedit) {
                TextButton(onClick = { onEvent(TugasEvent.BatalUbah) }) {
                    Text("Batal")
                }
            }
        }
    }
}

@Composable
private fun DaftarTugas(
    state: TugasUiState,
    onEvent: (TugasEvent) -> Unit
) {
    when {
        state.sedangMemuat -> CircularProgressIndicator()
        state.daftar.isEmpty() -> Text("Tidak ada tugas.")
        else -> state.daftar.forEach { tugas ->
            KartuTugas(tugas = tugas, onEvent = onEvent)
        }
    }
}

@Composable
private fun KartuTugas(
    tugas: Tugas,
    onEvent: (TugasEvent) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tugas.selesai,
                onCheckedChange = { onEvent(TugasEvent.ToggleSelesai(tugas)) }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tugas.nama,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (tugas.selesai) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "Mata Kuliah: ${tugas.mataKuliah}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = formatWaktu(tugas.dibuatPada),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                TextButton(onClick = { onEvent(TugasEvent.MulaiUbah(tugas)) }) {
                    Text("Ubah")
                }
                TextButton(onClick = { onEvent(TugasEvent.Hapus(tugas.id)) }) {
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
