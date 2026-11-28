# 02 · Arsitektur

## Gambaran

```
tools/precompute (Python, dijalankan pengembang)
   data/spec/*.json ──► precompute.py ──► data/generated/*.jejak.json
                                              │
                    backend: npm run seed ◄───┘ (impor ke PostgreSQL)
                                              │
Android ◄── REST (JSON, HTTPS, JWT) ── Express.js ── PostgreSQL
   │
   └─ assets/levels/ (salinan L01, L02 untuk mode tanpa koneksi dan pengembangan awal)
```

Aplikasi tidak pernah mengeksekusi kode Python. Saat pemain menekan Jalankan, aplikasi membentuk kunci susunan lalu mencari jejaknya di cache lokal.

## Android

Kotlin, Jetpack Compose, Clean Architecture + MVVM, Hilt, Navigation Compose, Retrofit + OkHttp + Kotlinx Serialization, Room, DataStore, Rive Android runtime, Credential Manager + Google ID. Pakai versi stabil terbaru dan version catalog (`gradle/libs.versions.toml`).

Untuk Rive: pastikan versi runtime mendukung data binding (View Model), karena file Rive memakai View Model `Dragon` [cek versi minimum di dokumentasi Rive].

### Struktur paket

```
android/app/src/main/java/com/pyt/app/      [cek nama paket]
├── PytApp.kt                     @HiltAndroidApp
├── MainActivity.kt               single activity
├── data/
│   ├── local/                    Room: PytDatabase, LevelDao, JejakDao, AntreanHasilDao
│   │   └── SesiDataStore.kt      token, flag cerita pembuka sudah dilihat
│   ├── asset/                    LevelAssetSource: baca assets/levels/*.json
│   ├── network/                  AuthApi, PytApi, dto/, TokenAuthenticator
│   ├── mapper/
│   └── repository/               AuthRepositoryImpl, LevelRepositoryImpl, ProgresRepositoryImpl
├── domain/
│   ├── model/                    Bab, Level, Puzzle, Blok, Susunan, Jejak, Peristiwa, UmpanBalik, Langkah
│   ├── repository/               antarmuka
│   └── usecase/                  CariJejak, SusunLangkahPeragaan, PilihUmpanBalik, HitungRingkasan, ...
├── di/                           AppModule, NetworkModule, DatabaseModule, RepositoryModule
├── presentation/
│   ├── navigation/               NavGraph, rute
│   ├── loading/  masuk/  cerita/  peta/  misi/
│   ├── puzzle/                   PuzzleScreen, PuzzleViewModel, PetunjukSheet, HasilSheet
│   ├── peragaan/                 PanggungRive, PemutarPeragaan, RiveKontrak.kt, RiveInspector (debug)
│   ├── ringkasan/
│   └── component/                TombolTebal, BlokKode, BarisSusunan, JendelaKode, BalonUcapan, ...
└── ui/theme/                     Color.kt, Type.kt, Shape.kt, Theme.kt
```

### Prinsip

- Unidirectional data flow: Screen mengirim aksi ke ViewModel. ViewModel memanggil use case, lalu memperbarui satu `StateFlow<UiState>`.
- Domain murni Kotlin dan diuji dengan JUnit tanpa emulator.
- `PemutarPeragaan` adalah kelas domain atau presentation yang memproses daftar `Langkah` satu per satu. Ia bergantung pada antarmuka `PanggungPeragaan`, bukan langsung pada Rive. Di test, panggung diganti versi palsu yang langsung melapor selesai.
- Sumber data level: pada M1 dari `assets/levels`. Pada M5 dari server, dengan Room sebagai cache. Asset tetap jadi cadangan untuk L01 dan L02.
- Hasil level yang gagal terkirim disimpan di `AntreanHasil` (Room) lalu dikirim ulang dengan WorkManager saat daring.

### Navigasi

```
Loading ─┬─(belum masuk)─► PilihMasuk ─► MasukEmail ─┐
         │                    └─(Google)────────────┤
         │                                           ▼
         │                         (cerita belum dilihat) Cerita 1..6 ─► Misi L01
         └─(sudah masuk)──────────────────────────────────────────────► Peta
Peta ─► Misi ─► Susun ─► Peragaan ─► Benar ─► (puzzle berikutnya | Ringkasan ─► Peta)
                            └──────► Salah/Galat ─► Coba lagi (kembali ke Susun, susunan tetap)
Susun ─► Petunjuk (bottom sheet/layar) ─► kembali ke Susun
```

Susun, Peragaan, dan hasil sebaiknya satu layar `PuzzleScreen` dengan beberapa mode di `UiState` (MENYUSUN, MEMERAGAKAN, HASIL), karena panggung Rive harus tetap hidup dan tidak dimuat ulang. Hasil tampil sebagai lembar di bagian bawah.

## Backend

Node.js + Express.js, PostgreSQL lewat `pg`, `bcrypt`, `jsonwebtoken`, `google-auth-library`, Jest + Supertest. Berlapis: routes (+ middleware JWT) → controller → service → repository. Validasi input dengan zod atau sejenisnya. Detail di docs/06.

Lingkungan pengembangan: `docker-compose.yml` untuk PostgreSQL, `.env.example` untuk variabel (DATABASE_URL, JWT_SECRET, JWT_REFRESH_SECRET, GOOGLE_CLIENT_ID).

## Precompute

`tools/precompute/pelacak.py` merekam jejak dengan `sys.settrace`. `precompute.py` membangkitkan semua susunan sah dari spesifikasi, menjalankannya, menggabungkan jejak yang identik, memastikan setiap jejak punya aturan umpan balik, lalu menulis `data/generated/<id>.jejak.json`. Skrip gagal bila ada jejak tanpa umpan balik atau tidak ada susunan benar.
