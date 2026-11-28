# 04 · Kontrak Rive

Pembagian tugas:

- Rive menggambar Pyt, ekspresi, efek (bintang, tanda roar), latar adegan, latar peta, dan animasi prolog.
- Compose menggambar semua yang lain: bilah atas, balon ucapan, jendela kode, blok, lembar hasil, tombol, teks cerita, node level di peta.

Berkas disimpan di `android/app/src/main/res/raw/`:

- `story.riv`: prolog dan latar peta.
- `pyt.riv`: Pyt, menetas, panggung level, layar selesai.

Nama resource Android harus huruf kecil, jadi `Story.riv` dan `Pyt.riv` diganti nama menjadi `story.riv` dan `pyt.riv`.

## Isi berkas

### `story.riv`

| Artboard | Isi | Input | Dipakai di |
| --- | --- | --- | --- |
| `prolog1` | Kepulauan Awan | – | Cerita 1 |
| `prolog2` | Sarang dan empat telur, lalu badai, telur hilang, dan pagi | `isRaining` → `isGone` → `isMorning` | Cerita 2 sampai 5 |
| `chapter1` | Latar peta Bab 1 · Bukit Sarang | – | Peta, bagian bab 1 |
| `chapter2` | Latar peta Bab 2 · Hutan Jamur | – | Peta, bagian bab 2 |
| `chapter3` | Latar peta Bab 3 · Sungai Batu | – | Peta, bagian bab 3 |
| `chapter4` | Latar peta Bab 4 · Tebing Angin | – | Peta, bagian bab 4 |

### `pyt.riv`

| Artboard | Isi | Input / properti | Dipakai di |
| --- | --- | --- | --- |
| `head` | Kepala dasar dan ekspresi | View Model `Dragon`, enum `expression`: `neutral`, `excited`, `surprised`, `roar`, `confused` | Di-nest oleh artboard lain. Dipakai sendiri untuk Pyt kecil di node peta (`neutral`, `excited` saat level baru selesai) dan ilustrasi kartu misi (`neutral`) |
| `full` | Badan utuh dengan `head` di dalamnya | ikut `expression` | Loading |
| `hatch` | Prolog 3, telur menetas | `isOpen` | Cerita 6 |
| `level1` | Panggung Level 1 dan 2 (sarang dan Pyt), ekspresi dari `head` | `expression` | Layar Puzzle L01 dan L02 |
| `finish` | Perayaan setelah level selesai | Tidak ada. State machine berjalan otomatis dan berulang | Ringkasan |
| `cloud` | Awan dekorasi | – | Peta, di antara bab |

### Urutan prolog

| Bagian cerita | Artboard | Aksi saat bagian dibuka |
| --- | --- | --- |
| 1 · Kepulauan Awan | `story/prolog1` | – |
| 2 · Empat telur | `story/prolog2` | keadaan awal |
| 3 · Badai | `story/prolog2` | `isRaining` |
| 4 · Tinggal satu | `story/prolog2` | `isGone` |
| 5 · Pagi | `story/prolog2` | `isMorning` |
| 6 · Menetas | `pyt/hatch` | `isOpen` |

Bagian 2 sampai 5 memakai satu instance `prolog2` yang sama. Jangan memuat ulang artboard saat pindah bagian, cukup ubah inputnya, supaya transisinya mulus. Tombol Lewati langsung menuju Misi L01. Teks narator tetap dari Compose.

Yang perlu dicek dengan RiveInspector:
- Apakah `isRaining`, `isGone`, `isMorning`, dan `isOpen` berupa Boolean, Trigger, atau properti View Model.
- Apakah ketiganya kumulatif (`isGone` dinyalakan saat `isRaining` masih true) atau saling menggantikan.
- Apa yang terjadi kalau pemain menekan kembali dari bagian 4 ke bagian 3. Kalau inputnya tidak bisa dibalik, tombol kembali di cerita dinonaktifkan [tentukan].

### Peta

Peta digulir vertikal. Susunannya dari atas ke bawah: `chapter1`, `cloud`, `chapter2`, `cloud`, `chapter3`, `cloud`, `chapter4`, sesuai urutan di `design/screens/PetaPenuh.png` [cek arah dengan desain]. Setiap latar ditampilkan dengan Fit.FitWidth. Node level 1 sampai 12, kartu level aktif, dan kepala peta digambar Compose di atasnya. Posisi node disimpan sebagai koordinat relatif terhadap latar bab, di satu berkas konstanta.

Peta memuat empat artboard Rive sekaligus. Ukur memori dan frame rate di perangkat API 24. Kalau berat, hentikan animasi bab yang tidak terlihat.

## Langkah pertama di M3: RiveInspector

Jangan menebak nama. Buat layar debug `RiveInspector` (hanya di build debug) yang memuat kedua berkas lalu mencetak ke layar dan Logcat:

- daftar artboard per berkas
- state machine di tiap artboard, beserta input-nya (nama dan tipe)
- View Model dan propertinya (nama, tipe, nilai enum)
- event yang dilaporkan saat state machine berjalan

Layar ini juga punya kontrol untuk mengubah `expression` dan menembak setiap input secara manual. Hasil inspeksi ditulis ke bagian "Nama final" di bawah, lalu semua nama dipindahkan ke `RiveKontrak.kt`.

## Nama final

Diisi dari hasil RiveInspector di M3.

## Kontrak yang dibutuhkan layar Puzzle

| Kebutuhan | Bentuk | Status |
| --- | --- | --- |
| Ganti ekspresi | `Dragon.expression` di artboard `level1` | Ada |
| Mulut bicara selama balon tampil | mis. `bicara` | Belum ada. Fase 1 jalan tanpa ini: balon tampil, mulut diam |
| Tahu kapan animasi satu langkah selesai | Rive Event, mis. `selesai` | Belum dibutuhkan untuk L01 dan L02 karena tidak ada gerak pindah tempat. Pakai durasi cadangan |
| Posisi kepala Pyt untuk balon ucapan | Koordinat relatif tetap untuk artboard `level1` | [tentukan] dengan mengukur di perangkat |
| Aksi gerak (jalan, lompat, kepak, ambil) | Trigger atau properti per aksi | Mulai Level 3 |

## Pemetaan hasil ke ekspresi

| Saat | `expression` |
| --- | --- |
| Menyusun, peragaan berjalan | `neutral` |
| Benar | dari `umpanBalik.ekspresi` (L01: `excited`, L02: `roar`) |
| Salah | `surprised` |
| Galat, galat sebelum berjalan, tidak berhenti | `confused` |
| Coba lagi | kembali `neutral` |

Nilai ekspresi selalu diambil dari data level (`umpanBalik[i].ekspresi`), bukan dari tabel ini di kode.

## Implementasi di Compose

- Satu komponen `PanggungRive` yang membungkus view Rive dan mengimplementasikan antarmuka domain `PanggungPeragaan`:

  ```kotlin
  interface PanggungPeragaan {
      suspend fun setEkspresi(ekspresi: String)
      suspend fun bicara(aktif: Boolean)
      suspend fun aksi(perintah: String)   // menunggu event selesai, dengan batas waktu
  }
  ```

- Komponen pembungkus umum `RiveArtboard(berkas, artboard, ...)` dipakai ulang untuk prolog, peta, loading, dan selesai.
- Semua nama berkas, artboard, state machine, input, properti, dan event hanya ada di `RiveKontrak.kt`.
- Bila input atau event yang diharapkan tidak ada di berkas, jangan crash. Catat peringatan di Logcat, lalu lanjut dengan durasi cadangan dari `DurasiPeragaan`.
- Panggung tidak boleh dimuat ulang saat pindah antara mode susun, peragaan, dan hasil.
- Selama M2 (sebelum M3), pakai PNG di `design/assets/` sebagai pengganti sementara.
