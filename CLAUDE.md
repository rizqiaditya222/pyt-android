# Pyt

Aplikasi Android untuk belajar Python dasar lewat puzzle susun blok. Tokohnya naga kecil bernama Pyt. Setiap susunan pemain diperagakan oleh Pyt (animasi Rive) sesuai jejak eksekusi yang sudah di-precompute, lalu pemain mendapat umpan balik tanpa jargon.

Proyek skripsi (fokus pengembangan). Bahasa antarmuka: Indonesia.

## Isi repo

```
android/          Aplikasi Kotlin + Jetpack Compose (dibuat di M0)
backend/          REST API Express.js + PostgreSQL (dibuat di M4)
tools/precompute/ Skrip Python: pelacak jejak + generator data level
data/spec/        Spesifikasi level (sumber kebenaran, ditulis manusia)
data/generated/   Jejak hasil precompute (JANGAN diedit manual, jalankan ulang skrip)
design/screens/   Screenshot desain final per layar (acuan visual utama)
design/html/      HTML desain asli, untuk membaca ukuran, warna, dan teks persis
design/assets/    Gambar dari desain (placeholder sampai aset Rive dipakai)
design/fonts/     Nunito dan JetBrains Mono (TTF variabel, lisensi OFL)
docs/             Spesifikasi. Baca yang relevan sebelum mengerjakan fitur
```

## Dokumen wajib baca

| Mengerjakan | Baca |
| --- | --- |
| Apa pun, pertama kali | `docs/01-produk-dan-cakupan.md`, `docs/07-milestone.md` |
| Struktur kode Android atau backend | `docs/02-arsitektur.md` |
| Layar dan komponen UI | `docs/03-desain-ui.md` + screenshot di `design/screens/` |
| Animasi, Pyt, peragaan | `docs/04-kontrak-rive.md`, `docs/05-level-jejak-peragaan.md` |
| Data level, jejak, umpan balik | `docs/05-level-jejak-peragaan.md` |
| API dan basis data | `docs/06-backend-api.md` |

## Perintah

```bash
# Precompute (Python 3.11+, tanpa dependensi)
cd tools/precompute && python precompute.py ../../data/spec/L01.json ../../data/spec/L02.json ../../data/generated

# Android (dari android/). Butuh JDK 17+; di laptop ini pakai JBR Android Studio:
#   export JAVA_HOME="/d/Programs/Android Studio/jbr"
# android/local.properties (tidak di-commit) berisi sdk.dir.
# Data level dibundel otomatis ke assets/levels oleh task salinLevel, jangan disalin manual.
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lint

# Backend (dari backend/)
npm test
npm run lint
npm run dev
npm run seed      # impor data/spec + data/generated ke PostgreSQL
```

Perbarui bagian ini bila perintah berubah.

## Aturan kerja

- Kerjakan per milestone di `docs/07-milestone.md`. Mulai dengan rencana singkat, tunggu persetujuan bila ada keputusan yang belum tertulis di docs.
- Kalau docs dan desain bertentangan, ikuti urutan ini: `docs/05` untuk data dan perilaku, `design/screens` untuk tampilan. Catat konflik di `docs/CATATAN.md`, jangan diam-diam memilih.
- Penanda `[cek]`, `[isi]`, `[tentukan]` di docs berarti belum diputuskan. Jangan mengarang nilainya. Pakai konstanta di satu tempat dan tanyakan.
- Setiap logika domain (kunci susunan, pemutar peristiwa, pencocokan umpan balik, ringkasan) wajib punya unit test. Pakai data asli di `data/generated/` sebagai fixture. Seluruh susunan L01 dan L02 harus teruji.
- Selesai satu tugas: jalankan build, test, dan lint, lalu laporkan hasilnya. Jangan menyatakan selesai kalau belum dijalankan.
- Untuk UI: bandingkan hasil dengan screenshot desain. Kalau bisa, ambil screenshot dari emulator atau Compose Preview dan sebutkan perbedaannya.

## Konvensi kode

- Android: Clean Architecture (presentation, domain, data) + MVVM. Satu `UiState` per layar lewat `StateFlow`. Layar tidak memanggil repository langsung.
- Domain murni Kotlin, tanpa dependensi Android.
- Nama domain memakai istilah Indonesia yang sudah ada di docs (Susunan, Jejak, Peristiwa, UmpanBalik, Petunjuk). Istilah teknis umum tetap Inggris (Repository, ViewModel, UseCase).
- Semua teks yang tampil ke pengguna ada di `strings.xml`, kecuali teks yang berasal dari data level.
- Warna, tipografi, radius, dan bayangan hanya dari theme (`ui/theme`). Jangan menulis hex di layar.
- Animasi dari dua berkas Rive: `res/raw/story.riv` (prolog, latar peta) dan `res/raw/pyt.riv` (Pyt, menetas, panggung level, selesai). Nama artboard, input, properti, dan event hanya ada di `RiveKontrak.kt`.
- Target sentuh minimal 48dp. minSdk 24, targetSdk 36.

## Server

- Akses lewat alias SSH `pyt-server` (diatur di ~/.ssh/config laptop). Selalu pakai `ssh -o BatchMode=yes pyt-server ...` agar perintah gagal cepat bila server meminta input.
- Jangan pernah meminta, menulis, atau menyimpan kata sandi, isi `.env` server, atau kunci privat.
- Aplikasi backend ada di `/srv/pyt` dan dijalankan dengan Docker Compose.
- Deploy lewat `scripts/deploy.sh` (dibuat saat milestone deploy). Perintah yang mengubah sistem server (apt, rm di luar `/srv/pyt`, konfigurasi SSH, firewall) tidak boleh dijalankan tanpa persetujuanku.
- `sudo` meminta kata sandi dan akan gagal. Kalau butuh sudo, berhenti dan minta aku yang menjalankannya.

## Git

- Commit kecil dan deskriptif, dalam bahasa Indonesia, mis. `feat(puzzle): pemutar peristiwa untuk PE-04`.
- Jangan menambahkan atribusi apa pun di commit dan PR: tanpa `Co-Authored-By`, tanpa tautan sesi, tanpa tanda "Generated with".
- Jangan commit `.env`, `local.properties`, keystore, atau berkas kredensial.
