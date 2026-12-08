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

## M2 · Layar dan komponen (2026-11-28)

### Dikerjakan
- Komponen (`presentation/component`, masing-masing dengan `@Preview`): `TombolTebal` (primer, aksen, lembut, putih, kaca), `TombolBulat` (44 dp tampil, 48 dp area sentuh), `GambarSelebar`, `PytIkon` (path SVG dari desain), `BilahProgres`, `BilahAtasLevel`, `BalonUcapan`, `JendelaKode` + `ChipNilai`, `BlokKode`, `SlotKosong`, `LembarBenar`, `LembarSalah`, `KotakNarasi`, `teksBerkode`, `kodeBerwarna`.
- Layar: Loading, PilihMasuk, MasukEmail (UI + validasi), Cerita 1–6, Peta, Misi, Puzzle (susun, peragaan, hasil, petunjuk dalam satu layar), Ringkasan. Navigasi mengikuti docs/02.
- Panggung sementara `PanggungLevel`: SVG `Main.dc.html` digambar ulang dengan Canvas, ditambah PNG Pyt per ekspresi. `PanggungGambar` mengimplementasikan `PanggungPeragaan`. Nama ekspresi hanya ada di `RiveKontrak.kt`.
- Domain baru dengan test: `PapanSusun` (ketuk, seret ke baris, tukar baris, blok kembar), `SusunPeta`, `ValidasiMasuk`. Presentation: `tokenPenyebab` (heuristik K13), `PuzzleViewModel`.
- Data M2: `KatalogLokalRepository` (bab/level dari docs/01, `tersedia` = ada di assets), `ProgresMemoriRepository` dan `SesiMemoriRepository` (di memori, hilang saat aplikasi ditutup, diganti di M5).
- Tangkapan layar Compose dengan Roborazzi + Robolectric (`TangkapanLayarTest`): 390x844 dp @2x = 780x1688 px, sama dengan `design/screens`. Hasil di `android/app/build/outputs/roborazzi/`.

### Test: 64, semua lulus
- 32 test M1 tetap lulus.
- `PapanSusunTest` (6), `SusunPetaTest` (3), `ValidasiMasukTest` (3), `TokenPenyebabTest` (ke-18 susunan).
- `PuzzleViewModelTest` (4): L01 salah → coba lagi (susunan tetap) → seret → benar → Ringkasan dan L02 terbuka. L02 galat → tukar baris → benar → L03 terbuka tapi "Segera". Petunjuk bertingkat tercatat di percobaan. Aksi susun diabaikan saat peragaan.
- `TangkapanLayarTest` (15 layar).
- Lint: 0 galat. Peringatan: `OldTargetApi` (disengaja), `UnusedResources` untuk `pyt.riv`/`story.riv` (dipakai di M3). `PluralsCandidate` dimatikan karena bahasa Indonesia tidak punya bentuk jamak.

### Perbandingan dengan design/screens
| Layar | Sama | Perbedaan yang tersisa |
|---|---|---|
| Loading | Tata letak, warna, teks | Bilah progres bergerak sesuai pemuatan, bukan tetap 60% |
| PilihMasuk | Judul, dua tombol, awan, Pyt | Ikon email digambar ulang dari SVG |
| MasukEmail | Label, isian, tombol, latar | Ada tombol mata di isian sandi (tambahan aksesibilitas) dan pesan galat di bawah isian (docs/03) |
| Cerita 1–6 | Indikator 6 segmen, Lewati, kotak narasi, "Beri ia nama" | Lewati disembunyikan di bagian 6 seperti desain. Latar PNG sampai M3 |
| Peta | Kepala, node, jalur titik, label bab, kartu | Latar per bab hanya gradien. Pulau sarang, jamur, sungai, tebing, dan sinar di node aktif belum ada (menunggu `story/chapter1–4` di M3). Kartu: "1 SOAL" mengikuti data (K2). Node selesai memakai warna aktif + centang (desain belum punya) |
| Misi | Gambar, label, kartu misi, perintah baru, Mulai | Label "Level 1" tanpa "Soal 1/3" karena hanya satu soal (docs/01) |
| Main | Panggung, bilah atas, area susun, blok tersedia, Jalankan | Urutan blok tersedia diacak tetap per puzzle (lihat K14). Jalankan tampil pudar sampai semua baris terisi (docs/03). Bilah progres kosong sampai soal selesai (K2) |
| Peragaan | Jendela kode, berjalan, chip, balon | Pyt memakai ekspresi `neutral` (`pyt_berdiri`), bukan gambar penasaran di desain (K6) |
| Benar | Lembar hijau, bintang, chip berkutip | Bilah progres penuh hijau (1/1 soal) |
| Salah | Baris penyebab, token merah, lembar | Token merah tanpa sudut membulat (latar span teks) |
| Galat | Baris berhenti, baris redup, lembar | Sama dengan Salah soal token |
| Petunjuk | Lembar, pil progres, kartu terbaru kuning, tombol buka | Bilah atas tetap terlihat di balik tirai |
| Ringkasan | Kartu bab, statistik, chip, kesalahan | Subjudul dan chip mengikuti data (docs/01, K3). Kalimat telur dibentuk dari level bab yang belum selesai |

Bilah atas di semua layar memakai `statusBarsPadding` + 6 dp. Di tangkapan JVM tidak ada status bar, jadi posisinya sedikit lebih tinggi dari desain (top 50).

### Keputusan
- **K14 Urutan blok tersedia** (docs belum mengatur): diacak dengan benih dari id puzzle (selalu sama), dan tidak pernah sama dengan urutan jawaban. Konstanta ada di `PapanSusun.kosong`.
- Bilah progres soal = soal selesai / jumlah soal (K2), dengan isi minimum 4% bila tidak nol.
- Lembar petunjuk: tingkat 1 langsung terbuka saat petunjuk pertama kali diminta. "Kembali menyusun" dari lembar Salah/Galat sekaligus kembali ke mode susun.
- Pyt PNG sementara: neutral → `pyt_berdiri`, excited/roar → `pyt_bersorak`, surprised/confused → `pyt_kaget` (sesuai `_peta_blob.md`). Jangkar balon sementara di koordinat adegan (160, 100).
- Masuk dengan Google dan email belum memanggil server (M5). Keduanya hanya menandai sesi lokal agar alur bisa dicoba.
- Tombol akun di Peta belum melakukan apa pun (layar akun di luar fase 1).
- Tombol kembali sistem di cerita tidak berbuat apa-apa (keputusan M0 #6).
- Seret dan lepas: blok tersedia → baris (blok lama kembali), baris → baris (tukar), baris → area tersedia (keluarkan).

### Lingkungan
- Drive C: penuh (sekitar 100 MB tersisa). Build memakai `GRADLE_USER_HOME=D:/Project/SKRIPSI/.gradle-home`. Unduhan Robolectric dan berkas sementara test diarahkan ke `D:/Project/SKRIPSI/.test-home` lewat `PYT_TEST_HOME`, `TMP`, dan `TEMP` (lihat CLAUDE.md). Kedua folder di luar repo.

### Uji di perangkat (Infinix X6880, Android 15, 1080x2436 @440 dpi)
Dijalankan lewat `adb` (ketuk dengan uiautomator, seret dengan `input swipe`). Tidak ada crash di seluruh sesi.

| Alur | Hasil |
|---|---|
| Loading → PilihMasuk → MasukEmail | Sandi 7 karakter ditolak ("Kata sandi minimal 8 karakter."). Sandi sah masuk ke Cerita |
| Cerita 1–6 | Lanjut maju per bagian. Tombol Back sistem tidak memundurkan bagian. "Beri ia nama" → Misi L01. Tutup Misi → Peta |
| L02 penuh | Main → Misi → Mulai → ketuk 4 blok (galat baris 1, token `suara` merah, baris lain redup) → Coba lagi (susunan tetap) → seret baris 3 ke 1 (tukar) → Salah "Cicitnya tidak terdengar" → seret baris 2 ke 3 → Benar (RAUNG!, ekspresi meraung) → Ringkasan (3 percobaan, 2 kesalahan diatasi, "Selesaikan level 3 …") → Peta (2/12, telur 2/3, L03 terkunci "Segera") |
| L01 ulang | Ulangi → papan kosong → seret `nama = "Pyt"` ke baris berisi (blok lama kembali ke tersedia) → ketuk `print(nama)` → peragaan (berjalan, chip) → Benar → Ringkasan (1 percobaan, dihitung ulang) → Peta |

Catatan dari perangkat: dialog "Simpan sandi" Google Password Manager muncul setelah masuk dengan email (perilaku sistem karena isian bertipe sandi). Gambar kepala Pyt di peta (`loading_pyt.png`) punya latar kotak terang, sama seperti di desain, dan akan hilang saat diganti Rive `pyt/head`.

### Belum
- K12 (umpan balik L02 `b3|b1|b2|b2`) dan K13 (token penyebab) masih menunggu keputusan. K13 sementara memakai heuristik.
- Uji font scale 1.3 (docs/03) belum dilakukan, dijadwalkan di M6.

## M3 · Rive (2026-11-28)

### Dikerjakan
- `app.rive:rive-android:11.17.0`. `Rive.init` dipanggil di `PytApp`, karena inisialisasi otomatis lewat androidx.startup tidak berjalan (crash `UnsatisfiedLinkError`). Bila gagal, aplikasi tetap jalan dengan cadangan PNG.
- `RiveInspectorActivity` (hanya build debug, `src/debug`): laporan statis, state machine dijalankan 6 detik tanpa layar untuk menangkap event, dan pratinjau hidup dengan tombol untuk setiap input dan nilai enum. Hasilnya di docs/04 §Nama final dan `docs/rive-inspeksi/`. Nama dikonfirmasi pemilik proyek.
- `RiveKontrak.kt`: satu-satunya tempat nama berkas, artboard, state machine, input, View Model, properti, dan nilai ekspresi.
- `RiveArtboard`: pembungkus umum. Berkas dimuat sekali, ekspresi dan input diterapkan hanya saat berubah, artboard/input/properti yang tidak ada dicatat di Logcat tanpa crash, dan cadangan PNG dipakai bila berkas gagal dimuat atau di test JVM.
- `PanggungRive` (dulu `PanggungGambar`) mengimplementasikan `PanggungPeragaan`. `PanggungLevel` merender `level1`.
- Semua ilustrasi desain diganti Rive (keputusan pemilik: gambar desain hanya contoh). Rinciannya di docs/04 §Penerapan M3.
- Peta: posisi node didefinisikan ulang relatif terhadap artboard bab (390 x 419), diukur dari isi artboard di perangkat. Jalur titik-titik dibentuk otomatis melalui node. `ProgresRepository.levelBaruSelesai` menentukan ekspresi Pyt di peta.
- `showStars` (input `head`) tidak dipakai (keputusan pemilik).

### Uji di perangkat (Infinix X6880, Android 15)
| Layar | Hasil |
|---|---|
| Loading, PilihMasuk, Misi | Pyt Rive tampil (`full`/`head`) |
| Cerita 1–6 | prolog1 → prolog2 siang, hujan, tinggal satu telur, pagi (satu instance) → hatch menetas |
| Puzzle L01 | Menyusun `neutral`. Salah `surprised` dan balon "nama? Itu bukan namaku!". Galat `confused` (tanda tanya). Benar `excited` dan "Namaku Pyt!". Petunjuk tanpa Pyt dan balon |
| Ringkasan | `finish` berjalan berulang |
| Peta | 4 bab + 3 awan, label bab, node, jalur. Setelah L01 selesai Pyt `excited` di node 2, telur 1/3 |
| Logcat | Tidak ada peringatan `RiveArtboard`, tidak ada crash |

### Build, test, lint
- `assembleDebug` lulus. `testDebugUnitTest` 64/64 lulus (tangkapan JVM memakai cadangan PNG karena Robolectric tidak punya pustaka native Rive). `lint`: 0 galat, 1 peringatan `OldTargetApi` (disengaja).

### Temuan dan yang belum
- **Intro watermark "RIVE"** sekitar 0,75 detik di awal setiap artboard (latar hitam). Berasal dari berkas `.riv`, tidak diakali di kode. Perlu berkas tanpa watermark dari pemilik/pembuat Rive.
- `level1` berisi close-up Pyt (bukan Pyt kecil di sarang seperti desain). Mengikuti Rive sesuai keputusan pemilik.
- Kriteria docs/07 yang belum bisa diuji: **kelancaran gulir peta di API 24**, karena tidak ada perangkat API 24 dan emulator tidak bisa jalan (drive C: penuh). Artboard di luar layar sudah dijeda sebagai mitigasi.
- **"Berkas Rive tidak lengkap tidak crash"**: ditangani di `RiveArtboard` (`runCatching` dan cadangan), dan crash akibat pergantian artboard di inspector sudah diperbaiki. Uji dengan berkas yang sengaja rusak belum dilakukan.
- Ekspresi `roar` di Puzzle L02 hanya diverifikasi di inspector (`level1`), belum lewat alur L02 di aplikasi setelah Rive disambungkan.

### Revisi M3 (masukan pemilik proyek)
- Loading: `pyt/full` di depan awan `pyt/cloud`.
- Ringkasan: `pyt/finish` selebar layar (rasio 390 x 387), bukan kotak kecil.
- Misi: ilustrasi memakai `pyt/level1` (panggung yang sama dengan Puzzle), bukan `pyt/head`.
- Diverifikasi di Infinix. Catatan: Loading biasanya hanya tampil sekitar 0,5 detik, jadi di pemakaian normal yang terlihat hanya intro watermark "RIVE". Susunan `full` + `cloud` baru terlihat setelah intro selesai (diperiksa dengan penahan sementara 5 detik yang tidak di-commit).

## Revisi berkas Rive (2026-12-02)

Pemilik proyek memperbarui `story.riv` dan `pyt.riv` (berisi panggung level 1–12). RiveInspector dijalankan ulang di Infinix, hasilnya di docs/04 §Nama final (revisi 2026-12-02).

### Perubahan di aplikasi
- `RiveKontrak`: panggung `level1` → `level1&2`. Peta panggung untuk L01–L12, input level 3–12, properti `char` dan `activity`, nilai `Karakter`/`Aktivitas`. Nama dipakai apa adanya (keputusan pemilik), termasuk `level 5` (berspasi), `isRIght`, `idMiddle`.
- `RiveArtboard`: parameter `properti` untuk properti enum View Model mana pun, diterapkan hanya saat berubah. Properti yang tidak ada dicatat sekali di Logcat.
- Artboard ber-`Dragon` (Loading, Masuk, Misi, Puzzle, Pyt di peta, Ringkasan, `hatch`) diberi `char=pyt` dan `activity=idle`.
- Warna langit di atas panggung diukur ulang: #A2D8FF.

### Uji di perangkat
- Intro watermark "RIVE" hilang. Loading langsung menampilkan `full` dengan `cloud`.
- Misi dan Puzzle memakai `level1&2`. Galat `confused`, Benar `excited`. Ringkasan `finish` selebar layar. Peta: Pyt `excited` setelah L01 selesai. Logcat tanpa peringatan Rive. Test 64/64, lint 0 galat.

### Belum
- **`hatch` (Cerita 6) tampil kosong/hitam** di berkas revisi. Sudah dicek di inspector tanpa properti apa pun: hasilnya sama. Menunggu perbaikan berkas dari pemilik proyek.
- Penamaan artboard yang tidak seragam dan kemungkinan salah ketik input (`isRIght`, `idMiddle`) dicatat di docs/04. Dipakai apa adanya sampai ada keputusan lain.
- 2026-12-02 (lanjutan): `story.riv` diperbarui dengan `hatch` yang berfungsi. Cerita 6 dipindah ke `story/hatch` dan diverifikasi di perangkat (telur menetas).

## Level 3–8 (2026-12-02)

Dikerjakan sebelum M4 atas permintaan pemilik proyek. Rancangan dari `docs/Alur 12 Level.md`. L09–L12 menunggu animasi Rive.

### Data dan precompute
- `data/spec/L03.json`–`L08.json`. Teks misi, petunjuk, dan umpan balik masih **draf** yang ditulis Claude dan menunggu review.
- `urutan` di spec diisi nomor level global (1–8), bukan urutan dalam bab.
- Precompute: `target.urutan`, kriteria `cocok` baru (`aksi`, `aksiMemuat`, `urutan`), `kodeAwal`, dan aturan indentasi struktural (lihat docs/05 §Kunci susunan). Keluaran L01 dan L02 identik byte demi byte dengan sebelumnya.
- Jumlah susunan sama dengan Alur: L03 120; L04 12 (+180 indentasi tidak sah); L05 300 (+41.940); L06 3.744 (+1.171.296); L07 60 (+420); L08 18 (+318). Total berkas jejak L01–L08 sekitar 440 KB, jadi belum perlu dikompres.

### Penyesuaian terhadap Alur 12 Level (keputusan pemilik proyek: ikuti Rive)
- **L06 Tiga Jalan:** di artboard `level 6`, Mira ada di jalan tengah (`isMid`). Jawaban benar menjadi `pyt.jalan()` di cabang `elif angka > 5`, dengan `angka = 7` sebagai `kodeAwal`.
- **L07 Menyeberangi Batu:** artboard `level 7` punya tiga batu dan tepi seberang (`step_1`–`step_4`), jadi jawabannya `range(4)`, bukan `range(3)`.

### Aplikasi
- PapanSusun mendukung geseran dan isian rumpang, dan layar Puzzle punya tombol geser dan chip isian.
- Indentasi yang ditolak dinilai lokal oleh `ValidasiIndentasi`.
- Panggung memakai artboard per level. Perintah PE-01 menyalakan input Rive lewat `RiveKontrak.inputAksi`, dan artboard dimuat ulang saat percobaan baru karena input Rive hanya maju.
- Lama satu gerak (`DurasiPeragaan.aksiMs`) sementara 1.500 ms [tentukan] karena berkas Rive tidak mengirim event selesai.
- Judul peta L04–L12 diambil dari Alur.

### Belum dipastikan
- Arti input Rive yang masih tebakan: L04 `isDark`/`idMiddle` (sekarang hanya `isWalking` yang dipakai), L05 `isHalfRight` untuk `ke_kanan` (berhenti di semak), L03 `isRoar`/`isFinish` (tidak dipakai).
- Uji di perangkat untuk L02–L08 belum selesai: HP terputus setelah L01.

### Uji di perangkat L01–L08 (2026-12-02, Infinix X6880)
Setiap level dimainkan dengan satu percobaan salah lalu jawaban benar, kecuali L01 dan L02 (langsung benar). Tidak ada crash dan tidak ada peringatan `RiveArtboard` di Logcat.

| Level | Percobaan salah | Jawaban benar |
|---|---|---|
| L01 | – | Berhasil, `excited` |
| L02 | – | "RAUNG!" dan `roar` (sebelumnya hanya diuji di inspector) |
| L03 | Pengecoh `"Halo, aku " + "nama"`: Salah, baris penyebab `print(salam)`, balon "Halo, aku... nama?" | Pyt menyapa dulu, lalu `isForward` berjalan ke tengah |
| L04 | Tanpa geseran: "Geseran baris 3 belum pas", `confused` | `isWalking`: Pyt berjalan melewati jamur sampai keluar layar |
| L05 | `!=`: Pyt belok kanan dan berhenti di semak (`isHalfRight` cocok untuk `ke_kanan`) | `==`: `isLeft`, Pyt belok kiri sampai keluar layar |
| L06 | `elif angka < 5`: `else` jalan, Pyt ke kanan, "Bukan jalan ini..." dengan `?` | `elif angka > 5`: `isMid`, Pyt sampai ke Mira, "Halo, Mira!" |
| L07 | `range(3)`: berhenti di batu ketiga, "Belum sampai..." | `range(4)`: `step1`–`step4` sampai seberang, "Sampai!" |
| L08 | Pengecoh `range(3)`: Pyt menyebut 0, "Batu nol?" | `range(1, 4)`: lompat dan menyebut 1, 2, 3, lalu "Satu, dua, tiga!" |

### Diperbaiki dari uji ini
- **Kartu peta tidak maju:** setelah L02 selesai, kartu bawah tetap "L02 · Ulangi". Penyebabnya, level aktif yang dipilih otomatis disimpan seperti node yang diketuk pemain. Sekarang ketukan pemain hanya bertahan sampai status progres berubah (`PetaViewModel`, test `PetaViewModelTest`). Sudah dicek di perangkat: kartu maju dari L02 ke L03, lalu dari L03 ke L04 (pindah bab).
- **Ilustrasi Misi selalu `level1&2`:** Misi sekarang memakai panggung level yang sama dengan Puzzle (`RiveKontrak.Artboard.PANGGUNG`). Dicek di perangkat untuk L03 dan L04.

### Temuan yang belum diputuskan
- **Ekspresi tidak bertahan setelah Pyt bergerak** (L03, L04, L05, L06): `excited`/`surprised` hanya tampil sesaat, lalu Pyt kembali netral, atau ekspresinya tidak berubah sama sekali. Di L01, L02, L07, dan L08 ekspresi bertahan. Dugaan: state machine artboard tersebut menimpa properti `expression` setelah animasi jalan. Perlu dicek di berkas Rive.
- **Pyt keluar layar** di Benar L04 dan L05, jadi lembar Berhasil menampilkan panggung kosong dengan balon yang tidak menunjuk siapa pun. Pilihan: biarkan (sesuai cerita), pakai input lain (L04 `idMiddle` + `isWalking` berhenti di dekat jamur), atau sembunyikan balon setelah Pyt keluar.
- **L03 `isFinish`** (tiga balon telur) belum dipakai. Usulan: nyalakan saat Benar L03, karena L03 menutup Bab 1.
- **Langit di atas panggung** memakai satu warna tetap (#A2D8FF). Di L04 (hutan gelap) terlihat sambungan warna di Misi dan Puzzle. Perlu warna langit per artboard.
- **Balon "Halo, Mira!"** (L06) sedikit menutupi kepala Pyt di posisi akhir. Jangkar balon masih satu titik untuk semua artboard.
- **Area blok tersedia** terpotong di belakang tombol Jalankan saat bloknya banyak (L03, L05, L06). Area ini bisa digulir, tapi tidak ada tanda bahwa bisa digulir.
- **Aksesibilitas rumpang:** deskripsi baris tetap berisi `__` setelah isian dipilih (mis. "Baris 2: if papan __ "kiri":"). Chip rumpangnya sendiri sudah benar ("Pilih isian, sekarang ==").
- L08 sekali pindah ke Ringkasan tanpa ketukan Lanjut dari skrip uji. Di kode, hanya tombol Lanjut yang mengarah ke Ringkasan, dan di L01–L07 lembar Berhasil tetap terbuka sampai Lanjut diketuk. Kemungkinan layar tersentuh dari luar. Dipantau di uji berikutnya.

### Build, test, lint
`assembleDebug` lulus. `testDebugUnitTest` 73/73 lulus. `lint` 0 galat, 1 peringatan `OldTargetApi` (disengaja).

## Masukan pemilik proyek (2026-12-02)

### Dikerjakan
- **Loading** memakai `pyt/head`. **PilihMasuk dan MasukEmail** memakai `pyt/full` di depan `pyt/cloud` di bawah layar.
- **Misi** memakai panggung level itu dengan Fit COVER, jadi memenuhi area atas. Artboard 390 x 280 perlu diperbesar sekitar 1,6 kali, sehingga sekitar 40% lebar adegan terpotong. Rata kiri bila Pyt berdiri di kiri adegan, rata tengah untuk L05 dan L07 (`RiveKontrak.Artboard.rataMisi`).
- **L03 dibalik**: Pyt berjalan dulu, baru menyapa. Blok di spec diurutkan ulang (b2 = `pyt.jalan()`), dan teks misi, instruksi, serta umpan balik disesuaikan. Precompute: 120 susunan, 3 benar (sebelumnya 1). Saat Benar, `isRoar` lalu `isFinish` dinyalakan berurutan (`RiveKontrak.inputBenar`, `PanggungRive.benar`). `isFinish` tidak berjalan tanpa `isRoar` (dicek di inspector).
- **Petunjuk L01–L08 ditulis ulang** (format di docs/05 §Petunjuk): satu kalimat, langkah bernomor, lalu contoh serupa yang bukan jawaban. Label menjadi "LANGKAH" dan "CONTOH SERUPA", dan di bawah contoh ada keterangan. Semua contoh dijalankan dengan Python dan keluarannya sesuai.

### Evaluasi petunjuk lama
- Tingkat 1 mengulang misi dengan kalimat panjang.
- Tingkat 2 sudah menyebut seluruh jawaban dalam satu paragraf.
- Tingkat 3 adalah jawaban persis, jadi pemain cukup menyalin, dan tingkat 2 serta 3 isinya sama.

### Uji di perangkat
- Loading `head`, Masuk `full` + `cloud`, Misi L01 dan L03 penuh di bagian atas.
- Lembar petunjuk L01 menampilkan ketiga tingkat dengan format baru.
- L03: Pyt berjalan, menyapa dengan ekspresi `excited` yang bertahan, meraung, lalu kamera mendekat dan tiga balon telur muncul.

### Catatan
- Di Benar L03, balon "Halo, aku Pyt!" sedikit bertumpuk dengan balon telur kuning (jangkar balon masih satu titik untuk semua artboard).
- Temuan "ekspresi tidak bertahan" di L03 hilang setelah urutannya dibalik. Di L03 lama, `isForward` dinyalakan setelah ekspresi `excited` diterapkan. Untuk L04–L06 masih perlu dicek.
- Build, test 73/73, lint 0 galat (1 peringatan `OldTargetApi`, disengaja).

## M4 · Backend (2026-12-02)

### Dikerjakan
- Lapisan routes → controllers → services → repositories (`pg`). Validasi body dengan zod (`src/skema.js`), bcrypt (cost 12), JWT HS256 (`jsonwebtoken`), `google-auth-library` untuk ID token Google, `express-rate-limit` untuk `/auth/*`.
- Endpoint docs/06: `/auth/masuk`, `/auth/google`, `/auth/refresh` (rotasi), `/auth/keluar`, `/peta`, `/level/:id`, `/level/:id/jejak` (ETag), `/level/:id/hasil` (idempoten lewat `idKlien`).
- Migrasi SQL berurutan di `backend/migrations/` dengan runner sendiri (`npm run migrate`, tabel `migrasi`), tanpa node-pg-migrate.
- `npm run seed`: katalog 4 bab + 12 level, lalu spec dan jejak setiap berkas di `data/spec` (L01–L08). Data diperiksa dulu (id, bab/urutan sesuai katalog, ada jejak BENAR per puzzle) sebelum basis data disentuh. Satu transaksi, bisa diulang.
- Keputusan detail API (kode galat, bentuk respons hasil, aturan percobaan terakhir, dll.) dicatat di docs/06 §Penerapan M4.

### Basis data pengembangan dan uji
- Laptop tidak punya Docker, dan PostgreSQL 18 lokal meminta sandi. Atas arahan pemilik proyek, dipakai `pyt-server`: container `postgres:18` di `/srv/pyt/db-dev` (Compose), port hanya `127.0.0.1:5433`, auth trust, DB `pyt` (dev) dan `pyt_uji` (test). Laptop mengakses lewat tunnel SSH `-L 5433:127.0.0.1:5433`. Bukan basis data produksi.
- Setiap berkas test membuat skema `uji_<acak>`, menjalankan migrasi dan seed data asli, lalu menghapus skemanya. Berkas test bisa berjalan paralel. `globalSetup` memberi pesan jelas bila tunnel belum dibuka.
- `backend/.env` lokal berisi URL di atas dan rahasia JWT acak khusus laptop (tidak di-commit).

### Keputusan sementara
| Penanda | Nilai |
|---|---|
| umur token akses / refresh (06) | 15 menit / 30 hari, bisa diubah lewat `.env` |
| batas laju `/auth/*` | 20 permintaan per 15 menit per IP |
| isi seed | semua `data/spec/*.json` (docs/06), sekarang L01–L08 |
| status level di `GET /level/:id` | tidak diperiksa, agar semua level bisa di-cache di M5 |

### Test: 57, semua lulus
- `auth.test.js` (17): masuk email baru/lama/sandi salah/sandi pendek/email tidak valid, akun Google saja, Google baru dan penautan ke akun email, token Google ditolak, refresh dengan rotasi, pemakaian ulang token mencabut semua sesi, token akses dan refresh tidak bisa ditukar, keluar, token kedaluwarsa, batas laju 429.
- `level.test.js` (13): peta pengguna baru (L01 TERBUKA, sisanya TERKUNCI, `tersedia` sesuai data), isi spec dan jejak L01–L08 sama dengan berkas, ETag/304, 404, wajib token.
- `hasil.test.js` (20): L01 membuka L02 dan percobaan tersimpan, idempotensi `idKlien`, `idKlien` pengguna lain 409, kunci bukan BENAR 422, BENAR yang bukan terakhir 422, kirim ulang setelah ditolak, level terkunci 403, validasi bentuk, ulang level selesai, L01–L08 berurutan (L03 → L04 lintas bab, L09 terbuka "Segera"). `periksa` diuji untuk **setiap** kunci susunan L01–L08 (4.272 susunan): diterima tepat bila jejaknya BENAR.
- `seed.test.js` (4) dan `kesehatan.test.js` (3).
- Uji mutasi: menghapus pemeriksaan jejak BENAR di `periksa` membuat 10 test gagal.

### Verifikasi
| Perintah | Hasil |
|---|---|
| `npm test` | 57/57 lulus (sekitar 20 detik lewat tunnel) |
| `npm run lint` | bersih |
| `npm run seed` | L01–L08 diimpor ke DB dev (L01 6 susunan/5 jejak, L02 12/7, ..., L06 3.744/150). Dijalankan dua kali tanpa galat |
| `npm run dev` + curl | `/kesehatan`, `/auth/masuk`, `/peta` menjawab benar |
| `npm audit --omit=dev` | 0 kerentanan |

### Belum
- `google-auth-library` 11 butuh Node 22, jadi dipakai 10.9.1 karena laptop masih Node 20.18. Verifikasi Google sungguhan belum diuji (butuh `GOOGLE_CLIENT_ID` dan Credential Manager di M5). Di test, verifikasi diganti versi palsu.
- Batas laju disimpan di memori, cukup untuk satu instance. Di balik nginx, isi `TRUST_PROXY=1`.
- Dockerfile/Compose produksi dan `scripts/deploy.sh` belum dibuat (milestone deploy).
- Aplikasi Android menyimpan `waktuMs` (epoch). Mapper M5 mengubahnya ke ISO 8601 untuk `waktu`.

## Panggung L09–L12 dan aset visual P1 (2026-12-03)

Atas permintaan pemilik proyek: menyelesaikan state machine level 9–12 di `pyt.riv` sesuai `docs/Alur 12 Level.md`, dan membuat aset P1 dari `Aset_Visual.md` dengan gaya artboard `pyt.riv`. Kontrak lengkapnya ada di docs/04 §Kontrak panggung level 9–12 dan §Artboard aset animasi.

### pyt.riv
- View Model `Scene` mendapat properti `posisi` (angka) serta trigger `sapa`, `mentok`, `hinggap`, `kepakDiTempat`. Ketiga panggung memakai cara kendali yang sama, dengan dua layer: posisi Pyt (`pyt_pos`) dan gerakan (`pyt_aksi`). `posisi=0` mengembalikan Pyt ke awal (Coba lagi).
- `level 9`: berjalan ke pohon 1–3, `mentok`, sapa Kai di pohon 3, sapa kosong di pohon lain.
- `level 10 & 11`: View Model diganti dari `Dragon` ke `Scene`, supaya sama dengan L09 dan L12. Aplikasi belum memakai panggung ini, jadi belum ada kode yang terdampak. Gerakan: naik tinggi 1–4, terpental (tinggi 1–2), hinggap di langkan (3), kelewatan (4), hinggap di tempat (0), kepak di tempat.
- `level 12`: seperti L10, ditambah sapa Rin di tinggi 2. Keputusan pemilik proyek:
  - Rin berdiri di rumput puncak tebing, bukan di langkan. Langkan batu yang sempat ditambahkan untuk Rin sudah dihapus. Pyt hinggap di sisi kiri puncak supaya tidak menumpuk dengan Rin.
  - `sapa` setelah Pyt hinggap di puncak memutar sapa Rin, bukan sapa kosong, karena Rin ada di sebelahnya. Benar-tidaknya susunan tetap ditentukan aplikasi.
- Artboard animasi baru: `anim_pyt_idle` (napas, menoleh, menguap secara acak), `anim_pyt_rayakan`, `anim_fx_confetti` dan `anim_fx_peti` (keduanya diputar ulang dengan trigger `mulai` di View Model `Efek`).
- Berkas diekspor ulang ke `res/raw/pyt.riv`. Ukurannya turun dari 1,85 MB ke 0,53 MB karena gambar mockup level 6 ("Three Paths, Two Dragons") sudah tidak ada di dokumen Rive. Font Nunito tetap tertanam.
- Diverifikasi dengan simulasi state machine di editor, untuk semua jalur di L09, L10, L12, `anim_pyt_idle`, `anim_fx_confetti` dan `anim_fx_peti`.

### Aset visual P1
- Sumber ada di `design/assets/visual/` (lihat README di sana): ikon navigasi, status, fitur dan UI; 9 lencana, masing-masing dengan versi `_terkunci`; ilustrasi Pyt (wajah dan badan utuh, dirender dari `pyt.riv`); latar `bg_bab1`–`bg_bab4` dari panggung level 3, 4, 7 dan 12; `bg_langit`; logo dan ikon aplikasi.
- 46 ikon dan lencana dikonversi ke Vector Drawable (`Svg2Vector` dari sdk-common, sama dengan Import Drawables di Android Studio) dan disalin ke `res/drawable`. Belum dipakai di layar mana pun, jadi lint mencatat `UnusedResources`.
- Ilustrasi, latar dan identitas belum diimpor ke `res`. Aset P2 dan P3 belum dibuat.
- Satu-satunya penyimpangan gaya: pose `neutral` Pyt di `pyt.riv` selalu menyertakan garis kilau kuning, dan garis itu dihapus dari gambar wajah dan badan utuh.

### Ikon aplikasi
- Pemilik proyek mengganti ikon aplikasi dengan `res/drawable/ic_launcher.png` (556×531) dan menghapus `ic_launcher.xml`. Manifest memakai `@drawable/ic_launcher`.
- Set adaptif di `mipmap-*` (`ic_launcher`, `ic_launcher_round`, `ic_launcher_foreground`) juga ada, tetapi belum dipakai manifest. Lint memberi peringatan `IconLauncherShape` dan `IconLocation` untuk PNG itu. Usulan, menunggu keputusan: arahkan manifest ke `@mipmap/ic_launcher` dan `@mipmap/ic_launcher_round`.

### Build, test, lint
`assembleDebug`, `testDebugUnitTest` dan `lint` lulus. Lint tanpa galat; peringatannya hanya `UnusedResources` untuk aset baru dan ikon `mipmap`, peringatan ikon aplikasi di atas, serta peringatan versi yang sudah ada sebelumnya.

### Belum
- Panggung L09–L12 dan artboard animasi baru belum diuji di perangkat (RiveInspector) dan belum dipakai aplikasi. Data level L09–L12 dan pemetaan `RiveKontrak` untuk properti baru belum dibuat.

## M7 · Format data soal latihan (2026-12-03)

Mengikuti `docs/Susunan_Soal_12_Level.md` versi baru. Format lengkap di docs/05 §Soal latihan.

### Keputusan pemilik proyek (sesi ini)
- **Lacak variabel bentuk tabel** dijawab dengan chip pilihan, bukan diketik. Panduan hanya memberi kunci, jadi pengecoh tabel ditulis Claude (**draf**): L02-S2 `cicit`, `cicit raung`; L06-S5 `False`; L08-S4 `5`, `3`.
- **`bingkai`** opsional dan belum diisi. Field sudah ada di format dan parser.
- **`konsep`** memakai daftar tetap 20 kode (docs/05 §Konsep), **draf** dari baris "Konsep:" di Susunan Soal. Daftar ini disiapkan juga untuk 20 kartu Kamus.
- Hasil sesi sebelumnya di-commit terpisah lebih dulu (Rive L09–L12, aset P1, ikon aplikasi, KNF-03, AGP 9.4.0, docs fase 2). `android/.idea/` dan `gradle-daemon-jvm.properties` tidak di-commit (berkas IDE).

### Keputusan teknis
- Soal disimpan di array `soal` pada `data/spec/Lxx.json`, sehingga `salinLevel` dan seed ikut membawanya tanpa perubahan. Nama field camelCase dan `jenis`, mengikuti spec dan docs/08. Usulan `tipe`/`umpan_balik`/`output_target` di Susunan Soal tidak dipakai.
- Penanda rumpang memakai `__`, sama dengan blok misi (Susunan Soal menulis `___`).
- Keluaran beberapa baris ditulis dengan `\n` di data (Susunan Soal memakai ` / `).
- Soal yang pilihannya bukan keluaran tetap `tebak_output`, dengan `pertanyaan` dan `verifikasi`: L03-S5 ("Apa yang terjadi?", diperiksa lewat urutan gerak/ucapan). L11-S4 (jumlah aksi) dan L10-S3 (lacak tanpa tabel, `hitungBaris`) sudah didukung alat untuk M9.
- `cari_bug.perbaikan` berisi kode utuh, bukan satu baris, karena perbaikan L09-S5 memindahkan baris.
- K18 tidak perlu koreksi lagi: aturan 5 di Susunan Soal versi baru sudah menyebut precompute. Rujukan nama berkas di docs/08 disesuaikan.
- K19: Susunan Soal versi baru sudah memakai `range(4)` di L07 (S2, S5), jadi tidak ada penyesuaian soal.
- Backend: tanpa migrasi. Soal ikut di JSONB spesifikasi, dan seed memeriksa bentuknya. Ringkasan seed menampilkan jumlah soal.

### Hasil
| Pemeriksaan | Hasil |
| --- | --- |
| `verifikasi_soal.py ../../data/spec` | 48 soal latihan L01–L08, 0 masalah |
| Uji mutasi alat (12 kesalahan sengaja: kunci salah, pengecoh sama, sel tabel salah, barisSalah salah, target susun salah, pilihan kembar) | semua tertangkap, keluar dengan kode 1 |
| Precompute | L02-S5: 12 susunan / 7 jejak / 1 benar. L08-S6: 12 / 11 / 1, 180 indentasi tidak sah |
| Jejak misi L01–L08 | L01, L03–L07 identik byte demi byte. L02 dan L08 identik sampai sebelum kunci `latihan` yang ditambahkan di akhir |
| Android `assembleDebug`, `testDebugUnitTest`, `lint` | lulus. 113 test (8 baru di `SoalLatihanParserTest`: 7 soal per level, sebaran jenis sama dengan tabel Susunan Soal, isi per jenis, kunci susunan Kotlin dan aturan indentasi sama dengan precompute untuk susun blok latihan). Lint 0 galat |
| Backend `npm test` / `npm run lint` | 61/61 lulus (57 lama + 4 soal), lint bersih |

### Belum
- `npm run seed` ke DB dev belum dijalankan (ditolak izin otomatis di sesi ini). Seed dengan data baru sudah diuji di skema sementara `pyt_uji`. Jalankan `npm run seed` dari `backend/` dengan tunnel terbuka.
- Teks soal, umpan balik, pengecoh tabel lacak, dan daftar konsep berstatus **draf** sampai direview pemilik proyek.
- Urutan pilihan di data selalu menaruh kunci di depan (mengikuti Susunan Soal). Pengacakan tampilan dikerjakan di M8.
- Beberapa soal latihan memakai perintah `pyt.*` sebelum misi levelnya (L03-S5 `jalan`, L07-S6 `lompat`). Aturan 2 Susunan Soal membolehkan perintah dari misi level yang sama, jadi tetap dipakai. Belum ada keputusan apakah perintah baru perlu dikenalkan di adegan pembuka.
- L09–L12 (24 soal latihan, termasuk susun blok L11-S6) menyusul di M9.

## M8 · Alur level 7 soal (2026-12-04)

Acuan tampilan `design/screens/v2` (10–20, 05). Keputusan K20, K25–K27 di docs/08.

### Alur
Peta (atau Cerita 6 untuk L01) → **Pembuka** (mockup 15) → **Latihan** S1–S6, lalu soal yang salah diulang (layar "Satu lagi sebelum misi!", mockup 20) → Misi (layar briefing yang sudah ada) → Puzzle sebagai S7 → **Sesi Selesai** (Ringkasan yang diperluas).

### Konflik desain dan docs yang dicatat
- docs/08 menulis "Layar Misi yang sudah ada menjadi pembuka level". Mockup v2 punya layar Pembuka tersendiri (15) yang tidak memuat teks misi. Diputuskan Claude: Pembuka dibuat baru sesuai mockup, dan layar Misi tetap tampil sebelum S7 sebagai briefing cerita misi (judul, teks, perintah baru). Ubah bila Misi sebaiknya dihapus dari alur.
- Lembar umpan balik latihan mengikuti mockup v2 (hijau muda "Tepat sekali!" / merah muda "Hampir!" dengan tombol Lanjut), bukan `LembarBenar`/`LembarSalah` milik misi seperti tertulis di docs/08, karena tombol Petunjuk/Coba lagi tidak berlaku di latihan.
- Mockup 10–12 memakai judul + subjudul tanpa label jenis; mockup 16–19 memakai label jenis + "Soal n dari 7". Semua jenis memakai bentuk kedua agar seragam.
- Petunjuk susun blok latihan (K26, satu tingkat) tampil di balon ucapan Pyt saat bohlam diketuk, bukan lembar petunjuk misi.
- Balon ucapan di soal dan pembuka ditempatkan di kanan atas panggung (posisi mockup), tidak menempel ke kepala Pyt seperti di Puzzle, karena panggung latihan lebih pendek dari artboard.
- Sesi Selesai menampilkan XP, akurasi, waktu, bab, dan soal yang diulang. Streak dan lencana baru (mockup 05) menyusul di M10–M11. Mockup menulis "Sesi 2 dari 4"; diganti "Level n" karena satu level = satu sesi.

### Keputusan teknis
- `SesiLatihan` (domain): antrean K20, status BELUM/BENAR/SALAH/DIPERBAIKI. Layar soal ulang tampil sekali, saat putaran pertama habis dan masih ada soal salah.
- Pilihan diacak setiap kali soal tampil (`AcakPilihan`), dan kunci tidak pernah berada di posisi datanya (data selalu menaruh kunci di depan).
- Penilaian `NilaiJawaban`: kunci statis, atau jejak `latihan` untuk susun blok (K18). Indentasi tidak sah dinilai salah.
- `PercobaanSoal` dicatat setiap Periksa, termasuk ulangan, dan dikirim sebagai `jawabanSoal` di antrean hasil (JSON, tanpa migrasi Room). Backend menilai ulang dan menyimpan di tabel baru `percobaan_soal` (migrasi 002).
- Level dimulai (percobaan dihapus) di Pembuka. Misi hanya memulai level bila level tidak punya soal latihan.
- XP perkiraan lokal (`AturanXp`: latihan benar pertama kali 1, misi 10, tanpa salah 5, maksimal 21) ditandai "perkiraan" di layar sampai M10. "± 5 menit" di Pembuka adalah konstanta `PERKIRAAN_MENIT_LEVEL` **[tentukan setelah uji pengguna]**.
- `adeganPembuka` L01–L08 mendapat satu kalimat Pyt (**draf**), tampil sebagai balon di Pembuka. Kalimat L07 dari mockup 15. Jejak precompute tetap identik.
- Puzzle (S7) pada level bersoal latihan memakai bilah 6 segmen biru + bintang misi aktif (K27). Level tanpa soal latihan tetap memakai bilah progres lama.
- Area susun seret-lepas dipindah dari `PuzzleScreen` ke komponen `PapanSusunBlok` agar dipakai ulang latihan.

### Hasil
| Pemeriksaan | Hasil |
| --- | --- |
| Android `assembleDebug`, `testDebugUnitTest`, `lint` | lulus. 156 test (baru: `SesiLatihanTest`, `NilaiJawabanTest` untuk 48 soal + semua susunan latihan, statistik sesi di `HitungRingkasanTest`, `LatihanViewModelTest`, 21 tangkapan `TangkapanLatihanTest`). Lint 0 galat |
| Backend `npm test` / `npm run lint` | 67/67 lulus (6 baru: jawaban tersimpan, antrean lama tanpa jawaban diterima, jawaban mengaku benar ditolak 422, soal di luar level ditolak, validasi bentuk, `nilaiJawaban` untuk semua soal di data/spec), lint bersih |
| `verifikasi_soal.py` | 48 soal, 0 masalah |
| Tangkapan layar | `app/build/outputs/roborazzi/Latihan_*`, `PembukaLevel.png`, `SoalUlang.png`, `SesiSelesai.png`, `MainS7.png` |
| Deploy pyt-server (2026-12-04) | backend `5ecf456`, data `410b5ad`. Migrasi 002 jalan, 8 level ter-seed dengan 7 soal, `/kesehatan` ok. DB dev (`npm run seed`) juga sudah termigrasi dan ter-seed |

### Uji perangkat (2026-12-04, Infinix X6880, Android, 1080 x 2436)
Semua level L01–L08 dimainkan dari Peta → Pembuka → S1–S6 → soal ulang → Misi → S7 → Sesi Selesai, dengan beberapa soal sengaja dijawab salah. L04 dimainkan manual, sisanya dengan skrip adb yang membaca kunci dari data/spec.

| Level | Sengaja salah | Layar soal ulang | Misi | Sesi Selesai (XP / akurasi) | Jawaban di server (baris / benar) |
| --- | --- | --- | --- | --- | --- |
| L01 | S1, S6 | "2 lagi sebelum misi!" | berhasil | +14 / 78% | 8 / 6 |
| L02 | S3 | "Satu lagi…" | berhasil | +15 / 88% | |
| L03 | S3 | "Satu lagi…" | berhasil | +15 / 88% | |
| L04 | S1 | "Satu lagi…", S1 tampil "diulang" | berhasil | +15 / 88% | 7 / 6 |
| L05 | S5 | "Satu lagi…" | berhasil | +15 / 88% | 7 / 6 |
| L06 | – | tidak tampil | berhasil | +21 / 100% | 6 / 6 |
| L07 | S2, S5 | "2 lagi sebelum misi!" | berhasil | +14 / 78% | 8 / 6 |
| L08 | S6 (susun blok) | "Satu lagi…" | berhasil | +15 / 88% | |

Kolom server diperiksa di tabel `percobaan_soal` sesudah L07 dan L01: jumlah baris dan jawaban benar sama dengan yang dimainkan, termasuk ulangan (mis. L04-S1 `false` lalu `true`). Pilihan teracak, perbaikan cari bug menampilkan indentasi, bilah 6 segmen + bintang tampil di S7.

Temuan dan perbaikannya:
- Kartu Peta menulis "1 SOAL" (jumlah puzzle). Sekarang `Level.jumlahSoal` = 7 untuk level bersoal latihan, juga dipakai Ringkasan.
- Pembuka dan latihan L04 menampilkan pita langit terang di atas hutan gelap karena panggung lebih tinggi dari artboard selebar layar. `PanggungLevel(penuh = true)` kini memakai Fit COVER rata kiri-bawah bila panggung lebih tinggi (sisi kanan adegan terpotong, sejalan dengan keputusan COVER di Misi). Bila lebih pendek, hasilnya sama dengan FIT_WIDTH.
- Ikon status bar gelap tak terbaca di atas hutan L04. `IkonStatusBarTerang` membuat ikon terang di Pembuka, Latihan, dan Misi untuk artboard di `RiveKontrak.Artboard.PANGGUNG_GELAP`. Diukur dari luminans tepi atas di perangkat: L04 51, L05 130, L01–L03 dan L06–L07 di atas 199. Hanya `level4` yang masuk.
- JetBrains Mono menampilkan `==` dan `!=` sebagai ligatur. Karena bedanya `=` dan `==` adalah miskonsepsi M-04, ligatur dimatikan untuk semua teks kode (`TANPA_LIGATUR` di `PytTeks.kode` dan span kode `teksBerkode`; keputusan pemilik proyek 2026-12-04). Tangkapan `Latihan_IsiRumpangL05_menjawab.png` dan `Latihan_BenarSalahL05_menjawab.png`.

### Belum
- L08 tidak diukur luminansnya, tetapi tangkapan Pembuka L08 terang (langit dan sungai), jadi tidak masuk `PANGGUNG_GELAP`.
- Panggung latihan menampilkan adegan utuh dengan Pyt kecil; mockup memakai bidikan dekat wajah Pyt. Perlu artboard/kamera Rive baru bila ingin sama.

## M10 · Gamifikasi di backend (2026-12-04)

### Keputusan pemilik proyek
- **K16:** hari untuk streak, target harian, dan bonus dihitung di zona waktu perangkat (nama IANA). Aplikasi mengirim `zonaWaktu` saat masuk dan bersama setiap hasil level. Bawaan `Asia/Jakarta`.
- **K17:** XP resmi dihitung server. Aplikasi tetap menampilkan perkiraan (`AturanXp.kt`) sampai M11 memakai respons server.
- **Mengulang level yang sudah selesai:** paling banyak 5 XP per kali ulang.
- **Ligatur kode dimatikan** (lihat M8).

### Keputusan teknis (diputuskan Claude, ubah bila perlu)
- `riwayat_soal` di docs/08 tidak dibuat: `percobaan_soal` (M8) sudah menyimpan pengguna, soal, benar, dan waktu untuk Review.
- Definisi latihan, misi, dan tanpa salah sama dengan perkiraan di aplikasi. Combo memakai urutan semua jawaban (latihan dan percobaan misi, termasuk ulangan) menurut waktu.
- Hari XP = hari lokal dari jawaban terakhir di kiriman (antrean luring masuk ke hari dimainkan), tidak melewati waktu server. Tanggal disimpan di `xp_log.tanggal`, jadi pindah zona tidak menggeser riwayat.
- Bonus target harian +10 dicatat sekali per hari saat XP hari itu (tanpa bonus) mencapai target. Mengubah target tidak memberi bonus mundur.
- Target harian: 10, 20, 30, 50 (Onboarding: Santai/Biasa/Serius/Intens), bawaan 20 (mockup Pengaturan "Biasa · 20 XP").
- Lencana streak memakai streak **terbaik**, jadi tetap diberikan walau streak sudah putus sebelum diperiksa.
- `penguasaan` per bab = soal latihan bab yang pernah dijawab benar ÷ soal latihan bab yang datanya sudah diimpor. `akurasi` = semua jawaban latihan.
- `tantangan_harian` dibuat di migrasi 003, logikanya di M12. Konstanta XP Review dan Tantangan sudah ada di `aturan/xp.js`.
- Zona waktu yang tidak dikenal diabaikan (tidak menggagalkan masuk).

### Hasil
| Pemeriksaan | Hasil |
| --- | --- |
| Backend `npm test` | 88/88 lulus (67 lama + 21 baru di `gamifikasi.test.js`: aturan XP/combo/ulang, tanggal di tengah malam WIB vs WIT, streak, lencana bab dan reuni, XP sekali per `idKlien`, bonus target sekali sehari, lencana tidak dobel, jawaban palsu ditolak tanpa XP, target 10/20/30/50, zona tak dikenal, waktu masa depan, seed ulang tidak mengubah XP/streak/lencana) |
| Backend `npm run lint` | bersih |
| Android `assembleDebug`, `testDebugUnitTest`, `lint` | lulus, 160 test, lint 0 galat (`zonaWaktu` dikirim di masuk dan hasil level) |

### Belum
- ~~Aplikasi belum menampilkan XP, streak, dan lencana dari server (M11).~~ Dikerjakan di M11.

## M11 · Layar gamifikasi (2026-12-04)

### Keputusan pemilik proyek
- **K15:** bilah bawah 5 tab persis mockup (Beranda, Peta, Latihan, Peringkat, Profil). Latihan dan Peringkat berisi layar "Segera hadir" sampai M12/M13.
- **K24:** Onboarding target harian tampil setelah Cerita 6, sebelum Pembuka L01. Pengguna lama yang sudah melewati cerita melihatnya sekali dari Beranda.
- **Pengaturan hanya berisi yang berfungsi:** target harian, pengingat + jam, Animasi Pyt, Getaran, Email, Keluar. Efek suara, ganti kata sandi, dan reset progres menyusul.

### Keputusan teknis (diputuskan Claude, ubah bila perlu)
- Profil, lencana, dan respons XP tiap kiriman di-cache di Room (`cache_json`, skema v2 lewat AutoMigration), hanya tampil untuk pengguna pemiliknya, dihapus saat keluar atau ganti akun.
- Target yang belum sampai ke server disimpan "tertunda" dan sudah berlaku di layar (Beranda, Pengaturan, dengan catatan oranye). Terkirim saat profil disegarkan berikutnya. Onboarding tidak menunggu jaringan.
- Profil dari cache hari lain: XP hari ini dianggap 0, dan streak dianggap putus bila hari terakhirnya tanpa XP (`AturanGamifikasi.streakHariIni`).
- Nama sapaan diambil dari huruf depan email (akun belum punya nama tampilan).
- Tombol akun di Peta sekarang membuka tab Profil. Dialog keluar dihapus, Keluar pindah ke Pengaturan.
- Level ditutup atau selesai kembali ke tab tempat level dibuka (Beranda atau Peta).
- Pengingat harian: WorkManager periodik 24 jam pada jam pilihan, `CANCEL_AND_REENQUEUE` saat jam berubah. Dengan `UPDATE`, jam baru baru berlaku sekitar 24 jam kemudian (uji perangkat). Notifikasi hanya muncul bila pemain masuk dan target hari ini belum tercapai. Izin POST_NOTIFICATIONS diminta saat pengingat dinyalakan. Bila ditolak, pengingat mati.
- Animasi Pyt mati: kepala Beranda/Profil/Sesi Selesai memakai gambar diam, tanpa confetti dan animasi peti. Peragaan di panggung level tetap jalan karena isinya bagian dari soal.
- Getaran: haptik `Reject` saat jawaban latihan salah atau hasil puzzle tidak benar.
- `RiveArtboard` mendapat parameter `pemicu` (trigger View Model). Peti dibuka dengan `Efek.mulai` 0,7 detik setelah tampil.

### Perbedaan dengan mockup (design/screens/v2)
| Layar | Perbedaan | Alasan |
| --- | --- | --- |
| Semua | Ikon fitur, telur, lencana, dan ikon tab Latihan memakai aset P1 (`design/assets/visual`), bukan gambar sederhana di mockup | Aset P1 adalah versi final |
| Semua tab | Ikon Peringkat dibuat dari SVG mockup (tidak ada di aset) | `ic_nav_peringkat(_aktif)` baru |
| Beranda | Kartu Review, Tantangan, Kamus berlabel "Segera" dan tidak bisa diketuk. Lencana "x / 9 terbuka" | Fitur M12/M13. P1 punya 9 lencana, mockup 18 |
| Beranda | Balon sapaan berisi nama bab level aktif, bukan nama tokoh | Data tokoh per bab belum ada di katalog |
| Beranda | Titik di kartu level = level bab yang selesai, bukan sesi | Level tidak punya sesi |
| Beranda, Profil | Kepala memakai artboard `finish` (cover), bukan gambar mockup | Mockup menulis "Animasi senang Pyt (pakai ulang)" |
| Profil | Chip "Liga Telur Biru" tidak ada. Penguasaan menampilkan semua bab dari server (bab tanpa data "–") | Liga di M13 |
| Lencana | Latar tanpa awan | Belum dibuat |
| Onboarding | Tanpa tombol kembali dan bilah progres | Onboarding hanya satu langkah |
| Sesi Selesai | Tata letak M8 dipertahankan, ditambah kartu streak 7 hari, kartu peti, dan lencana baru. Kepala `anim_pyt_rayakan` + `anim_fx_confetti`. Tombol "Lanjut" | XP resmi menggantikan perkiraan saat respons server tiba; luring tetap perkiraan |

### Hasil
| Pemeriksaan | Hasil |
| --- | --- |
| Android `assembleDebug`, `testDebugUnitTest`, `lint` | lulus, 192 test (32 baru: `AturanGamifikasiTest`, `GamifikasiDataTest` terhadap MockWebServer + Room, `GamifikasiViewModelTest`, 7 tangkapan `TangkapanGamifikasiTest`), lint 0 galat |
| Tangkapan vs mockup | Beranda, Profil, Lencana, Pengaturan, Onboarding, Sesi Selesai dibandingkan; perbedaan di tabel atas |

### Uji perangkat (2026-12-04, Infinix X6880)
- Pengguna lama: Beranda membuka Onboarding sekali. Pilih Intens → izin notifikasi diminta → Beranda. Bilah bawah dan kepala Rive tampil.
- Target Intens tertunda (server belum punya `/profil/target`) tampil di Beranda (0/50) dan Pengaturan dengan catatan.
- Pengingat: jam diubah ke 2 menit ke depan, notifikasi "Pyt menunggumu!" muncul tepat waktu, jadwal berikutnya +24 jam. Dikembalikan ke 19.00.
- Animasi Pyt mati → kepala Beranda gambar diam.
- Setelah deploy M10 (migrasi 003): target Intens yang tertunda terkirim saat Beranda dibuka. Target diganti ke Santai (10 XP) agar satu hari penuh cukup dengan dua kali ulang level.
- Satu hari penuh: Beranda → Ulangi L08 → Sesi Selesai **+5 XP** (batas ulang), streak dimulai, target 5/10, lencana baru Baru Menetas dan Penjaga Sarang → Beranda 5/10, streak 1, lencana 4/9 → ulangi lagi → **+15 XP** (5 + bonus 10), "Target harian tercapai!", peti terbuka → Profil 20 XP, streak 1, grafik Jumat 20, Lencana 4 dari 9 dengan kartu "Hampir terbuka".
- Ditemukan dan diperbaiki: chip Penguasaan konsep memotong nama dari server ("Variabe"). Chip sekarang berisi token kode per bab (`x=`, `if`, `for`, `while`, `R.array.profil_kode_bab`) seperti mockup, nama konsep lengkap jadi deskripsi pembaca layar.

### Streak keesokan hari tidak bisa diuji dengan mengubah jam perangkat
Server membatasi waktu kiriman ke jam server (`waktuKiriman`: `min(jawaban terakhir, sekarang)`) dan menghitung "hari ini" dari jam server. Ini sengaja (K17, anti-curang), jadi jam perangkat yang dimajukan tetap mencatat XP di hari server. Pergantian hari sudah diuji di backend dengan jam yang disuntik (`gamifikasi.test.js`). Uji perangkat dilakukan dengan hari sungguhan: main satu level pada 2026-12-05, streak harus menjadi 2 dan baris 7 hari menyala di Jumat dan Sabtu.

### Belum
- Uji streak hari berikutnya di perangkat (2026-12-05).
- Pembuka level ulang masih menulis "hingga 21 XP", padahal server memberi paling banyak 5 XP untuk level yang sudah selesai.

## M9 · Level 9–12 (2026-12-04)

### Keputusan pemilik proyek
- **K22:** susunan L12 yang memakai pengecoh `if tinggi = 2:` (blok `sintaksSalah`) dinilai lokal sebagai SyntaxError, sisanya di-precompute.
- **Penyimpanan jejak:** tetap satu berkas/JSONB per level, dikirim gzip. Tidak dipecah menjadi tabel `susunan` dan `jejak`.

### Keputusan teknis (diputuskan Claude, ubah bila perlu)
- Format jejak ringkas: BARIS = nomor baris, peristiwa lain `[kode, baris, nilai]`, tanpa indentasi. Jejak L01–L08 isinya sama, hanya bentuknya (docs/05 §Peristiwa).
- Perulangan tanpa akhir: precompute menyimpan 5 putaran (`PUTARAN_DISIMPAN`), aplikasi memeragakan 3 (`PUTARAN_TIDAK_BERHENTI`).
- Precompute hanya membangkitkan indentasi yang sah dan menghitung sisanya. Hasil L01–L11 identik byte demi byte, semua level selesai < 1 menit (L12 27 detik).
- Panggung `Scene` (L09–L12): `AdeganScene` mengubah perintah menjadi `posisi`/trigger sambil mengingat posisi Pyt. Durasi = tabel docs/04 + 200 ms. `RiveArtboard` mengarahkan `expression`/`activity` ke `Pyt/…` bersarang untuk ketiga artboard ini (juga di Misi, Pembuka, dan Latihan). Level 6 juga ber-`Scene` tetapi tidak diubah karena belum diuji.
- Meter tenaga L11 tidak ada di desain: pil kuning "Tenaga" berisi 4 kotak + angka di kanan atas panggung, tampil selama peragaan dan hasil, mengikuti nilai terakhir `tenaga` (`KeadaanPeragaan.variabel`).
- APK sudah mengompres assets (L09 3,7 MB → 249 KB), jadi tidak perlu gzip tambahan di assets.

### Data L09–L12 (semua teks **draf**, ditulis Claude)
| Level | Susunan | Jejak | Benar | Indentasi tidak sah | SyntaxError lokal | Berkas |
| --- | --- | --- | --- | --- | --- | --- |
| L09 | 16.560 | 8.320 | 2 | 421.200 | – | 3,7 MB |
| L10 | 4.920 | 364 | 2 | 133.320 | – | 287 KB |
| L11 | 3.480 | 569 | 2 | 57.960 | – | 392 KB |
| L12 | 50.400 | 1.793 | 6 | 165.080.160 | 206.640 | 3,0 MB |

Jumlah susunan, NameError, dan Tidak berhenti sama dengan tabel di `docs/Alur 12 Level.md`. Soal latihan mengikuti `docs/Susunan_Soal_12_Level.md`. Bingkai, pengecoh tabel lacak (L11-S2 `1`, `-1`; L12-S5 `True`), adegan pembuka/penutup, misi, petunjuk, dan umpan balik misi ditulis Claude. L12 punya aturan tambahan "Pyt tidak bergerak" (642 susunan tanpa aksi).

### Hasil
| Pemeriksaan | Hasil |
| --- | --- |
| `verifikasi_soal.py ../../data/spec` | 72 soal latihan L01–L12, 0 masalah |
| Android `assembleDebug`, `testDebugUnitTest`, `lint` | lulus, 200 test (baru: `AdeganSceneTest`, meter tenaga, sampel indentasi + SyntaxError L12 yang memeriksa ±750 kelompok × 2.187 indentasi dan total statistik). Lint 0 galat |
| Backend `npm test` / `npm run lint` | 98/98 lulus (baru: gzip jejak; test level tidak lagi menganggap L12 belum ada), lint bersih |
| `npm run seed` (DB dev) | 12 level diimpor |

### Belum
- **Uji di perangkat** (syarat selesai M9): HP tidak terhubung di sesi ini. Perlu RiveInspector untuk `level 9`, `level 10 & 11`, `level 12`, `anim_pyt_idle`, `anim_fx_confetti`, `anim_fx_peti`, lalu L09–L12 dimainkan sampai menyapa Rin. Cek juga posisi meter tenaga dan waktu muat jejak L09/L12 di perangkat.
- Server produksi belum di-deploy dan di-seed dengan L09–L12, jadi peta di HP masih menandai L09–L12 belum tersedia.
- Teks L09–L12 menunggu review pemilik proyek.

## Perbaikan tata letak setelah uji perangkat (2026-12-04)

Dari uji L09–L12 di Infinix dan komentar pemilik proyek.

### Keputusan pemilik proyek
- Animasi soal sering tertutup balon. Pemilik proyek memilih memperpanjang artboard (bukan menurunkan soal). Kesepuluh panggung level kini 390 x 380 (docs/04). Puzzle, Latihan, dan Pembuka memakai artboard utuh dari tepi atas layar (`tinggiPanggungAlami()`, ±383 dp di layar 390 dp).
- Pita biru (`langitLevel1`) di atas artboard pada soal studi kasus dihapus. Panggung tidak lagi lebih tinggi dari artboard.

### Keputusan teknis (diputuskan Claude, ubah bila perlu)
- Tempat balon per artboard (`RiveKontrak.Artboard.tempatBalon`): kanan atas di bawah bilah atas (bawaan), kiri atas untuk `level 6` (Mira di kanan atas), dan dinding tebing (x kanan, y 262) untuk `level 10 & 11` dan `level 12`. Pyt terbang di kiri dan tengah, hinggap di langkan kanan, dan Rin di puncak kanan, jadi hanya dinding tebing yang selalu kosong. Rencana jangkar dinamis per `mendarat` tidak diperlukan.
- Meter tenaga L11 dipindah dari panggung ke atas jendela kode di area peragaan, rata kanan.
- Latihan: panggung sama tinggi untuk semua jenis soal (mockup 190–250 dp terlalu sempit). Lembar soal tetap bisa digulir.
- Beranda: Pyt memakai artboard `full` (bertubuh penuh, latar transparan) di kiri kepala, balon di kanan. `anim_pyt_idle` tidak ikut ekspor pyt.riv (artboard `anim_*` tidak ada di daftar artboard runtime), jadi tidak dipakai. Ukuran dihitung dari bagian artboard yang terisi Pyt (x 0,14–0,77, y 0,16–0,67). Tinggi kepala = sisa tinggi layar setelah kartu (262–380 dp), sehingga kartu turun mengisi ruang kosong di bawah.
- Peta: jarak antar bab dari ±250 (setinggi awan) menjadi 90 unit. Awan berpusat di sambungan, di belakang artboard bab. Peta auto-gulir ke level aktif.
- Beranda dan Peta membaca ulang katalog setiap status progres berubah, agar level baru dari sinkron pertama setelah cold start ikut terbaca. Sebelumnya Beranda menampilkan "semua level tuntas" sampai aplikasi dibuka ulang.
- Temuan uji perangkat (cold start setelah L09–L12 diunduh): jejak L09 (3,7 MB) dan L12 (3,0 MB) yang tersimpan apa adanya di `jejak_cache` melebihi CursorWindow SQLite Android (2 MB), sehingga muncul `SQLiteBlobTooBigException` dan layar "Sarang belum bisa disiapkan". Perbaikan: `isi` disimpan dalam bentuk gzip + Base64 (`JejakTerkemas`, awalan `gz64:`, L09 < 1 MB) tanpa mengubah skema. Baris lama yang tidak terbaca dihapus lalu diunduh ulang tanpa ETag. Cache lama tanpa awalan tetap terbaca.
- Peta (revisi pemilik proyek 2026-12-04): ruang langit polos 130 unit di bawah bab 4 dihapus, sehingga semak bab 4 menyentuh tepi bawah area peta di belakang kartu level. Node L12 dinaikkan ke (325, 290) agar tetap di atas kartu. Kepala Pyt di node L12 diletakkan di atas node, karena di kanan tidak muat dan di kiri menimpa L11.
- Balon `TEBING` (L10–L12) rata bawah di kaki tebing (y 335) dan tumbuh ke atas. Pembuka dan Latihan memakai `tempatBalonDiam`: kalimatnya panjang dan Pyt diam, jadi balon tebing diganti langit kiri atas (balon pembuka L12 sebelumnya terpotong lembar).
- Akibat panggung lebih tinggi: di soal Lacak Variabel L12, pilihan jawaban baru terlihat setelah lembar soal digulir. Di layar susun, bank blok juga perlu digulir. Belum diubah, menunggu keputusan pemilik proyek.

## Beranda: Pyt sekeluarga yang bisa diketuk (2026-12-05, usulan pemilik proyek)

- Kepala Beranda memakai artboard `achievement family` (429 x 340, View Model `Achievement`). Angka `collected` = 1 + telur ditemukan (1 = Pyt saja, 4 = sekeluarga). Balon sapaan dihapus, sesuai permintaan pemilik proyek. String `beranda_sapaan*` dan `BerandaUiState.semuaSelesai` dihapus.
- Perubahan di editor Rive (file Pyt):
  - Tiap naga dibungkus grup `lompat pyt`, `lompat mira`, `lompat rin`, dan `lompat kai`.
  - Ada area ketuk transparan di tiap grup. Posisinya di-key di `stage 1`–`stage 4` agar mengikuti naga.
  - Trigger baru di `Achievement`: `ketukPyt`, `ketukMira`, `ketukRin`, `ketukKai`. Listener `down` di tiap area ketuk menembak trigger itu.
  - Empat layer baru: diam → lompat (0,7 s, dua lompatan) → diam saat animasi selesai.
  - Tidak ada balon.
- Artboard hanya ikut ekspor runtime bila ditandai sebagai component. `achievement family` sekarang ditandai. `anim_pyt_idle`, `anim_pyt_rayakan`, `anim_fx_confetti`, dan `anim_fx_peti` belum ditandai, jadi tidak ada di pyt.riv.
- Pada kepala ±390 x 340 dp, Fit COVER memotong ±20 dp di kiri dan kanan. Kepala Kai (paling kanan) sebagian tertutup chip telur.

## M12 · Review, Tantangan Harian, Kamus dan M13 · Peringkat, efek, audio (2026-12-05)

### Keputusan pemilik proyek
- Papan Peringkat selalu tampil, tidak menunggu liga berisi ≥ 5 pengguna (mengganti syarat K23). Satu liga untuk semua pengguna, tanpa naik/turun liga.
- Berkas audio dari `SKRIPSI/audio` (`click.wav`, `correct.wav`, `wrong.wav`), bersumber dari mixkit.co (docs/LISENSI-ASET.md). Pemilik proyek menerima Mixkit Free License sebagai pengganti syarat CC0 di docs/08. Hanya tiga suara: level selesai tetap memakai suara benar.

### Keputusan teknis (diputuskan Claude, ubah bila perlu)
- Migrasi `004_review_tantangan.sql`: `kiriman_hasil.jenis` (LEVEL, REVIEW, TANTANGAN) dan `level_id` boleh kosong, `tantangan_harian.id_klien`, tabel `kamus`, dan indeks `xp_log(tanggal)` untuk peringkat.
- Review (`backend/src/aturan/latihan.js`): soal "menunggu" = pernah salah dan belum dijawab benar di Review/Tantangan sesudahnya. Jawaban benar di dalam level tidak menghapusnya, karena di level soal salah selalu diulang sampai benar (K20). Prioritas: menunggu (salah terbaru dulu), konsep akurasi terendah, soal paling lama tidak muncul. Bisa disaring per bab atau per konsep (tombol Latih dan "Latih konsep ini" di Kamus).
- Kekuatan per bab: Kuat ≥ 80 %, Sedang ≥ 50 %, selain itu Perlu latihan.
- Tantangan Harian: level selesai ke-r (urut peta) berbobot r. Acak tetap per pengguna dan tanggal (mulberry32), jadi soal sama sepanjang hari. Terkunci sampai L01 selesai.
- XP: Review lengkap +5, Tantangan +10 dan +10 lagi tanpa petunjuk (sekali per tanggal). Varian soal dari template tidak dibuat.
- Nama di Peringkat = bagian lokal email (akun belum punya nama tampilan). Email tidak dikirim ke pengguna lain.
- Audio: SoundPool, suara dipangkas dan dijadikan mono (`sfx_ketuk`, `sfx_benar`, `sfx_salah`). Level selesai memakai `sfx_benar` sampai ada suara khusus. Bisa dimatikan di Pengaturan.
- Efek: goyang kartu dan haptic saat salah, blok masuk slot dengan haptic ringan, XP melayang di Sesi Selesai.

### Perbedaan dengan mockup (design/screens/v2)
- Review (08): ikon navigasi Latihan memakai dumbel, bukan panah putar. "Sering keliru" hanya tampil bila ada soal yang pernah salah (yang paling sering salah).
- Tantangan (09): keterangan "dari level yang sudah kamu selesaikan", bukan "dari semua bab", sesuai aturan M12. XP mengikuti nilai server (+20 = 10 + 10 bonus tanpa petunjuk).
- Kartu Kamus (14): tanpa diagram "Apa yang terjadi di dalam komputer", karena format kartu di docs/08 tidak memuatnya. Isi kartu dari `data/kamus`, bukan teks mockup.
- Peringkat (04): tanpa "5 teratas naik liga" dan "Zona naik liga", karena tidak ada naik/turun liga di fase ini.

### Hasil
- Android: testDebugUnitTest lulus, lint 0 galat. Backend: 117 test lulus, lint bersih, migrasi 004 sudah dijalankan di db dev.

### Belum
- Deploy backend (migrasi 004 + seed kamus) dan uji perangkat sesuai "Selesai bila" M12.
- Aset P2 (ikon tipe soal, lencana sisanya, potret, keadaan kosong).

## Masuk dengan Google (2026-12-05)

- OAuth client di Google Cloud Console (tanpa Firebase): Android `com.pyt.app` + SHA-1 debug laptop, dan Web client. Client ID Web diisi di `android/local.properties` (`pyt.googleWebClientId`) dan `GOOGLE_CLIENT_ID` di `/srv/pyt/app/.env` server.
- Uji di Infinix X6880 (build debug, API produksi): pemilih akun Google muncul, masuk dengan akun Google baru berhasil, akun dibuat tanpa sandi dengan `google_sub`, lalu cerita pembuka tampil. Keluar sebelumnya mencabut token refresh akun lama.
- Belum diuji: penautan Google ke akun email yang sudah ada, dan build rilis (butuh client Android kedua dengan SHA-1 keystore rilis).

## Daftar, lupa sandi, dan layar masuk Rive (2026-12-05)

### Keputusan pemilik proyek
- Layar masuk mendapat mekanisme Daftar dengan isian nama, email, sandi, dan ulangi sandi.
- Lupa sandi dikerjakan sekarang dengan kode OTP 6 digit lewat Gmail SMTP (App Password).
- Layar masuk memakai artboard Rive `login screen` layar penuh dengan kartu isian melayang. Mata Pyt mengikuti sentuhan; saat sandi diketik Pyt memejam.

### Keputusan teknis (diputuskan Claude, ubah bila perlu)
- `/auth/masuk` tidak lagi membuat akun. Email yang belum terdaftar menjawab `AKUN_TIDAK_ADA`, aplikasi mengarahkan ke Daftar. Aplikasi versi lama yang masih mengandalkan buat-otomatis akan menerima galat itu.
- "Ulangi sandi" hanya diperiksa di aplikasi. Server memeriksa nama 1–40 karakter.
- Lupa sandi selalu menjawab 202 agar email terdaftar tidak bisa ditebak; galat hanya bila SMTP belum diatur atau email gagal terkirim. Selisih waktu respons masih bisa membocorkan keberadaan akun (diterima untuk skripsi).
- Satu layar `MasukScreen` menggantikan PilihMasuk dan MasukEmail (rute `MasukEmail` dihapus, `masuk_pyt_menatap.png` dan warna `latarMasuk`/`awanMasuk` dihapus). Kartu: Masuk, Daftar, Lupa sandi (email → kode + sandi baru).
- Nama tampilan: Beranda dan Profil memakai `nama` dari `GET /profil` bila ada, selain itu tetap dari email.

### Hasil
- Backend: 133 test lulus (auth 32), lint bersih. Migrasi 005 belum dijalankan di server (ikut deploy).
- Android: testDebugUnitTest 226 lulus, lint 0 galat.

### Belum
- Deploy backend dan isi `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS` di `/srv/pyt/app/.env`.
- Uji perangkat: lirikan, pejam, reaksi berhasil/gagal, daftar, dan lupa sandi dengan email asli.
- Mengubah nama tampilan dari Profil belum ada.


## Lompat saat diketuk, apel, dan perbaikan Sesi Selesai (2026-12-05 – 2026-12-06)

### Keputusan pemilik proyek
- Naga di Beranda diam (`idle`) dan hanya melompat saat diketuk. Berlaku untuk keempat naga.
- Ekspresi `excited` hanya tampil selama lompatan. Ekspresi bawaan keempat naga di instance `Family` sekarang `neutral` (sebelumnya Pyt dan Rin `excited`, Kai `roar`).
- Kepala Pyt di Sesi Selesai dibuat lebih kecil, dan lingkarannya diturunkan.
- Poin belajar menjadi apel: setiap 10 poin = 1 apel. XP hanya bertambah saat apel dimakan Pyt (1 apel = 10 XP). Fitur ini di-commit dan di-deploy.

### Keputusan teknis (diputuskan Claude, ubah bila perlu)
- Penyebab lompat terus: di artboard `full`, layer `ketuk lompat` punya transisi `idle → lompat sekali` tanpa syarat. State `idle` di layer itu juga menimpa layer `activity`, sehingga bisa merusak `walk`/`fly` di layar lain yang memakai `full`.
- Layer `ketuk lompat` (`full`) sekarang: Entry → `tanpa lompat` (state tanpa animasi, tidak menimpa layer lain) → `lompat sekali` hanya saat trigger `Dragon.lompat` → kembali ke `tanpa lompat` setelah animasi `jump` selesai (exit time 100 %, 1,4 s). Ketukan saat sedang melompat memulai ulang lompatan (`lompat sekali` ↔ `lompat ulang`). Exit State tidak dipakai, karena layer yang sudah di Exit tidak bereaksi lagi pada ketukan berikutnya. Catatan "Empat layer baru ... dua lompatan" di bagian Beranda di atas sudah tidak berlaku.
- Artboard `head` mendapat dua layer baru di atas layer `expression`: `lompat gembira` (animasi `excited`) dan `lompat bintang` (`stars_on`). Keduanya menyala karena trigger `lompat` yang sama, berlangsung 1,4 s (sama dengan lompatan), lalu kembali ke state kosong sehingga ekspresi dari View Model berlaku lagi. Efek sampingnya: layar Beri Makan juga menampilkan wajah `excited` saat Pyt melompat sesudah makan. Kalau `lompat` ditembak saat `pejam`, wajah `excited` menimpa mata terpejam selama 1,4 s.
- Semua perubahan diuji dengan `simulateStateMachine` di editor Rive (tanpa ketukan: diam, satu ketukan: satu lompatan, ketukan di tengah lompatan: lompat ulang, ketukan berikutnya setelah diam: lompat lagi). pyt.riv diekspor ulang ke `res/raw`.
- Sesi Selesai (`KepalaSesiSelesai`): `KepalaPytBulat` mendapat parameter `skala`. Sesi Selesai memakai `SKALA_KEPALA_SELESAI = 1.15` (sebelumnya 1,6 sehingga wajah terpotong lingkaran). Layar soal ulang tetap 1,6. Lingkaran diletakkan di dasar kotak 300 dp (padding bawah 8 dp), bukan di tengah, sehingga tidak menempel status bar dan dekat dengan judul.
- Apel (backend commit `2eba1e9`, migrasi `006_apel.sql` tabel `makan_apel`): poin belajar tetap di `xp_log` (dipakai streak, target harian, dan peringkat). `apel = floor(poin / 10) - apel dimakan`. `POST /profil/makan` idempoten per `idKlien`. Kiriman poin menjawab `apelDidapat`, `apel`, dan `poinApel`. `GET /profil.totalXp` = apel dimakan × 10.
- Aplikasi menampilkan kotak APEL di Sesi Selesai hanya bila server mengirim `apelDidapat`. Sebelum deploy, server lama tidak mengirimnya, jadi layar masih menampilkan "TOTAL XP".
- Akibat dari aturan apel: apel dihitung dari seluruh poin sejak awal, termasuk poin sebelum fitur ini, dan total XP akun lama menjadi 0 sampai apel dimakan.

### Hasil
- Android: assembleDebug, testDebugUnitTest, dan lint lulus. Uji perangkat (Infinix X6880): Beranda dicek pengguna. Tangkapan Sesi Selesai sebelum perbaikan ada di perangkat. Tangkapan Roborazzi hanya menampilkan gambar cadangan, bukan Rive.
- Backend: 133 dari 134 test lulus, lint bersih. Yang gagal adalah `auth.test.js` "kode kedaluwarsa ditolak", karena jam server db dev 2,9 s lebih cepat dari jam laptop (test memundurkan `kedaluwarsa` 1 s dengan `now()` db, sedangkan kode membandingkan dengan jam proses Node). Ini hanya terjadi di lingkungan uji. Suite `hasil` sempat timeout saat dijalankan paralel lewat tunnel, tetapi lulus saat dijalankan sendiri.
- Deploy `scripts/deploy.sh` (backend 2eba1e9, data 3508717): migrasi 006 berjalan (lewat `seed`), 12 level di-seed, API sehat.

### Belum
- Uji perangkat: Sesi Selesai dengan kepala dan lingkaran baru, kotak APEL, dan memberi makan Pyt setelah deploy.
- Commit backend belum di-push ke GitHub. Perubahan di repo `pyt-android` (aplikasi apel, Rive, Sesi Selesai) belum di-commit.
- Uji tes `auth` dengan jam yang tidak bergantung pada selisih jam laptop dan server (mis. memundurkan `kedaluwarsa` lebih jauh, atau membandingkan dengan `now()` db).
- Lag di build debug: sudah dibuat APK rilis yang ditandatangani kunci debug laptop (`-Pandroid.injected.signing.*`, tanpa mengubah `build.gradle.kts`) untuk perbandingan, tetapi belum terpasang karena wireless debugging terputus. R8 (`isMinifyEnabled`) di rilis masih mati dan perlu aturan ProGuard untuk Rive, jaringan, dan serialisasi.

## 2026-12-06: awan di tab, foto profil, peta tanpa kepala

Permintaan pemilik proyek; menyimpang dari desain berikut:
- Peringkat dan tab Latihan (Review): awan Rive `cloud` (`LatarAwan`) di belakang isi, tetap di tempat saat digulir. Latar gradien dipindah ke kotak luar.
- Loading: latar gradien `ulangLangit` (sama dengan soal ulang) menggantikan `loadingLatar` polos, dan awan di belakang kepala Pyt.
- Peta: kartu kepala (bab, judul, telur, progres level) dibuang (beda dengan Peta.dc.html). `ATAS_DESAIN` 96 → 16. String `peta_bab`, `peta_telur`, `peta_cd_telur`, `peta_progres`, `peta_cd_progres` dihapus.
- Profil: avatar bisa diketuk (lencana pensil) untuk memilih satu dari empat foto (`FotoProfil`: pyt, khai, mira, rin). Pilihan disimpan di server (`PUT /profil/foto`, kolom `pengguna.foto_profil`, migrasi 007), tampil di Peringkat untuk semua peserta, dan ikut pindah perangkat. Pilihan yang belum terkirim disimpan sebagai `foto_tertunda` dan sudah berlaku di layar. Sebelum memilih, avatar tetap lingkaran inisial. Beranda ikut memakai foto ini.
- Gambar foto dipindah dari `res/drawable/profile/` ke `res/drawable-nodpi/`, karena Android tidak mendukung subfolder di `res/drawable`.
- Ganti foto profil memakai konfirmasi: mengetuk foto hanya menandainya, foto dipakai setelah tombol "Simpan" (aktif bila pilihan berbeda dari foto sekarang), lalu muncul toast "Foto profil diganti".
- Backend `2b5763c` (migrasi 007) sudah di-deploy 2026-12-06; `PUT /profil/foto` menjawab 401 tanpa token. `npm test` belum dijalankan untuk commit ini (tunnel db dev tidak dibuka).

## 2026-12-06: materi pengantar sebelum level

Masukan dosen pembimbing: pemain langsung menjawab soal tanpa materi awal. Keputusan pemilik proyek:
- Alur level menjadi Pembuka → **Materi** → Latihan → Misi (rute `Rute.Materi`). Tidak ada di desain.
- Sumber materi = kartu Kamus (`data/kamus`), tanpa teks baru. `PilihMateri`: kartu yang `level`-nya sama dengan level ini; bila tidak ada (L11), kartu konsep yang dipakai soal latihannya (L11 → `while`). Test memastikan L01–L12 semuanya punya materi.
- Materi muncul setiap level dimulai. Tombol "Lewati" hanya untuk level yang sudah pernah SELESAI. Bila materi gagal dimuat atau kosong, langsung ke soal.
- Bentuk: kartu geser (penjelasan, contoh, output, "Ingat"), tombol Lanjut lalu "Mulai latihan" (atau "Mulai misi" untuk level tanpa soal latihan). Tidak ada XP dan tidak dicatat ke server.
- Catatan: L11 ("while dengan nilai berkurang") hanya mendapat kartu `while` umum. Bila perlu kartu khusus, harus menambah konsep baru ke daftar konsep (docs/05, app, backend, verifikasi_soal).

## Suara lompat/selesai dan apel di depan Pyt (2026-12-06, permintaan pemilik proyek)

- `res/raw/jump.wav` dan `finish.wav` dari pemilik proyek. `Efek.LOMPAT` (jump) diputar saat naga di kepala Beranda diketuk dan saat Pyt melompat setelah makan apel. `Efek.SELESAI` kini memakai `finish` (Ringkasan level dan layar Sesi Selesai).
- Ketukan naga ditangani listener Rive di `achievement family`. Listener itu menembak trigger `lompat` milik `Dragon` bersarang (`Pyt/lompat`, `Mira/lompat`, `Rin/lompat`, `Kai/lompat`), bukan `ketukPyt` dkk. di `Achievement` (trigger itu tidak dipakai). Aplikasi mendengarnya lewat parameter baru `RiveArtboard(dengar, onPemicuRive)` (`valueFlow` trigger View Model). Diuji di Infinix: ketukan Pyt tercatat sebagai `Pyt/lompat`.
- `feed pyt`: node `Apple` dipindah ke paling depan (di atas `full`), sehingga apel tergambar di depan Pyt. pyt.riv diekspor ulang.

## Target harian di Beranda dan penjelasan apel (2026-12-06, permintaan pemilik proyek)

- Kartu "Misi harian" diganti nama menjadi "Target harian" agar tidak tertukar dengan misi level. Teks bawah kini menjelaskan cara mengisi.
- Kartu bisa diketuk: dialog menjelaskan sumber poin (latihan benar, misi, combo, Review, Tantangan) dan bonus peti +10, dengan tombol "Main sekarang" ke level aktif.
- Ringkasan level dan Sesi Selesai menambah satu baris: poin belajar yang didapat, aturan 10 poin = 1 apel, dan progres menuju apel berikutnya (`poinApel`). Sebelumnya hanya tampil "+N poin" atau "+0 apel" tanpa penjelasan.

## 2026-12-06: perluasan menjadi 20 level (5 per bab)

Keputusan pemilik proyek: level baru di bab lama, berupa pendalaman materi lama (tanpa konsep baru), sekitar 20 level. Id boleh bergeser karena pengguna masih penguji.

- Level lama dinomori ulang: L03→L05, L04→L06, L05→L07, L06→L10, L07→L11, L08→L12, L09→L15, L10→L16, L11→L17, L12→L20. Level penutup bab tetap di akhir bab.
- 8 level baru (spec, jejak precompute, 6 soal latihan + misi), memakai ulang panggung Rive yang ada:

  | Level | Judul | Pendalaman | Panggung |
  | --- | --- | --- | --- |
  | L03 | Hari Kedua | mengubah nilai angka (`hari = hari + 1`) | level1&2 |
  | L04 | Nama Lengkap | menggabung teks dengan spasi | level1&2 |
  | L08 | Siap Melangkah | `if` di dalam `if` | level4 |
  | L09 | Semak Berduri | `!=` dan `else` | level 5 |
  | L13 | Hitung Mundur | mengurangi nilai di dalam `for` | level 7 |
  | L14 | Kumpulkan Kerikil | menjumlahkan `i` di dalam `for` | level 8 |
  | L18 | Hitung Kepakan | `print` di dalam `while` | level 10 & 11 |
  | L19 | Seru di Langkan | `if` di dalam `while` | level 10 & 11 |

- Tidak ada artboard atau state Rive baru: input panggung (`inputAksi`, `rataMisi`, `Scene.adegan`) kini ditentukan oleh artboard, bukan id level, sehingga level baru mendapat gerak yang sama dengan level asal panggungnya. Meter tenaga tetap hanya di L17.
- Kartu Kamus mengikuti level pertama yang memakai konsepnya: `gabung-teks` → L04, `akumulator` → L13, `if-dalam-perulangan` → L19.
- Peta: 5 node per bab dengan posisi zig-zag baru di `NODE_PER_BAB`. Dicek di Infinix: semua node terbaca dan tidak saling menimpa; node 2 di depan telur dan node 17 sedikit menutupi bendera.
- Backend: katalog 20 level, migrasi `008_level_20.sql` memindahkan progres, kiriman, percobaan, jawaban soal, XP, kamus, dan tantangan harian ke id baru (dari id terbesar agar tidak bentrok), lalu membuka (TERBUKA) level baru yang berada sebelum level terjauh pengguna. Diuji di `tests/migrasi.test.js`. Setelah migrasi, `npm run seed` wajib dijalankan.
- `docs/Alur 12 Level.md` dan `docs/Susunan_Soal_12_Level.md` tetap memakai nomor lama (diberi catatan di atasnya). Rancangan level baru ada di `data/spec`.
- Hasil: `verifikasi_soal` 120 soal, 0 masalah; Android build + 238 test lulus, lint 0 error; backend 152 test lulus, lint bersih.
- Deploy 2026-12-06 (backend 474ff19, data d4e11d4): migrasi 008 berjalan, 20 level di-seed, API sehat. Di akun uji, progres lama pindah benar (L01, L02, L05 selesai; L03, L04 terbuka; level aktif L03).

## 2026-12-06: kepala tab Latihan dan Peringkat tanpa lembar putih

Permintaan pemilik proyek, menyimpang dari Review.dc.html dan Peringkat.dc.html: lembar putih membulat (dan bayangannya) di belakang label dan judul `KepalaTab` dibuang. Teks kini langsung di atas langit bergradien dan awan.

## 2026-12-06: ikon api dan petir beranimasi, layar pencapaian streak dan XP

Permintaan pemilik proyek. Tidak ada di desain; tata letak mengikuti tangkapan referensi layar pencapaian (`rev/achievment.jpeg`), dengan ikon dan warna Pyt sendiri.
- Rive (`pyt.riv`): artboard `icons` hanya berisi gambar raster (api, petir, apel), jadi dibuat ulang dengan shape vektor di dua artboard baru 200 x 200 berlatar transparan: `ikon api` (tiga lapis api dan dua bara, animasi berulang `nyala`) dan `ikon petir` (petir, kilau, empat percikan, animasi berulang `kilat`). Keduanya diputar state machine bawaan. Artboard `icons` dibiarkan sebagai acuan. Apel belum dibuat ulang.
- Ketuk chip streak atau XP di Beranda membuka `LayarPencapaian` (layar penuh) menggantikan dialog kecil: tombol tutup, ikon Rive dengan angka besar bergaris putih, pil tanggal hari ini, kalimat pencapaian, dan tombol (streak: "Main sekarang" ke level aktif; XP: "Beri makan Pyt"). Streak menampilkan tujuh hari terakhir dengan komponen `BarisHariStreak`, dipisah dari kartu streak Sesi Selesai agar sama persis.
- Bila animasi dimatikan atau artboard tidak ada, ikon memakai `ic_streak`/`ic_xp`.
- Artboard baru baru ikut ter-export ke `pyt.riv` setelah dijadikan komponen oleh pemilik proyek (sebelumnya export menghasilkan berkas lama tanpa `icons`, `ikon api`, `ikon petir`). `pyt.riv` 594.566 byte. Diuji di Infinix: api dan petir beranimasi di layar streak dan XP.

## 2026-12-06: siluet di kartu fitur Beranda

Permintaan pemilik proyek, tidak ada di Main.dc.html: kartu Review, Tantangan, Kamus Pyt, dan Lencana diberi dua lingkaran siluet seperti kartu level biru (besar terpotong di kanan atas, kecil di kanan bawah). Warnanya warna bayangan kartu masing-masing dengan alfa 0,35 (`ALFA_SILUET`), jadi tetap dari theme.

## 2026-12-06: tujuan misi di layar susun kode

Laporan uji pengguna: setelah 6 soal latihan lalu masuk misi, layar susun kode hanya menampilkan "Susun kodenya" dan instruksi umum (mis. L03 "Susun dari atas ke bawah"), sehingga pemain tidak tahu targetnya. Teks misi (`puzzle[].misi.teks`) sebelumnya hanya tampil di layar Misi. Sekarang `PuzzleUiState.teksMisi` ditampilkan sebagai kartu "Misi" di atas judul papan susun (`KartuTujuanMisi`). Tidak ada di design/screens: tambahan di luar desain. Akibatnya blok tersedia sedikit turun dan perlu digulir di layar pendek.

## 2026-12-06: medali lencana Rive, awan, dan layar detail lencana

- Medali Rive `medal1` sampai `medal1 9` dipakai untuk lencana terbuka di layar Lencana dan detailnya; artboard awalnya berlatar abu gelap (#282828) dan tidak ikut export (`iscomponent`/`includeinexport` mati), keduanya diperbaiki. `pyt.riv` naik ke 1.448.069 byte karena gambar medali tertanam.
- Layar Lencana: dua awan Rive `cloud` di belakang koleksi.
- Lencana diketuk membuka layar penuh seperti streak dan XP (`Pencapaian.Medali`): medali, pil TERBUKA/BELUM TERBUKA, nama, syarat, dan bilah progres untuk yang terkunci.
- `RiveAnimationView` menahan sentuhan, jadi sel lencana diberi lapisan ketuk transparan di atas medali.

## 2026-12-06: kartu biru Mode Review

- Judul menampilkan jumlah soal yang pernah salah ("3 soal menunggu diulang"), sedangkan tombol menampilkan isi sesi ("Mulai 5 soal"). Sesi Review (`pilihReview`, maks. 5) mendahulukan soal yang pernah salah lalu mengisi sisanya dengan soal lain yang pernah dikerjakan. Sekarang judul dan tombol memakai jumlah sesi yang sama, dan keterangan menyebut berapa yang pernah salah (`review_keterangan_salah`, atau `review_keterangan_banyak` bila yang salah lebih dari isi sesi). String `review_menunggu` dihapus.
- Gambar PNG Pyt (terpotong, tidak sejajar dengan teks) diganti `KepalaPytBulat` (Rive `head`, ekspresi gembira) 84 dp.

## 2026-12-06: bunyi ketuk dan nama panjang

- Bunyi ketuk (`Efek.KETUK`) di semua tombol dan kartu lewat `Modifier.ketukBersuara` / `pilihBersuara` (Suara.kt), dipakai oleh `TombolTebal`, `TombolBulat`, `barisKetuk`, tab bilah bawah, pilihan jawaban, dan kartu lain. Ikut pengaturan Efek suara. Yang sengaja tidak: blok susun (sudah berbunyi sendiri) dan tirai lembar petunjuk.
- Nama akun panjang mendorong chip di Beranda dan judul Profil. Beranda kini menampilkan nama depan (`AturanGamifikasi.namaDepan`) dan pilnya boleh menyusut dengan elipsis; Profil menampilkan nama lengkap paling banyak dua baris. Backend belum punya endpoint ubah nama, jadi pengaturan akun belum ada.

## 2026-12-06: splash Android 12+

Tanpa atribut splash, Android 15 di Infinix (XOS) membungkus ikon launcher dengan pelat putih membulat sehingga gambar Pyt tampak kecil di tengah. `values-v31/themes.xml` kini mengatur `windowSplashScreenAnimatedIcon` = `drawable/splash_pyt` (gambar latar depan ikon di-inset 1/6 tiap sisi karena sistem hanya menampilkan 2/3 tengah), latar splash dan latar ikon = `latar_langit`. Latar ikon adaptif (`ic_launcher_background`) diganti dari grid hijau template menjadi warna langit polos.

## 2026-12-06: medali terkunci

Akun tanpa lencana terbuka menampilkan PNG terkunci lama sehingga terlihat seperti versi lama. `MedaliLencana` kini memakai artboard Rive medali juga untuk yang terkunci: dijeda, saturasi 0 lewat `RenderEffect` (alfa 0.75), dan gembok di kanan bawah. Android < 12 (tanpa RenderEffect) dan animasi mati tetap memakai PNG.

## 2026-12-06: peragaan soal latihan

Bagian A dari rencana peragaan dan varian soal (keputusan pemilik proyek: varian dipakai saat level diulang, Review, dan Tantangan; peragaan lewat tombol; varian pilot Bab 3–4).

- Format data di docs/05 §Peragaan soal latihan. `precompute.py` menulis `peragaanSoal` untuk semua soal berkode (100 soal di 20 level) dan menambah `peristiwa` ke jejak `latihan`. Bagian `puzzle` semua berkas jejak tidak berubah (dibandingkan dengan HEAD).
- `Langkah.Akhir.ucapan` kini boleh null: peragaan soal latihan tidak punya ucapan akhir, jadi balon terakhir dibiarkan.
- `SusunLangkahPeragaan.untukSoal(jejak, ekspresi)` memakai inti pemetaan peristiwa yang sama dengan puzzle.
- `PemutarSoalViewModel` membuat `PanggungRive(levelAsal)` baru setiap kali peragaan diputar. `versiPanggung` naik (artboard dimuat ulang) hanya bila sudah ada input Rive yang menyala.
- Jendela kode latihan memakai komponen baru `JendelaPeragaanSoal`. `AreaPeragaan` milik Puzzle tidak dipindah (ada kodeAwal dan meter tenaga), berbeda dari rencana awal.
- Rencana awal meminta precompute gagal bila ada aksi `pyt.*` tanpa animasi di panggung level itu. Tidak dibuat: `RiveKontrak.inputAksi` memang mengembalikan null untuk banyak gerak yang sah (mis. `jalan` kedua di level 3), dan peragaan tetap berjalan dengan durasi cadangan.
- Pengaturan "Animasi Pyt" tidak memengaruhi peragaan latihan, sama dengan misi S7.
- Tidak ada di design/screens: tombol "Lihat Pyt menjalankannya" (`VarianTombol.LEMBUT`, 48 dp) di atas Lanjut, dan dua tombol "Jalankan kode awal" / "Jalankan perbaikan" untuk cari bug. Tangkapan: `Latihan_TebakOutput_salah_tombolPeragaan`, `Latihan_CariBug_benar_tombolPeragaan`, `Latihan_TebakOutput_memeragakan`.
- Uji: test domain, parser, dan ViewModel (`LatihanViewModelTest`: tombol hanya untuk soal berkode, urutan peragaan, Lanjut membatalkan, cari bug dua jejak, isi rumpang memakai pilihan pemain, susun blok). `testDebugUnitTest`, `lint` (0 galat, tanpa peringatan baru), `assembleDebug`, dan `verifikasi_soal` lulus. Belum diuji di perangkat.
- Server perlu `npm run seed` ulang agar `GET /level/:id/jejak` membawa `peragaanSoal`. Sebelum itu, aplikasi memakai jejak bawaan di assets (salinLevel) bila cache server belum ada; cache server lama tanpa `peragaanSoal` membuat tombol tidak muncul.

## 2026-12-06: varian soal (Bab 3–4)

Bagian B dari rencana peragaan dan varian soal. Format di docs/05 §Varian soal, API di docs/06.

- Data: `templat` ditulis untuk 49 soal berkode di L11–L20 (tebak output, isi rumpang, lacak variabel, cari bug), masing-masing 3 varian. Semua varian lulus `verifikasi_soal`, dan keluaran generator deterministik. L20-S5 tidak bervarian: pilihannya hanya True/False dan kolom tabelnya (`tinggi == 2`) tidak bisa diberi parameter.
- **Teks varian perlu ditinjau pemilik proyek sebelum seed produksi.** Teks varian (bingkai, pertanyaan, umpan balik) ditulis Claude dan diisi dari parameter. Generator hanya memeriksa jawaban dan pilihannya, bukan teksnya.
- L15-S6: bingkai varian diganti "Kai menambahkan nilai `i` ke total.", karena di varian `i` tidak dimulai dari 1, jadi "nomor putaran" tidak lagi tepat.
- Generator: perbaikan cari bug yang hanya menukar baris tetap memakai `barisSalah` soal asli. Sebelumnya difflib memilih baris yang berpindah (L18-S5 menjadi baris 5, padahal soal aslinya baris 4 dan umpan baliknya "Tukar baris 4 dan 5").
- Backend (`06de23e`, `de89238`): migrasi 009 `percobaan_soal.varian`. Seed menggabung `<level>.varian.json` ke `spesifikasi.varianSoal` dan membuang `templat`. Jawaban dinilai terhadap variannya; varian yang tidak ada ditolak 422. Review mengundi varian setiap permintaan. Tantangan memakai benih `pengguna|tanggal|soalId`, jadi tidak perlu kolom baru di `tantangan_harian`. Varian 0 ikut diundi.
- Android (`937d50a`): main pertama memakai soal asli. Level yang sudah SELESAI dan diulang memakai varian acak. Review dan Tantangan memakai varian dari server; varian yang tidak ada di data perangkat (cache lama) diganti soal asli. Soal yang salah diulang dengan varian yang sama. Peragaan memakai `peragaanSoal[id][varian]`.
- Uji: `testDebugUnitTest`, `lint` (0 galat), `assembleDebug`. Backend `npm run lint` bersih. `npm test --runInBand`: 156/157 lulus; yang gagal sama dengan sebelumnya (`auth.test.js` "kode kedaluwarsa ditolak", selisih jam db dev). Dijalankan paralel lewat tunnel, beberapa test seed timeout.
- Belum: deploy backend (migrasi 009 + `npm run seed`, yang juga membawa `peragaanSoal`) menunggu persetujuan pemilik proyek. Uji perangkat untuk peragaan dan varian belum dilakukan.

## 2026-12-06: varian soal Bab 1–2 dan uji perangkat peragaan

- Deploy backend `de89238` + data `1d2d7c7` (`scripts/deploy.sh`): migrasi 009 berjalan, 20 level di-seed. Dicek langsung di db produksi: kolom `percobaan_soal.varian` (bawaan 0), `varianSoal` di L11–L20, 4 jejak peragaan per soal, tanpa `templat`.
- Uji perangkat (Infinix X6880, akun pemilik di L04; level tidak diselesaikan sehingga progres tidak berubah): tombol "Lihat Pyt menjalankannya" muncul setelah jawaban salah dan benar. Peragaan menyorot baris, menampilkan chip nilai dan balon keluaran, lalu lembar hasil kembali. Benar/salah tanpa tombol. Isi rumpang memperagakan pilihan pemain (`Nama` berhenti di baris 2 dengan wajah bingung). Cari bug menampilkan dua tombol, dan "Jalankan perbaikan" menampilkan `Pyt Awan`.
- Temuan kecil: bila baris kode terbungkus (L04-S5 baris 3), tepi bawah jendela kode tertutup lembar hasil. Teksnya tetap terbaca. Belum diperbaiki.
- Varian untuk Bab 1–2: `templat` ditulis untuk 49 soal di L01–L10, masing-masing 3 varian. Dengan begitu semua soal berkode di L01–L20 bervarian (98 dari 120 soal latihan), kecuali L05-S5 (`verifikasi.urutan` belum didukung generator) dan L20-S5. **Teks varian ditulis Claude dan perlu ditinjau pemilik proyek.** Beberapa varian mengganti tokoh atau nama variabel (mis. `teman`, `warna`) sehingga bingkainya ikut diubah.
- Test: `DataUji.teksSpecServer` membentuk spesifikasi seperti `GET /level/:id` (tanpa `templat`, dengan `varianSoal`). `LapisanDataTest` kini memakainya, karena server memang mengirim varian.
- Lingkungan uji: unggahan ke pyt-server saat ini sekitar 130 KB/s, jadi seed per berkas test backend butuh sekitar 140 detik (biasanya di bawah 30 detik). Data hanya bertambah sekitar 3 %.
- Uji perangkat varian (data `e5f7d6e` sudah di-deploy): Tantangan Harian menampilkan varian (L05-S1 varian 3, `"Selamat pagi, " + "Rin"`). Dibuka ulang pada hari yang sama, variannya tetap sama dan urutan pilihannya diacak ulang. Peragaan memakai jejak varian itu (balon `Selamat pagi, Rin`). Mengulang L01 yang sudah selesai menampilkan varian (`print("Cicit")`). Tantangan dan level tidak diselesaikan, jadi kiriman varian ke server produksi belum teruji di perangkat (sudah teruji di test backend).
- Backend `3383e7c`: test Review dan seed menyesuaikan diri karena semua level kini bervarian. Empat suite data (97 test) lulus, dijalankan berurutan dengan `--testTimeout=600000` karena koneksi lambat.

## 2026-12-06: tutorial awal (K28)

- Permintaan pemilik proyek: tur untuk pengguna baru. Bentuk dan penanda dipilih pemilik: sorotan + Pyt, penanda per akun di server.
- **Tidak ada desain di `design/screens`.** Tampilan dibuat dari komponen yang ada: tirai #10233A 70 % (`tiraiSorotan`), lubang dengan garis kuning, kepala Pyt bulat, balon putih, `TombolTebal`. Panel Pyt diletakkan di sisi layar yang berseberangan dengan target. Bilah navigasi bawah tidak ikut diredupkan (tur ada di dalam layar Beranda); bila pemain pindah tab, tur berlanjut saat kembali.
- **Teks Pyt (`tutorial_*` di strings.xml) ditulis Claude dan perlu ditinjau pemilik proyek.** Angka (10 poin per apel, 10 XP per apel, bonus peti) diambil dari `AturanGamifikasi`.
- Tur misi memakai 4 langkah (rencana: 5); "blok tersedia" dan "papan" digabung karena keduanya satu area di layar. Langkah petunjuk menyorot bilah atas (tombol lampu ada di sana).
- Akun baru melihat tur Beranda setelah keluar dari L01 (alur Cerita → target → L01 tidak berubah), dan tur misi di puzzle pertama yang dibuka (L01-S7).
- Bug yang ditemukan test: tur Beranda bisa mulai sebelum pengaturan termuat (nilai bawaan `perluOnboarding` false), sehingga tampil bersamaan dengan Onboarding. Syarat kini dibaca langsung dari `PengaturanRepository`.

## 2026-12-07: peti harian diklaim, layar apel, Beri Makan lebih ringkas

Permintaan pemilik proyek.

- **Bonus target harian tidak lagi otomatis.** Kiriman hasil tidak mencatat `TARGET_HARIAN`; `targetTercapai` di respons berarti kiriman itu yang membuat target penuh. Pemain membuka peti lewat `POST /profil/peti` pada hari yang sama; peti yang tidak dibuka sampai tengah malam hangus (keputusan pemilik). `targetHarian` kini memuat `petiDibuka`. Kiriman duplikat menghitung ulang `targetTercapai` dari `xp_log`. Bonus lama yang sudah tercatat tidak berubah.
- **Layar Peti** (ketuk kartu target harian di Beranda, menggantikan dialog target): layar penuh seperti layar streak dengan peti Rive `anim_fx_peti`. Belum penuh: sisa poin dan bilah progres, tombol Main. Penuh: "Buka peti" → klaim ke server, trigger `Efek.mulai` (animasi buka), lalu "+10" dihitung naik. Peti yang sudah dibuka tampil sebagai gambar diam agar animasi buka tidak berulang. Kartu target di Beranda memakai peti Rive yang bergoyang. Kartu peti di Sesi Selesai tidak lagi terbuka sendiri: "Buka petinya di Beranda".
- **Layar Apel** (ketuk chip apel di Beri Makan): ikon Rive `ikon apel` (dibuat Claude di editor Rive dari acuan `Game Power Icons`), jumlah apel, cara mendapatkannya, progres menuju apel berikutnya, dan tombol ke Peta level.
- **Beri Makan:** panel petunjuk ("Seret apel...", "Apel berikutnya", bilah progres) dihapus. Galat dan "apel habis" tampil sebagai pesan singkat yang hilang setelah 3 detik.
- Layar Peti dan Apel memakai kerangka sendiri (`LayarHadiah.kt`, `DialogLayarPenuh`), tidak mengubah `LayarPencapaian.kt`.


## 2026-12-07: evaluasi soal, papan L10, balon, sapa tebing, teks

Lima masalah yang ditemukan saat bermain, sudah diperbaiki:

1. **Papan angka L10 (bertemu Mira).** Cerita menyebut angka 7 di papan, tetapi panggung `level 6` tidak menampilkannya. Sekarang ada papan Compose (`PapanNilai`) di titik artboard (300, 330), di Pembuka dan Puzzle. `level 6` juga dimasukkan ke `Scene.ARTBOARD`, karena sebelumnya ekspresi Pyt di L07/L09/L10 tidak pernah berubah.
   - *Menyimpang dari rencana:* papan **tidak** ditampilkan di Latihan, karena soal latihan L10 memakai variabel lain (mis. papan 3, 5, 9). Papan yang selalu bertuliskan 7 justru menyesatkan.
2. **Soal `cari_bug` ambigu.** Semua soal `cari_bug` kini wajib punya `pertanyaan` yang menyebut hasil seharusnya (dicek `verifikasi_soal.py`). Bila perbaikannya menukar baris, `barisSalah` berupa array dan semua baris yang tertukar diterima (L01-S6, L03-S5, L18-S5). L09-S5 dirancang ulang supaya hanya satu baris yang salah. Untuk `isi_rumpang` dan `tebak_output` sudah ada pemeriksaan otomatis bahwa tepat satu pilihan benar. `benar_salah` ditinjau manual dan tidak ada yang bermakna ganda, hanya kaku.
3. **Teks kaku.** 689 teks di `data/spec` L01–L20 dan `data/kamus` ditulis ulang mengikuti docs/05 §Gaya teks. Daftar sebelum → sesudah ada di `docs/Tinjauan_Teks.md`. **[cek] Semua teks itu ditulis Claude dan perlu ditinjau pemilik.** Misi, `arti`, dan instruksi puzzle sekarang juga menampilkan kode bertanda backtick (`teksBerkode`).
4. **Balon salah posisi.** Balon sekarang menempel di kepala Pyt (`TataPanggung.kepala`), mengikuti batu, pohon, ketinggian, dan saat hinggap, lalu dijepit di dalam panggung yang terlihat.
   - *Batasan:* di artboard yang digerakkan input (`level3`, `level4`, `level 5`, `level 6`), balon tetap di posisi awal Pyt, karena posisi Pyt saat berjalan tidak dibaca dari Rive.
5. **Sapa di tebing bolak-balik.** Timeline `sapa kosong` (level 9 dan level 12) tidak lagi membalik badan (`sx`). Gantinya Pyt bergoyang miring ±6°. Soal latihan L20 yang menyapa di dalam perulangan sekarang memanggil `pyt.kepak()`, jadi Pyt benar-benar naik dan menyapa Rin di tinggi 2.
   - **[cek] Simpan `pyt.riv` di editor Rive.** Perubahan sudah diekspor ke `res/raw/pyt.riv`.

## 2026-12-07: kartu XP dan streak di Profil, layar pencapaian putih penuh

- Kartu Total XP dan Streak di Profil kini bisa diketuk dan membuka `LayarPencapaian` yang sama dengan chip Beranda. Tombol XP menuju Beri Makan, tombol Streak menuju Peta.
- `LayarPencapaian`: latar window dan bilah status/navigasi diisi `PytWarna.permukaan` tanpa redup bawaan dialog, sehingga tepi layar tidak keabu-abuan.
- Uji: `assembleDebug`, `testDebugUnitTest`, `lint` (0 galat). Di perangkat (Infinix X6880): kedua kartu membuka layarnya dengan latar putih penuh, "Beri makan Pyt" membuka Beri Makan, "Main sekarang" membuka Peta.

## Revisi soal cari bug (2026-12-08)

Soal salah urutan (L01-S6, L03-S5, L18-S5) bertanya "baris mana yang salah" padahal dua baris sama-sama bisa dianggap salah, jadi pemain tidak tahu apa yang dicari. Sekarang pertanyaannya menyebut jenis kesalahan ("Baris mana yang dijalankan terlalu cepat?") dan `barisSalah` hanya satu baris (baris `print` yang memakai nilai sebelum siap). Soal indentasi (L06-S5, L08-S5, L11-S6, L13-S5, L16-S5, L19-S5, L20-S6) dan L05-S6 juga menyebut jenis kesalahannya. `verifikasi_soal.py` dan `varian_soal.py` disesuaikan; menggantikan keputusan "array `barisSalah`" di catatan 2 di atas.
