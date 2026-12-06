# 01 · Produk dan cakupan

## Ringkasan

Pyt adalah aplikasi Android untuk belajar Python dasar. Pemain menyusun blok kode (gaya Parsons problem), lalu menekan Jalankan. Naga Pyt memperagakan hasil eksekusi susunan itu baris demi baris: berbicara (print), bergerak, atau berhenti karena galat. Setelah itu muncul umpan balik singkat yang menjelaskan apa yang terjadi.

Aplikasi tidak menjalankan Python. Semua susunan yang mungkin sudah dijalankan sebelumnya oleh skrip precompute, dan aplikasi hanya mencari jejak berdasarkan kunci susunan.

## Cerita

Di Kepulauan Awan, badai menerbangkan tiga dari empat telur naga. Telur yang tersisa menetas menjadi Pyt. Pyt belajar bernama, bersuara, berjalan, lalu menjemput saudaranya Mira, Kai, dan Rin.

4 bab × 5 level = 20 level, satu puzzle per level (perluasan 2026-12-06, dulu 4 × 3 = 12; lihat docs/CATATAN.md):

| Bab | Latar | Materi | Level |
| --- | --- | --- | --- |
| 1 | Bukit Sarang | Variabel dan print | 1 Menetas, 2 Suara Pertama, 3 Hari Kedua, 4 Nama Lengkap, 5 Salam |
| 2 | Hutan Jamur | Percabangan | 6 Jamur yang Menyala, 7 Kiri atau Kanan, 8 Siap Melangkah, 9 Semak Berduri, 10 Tiga Jalan |
| 3 | Sungai Batu | Perulangan for | 11 Menyeberangi Batu, 12 Batu Bernomor, 13 Hitung Mundur, 14 Kumpulkan Kerikil, 15 Menghitung Pohon |
| 4 | Tebing Angin | Perulangan while | 16 Belajar Terbang, 17 Tenaga Sayap, 18 Hitung Kepakan, 19 Seru di Langkan, 20 Rin di Tebing |

## Cakupan fase 1 (sekarang)

Animasi siap sampai Level 2. Fase 1 adalah aplikasi lengkap end-to-end, tapi kontennya Level 1 dan 2 saja.

Masuk ke fase 1:

1. Loading, pilih cara masuk, masuk dengan email (email baru otomatis dibuatkan akun), masuk dengan Google.
2. Cerita pembuka 6 bagian. Hanya muncul sekali, bisa dilewati.
3. Peta 12 level. Level 1 dan 2 bisa dimainkan. Level 3 sampai 12 tampil terkunci. Kalau data levelnya belum ada, beri label "Segera" [cek teks dengan pemilik proyek].
4. Kartu misi, layar susun blok, peragaan, umpan balik (Benar, Salah, Galat), petunjuk 3 tingkat, ringkasan level.
5. Progres tersimpan ke server, plus cache lokal agar Level 1 dan 2 tetap bisa dimainkan tanpa koneksi.
6. Backend: autentikasi, peta, level, jejak, hasil.

Belum masuk fase 1: layar akun lengkap, efek suara.

Tambahan sebelum M4 (2026-12-02, permintaan pemilik proyek): Level 3 sampai 8 ikut dibuat dan dibundel, termasuk indentasi, rumpang, dan baris tetap `kodeAwal`. Rancangannya mengikuti `docs/Alur 12 Level.md`. Teks misi, petunjuk, dan umpan balik L03–L08 masih draf dan menunggu review pemilik proyek. Level 9 sampai 12 menunggu animasi Rive.

## Kebutuhan fungsional yang dipenuhi fase 1

KF-01 masuk dan keluar, KF-02 peta dengan status level, KF-03 buka level berikutnya, KF-04 kartu misi, KF-05 adegan cerita bisa dilewati, KF-06 susun blok seret dan lepas, KF-08 blok pengecoh, KF-09 peragaan sesuai jejak dengan sorotan baris, KF-10 penjelasan kesalahan, KF-11 tanda baris penyebab, KF-12 petunjuk bertingkat, KF-13 coba ulang tanpa batas, KF-14 ringkasan, KF-16 progres tersimpan.

Nonfungsional: minSdk 24 / targetSdk 36, peragaan mulai < [tentukan] ms setelah Jalankan, teks Indonesia tanpa jargon, kata sandi di-hash, target sentuh ≥ 48dp.

## Konflik yang sudah diketahui

- Desain menulis "Level 1 · 3 soal" dan progres soal 1/3. Data saat ini satu puzzle per level. Ikuti data: tampilkan jumlah soal dari data, dan sembunyikan teks "Soal x/y" bila hanya ada satu puzzle. Model data tetap mendukung banyak puzzle per level.
- Desain Ringkasan Level 1 menulis "Pyt sudah punya nama dan bisa meraung", padahal meraung adalah materi Level 2. Teks ringkasan diambil dari data level (`adeganPenutup` dan `konsep`), bukan ditulis tetap.
- Latar adegan, peta, dan ilustrasi Pyt di desain adalah gambar contoh. Di aplikasi semuanya berasal dari `story.riv` dan `pyt.riv` (pemetaannya di docs/04).
