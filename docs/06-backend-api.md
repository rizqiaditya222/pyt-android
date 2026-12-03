# 06 · Backend dan API

Express.js + PostgreSQL. REST, JSON, HTTPS. Endpoint yang butuh autentikasi membaca `Authorization: Bearer <token akses>`.

## Endpoint

| Metode | Endpoint | Fungsi | Auth |
| --- | --- | --- | --- |
| POST | `/auth/masuk` | Email + sandi. Email belum terdaftar langsung dibuatkan akun | – |
| POST | `/auth/google` | Verifikasi ID token Google, buat akun bila belum ada | – |
| POST | `/auth/refresh` | Tukar token refresh dengan pasangan token baru (rotasi) | token refresh |
| POST | `/auth/keluar` | Cabut token refresh | ya |
| GET | `/peta` | Status tiap level dan jumlah level selesai per bab | ya |
| GET | `/level/:id` | Spesifikasi level (isi `data/spec`) | ya |
| GET | `/level/:id/jejak` | Isi `data/generated/<id>.jejak.json` | ya |
| POST | `/level/:id/hasil` | Kirim daftar percobaan dan tandai level selesai | ya |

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
| `percobaan_soal` | `pengguna_id`, `level_id`, `soal_id`, `jawaban`, `benar`, `waktu`, `durasi_ms`, `id_klien` (migrasi 002, M8) |

Level tanpa baris `progres_level` dianggap terkunci, kecuali L01 yang selalu terbuka. Telur bab dihitung dari jumlah level selesai per bab, tidak disimpan.

Fase 1 menyimpan jejak per level sebagai satu JSONB karena datanya kecil. Kalau nanti satu level punya ratusan ribu susunan, pecah menjadi tabel `jejak` dan `susunan` [tentukan saat level 9 atau 12 dikerjakan].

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
| `EMAIL_TIDAK_VALID`, `SANDI_TIDAK_VALID` | 400 | validasi `/auth/masuk` |
| `PERMINTAAN_TIDAK_VALID` | 400 | bentuk body lain tidak sesuai |
| `SANDI_SALAH` | 401 | sandi salah |
| `MASUK_DENGAN_GOOGLE` | 401 | akun dibuat lewat Google (tanpa sandi), lalu masuk dengan email |
| `TOKEN_GOOGLE_TIDAK_VALID` | 401 | ID token gagal diverifikasi atau email belum terverifikasi Google |
| `TOKEN_TIDAK_VALID` | 401 | token akses atau refresh tidak sah, sudah dicabut, atau sudah dirotasi |
| `TOKEN_KEDALUWARSA` | 401 | token akses habis. Aplikasi memanggil `/auth/refresh` |
| `LEVEL_TERKUNCI` | 403 | hasil untuk level yang belum terbuka |
| `LEVEL_TIDAK_ADA` | 404 | level tidak dikenal atau datanya belum diimpor |
| `AKUN_BENTROK`, `ID_KLIEN_DIPAKAI` | 409 | email sudah tertaut ke akun Google lain, atau `idKlien` milik pengguna/level lain |
| `HASIL_TIDAK_SAH` | 422 | puzzle bukan bagian level, percobaan terakhir sebuah puzzle bukan jejak BENAR, jawaban untuk soal yang bukan soal latihan level ini, atau nilai `benar` jawaban latihan berbeda dengan penilaian server |
| `TERLALU_SERING` | 429 | batas laju `/auth/*` |
| `GOOGLE_BELUM_SIAP` | 503 | `GOOGLE_CLIENT_ID` belum diisi |

Aturan lain:
- Email dinormalkan (trim, huruf kecil). Masuk dengan Google memakai akun email yang sama bila emailnya terverifikasi Google, lalu menautkan `google_sub`.
- Rotasi refresh: token lama dicabut. Token yang sudah dicabut lalu dipakai lagi dianggap bocor, jadi semua token refresh pengguna itu dicabut.
- "Percobaan terakhir" = urut menurut `waktu`, lalu urutan dalam array. Kiriman `selesai: false` hanya menyimpan percobaan. Kunci yang tidak ada di jejak (mis. indentasi yang ditolak lokal) boleh ada di percobaan selain yang terakhir.
- Level berikutnya = level dengan `urutan` global berikutnya, termasuk lintas bab dan level yang belum tersedia (tampil "Segera"). Level SELESAI tidak diturunkan saat diulang.
- `GET /level/:id` dan `/jejak` tidak memeriksa status terkunci, agar aplikasi bisa meng-cache semua level. Jejak memakai `ETag` (16 hex pertama SHA-256 berkas jejak, sama dengan kolom `versi`) dan menjawab 304 untuk `If-None-Match`.
- Katalog 4 bab dan 12 judul level ada di `backend/src/db/katalog.js`, supaya level tanpa data tetap muncul di peta. Judul dari spec menimpa judul katalog saat seed. Seed gagal bila `bab`/`urutan` spec berbeda dari katalog.
- Umur token akses 15 menit dan refresh 30 hari (sementara, `UMUR_TOKEN_AKSES`/`UMUR_TOKEN_REFRESH`). Batas laju 20 permintaan per 15 menit per IP (`BATAS_LAJU_AUTH`).
