# 03 · Desain UI

Acuan visual utama adalah `design/screens/*.png`, hasil render dari desain final "Layar Level 1 Pyt" pada lebar 390 px (skala 2x). Untuk ukuran, warna, dan teks yang persis, baca `design/html/<Layar>.dc.html` (inline style). Gambar di HTML dirujuk sebagai `/_blob/<id>`. Peta id ke berkas ada di `design/assets/_peta_blob.md`.

Konversi: 1 px desain = 1 dp. Ukuran font px = sp.

## Gaya umum

Ceria, membulat, dan "tebal": tombol dan kartu punya bayangan padat di bawahnya (bukan blur), seperti tombol fisik. Latar langit biru muda. Kode memakai JetBrains Mono, teks lain memakai Nunito tebal (700–900).

### Token warna

| Token | Hex | Dipakai untuk |
| --- | --- | --- |
| `teks` | #10233A | teks utama |
| `teksNarasi` | #1B3550 | teks kotak cerita dan login |
| `teksSekunder` | #3E5A78 | subjudul, label kecil |
| `teksRedup` | #5E7389 | nomor baris, placeholder |
| `primer` | #2F6DB8 | tombol utama, progres |
| `primerBayangan` | #1F4F8A | bayangan tombol utama |
| `latarLangit` | #DCEFFA | latar layar level |
| `langitAtas` / `langitBawah` | #B9E1FA / #DDF1FD | gradien panggung |
| `permukaan` | #FFFFFF | kartu, lembar bawah |
| `permukaanKode` | #F2F7FC | isi jendela kode |
| `kepalaJendela` | #A9CDEF | strip atas jendela kode |
| `garisLembut` | #C9DCEA | bayangan kartu putih, garis putus-putus |
| `kuning` | #F2B530 | tombol aksen (Misi, "Beri ia nama") |
| `kuningBayangan` | #C48A12 | |
| `kuningLembut` | #FFF1C9 | blok penugasan, tombol Petunjuk |
| `kuningLembutBayangan` | #E8C66B | |
| `biruBlok` | #E3F1FB | blok print di area tersedia |
| `biruBlokBayangan` | #BCD8EC | |
| `kodeKeyword` | #2F78C8 | `print` |
| `kodeString` | #B85A0C | literal string |
| `sukses` | #2E7D4F | latar lembar Benar |
| `suksesTua` | #1E5C38 | |
| `galat` | #C0392B | garis baris penyebab, token penyebab |
| `galatLatar` | #FDECE9 | latar baris penyebab |
| `galatJudul` | #8C3413 | judul lembar Salah/Galat |
| `galatTeks` | #8E1F14 | label "penyebab", "berhenti" |

Ambil nilai lain yang belum ada di tabel langsung dari HTML, lalu tambahkan ke theme. Jangan menulis hex di layar.

### Bentuk dan bayangan

Radius yang dipakai: 10, 12, 14, 16, 18, 22, 26, 28 dp, dan pill penuh. Lembar bawah: 28 dp hanya di sudut atas.

Bayangan padat: `0 Ydp 0 warna`, dengan Y = 3, 4, 5, 6, atau 8. Buat satu modifier `Modifier.bayanganTebal(warna, y)` yang menggambar bentuk yang sama digeser Y ke bawah di belakang komponen. Saat tombol ditekan, isi turun Y dp dan bayangan hilang (efek tombol ditekan).

### Tipografi

Nunito variabel (`design/fonts/nunito_variable.ttf`, wght 200–1000) dan JetBrains Mono variabel (`jetbrains_mono_variable.ttf`, wght 100–800). Masukkan ke `res/font` dan pakai `FontVariation` untuk berat.

| Gaya | Ukuran | Berat |
| --- | --- | --- |
| Judul besar (Ringkasan) | 28 | 900 |
| Judul layar (Misi) | 26 | 900 |
| Judul lembar hasil | 20 | 900 |
| Teks narasi / tombol utama | 19 | 800–900 |
| Isi lembar hasil | 16 | 700, tinggi baris 1.5 |
| Kode | 15 | Mono 700 |
| Label | 13–15 | 800 |

Teks harus tetap rapi saat font scale 1.3. Uji ini.

## Komponen

| Komponen | Keterangan | Lihat |
| --- | --- | --- |
| `TombolTebal` | Varian primer (biru), aksen (kuning), lembut (kuning muda + ikon lampu), putih (di lembar hijau). Tinggi 48–56 dp | semua layar |
| `BilahAtasLevel` | Tombol tutup bulat 44 dp, progres soal (pill putih, isi biru), tombol petunjuk bulat kuning | Main, Peragaan |
| `JendelaKode` | Kartu dengan strip kepala (3 titik warna), baris bernomor. Tiap baris bisa berstatus: biasa, berjalan (kuning, label "berjalan"), penyebab (merah, label "penyebab"), berhenti (merah, label "berhenti"), redup (belum dijalankan). Chip nilai variabel di kanan, mis. `nama = Pyt` | Peragaan, Salah, Galat, Benar |
| `BarisSusunan` | Slot bernomor. Kosong: garis putus-putus "baris kosong". Terisi: blok dengan warna sesuai jenis | Main |
| `BlokKode` | Blok seret. Penugasan berlatar kuning muda, print berlatar biru muda. Pewarnaan sintaks sederhana (keyword, string) | Main |
| `BalonUcapan` | Gelembung putih, sudut kiri bawah 4 dp, bayangan padat 3 dp. Muncul di dekat kepala Pyt. Digambar Compose, posisinya mengikuti titik jangkar dari Rive [cek docs/04] | Peragaan, Salah, Galat, Benar |
| `LembarHasil` | Lembar bawah. Benar: hijau, ikon bintang, tombol putih Lanjut. Salah/Galat: putih, ikon tanda seru, judul merah bata, tombol Petunjuk + Coba lagi | Benar, Salah, Galat |
| `KotakNarasi` | Kartu putih bawah dengan label pembicara hitam, teks 19 sp, tombol Lanjut | Cerita1–6 |

## Layar

| Layar | Screenshot | Catatan |
| --- | --- | --- |
| Loading | `Loading.png` | Pyt + bilah progres. Rive `pyt/full` [tentukan, atau `head`], PNG sebagai cadangan |
| Pilih cara masuk | `PilihMasuk.png` | Email atau Google |
| Masuk dengan email | `MasukEmail.png` | Validasi email dan sandi minimal 8 karakter. Pesan galat di bawah isian |
| Cerita 1–6 | `Cerita1.png` … `Cerita6.png` | Indikator 6 segmen, Lewati, Lanjut. Bagian 6 memakai tombol kuning "Beri ia nama" menuju Misi L01. Latar: `story/prolog1`, `story/prolog2` (input bertahap), `pyt/hatch`. Urutan lengkap di docs/04. PNG di `design/assets/cerita*.png` sebagai cadangan |
| Peta | `Peta.png`, `PetaPenuh.png` | Kepala tetap (bab, telur 0/3, akun, progres x/12), peta bisa digulir, kartu level aktif di bawah. Node: terkunci, aktif (berdenyut), selesai. Latar: `story/chapter1`–`chapter4` dengan `pyt/cloud` di antara bab. Pyt kecil di node aktif: `pyt/head`. Node, label bab, dan kartu digambar Compose (docs/04) |
| Kartu misi | `Misi.png` | Judul misi, teks, "Perintah baru" dari data `misi.perintahBaru`, tombol Mulai. Ilustrasi atas: `pyt/head` dengan `neutral`, di atas latar gradien langit. PNG sebagai cadangan |
| Susun blok | `Main.png` | Panggung `pyt/level1` di atas, area kode di bawah: instruksi, baris susunan, blok tersedia, Jalankan. Jalankan aktif hanya bila semua baris terisi |
| Peragaan | `Peragaan.png` | Area susun diganti jendela kode. Baris aktif disorot "berjalan". Chip nilai variabel muncul saat PE-02/PE-03 |
| Benar | `Benar.png` | Lembar hijau. Semua baris berchip nilai |
| Salah | `Salah.png` | Baris penyebab merah. Judul, isi, tombol Petunjuk dan Coba lagi |
| Galat | `Galat.png` | Baris galat merah "berhenti", baris sesudahnya redup |
| Petunjuk | `Petunjuk.png` | 3 tingkat dibuka bertahap: arah umum, langkah, contoh serupa (label diubah 2026-12-02, lihat docs/05 §Petunjuk). Tidak menampilkan Pyt |
| Ringkasan | `Ringkasan.png` | Ilustrasi atas: `pyt/finish`. Telur bab dan progres bab, jumlah soal, percobaan, kesalahan diatasi, konsep, daftar kesalahan yang diatasi |

Interaksi susun blok (desain hanya menggambar keadaan diam, jadi ini spesifikasinya):

- Ketuk blok tersedia: blok masuk ke baris kosong pertama. Ketuk blok di baris: blok kembali ke area tersedia.
- Seret blok ke baris tertentu juga harus bisa. Seret di antara baris untuk menukar urutan.
- Blok kembar (mis. dua `print(suara)` di L02) tampil dua kali dan berperilaku sebagai dua blok terpisah.
- Tombol indentasi disembunyikan bila `indentMaksimal = 0`.
- Coba lagi mengembalikan ke mode susun dengan susunan terakhir tetap ada.

## Aksesibilitas

Target sentuh ≥ 48 dp (beberapa tombol 44 px di desain, perbesar area sentuhnya tanpa mengubah tampilan). `contentDescription` untuk Pyt dan ikon. Kontras teks minimal 4.5:1. Status baris (penyebab, berhenti) tidak boleh hanya dibedakan dengan warna: labelnya tetap tampil.
