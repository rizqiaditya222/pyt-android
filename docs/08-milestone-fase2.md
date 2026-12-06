# 08 · Milestone fase 2

Lanjutan `07-milestone.md`. Aturannya sama: satu milestone per sesi Claude Code bila memungkinkan, diakhiri build + test + lint hijau, commit, dan catatan di `docs/CATATAN.md`.

Fase 2 mengubah satu level dari satu puzzle menjadi **7 soal** (6 soal latihan + misi), lalu menambah lapisan gamifikasi, Review, Tantangan Harian, dan Kamus.

## Sumber rancangan

| Berkas | Isi | Simpan di |
| --- | --- | --- |
| `Susunan_Soal_12_Level.md` | 6 soal latihan per level, aturan, usulan format | `docs/Susunan_Soal_12_Level.md` |
| `Aset_Visual.md` | Daftar aset, nama berkas, prioritas | `docs/Aset Visual.md` |
| Mockup kanvas "Pyt — Mockup Layar Pelengkap" | 20 layar baru | `design/screens/v2/png` (780×1688, 390×844 dp @2x), sumber di `design/screens/v2/sumber` |

Penamaan di mockup yang mengikuti data: label lencana mengikuti `Aset_Visual.md` (bukan "Penyimpan Nilai"/"Penjinak Loop" di mockup), dan judul/teks level mengikuti `data/spec`.

---

## Keputusan sebelum mulai

Lanjutan penomoran K di CATATAN. Isi sebelum milestone yang terdampak.

| Kode | Pertanyaan | Usulan | Dibutuhkan di |
| --- | --- | --- | --- |
| **K15** | Navigasi: bottom nav 5 tab (Beranda, Peta, Latihan, Peringkat, Profil) atau Peta tetap layar utama dengan XP/streak di kepala peta | **Diputuskan 2026-12-04: bottom nav 5 tab persis mockup.** Latihan dan Peringkat menampilkan layar "Segera" sampai M12/M13 | M11 |
| **K16** | Batas "hari" untuk streak, target harian, dan tantangan | **Diputuskan 2026-12-04:** server menyimpan `zonaWaktu` pengguna (dikirim perangkat saat masuk dan bersama hasil), hari dihitung dengan zona itu | M10 |
| **K17** | XP dihitung di server atau klien | **Diputuskan 2026-12-04: server**, dari hasil yang dikirim. Klien hanya menampilkan perkiraan saat luring. Mengulang level: maks. 5 XP per kali ulang | M10 |
| **K18** | Penilaian `susun_blok` latihan | **Precompute**, sama dengan misi (aplikasi tidak menjalankan Python). Aturan 5 di Susunan Soal versi baru sudah sesuai | M7 |
| **K19** | Soal latihan disesuaikan dengan keputusan level yang sudah ada | L07 memakai `range(4)` (tiga batu + tepi), jadi bingkai cerita L07 menyebut 4 lompatan. L06 S3–S6 tetap sah karena hanya membahas aturan `elif`. L03 sudah sesuai urutan baru (jalan dulu, baru menyapa) | M7 |
| **K20** | Soal salah diulang sampai benar, atau sekali saja | **Diputuskan 2026-12-03: diulang sampai benar** (aturan 4 Susunan Soal). Soal yang pernah salah tetap dicatat untuk Review. Urutan pilihan diacak ulang setiap kali soal tampil | M8 |
| **K25** | Balon ucapan Pyt di soal latihan (mockup 16–18) | **Diputuskan:** field `bingkai` diisi untuk semua soal latihan (draf), tampil sebagai `BalonUcapan` | M8 |
| **K26** | Petunjuk (bohlam) di soal latihan | **Diputuskan:** hanya `susun_blok` latihan (satu tingkat, field `petunjuk`) dan misi. Soal pilihan tanpa petunjuk | M8 |
| **K27** | Bilah progres level | **Diputuskan:** 6 segmen + bintang misi (mockup 15–20). Segmen soal aktif kuning, soal yang salah merah, soal selesai biru | M8 |
| **K21** | Hearts/nyawa | Tidak ada (keputusan desain) | M8 |
| **K22** | Precompute L12 (257.040 susunan sah) terlalu besar untuk berkas jejak | **Diputuskan 2026-12-04:** susunan yang memakai blok `sintaksSalah` (`if tinggi = 2:`) dinilai lokal sebagai SyntaxError seperti indentasi, sisanya di-precompute. Berkas jejak tetap satu JSONB per level, dikirim dan dibundel dengan gzip | M9 |
| **K23** | Peringkat mingguan butuh banyak pengguna, sementara uji tertutup kecil | Jadikan opsional (M13). Tampilkan hanya bila liga berisi ≥ 5 pengguna | M13 |
| **K24** | Onboarding target harian ditampilkan kapan | **Diputuskan 2026-12-04:** setelah Cerita 6, sebelum Pembuka L01 pertama kali | M11 |
| **K28** | Tutorial awal untuk pengguna baru | **Diputuskan 2026-12-06:** tur sorotan (layar diredupkan, satu bagian disorot, Pyt menjelaskan lewat balon, Lanjut/Lewati). Dua tur: Beranda (6 langkah, saat Beranda pertama tampil setelah Onboarding) dan misi (4 langkah, di puzzle pertama). Penanda per akun di server (`pengguna.tutorial_dilihat`); akun yang sudah ada dianggap sudah melihat. Pengaturan punya "Lihat tutorial lagi" (hanya perangkat itu) | Fase 2 |

---

## M5 · Menyambungkan aplikasi ke backend

Tetap seperti di `07-milestone.md`. Dikerjakan lebih dulu, karena XP, streak, lencana, dan Review di fase 2 bergantung pada progres yang tersimpan di server.

---

## M7 · Format data soal latihan

- docs/05: tambah §Soal latihan. Jenis: `tebak_output`, `benar_salah`, `isi_rumpang`, `lacak_variabel`, `cari_bug`, `susun_blok`, dan `misi` (puzzle yang sudah ada, tidak berubah).
- Perluas `data/spec/Lxx.json` dengan daftar soal berurutan. Field umum: `id` (`L03-S1`), `jenis`, `bingkai` (kalimat Pyt yang mengaitkan soal dengan cerita), `konsep` (untuk Review dan Kamus), `umpanBalik`. Field per jenis mengikuti §Usulan format data di Susunan Soal. Kode ditandai backtick sesuai K1.
- Tambah `adeganPembuka` per level: dialog Pyt sebelum S1.
- `susun_blok` latihan: blok + `target.keluaran`, diproses `precompute.py` menjadi jejak seperti misi, tetapi tanpa `aksi`.
- Alat baru `tools/verifikasi_soal/`: jalankan setiap `kode` soal dengan Python, lalu pastikan:
  - keluaran `tebak_output` sama dengan pilihan kunci;
  - nilai `lacak_variabel` sama dengan hasil eksekusi;
  - `cari_bug` benar-benar galat atau salah, dan baris yang ditandai memang penyebabnya;
  - setiap pilihan pengecoh `isi_rumpang` menghasilkan hal lain dari kunci.

  Bila ada yang tidak sesuai, alat gagal dengan pesan per soal.
- Isi L01–L08 dari Susunan Soal, dengan penyesuaian K19. Teks bingkai dan umpan balik berstatus **draf** sampai direview pemilik proyek.
- Kotlin: `sealed interface Soal` dengan satu kelas per jenis, parser, dan test parser untuk semua soal L01–L08.
- `salinLevel` dan `npm run seed` ikut membawa soal latihan. Skema penyimpanan di backend disesuaikan dengan cara M4 menyimpan spec [tentukan].

Selesai bila: verifikasi soal lulus untuk 48 soal latihan L01–L08, jejak misi L01–L08 identik byte demi byte dengan sebelumnya, serta parser, seed, dan test backend lulus.

---

## M8 · Alur level 7 soal

- `SesiLevel` (domain): antrean soal, aturan ulang soal salah (K20), progres = soal selesai / jumlah soal (menyelesaikan K2), dan ringkasan sesi (akurasi, waktu, soal yang diulang).
- Komponen di docs/03, masing-masing dengan `@Preview`:
  - `KartuPilihan`: pilihan tebal untuk tebak output dan benar/salah, dengan keadaan dipilih, benar, dan salah.
  - `SoalRumpang`: pakai ulang chip isian dari Puzzle.
  - `TabelLacak`: tabel putaran dengan sel isian.
  - `KodeBisaDiketuk`: baris kode yang bisa diketuk untuk cari bug, dengan sorotan baris dan lembar perbaikan.
  - `SoalSusun`: pakai ulang `PapanSusun` tanpa peragaan.
  - Lembar umpan balik: pakai ulang `LembarBenar`/`LembarSalah`, ditambah satu kalimat penjelasan.
- Layar `Soal`: panggung level di atas dengan Pyt hanya berganti ekspresi (`neutral` → `excited`/`surprised`), tanpa input aksi. Bingkai cerita tampil sebagai `BalonUcapan`.
- Layar Misi yang sudah ada menjadi pembuka level dan menampilkan `adeganPembuka`. Puzzle yang sudah ada menjadi S7.
- Catat setiap jawaban sebagai `PercobaanSoal` (id soal, jawaban, benar, waktuMs) untuk Review, statistik konsep, dan data evaluasi skripsi. Ikut terkirim bersama hasil level (antrean WorkManager M5).
- Ringkasan diperluas menjadi Sesi Selesai: akurasi, waktu, dan soal yang diulang. XP dan streak menyusul dari M10. Sementara dihitung lokal dan ditandai sebagai perkiraan.
- Roborazzi untuk setiap jenis soal dalam keadaan menjawab, benar, dan salah.

Selesai bila: L01–L08 bisa dimainkan 7 soal dari Peta sampai Sesi Selesai, soal salah diulang sesuai K20, percobaan tersimpan dan terkirim, dan diuji di perangkat untuk minimal L01, L04, dan L07.

---

## M9 · Level 9–12

- `RiveKontrak`: View Model `Scene` (properti `posisi`, trigger `sapa`, `mentok`, `hinggap`, `kepakDiTempat`), artboard `level 9`, `level 10 & 11`, `level 12`. Jalankan RiveInspector dan catat nama final di docs/04.
- `data/spec/L09.json`–`L12.json`, termasuk soal latihan dari Susunan Soal. Precompute dengan keputusan K22 untuk L12.
- Perintah peragaan baru: `pyt.sapa()`, `pyt.kepak()`, `pyt.hinggap()`, serta meter tenaga L11 di Compose yang mengikuti nilai `tenaga`.
- Perulangan tidak berhenti (L10–L12): peragaan dihentikan setelah `PUTARAN_TIDAK_BERHENTI`, Pyt `confused`.
- Uji di perangkat: `anim_pyt_idle`, `anim_fx_confetti`, dan `anim_fx_peti` lewat RiveInspector.

Selesai bila: L09–L12 bisa dimainkan di perangkat, `npm run seed` mengimpor L01–L12, dan bab 4 bisa ditamatkan sampai menyapa Rin.

---

## M10 · Gamifikasi di backend

- Migrasi:
  - `pengguna`: kolom `zonaWaktu` (K16) dan `targetHarian` (XP).
  - `xp_log`: pengguna, sumber, jumlah, waktu, `idKlien` (idempoten).
  - `lencana_pengguna`: pengguna, kode lencana, waktu.
  - `riwayat_soal`: pengguna, id soal, benar, waktu.
  - `tantangan_harian`: pengguna, tanggal, daftar id soal, selesai.
- Aturan XP (docs/06, konstanta di satu tempat):

  | Sumber | XP |
  | --- | --- |
  | Soal latihan benar | 1 per soal |
  | Misi berhasil | 10 |
  | Level tanpa salah | +5 |
  | Combo 3 benar berturut-turut | +1 per soal berikutnya, maks. +5 |
  | Mengulang level yang sudah selesai | maks. 5 per level |
  | Sesi Review (5 soal) | 5 |
  | Tantangan harian | 10, +10 tanpa petunjuk |
  | Target harian tercapai (peti) | +10, sekali sehari |

- Streak dihitung dari `xp_log` per tanggal di zona pengguna.
- Lencana: 9 lencana P1 di Aset Visual. Diperiksa setiap kali hasil diterima, tidak pernah diberikan dua kali.
- Endpoint:
  - `POST /level/:id/hasil` diperluas: menerima jawaban latihan, server memeriksanya terhadap spec, lalu merespons `xpDidapat`, `streak`, `targetTercapai`, `lencanaBaru`.
  - `GET /profil`: total XP, streak (sekarang dan terbaik), level selesai, akurasi, XP 7 hari, penguasaan per konsep.
  - `PUT /profil/target`, `GET /lencana`.
- Test Supertest: XP hanya sekali per `idKlien`, streak benar di sekitar tengah malam di dua zona waktu berbeda, lencana tidak dobel, jawaban latihan palsu ditolak, XP mengulang level dibatasi.

Selesai bila: semua test lulus, termasuk 57 test M4, dan data XP, streak, dan lencana konsisten setelah seed ulang.

---

## M11 · Layar gamifikasi

- Navigasi sesuai K15. Tab aktif memakai ikon terisi dari `design/assets/visual`.
- Layar baru, dibandingkan dengan `design/screens/v2`:
  - **Beranda:** kepala dengan streak, XP, dan telur; misi harian (peti); kartu Lanjutkan level; empat pintasan.
  - **Profil & Statistik:** total XP, streak, level selesai, akurasi, grafik XP 7 hari, penguasaan konsep.
  - **Lencana:** koleksi terbuka/terkunci dan "hampir terbuka".
  - **Pengaturan:** target harian, pengingat, suara, animasi, akun, keluar.
  - **Onboarding target harian** (K24).
- Sesi Selesai versi akhir: XP dari server, baris streak 7 hari, lencana baru, `anim_pyt_rayakan`, dan `anim_fx_confetti`. Peti terbuka (`anim_fx_peti`) saat target harian tercapai.
- Pengingat harian lokal (WorkManager), izin `POST_NOTIFICATIONS` di API 33+. Pengingat tidak muncul bila target hari itu sudah tercapai.
- Profil dan lencana di-cache di Room untuk luring.

Selesai bila: setiap layar dibandingkan dengan mockup dan perbedaannya dicatat, satu hari belajar penuh (Beranda → level → Sesi Selesai → target tercapai → peti) berjalan di perangkat, dan streak bertambah keesokan harinya (diuji dengan mengubah jam perangkat).

---

## M12 · Review, Tantangan Harian, Kamus

- **Review:** server memilih 5 soal dari `riwayat_soal`. Prioritasnya soal yang terakhir salah, lalu konsep dengan akurasi terendah, lalu soal yang paling lama tidak muncul. Hanya soal dari level yang sudah dikerjakan. Bila kosong, tampilkan keadaan kosong. Layar: kartu "N soal menunggu", latih per konsep, "Sering keliru".
- **Tantangan Harian:** dibuat server sekali per tanggal pengguna, 5 soal campuran dari level yang sudah selesai, berbobot ke level terbaru. Terkunci sampai L01 selesai. Varian soal dari template bersifat opsional: bila dibuat, varian dihasilkan offline oleh `tools/varian_soal/` lalu lolos `verifikasi_soal`, tidak dibuat di perangkat.
- **Kamus:** `data/kamus/*.json` berisi 20 kartu (konsep, penjelasan, contoh kode, keluaran, catatan "Ingat"). Kartu terbuka saat level yang mengenalkannya selesai. Contoh kode ikut diverifikasi. Ilustrasi kartu (P2) menyusul. Selama belum ada, kartu tampil tanpa gambar.
- Endpoint: `GET /review`, `POST /review/hasil`, `GET /tantangan`, `POST /tantangan/hasil`, `GET /kamus`.

Selesai bila: Review hanya berisi soal yang pernah dikerjakan, tantangan sama sepanjang hari dan berganti keesokan harinya, kartu Kamus terbuka sesuai progres, dan semuanya diuji di perangkat.

---

## M13 · Peringkat dan sentuhan akhir (opsional)

- Peringkat mingguan (K23): `GET /peringkat`, liga sederhana tanpa naik/turun liga di fase ini.
- Efek: XP melayang, getar kartu saat salah, blok masuk slot, haptic ringan.
- Audio: SFX benar, salah, ketuk blok, level selesai. Sumber berlisensi CC0, dicatat di docs/04 atau docs baru `docs/LISENSI-ASET.md`. Bisa dimatikan di Pengaturan.
- Aset P2: ikon tipe soal, lencana sisanya, potret Mira/Kai/Rin, keadaan kosong.

---

## M6 · Rapikan (diperluas)

Seperti `07-milestone.md`, ditambah:
- Aksesibilitas soal baru: `contentDescription` untuk kartu pilihan dan baris cari bug, urutan baca TalkBack di tabel lacak, dan target sentuh 48 dp.
- Ekspor data evaluasi dari server (percobaan per soal, XP, streak, waktu belajar) ke CSV untuk analisis skripsi.
- Perbarui tabel ketertelusuran KF untuk fitur fase 2.

---

## Urutan dan target waktu

| Target | Milestone |
| --- | --- |
| Kemajuan 80% (11 Desember) | M5 → M7 → M8 → M10 → M11 (minimal Beranda, Profil, Sesi Selesai) |
| Sebelum semhas (21 Desember) | M9 → M12 → M6 |
| Jika masih ada waktu | M13 |

Bila waktu tidak cukup, potong dari bawah: Peringkat, varian soal tantangan, ilustrasi Kamus, lalu audio. Inti yang tidak boleh terpotong: 7 soal per level, 12 level, XP + streak + lencana, dan Sesi Selesai.

## Cara memulai sesi Claude Code

Beri instruksi singkat per sesi, misalnya:

> Kerjakan M7 di `docs/08-milestone-fase2.md`. Baca dulu docs/05 dan `docs/Susunan_Soal_12_Level.md`. Keputusan K18 dan K19 sudah diisi di §Keputusan. Tulis rencana dulu, tunggu persetujuan, lalu kerjakan sampai kriteria "Selesai bila" terpenuhi dan catat di CATATAN.
