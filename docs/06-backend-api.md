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
  ]
}
```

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
