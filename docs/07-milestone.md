# 07 · Milestone

Satu milestone per sesi Claude Code bila memungkinkan. Setiap milestone diakhiri dengan build + test + lint hijau, commit, dan catatan singkat di `docs/CATATAN.md` (apa yang dikerjakan, keputusan yang diambil, yang belum).

## M0 · Kerangka proyek

- `android/`: proyek Compose satu modul `app`, Kotlin DSL, version catalog, Hilt, Navigation Compose, minSdk 24, targetSdk 36. Tema dari docs/03 (warna, font dari `design/fonts`, bentuk, `Modifier.bayanganTebal`).
- `backend/`: Express + struktur berlapis, Jest, ESLint, `docker-compose.yml` PostgreSQL, `.env.example`.
- `.gitignore` untuk keduanya.
- Salin `data/spec/L01.json`, `L02.json`, dan berkas jejaknya ke `android/app/src/main/assets/levels/` lewat task Gradle atau skrip, jangan disalin manual.

Selesai bila: `./gradlew assembleDebug` dan `npm test` lulus, aplikasi terbuka dan menampilkan layar kosong bertema.

## M1 · Inti domain (tanpa UI)

- Model domain dan pembaca level dari assets.
- `Susunan.kunci()` sesuai docs/05.
- `CariJejak`, `SusunLangkahPeragaan`, `PemutarPeragaan` (dengan `PanggungPeragaan` palsu), `HitungRingkasan`.
- Unit test berbasis data: untuk setiap kunci di `L01.jejak.json` dan `L02.jejak.json`, bentuk susunan dari blok, pastikan kuncinya sama, jejaknya ditemukan, langkahnya benar, dan umpan baliknya sesuai.

Selesai bila: semua 18 susunan L01 dan L02 teruji dan lulus.

## M2 · Layar dan komponen

- Komponen di docs/03, masing-masing dengan `@Preview`.
- Layar: Loading, PilihMasuk, MasukEmail (UI saja), Cerita 1–6, Peta, Misi, Puzzle (susun, peragaan, hasil), Petunjuk, Ringkasan.
- Panggung sementara: gambar PNG dari `design/assets` di atas latar gradien. Akan diganti Rive di M3.
- Alur bermain L01 dan L02 sudah jalan penuh secara lokal dengan data assets.

Selesai bila: setiap layar dibandingkan dengan screenshot desain, perbedaannya dicatat, dan L01 serta L02 bisa diselesaikan dari Peta sampai Ringkasan.

## M3 · Rive

- `RiveInspector` (debug) dan pencatatan nama final ke docs/04.
- `RiveKontrak.kt`, `PanggungRive` yang mengimplementasikan `PanggungPeragaan`.
- Ganti semua PNG sementara dengan Rive: Loading (`full`), Cerita 1–6 (`prolog1`, `prolog2`, `hatch`), Peta (`chapter1`–`4`, `cloud`), Puzzle L01–L02 (`level1`), Ringkasan (`finish`).

Selesai bila: semua ekspresi tampil sesuai hasil untuk ke-18 susunan L01 dan L02, prolog berjalan berurutan tanpa memuat ulang `prolog2`, peta tetap lancar digulir di API 24, dan berkas Rive yang tidak lengkap tidak menyebabkan crash.

## M4 · Backend

- Migrasi, seed, endpoint di docs/06, middleware JWT, rate limit.
- Test Supertest sesuai daftar di docs/06.

Selesai bila: `npm test` lulus dan `npm run seed` mengimpor L01 dan L02.

## M5 · Menyambungkan aplikasi ke backend

- Retrofit, DTO, mapper, TokenAuthenticator, DataStore untuk token.
- Masuk dengan email dan Google (Credential Manager).
- Peta dari server, level dan jejak di-cache di Room, assets sebagai cadangan.
- Kirim hasil, antrean hasil dengan WorkManager saat luring.

Selesai bila: pengguna baru bisa masuk, menyelesaikan L01, L02 terbuka di peta, dan progres bertahan setelah aplikasi dipasang ulang dan masuk lagi.

## M6 · Rapikan

- Aksesibilitas (target sentuh, contentDescription, font scale 1.3), mode gelap dimatikan atau dirancang [tentukan].
- Uji di API 24 dan API terbaru.
- Ukur waktu dari Jalankan sampai peragaan mulai (KNF-03).
- Perbarui `docs/CATATAN.md` dan tabel ketertelusuran KF ke modul kode.

