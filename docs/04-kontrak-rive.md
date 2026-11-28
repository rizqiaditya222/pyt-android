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

Hasil `RiveInspectorActivity` (build debug) dengan runtime `app.rive:rive-android:11.17.0`, dijalankan di Infinix X6880 (Android 15) pada 2026-11-28. Semua nama dibaca dari runtime, tidak ada yang ditebak. Bukti visual ada di `docs/rive-inspeksi/`.

### `story.riv`

| Artboard | Ukuran | State machine | Input | View Model terikat |
| --- | --- | --- | --- | --- |
| `prolog1` | 390 x 844 | `State Machine 1` | – | – |
| `prolog2` | 390 x 844 | `State Machine 1` | `isRaining` Boolean, `isGone` Boolean, `isMorning` Boolean | – |
| `chapter1` | 390 x 419 | `State Machine 1` | – | – |
| `chapter2` | 390 x 419 | `State Machine 1` | – | – |
| `chapter3` | 390 x 419 | `State Machine 1` | – | – |
| `chapter4` | 390 x 419 | `State Machine 1` | – | – |
| `Watermark` | 1920 x 1080 | `State Machine 1` | – | – |
| `NuRiveBrandmark01` | 800 x 800 | `State Machine 1` | – | – |
| `NuRiveWordmark01` | 800 x 400 | `State Machine 1` | – | – |

View Model: `ViewModel1` (instance `Instance`, tanpa properti, tidak terikat ke artboard mana pun). Enum: tidak ada.

### `pyt.riv`

| Artboard | Ukuran | State machine | Input | View Model terikat |
| --- | --- | --- | --- | --- |
| `head` | 500 x 443 | `State Machine 1` | `showStars` Boolean | `Dragon` |
| `full` | 464 x 786 | `State Machine 1` | – | `Dragon` |
| `hatch` | 390 x 844 | `State Machine 1` | `isOpen` Boolean | – |
| `level1` | 390 x 280 | `State Machine 1` | – | `Dragon` |
| `finish` | 390 x 387 | `State Machine 1` | – | `Dragon` |
| `cloud` | 441 x 283 | `State Machine 1` | – | – |
| `Watermark` | 1920 x 1080 | `State Machine 1` | – | – |
| `NuRiveBrandmark01` | 800 x 800 | `State Machine 1` | – | – |
| `NuRiveWordmark01` | 800 x 400 | `State Machine 1` | – | – |

View Model `Dragon` (instance `Instance`):

| Properti | Tipe | Nilai |
| --- | --- | --- |
| `expression` | Enum `Expression` | `excited`, `neutral`, `surprised`, `roar`, `confused` |

### Event

Tidak ada event di kedua berkas. Setiap state machine dijalankan 6 detik tanpa input (dengan View Model bawaan terikat), lalu diuji langsung dengan setiap input dan setiap nilai `expression`. `eventsReported` dan `RiveEventListener` tidak pernah melaporkan event.

### Perilaku yang teramati

- **`prolog2`** (`prolog2_input.png`): keadaan awal adalah siang dengan empat telur (Cerita 2). Input bekerja **berurutan dan hanya maju**: `isRaining` → badai, lalu `isGone` → tinggal satu telur, lalu `isMorning` → pagi. `isGone` tanpa `isRaining` lebih dulu tidak mengubah apa pun. Mengembalikan input ke `false` tidak membalik adegan. Jadi ketiganya kumulatif, dan mundur antarbagian cerita memang tidak bisa (keputusan M0 #6 tetap: mundur dinonaktifkan).
- **`hatch`** (`hatch_head.png`): `isOpen=true` memecahkan telur. `isOpen=false` tidak menutupnya kembali.
- **`expression`** (`level1_expression.png`): kelima nilai mengubah wajah Pyt di `level1` dan `head`. excited (bintang), surprised (mulut kecil), roar (mulut lebar + tanda raung), confused (tanda tanya), neutral (senyum). Nilai bawaan instance tidak dipakai. Aplikasi selalu mengatur `expression` secara eksplisit.
- **`head`**: `showStars=true` menampilkan bintang di samping kepala.
- **`finish`**, **`full`**, **`cloud`**, **`chapter1–4`**, **`prolog1`**: berjalan otomatis dan berulang tanpa input.

### Selisih dengan rencana di atas

| Rencana docs/04 | Hasil inspeksi |
| --- | --- |
| Nama state machine belum ditulis | Semua artboard memakai `State Machine 1` |
| `head` tanpa input | `head` punya input `showStars` (Boolean), tidak disebut di rencana |
| `finish` tanpa input | Benar, tetapi `Dragon` terikat ke `finish` |
| Panggung `level1` untuk layar Puzzle | Ukuran artboard 390 x 280, sedangkan panggung desain 300 dp (susun) dan 330 dp (peragaan). Perlu pilihan Fit saat disambungkan |
| `bicara` (mulut bicara) | Tidak ada, sesuai perkiraan (fase 1 tanpa gerak mulut) |
| Event `selesai` | Tidak ada, sesuai perkiraan (pakai `DurasiPeragaan`) |
| – | Artboard tambahan `Watermark`, `NuRiveBrandmark01`, `NuRiveWordmark01` di kedua berkas, serta `ViewModel1` kosong di `story.riv`. Tidak dipakai aplikasi |

## Kontrak yang dibutuhkan layar Puzzle

| Kebutuhan | Bentuk | Status |
| --- | --- | --- |
| Ganti ekspresi | `Dragon.expression` di artboard `level1` | Ada |
| Mulut bicara selama balon tampil | mis. `bicara` | Belum ada. Fase 1 jalan tanpa ini: balon tampil, mulut diam |
| Tahu kapan animasi satu langkah selesai | Rive Event, mis. `selesai` | Belum dibutuhkan untuk L01 dan L02 karena tidak ada gerak pindah tempat. Pakai durasi cadangan |
| Posisi kepala Pyt untuk balon ucapan | Koordinat relatif tetap untuk artboard `level1` | Diukur di perangkat (M3): kiri atas balon di (232, 18) dalam koordinat artboard 390 x 280, di `PanggungRive.kt` |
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
- Selama M2 (sebelum M3), pakai PNG di `design/assets/` sebagai pengganti sementara. Sejak M3, PNG hanya cadangan bila Rive gagal dimuat (dan di test JVM, yang tidak punya pustaka native Rive).

## Penerapan M3

| Layar | Artboard | Pengaturan |
| --- | --- | --- |
| Loading | `pyt/full` di depan `pyt/cloud` | Awan selebar layar (Fit FIT_WIDTH) di belakang, Pyt 250 x 360 dp, `expression=excited` |
| PilihMasuk, MasukEmail | `pyt/head` | 390 dp di bawah, Fit COVER rata atas, `neutral` |
| Cerita 1 | `story/prolog1` | Fit COVER |
| Cerita 2–5 | `story/prolog2` (satu instance) | `isRaining` (bagian 3), `isGone` (bagian 4), `isMorning` (bagian 5), hanya maju |
| Cerita 6 | `pyt/hatch` | `isOpen=true` saat bagian dibuka |
| Peta | `story/chapter1–4`, `pyt/cloud` di antaranya, `pyt/head` di node aktif | Fit FIT_WIDTH. Latar bab transparan, jadi gradien zona digambar Compose di bawahnya. Artboard di luar layar dijeda (`pause`). Pyt di node: `excited` setelah level baru selesai, selain itu `neutral` |
| Misi | `pyt/level1` | Sama dengan panggung Puzzle: selebar layar, rata bawah di tepi atas kartu misi, langit #7CC1F3 di atasnya, `neutral` |
| Puzzle | `pyt/level1` | Fit FIT_WIDTH rata bawah. Ruang di atas diisi warna langit artboard (#7CC1F3). Tinggi panggung desain (300/330 dp) ditambah tinggi status bar. Saat petunjuk terbuka, artboard disembunyikan (alpha 0, instance tetap) |
| Ringkasan | `pyt/finish` | Selebar layar dengan rasio artboard (390 x 387), ikut tergulir bersama isi |

### Masalah di berkas: intro watermark "RIVE"

Setiap artboard di kedua berkas diawali intro logo "RIVE" di latar hitam sekitar 0,75 detik, baru kemudian adegan tampil (`docs/rive-inspeksi/watermark_intro.png`). Ini berasal dari berkas (artboard `Watermark`, `NuRiveBrandmark01`, `NuRiveWordmark01`), kemungkinan dari ekspor Rive paket gratis. Aplikasi tidak menyembunyikan atau mengakalinya. Perlu berkas yang diekspor tanpa watermark.
