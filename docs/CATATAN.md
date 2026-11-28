# Catatan pengembangan

Diisi per milestone: apa yang dikerjakan, keputusan yang diambil (dan alasannya), konflik yang ditemukan, dan yang belum selesai.

## M0 · Kerangka proyek (2026-11-28)

### Dikerjakan
- Repo git (`main`), `.gitignore` dan `.gitattributes` di root. Akhir baris dinormalkan ke LF, kecuali `*.bat`.
- `android/`: satu modul `app`, Kotlin DSL, version catalog, Hilt, Navigation Compose (rute bertipe), satu layar `KosongScreen` bertema.
  - Theme di `ui/theme`: `PytWarna` (token docs/03 + tambahan dari HTML), `PytTeks` (Nunito dan JetBrains Mono variabel), `PytBentuk`, `PytBayangan`, `Modifier.bayanganTebal`.
  - Komponen pertama: `TombolTebal` (primer, aksen, lembut, putih) dengan efek tekan.
  - Task Gradle `salinLevel` menyalin `data/spec/L0{1,2}.json` dan `data/generated/L0{1,2}.jejak.json` ke `assets/levels/` di APK. `SalinLevelTest` memeriksa isinya sama persis dengan sumber.
- `backend/`: Express 5 berlapis (routes → controllers, plus middleware galat seragam `{galat:{kode,pesan}}`), `GET /kesehatan`, Jest + Supertest, ESLint flat config, `docker-compose.yml` (postgres:18), `.env.example`.

### Versi
| Komponen | Versi |
|---|---|
| Gradle wrapper | 9.9.3 |
| AGP | 9.5.3 (Kotlin bawaan AGP 9, tanpa plugin `kotlin-android`) |
| Kotlin (compose/serialization plugin) | 2.4.21 |
| KSP | 2.3.14 |
| Compose BOM | 2026.11.01 |
| core-ktx / activity-compose / lifecycle / navigation | 1.19.1 / 1.13.0 / 2.11.1 / 2.10.2 |
| Hilt / hilt-navigation-compose | 2.60.1 / 1.4.0 |
| kotlinx-serialization-json | 1.13.0 |
| compileSdk / targetSdk / minSdk | 37 / 36 / 24 |
| express / dotenv | 5.3.0 / 18.0.10 |
| jest / supertest | 30.5.2 / 7.3.2 |
| eslint / @eslint/js / globals | 9.39.5 / 9.39.5 / 17.14.0 |

### Keputusan sementara (penanda di docs)
Disetujui lewat rencana M0. Nilai yang memengaruhi kode dikumpulkan sebagai konstanta saat fiturnya dibuat (M1/M2).

| Penanda | Nilai sementara |
|---|---|
| nama paket (02) | `com.pyt.app` |
| label level tanpa data (01) | "Segera" |
| peragaan mulai < ? ms (01) | 500 ms, diukur di M6 |
| Loading `full`/`head` (03) | `full`. M2 memakai PNG |
| jangkar balon (03, 04) | koordinat relatif panggung, diukur dari Peragaan.png, konstanta `JangkarBalon` |
| mundur antar bagian cerita (04) | dinonaktifkan. Back sistem di cerita tidak berbuat apa-apa |
| arah peta (04) | `chapter1` di atas, `chapter4` di bawah (PetaPenuh.png) |
| token kode di teks (05) | backtick eksplisit di `data/spec` (dikerjakan di M1/M2, lihat K1) |
| `bicara` (05) | fase 1 tanpa gerak mulut |
| putaran PE-11 (05) | 3 |
| DurasiPeragaan (05) | sorot 500, balon 1200, jeda hasil 600 ms |
| tombol lewati peragaan (05) | tidak ada di fase 1 |
| subjudul Ringkasan (05) | `adeganPenutup[0].teks` |
| mode gelap (07) | dimatikan, tema terang saja |
| versi Rive (02) | ditunda ke M3 |

### Konflik dan hal yang belum jelas
- **K1** `isi` umpan balik memuat kode yang ditampilkan mono, termasuk `NameError` yang tidak ada di blok mana pun. Diputuskan: tandai dengan backtick di data spec.
- **K2** Desain "3 soal"/"Soal 1/3" vs data satu puzzle: ikuti data (docs/01). Bilah progres = puzzle selesai / jumlah puzzle.
- **K3** Chip "Yang kamu pelajari" di Ringkasan berbeda dari data (`perintahBaru` + `konsep`): ikuti data.
- **K4** Chip keluaran print di Benar.png memakai kutip (`"Pyt"`): chip keluaran berkutip, chip variabel tanpa kutip (`nama = Pyt`).
- **K5** Arti telur "0/3": sementara = level selesai di bab aktif / 3. Perlu konfirmasi pemilik proyek.
- **K6** Peragaan.png menampilkan Pyt bingung saat berjalan: ikuti docs/04 (`neutral`).
- **K7** `nama ="Pyt"` di Main.png adalah salah ketik desain: ikuti data.
- **K8** Teks Cerita 1–6 diambil dari HTML desain ke `strings.xml`.
- **K9** docs/07 menyebut `src/main/assets/levels/`. Salinan dibuat di direktori build yang didaftarkan sebagai sumber assets, supaya tidak ada salinan basi di git. Isi APK tetap `assets/levels/`.

### Lingkungan dan temuan
- JDK yang dipakai: JBR Android Studio 2026.2.1 (JDK 25), karena itu Gradle ≥ 9.1. Studio ini mendukung AGP 9.5.
- Python laptop 3.10.0, sementara CLAUDE.md menulis 3.11+. `precompute.py` tetap jalan di 3.10, dan isi JSON hasilnya identik dengan `data/generated`. Di Windows skrip menulis akhir baris CRLF. Git menormalkannya ke LF lewat `.gitattributes`.
- Docker tidak terpasang, tapi PostgreSQL 18 lokal ada. Pilihan basis data uji diputuskan di M4.
- Node 20.18: ESLint 10 butuh Node ≥ 20.19, jadi dipakai ESLint 9.39.5 (sudah tidak didukung). Saran: naikkan Node ke LTS 22/24, lalu pindah ke ESLint 10.
- `npm audit`: 18 kerentanan moderat, semuanya transitif lewat Jest (glob, minimatch). Hanya dependensi dev, tidak ikut produksi.
- Font variabel: `FontVariation` baru berlaku di API 26+. Di API 24–25 semua berat Nunito tampil dengan berat bawaan berkas. Diuji di M6. Bila terlalu tipis, tambahkan TTF statis untuk API < 26.
- Ikon launcher masih vektor sementara.

- compileSdk dinaikkan ke 37.2 (`release(37) { minorApiLevel = 2 }`) karena Compose 1.13 menolak compile terhadap android-37.0. AGP mengunduh platform 37.2 ke SDK lokal. targetSdk tetap 36.

### Hasil verifikasi
| Perintah | Hasil |
|---|---|
| `./gradlew assembleDebug` | lulus. APK berisi `assets/levels/` (4 berkas), `res/font/` (2 font) |
| `./gradlew testDebugUnitTest` | lulus, `SalinLevelTest` 3/3 |
| `./gradlew lint` | 0 galat, 1 peringatan `OldTargetApi` (targetSdk 36 disengaja sesuai CLAUDE.md) |
| `npm test` | lulus, 3/3 |
| `npm run lint` | bersih |
| precompute di Python 3.10 | isi identik dengan `data/generated` |

| Jalan di perangkat | Infinix X6880 (Android 15 / API 35) lewat USB: terpasang, terbuka tanpa crash (cold start 3,4 s, debug build). Layar kosong bertema tampil: latar `latarLangit`, judul Nunito Black, tombol primer dengan bayangan padat 5 dp |

### Belum
- Emulator `Medium_Phone_API_37.0` gagal start: drive C: hanya punya 5,3 GB kosong, sedangkan partisi userdata AVD butuh 12 GB. Untuk sekarang pengujian memakai Infinix lewat USB. Uji API 24 (M6) butuh emulator, jadi kosongkan C: atau pindahkan `ANDROID_AVD_HOME` ke D:.
- Commit M0 menunggu perintah.

## M1 · Inti domain (2026-11-28)

### Dikerjakan
- Model domain murni Kotlin (`domain/model`): `Level`, `Puzzle`, `Blok`, `UmpanBalik`, `Susunan`, `Jejak`, `Peristiwa`, `Langkah`, `KeadaanPeragaan`, `Percobaan`, `Ringkasan`, `pecahTeksBerkode`.
- `Susunan.kunci()`: format sama persis dengan `precompute.py` (`<kunci blok>:<indent>[:<token>]`, digabung `|`).
- Use case: `CariJejak`, `SusunLangkahPeragaan` (+ `reprKeTeks`), `PilihUmpanBalik` (ganti `{baris}`), `HitungRingkasan`.
- `PemutarPeragaan` + antarmuka `PanggungPeragaan` + `DurasiPeragaan` (500/1200/600 ms sementara).
- Data: `LevelJsonParser` (kotlinx.serialization), `LevelAssetSource`, `LevelRepositoryImpl` (cache memori), `RepositoryModule` (Hilt).

### Test (32, semua lulus)
Fixture langsung dari `data/spec` dan `data/generated`, bukan salinan.
- `SusunanKunciTest`: ke-18 kunci terbentuk ulang dari blok sungguhan, dan himpunan kunci hasil permutasi Kotlin sama dengan berkas jejak. Blok kembar ditukar menghasilkan kunci sama. Format rumpang/indent juga diuji.
- `CariJejakTest`: ke-18 susunan menemukan jejak yang benar. Kunci tak dikenal menghasilkan `TidakDitemukan` tanpa crash.
- `SusunLangkahPeragaanTest`: langkah ke-18 susunan dibandingkan dengan harapan tulis tangan (L01 dari tabel docs/05, L02 dari jejak), plus repr Python, GALAT_AWAL, dan PE-11 sintetis.
- `PilihUmpanBalikTest`: judul, label, ekspresi, dan baris penyebab ke-18 susunan.
- `PemutarPeragaanTest`: keadaan akhir ke-18 susunan dengan panggung palsu. Linimasa L01 Benar dicocokkan dengan Peragaan.png dan Benar.png (waktu virtual 2800 ms).
- `HitungRingkasanTest`, `TeksBerkodeTest`, `LevelJsonParserTest`.
- Uji mutasi: menukar urutan bagian kunci membuat 6 test gagal, jadi test benar-benar mengunci format precompute.

### Perubahan data dan skrip
- `data/spec/L01.json`, `L02.json`: kode di `isi`, `petunjuk`, dan `kesalahan` ditandai backtick (keputusan K1). Precompute dijalankan ulang. Statistik tetap (6/5/1, 12/7/1) dan `data/generated` tidak berubah, karena jejak hanya menyimpan indeks umpan balik.
- `tools/precompute/precompute.py`: berkas jejak ditulis dengan akhir baris LF di semua OS. Sebelumnya di Windows tertulis CRLF, sehingga setiap kali dijalankan berkas tampak berubah di git.

### Keputusan
- `PUTARAN_TIDAK_BERHENTI = 3`. Satu putaran dihitung saat baris berikutnya ≤ baris sebelumnya (lompat mundur).
- Ekspresi `neutral` saat menyusun/peragaan diatur ViewModel (M2), bukan pemutar, agar nama Rive tidak masuk domain.
- `Percobaan.waktuMs` memakai epoch milidetik karena `java.time` butuh desugaring di API 24.
- Penanda baris akhir: SALAH → `PENYEBAB`, GALAT/GALAT_AWAL → `BERHENTI`, BENAR/BATAS_LANGKAH → tanpa tanda.

### Temuan untuk diputuskan
- **K12 Umpan balik L02 `b3|b1|b2|b2`** (raung → cicit → print → print): keluarannya `cicit, cicit`, sama dengan `b1|b2|b2|b3`, jadi mendapat aturan "Pyt bercicit dua kali" dengan label "Mengganti nilai setelah nilainya dipakai". Padahal kesalahannya urutan penugasan terbalik. `cocok` di precompute hanya bisa melihat hasil, galat, dan keluaran, jadi kedua susunan ini tidak bisa dibedakan. Pilihan: (a) biarkan, (b) ubah teks aturan agar netral untuk kedua kasus, atau (c) tambah kriteria `cocok` baru (mis. urutan peristiwa). Perlu keputusan pemilik konten.
- **K13 Token merah di baris penyebab** (Salah.png: `"nama"`, Galat.png: `nama`): jejak tidak menyimpan token mana yang salah. NameError hanya mencatat jenis galat, bukan nama variabelnya. Untuk M2, usulan: Galat menyorot nama dari pesan galat (perlu `pelacak.py` mencatat nama variabel), dan Salah menyorot literal string pengecoh. Perlu keputusan sebelum M2.

### Belum
- `story.riv` dan `pyt.riv` sudah ada di `res/raw` (di-stage pemilik proyek, ikut commit M1). Lint: belum dipakai sampai M3.
