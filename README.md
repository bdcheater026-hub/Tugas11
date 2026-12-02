# Tugas 11: Aplikasi Daftar Tugas Kuliah (Android Studio - Room & DataStore)

Aplikasi Android ini dibangun menggunakan **Jetpack Compose**, **Room Database (SQLite)**, **DataStore Preferences**, **Kotlin Coroutines / Flow**, dan **Architecture Component (MVVM + Repository Pattern)**.

---

## 📋 Daftar Isi
1. [Fitur Utama Aplikasi](#-fitur-utama-aplikasi)
2. [Struktur Proyek & Penjelasan Kode](#-struktur-proyek--penjelasan-kode)
3. [Alur Arsitektur & Pemanggilan Data (Call Stack)](#-alur-arsitektur--pemanggilan-data-call-stack)
4. [Penjelasan 6 Poin Utama "Yang Harus Bisa Diceritakan Ulang"](#-penjelasan-6-poin-utama-yang-harus-bisa-diceritakan-ulang)
5. [Penjelasan Tampilan & Fungsi Toggle / Switch](#-penjelasan-tampilan--fungsi-toggle--switch)
6. [Panduan Mengubah Warna Tema Aplikasi](#-panduan-mengubah-warna-tema-aplikasi)
7. [Cara Menjalankan Proyek](#-cara-menjalankan-proyek)

---

## ✨ Fitur Utama Aplikasi
* **Manajemen Tugas Kuliah (CRUD Room)**:
  * Tambah tugas kuliah baru (Nama Tugas & Mata Kuliah).
  * Menandai tugas sebagai selesai/belum selesai via Checkbox.
  * Mengubah (*edit*) dan menghapus (*delete*) tugas.
  * Menampilkan tanggal & waktu pembuatan tugas berformat (contoh: `02 Des 2026, 18:41`).
* **Penyimpanan Pengaturan (DataStore Preferences)**:
  * Simpan Nama Mahasiswa persisten di DataStore.
  * Filter saklar (*Switch*) "Hanya Belum Selesai" menggunakan **`flatMapLatest`** di SQL murni.
  * Menampilkan hitungan reaktif jumlah tugas yang belum selesai via `COUNT(*)`.

---

## 📁 Struktur Proyek & Penjelasan Kode

```
app/src/main/java/com/example/tugas11/
├── MainActivity.kt                      # Host Activity
├── data/
│   ├── Tugas.kt                         # Room Entity (Tabel "tugas")
│   ├── TugasDao.kt                      # Room DAO (Query SQL Murni)
│   ├── TugasDatabase.kt                 # Database Room Singleton ("tugas_kuliah.db")
│   ├── PengaturanDataStore.kt           # DataStore Preferences ("pengaturan_tugas")
│   └── TugasRepository.kt               # Repository dengan flatMapLatest
└── ui/
    ├── TugasEvent.kt                    # Event UI (Sealed Interface)
    ├── TugasUiState.kt                  # State Tampilan Layar
    ├── TugasViewModel.kt                # ViewModel Pengelola State
    ├── TugasScreen.kt                   # UI Jetpack Compose
    └── theme/
        ├── Color.kt                     # Definisi Kode Warna HEX
        ├── Theme.kt                     # Pengaturan Tema Material 3
        └── Type.kt                      # Tipografi Aplikasi
```

---

### 1. `data/Tugas.kt` (Entity Room)
```kotlin
package com.example.tugas11.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "tugas")
data class Tugas(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nama: String,
    @ColumnInfo(name = "mata_kuliah")
    val mataKuliah: String,
    val selesai: Boolean = false,
    @ColumnInfo(name = "dibuat_pada")
    val dibuatPada: String = formatWaktuSekarang()
)

fun formatWaktuSekarang(): String {
    val pemformat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return pemformat.format(Date())
}
```
* **Fungsi**: Mendefinisikan struktur tabel SQLite `tugas`. Kolom `dibuat_pada` menyimpan teks tanggal & waktu langsung.

---

### 2. `data/TugasDao.kt` (DAO - Data Access Object)
```kotlin
package com.example.tugas11.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TugasDao {
    @Query("SELECT * FROM tugas ORDER BY id DESC")
    fun amatiSemua(): Flow<List<Tugas>>

    @Query("SELECT * FROM tugas WHERE selesai = 0 ORDER BY id DESC")
    fun amatiBelumSelesai(): Flow<List<Tugas>>

    @Query("SELECT COUNT(*) FROM tugas WHERE selesai = 0")
    fun amatiJumlahBelumSelesai(): Flow<Int>

    @Query("SELECT * FROM tugas WHERE id = :id")
    suspend fun cariById(id: Long): Tugas?

    @Insert
    suspend fun sisipkan(tugas: Tugas): Long

    @Update
    suspend fun perbarui(tugas: Tugas)

    @Delete
    suspend fun hapus(tugas: Tugas)

    @Query("DELETE FROM tugas WHERE id = :id")
    suspend fun hapusById(id: Long)
}
```
* **Fungsi**: Kumpulan perintah SQL murni. Query `WHERE selesai = 0` digunakan untuk menyaring tugas belum selesai secara langsung di tingkat database.

---

### 3. `data/TugasDatabase.kt` (Database Room)
```kotlin
package com.example.tugas11.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Tugas::class], version = 1, exportSchema = false)
abstract class TugasDatabase : RoomDatabase() {
    abstract fun tugasDao(): TugasDao

    companion object {
        @Volatile private var INSTANCE: TugasDatabase? = null

        fun getInstance(context: Context): TugasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TugasDatabase::class.java,
                    "tugas_kuliah.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
```
* **Fungsi**: Membuka koneksi file SQLite `tugas_kuliah.db` secara tunggal (Singleton).

---

### 4. `data/PengaturanDataStore.kt` (DataStore Preferences)
```kotlin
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
```
* **Fungsi**: Menyimpan preferensi nama mahasiswa dan status saklar filter agar tetap tersimpan saat aplikasi ditutup.

---

### 5. `data/TugasRepository.kt` (Repository dengan `flatMapLatest`)
```kotlin
package com.example.tugas11.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

class TugasRepository(
    private val dao: TugasDao,
    private val pengaturan: PengaturanDataStore
) {
    val namaPengguna: Flow<String> = pengaturan.namaPengguna
    val hanyaBelumSelesai: Flow<Boolean> = pengaturan.hanyaBelumSelesai
    val jumlahBelumSelesai: Flow<Int> = dao.amatiJumlahBelumSelesai()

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
```
* **Fungsi**: Mengatur aliran data dengan **`flatMapLatest`**. Ketika saklar filter di DataStore berubah, `flatMapLatest` secara otomatis beralih memicu query `dao.amatiBelumSelesai()` atau `dao.amatiSemua()`.

---

## 🔄 Alur Arsitektur & Pemanggilan Data (Call Stack)

```
[ Pengguna berinteraksi di UI (TugasScreen.kt) ]
                       │
             1. Mengirim TugasEvent
                       ▼
            [ TugasViewModel.onEvent() ]
                       │
       2. Memanggil Suspend / Flow Function
                       ▼
              [ TugasRepository ]
            ┌──────────┴──────────┐
            ▼                     ▼
   [ PengaturanDataStore ]   [ TugasDao ]
   (DataStore Preferences)   (Room SQLite)
            └──────────┬──────────┘
                       │
 3. flatMapLatest & combine Aliran Flow
                       ▼
         [ StateFlow<TugasUiState> ]
                       │
       4. Merender Ulang Tampilan UI
                       ▼
       [ UI Layar HP Pengguna Ter-update ]
```

---

## 💡 Penjelasan 6 Poin Utama "Yang Harus Bisa Diceritakan Ulang"

1. **ViewModel Tahan Rotasi. ViewModel Tidak Tahan Proses yang Dimatikan.**
   * `TugasViewModel` tahan terhadap perubahan konfigurasi (*rotation screen*). Saat HP diputar, Activity direkonstruksi tetapi `TugasViewModel` tetap hidup sehingga data di `TextField` dan state UI tidak hilang.
   * Jika sistem Android mematikan proses karena kehabisan RAM (*process death*), ViewModel akan terhapus. Namun data tugas kita tetap aman karena tersimpan persisten di SQLite Room (`tugas_kuliah.db`) dan DataStore (`pengaturan_tugas`).

2. **Banyak Baris yang di-CRUD Masuk Room. Sedikit Pengaturan Masuk DataStore.**
   * **Room**: Menyimpan data berstruktur dan berjumlah banyak yang di-CRUD (tabel `tugas`).
   * **DataStore**: Menyimpan preferensi ringan pasangan *key-value* (`nama_pengguna` & `hanya_belum_selesai`).

3. **Entity Adalah Tabel. DAO Adalah SQL. Database Adalah File yang Dijaga Satu.**
   * **Entity (`Tugas.kt`)**: Pemetaan tabel SQLite `@Entity(tableName = "tugas")`.
   * **DAO (`TugasDao.kt`)**: Kumpulan perintah SQL murni (`@Query`, `@Insert`, `@Update`, `@Delete`).
   * **Database (`TugasDatabase.kt`)**: File SQLite tunggal (`tugas_kuliah.db`) menggunakan pola **Singleton** agar tidak terjadi bentrokan koneksi.

4. **Daftar Diamati sebagai Flow. Simpan, Ubah, dan Hapus Adalah Suspend.**
   * **Flow**: Pemantauan daftar tugas dilakukan secara asinkron reaktif lewat `Flow<List<Tugas>>`. Begitu data SQLite berubah, Room otomatis mengirimkan daftar terbaru ke UI tanpa *refresh* manual.
   * **Suspend**: Fungsi pembaruan data (`sisipkan`, `perbarui`, `hapusById`) bersifat `suspend` dan dijalankan di luar *Main Thread* agar UI tidak patah-patah (*lag*).

5. **Repository Adalah Satu-Satunya Pintu yang Dikenali ViewModel.**
   * ViewModel tidak memanggil DAO atau DataStore secara langsung. ViewModel hanya memanggil `TugasRepository` yang menyatukan seluruh aliran data menggunakan **`flatMapLatest`**.

6. **UI Tetap Buta terhadap SQL. Event Naik, State Turun (Unidirectional Data Flow / UDF).**
   * **UI Buta terhadap SQL**: `TugasScreen.kt` tidak memiliki query SQL.
   * **Event Naik**: Pengguna menekan tombol/checkbox $\rightarrow$ UI mengirim `TugasEvent` naik ke ViewModel.
   * **State Turun**: ViewModel mengolah event $\rightarrow$ Menurunkan `TugasUiState` terbaru ke UI untuk digambar kembali.

---

## 🎛️ Penjelasan Tampilan & Fungsi Toggle / Switch

### 1. Switch Filter (`Filter: Hanya Belum Selesai`)
* **Fungsi**: Mengubah status simpanan boolean di DataStore (`hanya_belum_selesai`).
* **Alur**: Saat di-switch ON $\rightarrow$ DataStore menyimpan `true` $\rightarrow$ `flatMapLatest` di Repository beralih mengeksekusi `dao.amatiBelumSelesai()` (SQL `WHERE selesai = 0`) $\rightarrow$ UI hanya menampilkan tugas yang belum dikerjakan.

### 2. Checkbox pada Kartu Tugas
* **Fungsi**: Mengubah status kolom `selesai` pada baris tugas di SQLite (0 menjadi 1 atau sebaliknya).
* **Alur**: Di-check $\rightarrow$ Mengirim `TugasEvent.ToggleSelesai` $\rightarrow$ DAO mengeksekusi `@Update` $\rightarrow$ Angka hitungan tugas belum selesai (`COUNT(*)`) berkurang secara reaktif.

---

## 🎨 Panduan Mengubah Warna Tema Aplikasi

Warna tema diatur di folder **`app/src/main/java/com/example/tugas11/ui/theme/`**:

1. **`ui/theme/Color.kt`** (Mendefinisikan kode warna HEX):
```kotlin
package com.example.tugas11.ui.theme

import androidx.compose.ui.graphics.Color

val Teal40 = Color(0xFF0F766E)    // Warna Utama (Primary)
val Amber40 = Color(0xFFB45309)   // Warna Aksesori (Secondary)
```

2. **`ui/theme/Theme.kt`** (Memasangkan warna ke Material 3):
```kotlin
private val LightColorScheme = lightColorScheme(
    primary = Teal40,               // Warna tombol utama & header
    onPrimary = Color.White,
    background = Color(0xFFF4F7FB),  // Warna latar belakang layar
    surface = Color.White            // Warna latar belakang kartu
)
```
> **Cara Mengubah**: Cukup ubah kode HEX `Color(0xFF......)` di `Color.kt` atau `Theme.kt` (contoh: ubah `0xFF0F766E` menjadi warna Biru `0xFF1D4ED8`), maka seluruh tombol dan header aplikasi akan berubah secara otomatis.

---

## 🚀 Cara Menjalankan Proyek

1. Buka folder proyek di **Android Studio**.
2. Pastikan koneksi internet aktif untuk download dependensi Gradle.
3. Hubungkan HP Android atau aktifkan Emulator.
4. Klik tombol **Run 'app'** (tombol hijau ▶️ di bagian atas Android Studio).
