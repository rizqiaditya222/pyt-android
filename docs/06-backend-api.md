# 06 · Backend dan API

Express.js + PostgreSQL. REST, JSON, HTTPS. Endpoint yang butuh autentikasi membaca `Authorization: Bearer <token akses>`.

## Endpoint

| Metode | Endpoint | Fungsi | Auth |
| --- | --- | --- | --- |
| POST | `/auth/daftar` | Nama + email + sandi. Membuat akun lalu langsung masuk (201). Sejak 2026-12-05 | – |
| POST | `/auth/masuk` | Email + sandi untuk akun yang sudah terdaftar. Sebelum 2026-12-05 email baru langsung dibuatkan akun | – |
| POST | `/auth/lupa-sandi` | Kirim kode 6 digit ke email (202, jawaban sama walau email tidak terdaftar) | – |
| POST | `/auth/atur-ulang-sandi` | Email + kode + sandi baru. Mencabut semua sesi lama lalu langsung masuk | – |
| POST | `/auth/google` | Verifikasi ID token Google, buat akun bila belum ada | – |
| POST | `/auth/refresh` | Tukar token refresh dengan pasangan token baru (rotasi) | token refresh |
| POST | `/auth/keluar` | Cabut token refresh | ya |
| GET | `/peta` | Status tiap level dan jumlah level selesai per bab | ya |
| GET | `/level/:id` | Spesifikasi level (isi `data/spec`) | ya |
| GET | `/level/:id/jejak` | Isi `data/generated/<id>.jejak.json` | ya |
| POST | `/level/:id/hasil` | Kirim daftar percobaan dan tandai level selesai. Respons memuat XP, streak, target harian, dan lencana baru (M10) | ya |
| GET | `/profil` | Total XP, streak, target harian, level selesai, akurasi, XP 7 hari, penguasaan per bab (M10) | ya |
| PUT | `/profil/target` | Ubah target harian (10, 20, 30, atau 50 poin) | ya |
| PUT | `/profil/foto` | Ubah foto profil: `{"fotoProfil": "pyt" \| "khai" \| "mira" \| "rin" \| null}`. Sejak 2026-12-06 | ya |
| POST | `/profil/peti` | Buka peti target harian hari ini: bonus `TARGET_HARIAN` dicatat sekali sehari bila target hari ini tercapai, menjawab `{"baru","bonus","apelDidapat","poin","apel","poinApel","targetHarian"}`. Sejak 2026-12-07 | ya |
| PUT | `/profil/tutorial` | Tandai tur tutorial sudah dilihat: `{"bagian": "beranda" \| "puzzle"}`, menjawab `{"tutorialDilihat": [...]}`. Idempoten. Sejak 2026-12-06 (K28) | ya |
| POST | `/profil/makan` | Beri Pyt apel: `{"idKlien", "jumlah"?}` (1–10, bawaan 1), tiap apel +10 XP. Sejak 2026-12-05 | ya |
| GET | `/lencana` | Semua lencana P1 dengan status terbuka dan progresnya | ya |

Respons galat seragam: `{"galat": {"kode": "EMAIL_TIDAK_VALID", "pesan": "..."}}`. Pesan dalam bahasa Indonesia tanpa jargon, karena bisa tampil ke pengguna.

### Contoh

`POST /auth/masuk`

```json
// permintaan
{"email": "rizqi@contoh.id", "kataSandi": "rahasia123"}
// respons 200
{"tokenAkses": "...", "tokenRefresh": "...", "pengguna": {"id": "...", "email": "...", "baru": true}}
```

Sandi salah untuk email yang sudah ada → 401 `SANDI_SALAH`. Sandi kurang dari 8 karakter → 400.

`GET /peta`

```json
{
  "bab": [{"urutan": 1, "judul": "Bukit Sarang", "konsep": "Variabel", "levelSelesai": 0, "jumlahLevel": 3}],
  "level": [
    {"id": "L01", "bab": 1, "urutan": 1, "judul": "Menetas", "status": "TERBUKA", "tersedia": true},
    {"id": "L03", "bab": 1, "urutan": 3, "judul": "Salam", "status": "TERKUNCI", "tersedia": false}
  ]
}
```

`tersedia: false` berarti datanya belum diimpor. Aplikasi menampilkannya terkunci dengan label "Segera".

`POST /level/:id/hasil`

```json
{
  "idKlien": "uuid-v4",              // idempotensi untuk pengiriman ulang dari antrean
  "selesai": true,
  "percobaan": [
    {"puzzleId": "L01-P1", "kunciSusunan": "b1:0|d1:0", "hasil": "SALAH", "petunjukDipakai": 1, "waktu": "2026-11-28T06:00:00Z"}
  ],
  "jawabanSoal": [                   // opsional (M8): jawaban soal latihan, termasuk ulangan
    {"soalId": "L01-S1", "jawaban": "Halo", "benar": true, "waktu": "2026-11-28T05:58:00Z", "durasiMs": 4200}
  ]
}
```

`jawabanSoal[].varian` (opsional, bawaan 0, 2026-12-06): nomor varian soal yang dijawab (docs/05 §Varian soal). 0 = soal asli, n = `spesifikasi.varianSoal[soalId][n-1]`. Server menilai ulang terhadap varian itu dan menolak varian yang tidak ada (422 `HASIL_TIDAK_SAH`). Field yang sama berlaku untuk `POST /review/hasil` dan `POST /tantangan/hasil`. `GET /review` dan `GET /tantangan` mengembalikan `soal: [{levelId, soalId, varian}]`: varian Review diundi setiap permintaan, varian Tantangan tetap untuk pengguna dan tanggal yang sama (benih `pengguna|tanggal|soalId`), jadi `tantangan_harian` tidak perlu kolom baru. `GET /level/:id` membawa `varianSoal` bila level punya varian; `templat` tidak dikirim.

`jawaban` ditulis dalam bentuk yang bisa dinilai ulang server: teks pilihan (tebak output, isi rumpang, lacak variabel), `true`/`false` (benar/salah), nomor baris mulai dari 1 (cari bug), atau kunci susunan (susun blok, dicocokkan ke `latihan` di berkas jejak). Server menghitung ulang `benar` dari spesifikasi level dan menolak kiriman bila berbeda. Kelengkapan tidak diwajibkan, agar antrean dari versi aplikasi lama tetap diterima.

Bila `selesai`, server menandai level SELESAI dan membuka level berikutnya (TERBUKA). Server memeriksa bahwa percobaan terakhir untuk setiap puzzle berhasil, dengan mencocokkan kunci susunannya ke jejak BENAR. Permintaan dengan `idKlien` yang sama tidak diproses dua kali.

## Basis data

| Tabel | Kolom penting |
| --- | --- |
| `pengguna` | `id` uuid, `email` unik, `kata_sandi_hash` (bcrypt, null untuk akun Google saja), `google_sub` unik null, `dibuat_pada` |
| `token_refresh` | `id`, `pengguna_id`, `token_hash`, `kedaluwarsa`, `dicabut` |
| `bab` | `urutan`, `judul`, `konsep` |
| `level` | `id` ('L01'), `bab_urutan`, `urutan`, `judul`, `spesifikasi` JSONB |
| `jejak_level` | `level_id`, `isi` JSONB (isi berkas jejak), `versi` |
| `progres_level` | `pengguna_id`, `level_id`, `status` (TERBUKA/SELESAI), `selesai_pada` |
| `percobaan` | `pengguna_id`, `puzzle_id`, `kunci_susunan`, `hasil`, `petunjuk_dipakai`, `waktu` |
| `kiriman_hasil` | `id_klien` unik, `pengguna_id`, `diterima_pada` |
| `percobaan_soal` | `pengguna_id`, `level_id`, `soal_id`, `jawaban`, `benar`, `waktu`, `durasi_ms`, `id_klien` (migrasi 002, M8), `varian` (migrasi 009, bawaan 0). Juga dipakai sebagai riwayat soal untuk Review (M12); statistik tetap per `soal_id` dasar |
| `pengguna` (migrasi 003) | tambahan `zona_waktu` (IANA, bawaan `Asia/Jakarta`) dan `target_harian` (10/20/30/50, bawaan 20) |
| `xp_log` | `pengguna_id`, `sumber`, `jumlah`, `waktu`, `tanggal` (hari lokal saat XP didapat), `level_id`, `id_klien`. Unik per (`id_klien`, `sumber`) dan satu `TARGET_HARIAN` per pengguna per tanggal |
| `lencana_pengguna` | `pengguna_id` + `kode` (kunci), `waktu`, `id_klien` |
| `tantangan_harian` | `pengguna_id` + `tanggal` (kunci), `soal_id` text[], `selesai`. Diisi di M12 |

Level tanpa baris `progres_level` dianggap terkunci, kecuali L01 yang selalu terbuka. Telur bab dihitung dari jumlah level selesai per bab, tidak disimpan.

Jejak per level disimpan sebagai satu JSONB. **Diputuskan 2026-12-04 (M9, K22):** tetap satu JSONB walau L09–L12 lebih besar (L09 3,7 MB, L12 3 MB setelah blok `sintaksSalah` dinilai lokal). `GET /level/:id/jejak` dikirim gzip bila klien memintanya (dikompres sekali per versi, disimpan di memori), dan assets APK sudah terkompres.

Migrasi memakai berkas SQL berurutan (mis. node-pg-migrate). `npm run seed` membaca `data/spec/*.json` dan `data/generated/*.jejak.json` lalu meng-upsert `bab`, `level`, dan `jejak_level`.

## Keamanan

- bcrypt untuk sandi. Token refresh disimpan sebagai hash.
- JWT akses berumur pendek [tentukan, mis. 15 menit], refresh lebih panjang [tentukan, mis. 30 hari], dengan rotasi.
- Batasi laju `/auth/*`.
- `GOOGLE_CLIENT_ID` untuk verifikasi audiens ID token.
- Jangan pernah log sandi atau token.

## Pengujian

Jest + Supertest dengan basis data uji (container terpisah atau skema sementara). Minimal: alur masuk email (baru, lama, sandi salah), refresh dan keluar, peta untuk pengguna baru, hasil membuka level berikutnya, idempotensi `idKlien`, penolakan hasil yang kunci susunannya bukan jejak BENAR.

## Penerapan M4 (2026-12-02)

Detail yang belum diatur di atas dan diputuskan saat M4.

Body permintaan `/auth/google`: `{"idToken": "..."}`. Body `/auth/refresh` dan `/auth/keluar`: `{"tokenRefresh": "..."}`. Respons refresh: `{"tokenAkses", "tokenRefresh"}`. Keluar menjawab 204.

Respons `POST /level/:id/hasil`:

```json
{"levelId": "L01", "status": "SELESAI", "levelBerikutnya": {"id": "L02", "status": "TERBUKA"}, "duplikat": false}
```

`duplikat: true` bila `idKlien` sudah pernah diterima. Respons tetap 200 dan berisi status terkini, jadi antrean di aplikasi boleh menganggapnya terkirim.

| Kode galat | Status | Kapan |
| --- | --- | --- |
| `EMAIL_TIDAK_VALID`, `SANDI_TIDAK_VALID` | 400 | validasi `/auth/masuk`, `/auth/daftar`, `/auth/lupa-sandi`, `/auth/atur-ulang-sandi` |
| `NAMA_TIDAK_VALID` | 400 | nama kosong atau lebih dari 40 karakter |
| `KODE_SALAH` | 400 | kode bukan 6 angka atau tidak cocok (dihitung, maks. 5 per kode) |
| `KODE_KEDALUWARSA` | 400 | kode lewat 10 menit, sudah dipakai, diganti kode baru, atau sudah 5 kali salah |
| `AKUN_TIDAK_ADA` | 401 | `/auth/masuk` dengan email yang belum terdaftar |
| `EMAIL_TERDAFTAR` | 409 | `/auth/daftar` dengan email yang sudah ada |
| `PERMINTAAN_TIDAK_VALID` | 400 | bentuk body lain tidak sesuai |
| `SANDI_SALAH` | 401 | sandi salah |
| `MASUK_DENGAN_GOOGLE` | 401 / 409 | akun dibuat lewat Google (tanpa sandi), lalu masuk (401) atau daftar (409) dengan email |
| `TOKEN_GOOGLE_TIDAK_VALID` | 401 | ID token gagal diverifikasi atau email belum terverifikasi Google |
| `TOKEN_TIDAK_VALID` | 401 | token akses atau refresh tidak sah, sudah dicabut, atau sudah dirotasi |
| `TOKEN_KEDALUWARSA` | 401 | token akses habis. Aplikasi memanggil `/auth/refresh` |
| `APEL_KURANG` | 409 | `POST /profil/makan` dengan apel yang tidak cukup |
| `FOTO_TIDAK_VALID` | 400 | `PUT /profil/foto` dengan nilai selain pyt, khai, mira, rin, atau null |
| `PETI_BELUM_PENUH` | 409 | `POST /profil/peti` sebelum target harian hari ini tercapai |
| `TUTORIAL_TIDAK_VALID` | 400 | `PUT /profil/tutorial` dengan bagian selain beranda atau puzzle |
| `TARGET_TIDAK_VALID` | 400 | `PUT /profil/target` dengan nilai selain 10, 20, 30, 50 |
| `LEVEL_TERKUNCI` | 403 | hasil untuk level yang belum terbuka |
| `LEVEL_TIDAK_ADA` | 404 | level tidak dikenal atau datanya belum diimpor |
| `AKUN_BENTROK`, `ID_KLIEN_DIPAKAI` | 409 | email sudah tertaut ke akun Google lain, atau `idKlien` milik pengguna/level lain |
| `HASIL_TIDAK_SAH` | 422 | puzzle bukan bagian level, percobaan terakhir sebuah puzzle bukan jejak BENAR, jawaban untuk soal yang bukan soal latihan level ini, atau nilai `benar` jawaban latihan berbeda dengan penilaian server |
| `TERLALU_SERING` | 429 | batas laju `/auth/*` |
| `GOOGLE_BELUM_SIAP` | 503 | `GOOGLE_CLIENT_ID` belum diisi |
| `LUPA_SANDI_BELUM_SIAP` | 503 | SMTP (`SMTP_HOST`, `SMTP_USER`, `SMTP_PASS`) belum diisi |
| `EMAIL_GAGAL` | 503 | email kode gagal dikirim SMTP |

Aturan lain:
- Daftar dan lupa sandi (2026-12-05): `pengguna.nama` (migrasi 005) diisi saat daftar, atau dari nama profil Google untuk akun Google baru; penautan Google tidak menimpa nama yang sudah ada. `GET /profil` memuat `nama`, dan Peringkat memakai `nama` bila ada, selain itu bagian lokal email. Kode lupa sandi disimpan sebagai hash SHA-256 di `reset_sandi`, berlaku 10 menit, maks. 5 tebakan salah, kode baru menonaktifkan kode lama, dan permintaan kode ulang paling cepat 60 detik (permintaan lebih cepat tetap dijawab 202 tanpa email). Akun Google saja boleh membuat sandi lewat kode. Email dikirim lewat SMTP (`nodemailer`, Gmail dengan App Password).
- Email dinormalkan (trim, huruf kecil). Masuk dengan Google memakai akun email yang sama bila emailnya terverifikasi Google, lalu menautkan `google_sub`.
- Rotasi refresh: token lama dicabut. Token yang sudah dicabut lalu dipakai lagi dianggap bocor, jadi semua token refresh pengguna itu dicabut.
- "Percobaan terakhir" = urut menurut `waktu`, lalu urutan dalam array. Kiriman `selesai: false` hanya menyimpan percobaan. Kunci yang tidak ada di jejak (mis. indentasi yang ditolak lokal) boleh ada di percobaan selain yang terakhir.
- Level berikutnya = level dengan `urutan` global berikutnya, termasuk lintas bab dan level yang belum tersedia (tampil "Segera"). Level SELESAI tidak diturunkan saat diulang.
- `GET /level/:id` dan `/jejak` tidak memeriksa status terkunci, agar aplikasi bisa meng-cache semua level. Jejak memakai `ETag` (16 hex pertama SHA-256 berkas jejak, sama dengan kolom `versi`) dan menjawab 304 untuk `If-None-Match`.
- Katalog 4 bab dan 12 judul level ada di `backend/src/db/katalog.js`, supaya level tanpa data tetap muncul di peta. Judul dari spec menimpa judul katalog saat seed. Seed gagal bila `bab`/`urutan` spec berbeda dari katalog.
- Umur token akses 15 menit dan refresh 30 hari (sementara, `UMUR_TOKEN_AKSES`/`UMUR_TOKEN_REFRESH`). Batas laju 20 permintaan per 15 menit per IP (`BATAS_LAJU_AUTH`).

## Gamifikasi M10 (2026-12-04)

Keputusan: K16 hari dihitung di zona perangkat, K17 XP dihitung server, mengulang level dibatasi 5 XP per kali ulang. Aturan XP ada di `backend/src/aturan/xp.js`, hari dan streak di `aturan/hari.js`, lencana di `aturan/lencana.js`.

`zonaWaktu` (nama IANA, mis. `Asia/Makassar`) opsional di body `/auth/masuk`, `/auth/google`, dan `/level/:id/hasil`. Zona yang tidak dikenal diabaikan, bukan ditolak.

Respons `POST /level/:id/hasil` (tambahan M10, juga pada `duplikat: true` dengan XP dan lencana yang dulu diberikan):

```json
{
  "levelId": "L01", "status": "SELESAI", "levelBerikutnya": {"id": "L02", "status": "TERBUKA"}, "duplikat": false,
  "xpDidapat": 35,
  "rincianXp": [{"sumber": "LATIHAN", "jumlah": 6}, {"sumber": "MISI", "jumlah": 10}, {"sumber": "TANPA_SALAH", "jumlah": 5},
                {"sumber": "COMBO", "jumlah": 4}, {"sumber": "TARGET_HARIAN", "jumlah": 10}],
  "streak": {"sekarang": 1, "terbaik": 1},
  "targetHarian": {"target": 20, "xpHariIni": 25, "tercapai": true},
  "targetTercapai": true,
  "lencanaBaru": [{"kode": "baru_menetas", "nama": "Baru Menetas"}, {"kode": "tanpa_cela", "nama": "Tanpa Cela"}]
}
```

Aturan perhitungan:
- `LATIHAN`: 1 per soal latihan yang jawaban **pertamanya** benar. `MISI`: 10 bila `selesai`. `TANPA_SALAH`: 5 bila semua jawaban pertama latihan benar dan percobaan pertama setiap puzzle BENAR.
- `COMBO`: semua jawaban latihan dan percobaan misi diurutkan menurut waktu. Setiap jawaban benar setelah 3 benar berturut-turut memberi +1, paling banyak +5 per kiriman. Jawaban salah memutus combo.
- `ULANG_LEVEL`: bila level sudah SELESAI sebelum kiriman, semua XP di atas digabung dan dibatasi 5.
- `TARGET_HARIAN`: +10 sekali per hari, saat XP hari itu (tanpa bonus) mencapai `target_harian`.
- Hari XP = tanggal lokal dari waktu jawaban terakhir di kiriman (agar antrean luring masuk ke hari dimainkan), dibatasi tidak melewati waktu server. Tanggal disimpan di `xp_log.tanggal`.
- Streak = hari berurutan yang punya XP. `sekarang` dihitung dari hari ini, atau dari kemarin bila hari ini belum ada XP. `terbaik` = rangkaian terpanjang.
- Lencana P1 (Aset_Visual.md): `baru_menetas` (L01), `bab1`–`bab4` (semua level bab selesai), `reuni` (bab 2, 3, 4), `streak3`, `streak7` (streak terbaik), `tanpa_cela`. Diperiksa setiap hasil diterima, tidak pernah diberikan dua kali.

`GET /profil`:

```json
{
  "email": "pyt@contoh.id", "bergabung": "2026-11-28T06:00:00.000Z",
  "totalXp": 120, "streak": {"sekarang": 3, "terbaik": 5},
  "targetHarian": {"target": 20, "xpHariIni": 12, "tercapai": false}, "zonaWaktu": "Asia/Jakarta",
  "levelSelesai": 4, "akurasi": 82,
  "xp7Hari": [{"tanggal": "2026-11-28", "xp": 0}, "... 7 hari, terakhir = hari ini"],
  "penguasaan": [{"bab": 1, "konsep": "Variabel", "persen": 67}, {"bab": 4, "konsep": "...", "persen": null}]
}
```

`akurasi` = persen seluruh jawaban latihan yang benar (null bila belum ada). `penguasaan` per bab = soal latihan bab itu yang pernah dijawab benar dibanding semua soal latihan bab yang datanya sudah diimpor (null bila belum ada data).

### Apel (2026-12-05)

Poin yang dicatat di `xp_log` (latihan, misi, combo, Review, Tantangan, bonus target) tidak lagi langsung menjadi XP. Setiap 10 poin = 1 apel, dan XP baru bertambah saat apel dimakan Pyt (`POST /profil/makan`, tabel `makan_apel`, migrasi 006). Streak, target harian, grafik 7 hari, dan Peringkat tetap memakai poin.

- `apel` = floor(poin / 10) − apel dimakan, `poinApel` = poin % 10 (progres menuju apel berikutnya), `totalXp` = apel dimakan × 10.
- `GET /profil` menambah `poin`, `apel`, `apelDimakan`, `poinApel`; `totalXp` kini XP dari makan.
- Jawaban `POST /level/:id/hasil`, `/review/hasil`, dan `/tantangan/hasil` menambah `apelDidapat`, `apel`, `poinApel`. `xpDidapat` tetap berarti poin kiriman itu.
- `POST /profil/makan` idempoten per `idKlien`: kiriman ulang menjawab `duplikat: true` tanpa memotong apel lagi. Respons `{"xpDidapat", "duplikat", "totalXp", "apel", "apelDimakan", "poinApel"}`.

`PUT /profil/target` body `{"targetHarian": 30}`, respons sama. `GET /lencana`: `{"lencana": [{"kode", "nama", "syarat", "terbuka", "waktu", "progres": {"nilai", "target"}}]}`, sembilan lencana urut Aset_Visual. Lencana yang sudah dimiliki selalu berprogres penuh.

### Foto profil (2026-12-06)

Kolom `pengguna.foto_profil` (migrasi 007, CHECK pyt/khai/mira/rin, NULL = lingkaran inisial). `GET /profil` memuat `fotoProfil`, dan setiap peserta `GET /peringkat` memuat `fotoProfil`. `PUT /profil/foto` menjawab `{"fotoProfil"}`. Aplikasi menyimpan pilihan yang belum terkirim (DataStore `foto_tertunda`) dan mengirimnya lagi saat `segarkan` berikutnya, sama seperti target harian.

Kolom `pengguna.tutorial_dilihat` (migrasi 010, `text[]`, bawaan kosong; akun yang sudah ada diisi `{beranda,puzzle}`). `GET /profil` memuat `tutorialDilihat`. Aplikasi menganggap profil tanpa field ini (server lama) sudah melihat semua tur. Tur yang ditutup saat luring disimpan di DataStore `tutorial_tertunda`, berlaku langsung, dan dikirim saat `segarkan`. "Lihat tutorial lagi" di Pengaturan hanya mengisi `tutorial_ulang` di perangkat itu; server tidak diubah.
