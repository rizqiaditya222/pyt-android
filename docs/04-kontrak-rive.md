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

## Nama final (revisi 2026-12-02, berkas berisi level 1–12)

Hasil `RiveInspectorActivity` terhadap berkas yang diperbarui pemilik proyek pada 2026-12-02 (runtime 11.17.0, Infinix X6880). Semua nama dibaca dari runtime, tidak ada yang ditebak. Disambungkan ke aplikasi pada 2026-12-02 setelah dikonfirmasi pemilik proyek (nama dipakai apa adanya).

### `story.riv`

| Artboard | Ukuran | State machine | Input | View Model terikat |
| --- | --- | --- | --- | --- |
| `prolog1` | 390 x 844 | `State Machine 1` | – | – |
| `prolog2` | 390 x 844 | `State Machine 1` | `isRaining`, `isGone`, `isMorning` (Boolean) | – |
| `chapter1`–`chapter4` | 390 x 419 | `State Machine 1` | – | – |

View Model `ViewModel1` (instance `Instance`, tanpa properti, tidak terikat). Enum: tidak ada. Isi tidak berubah, kecuali artboard watermark yang hilang.

### `pyt.riv`

| Artboard | Ukuran | State machine | Input (semua Boolean) | View Model terikat |
| --- | --- | --- | --- | --- |
| `head` | 500 x 443 | `State Machine 1` | `showStars` | `Dragon` |
| `full` | 464 x 786 | `State Machine 1` | – | `Dragon` |
| `hatch` | 390 x 844 | `State Machine 1` | `isOpen` | `Dragon` |
| `finish` | 390 x 387 | `State Machine 1` | – | `Dragon` |
| `cloud` | 441 x 283 | `State Machine 1` | – | – |
| `level1&2` | 390 x 380 | `State Machine 1` | – | `Dragon` |
| `level3` | 390 x 380 | `State Machine 1` | `isForward`, `isRoar`, `isFinish` | `Dragon` |
| `level4` | 390 x 380 | `State Machine 1` | `isWalking`, `isDark`, `idMiddle` | `Dragon` |
| `level 5` | 390 x 380 | `State Machine 1` | `isLeft`, `isHalfLeft`, `isRIght`, `isHalfRight` | `Dragon` |
| `level 6` | 390 x 380 | `State Machine 1` | `isLeft`, `isRIght`, `isMid`, `isStop`, `isCorrect` | `Scene` |
| `level 7` | 390 x 380 | `State Machine 1` | `step1`, `step2`, `step3`, `step4`, `isRoar` | `Dragon` |
| `level 8` | 390 x 380 | `State Machine 1` | `step1`, `step2`, `step3`, `step4`, `isRoar` | `Dragon` |
| `level 9` | 390 x 380 | `State Machine 1` | Properti `Scene` (lihat "Kontrak panggung level 9–12") | `Scene` |
| `level 10 & 11` | 390 x 380 | `State Machine 1` | Properti `Scene` (lihat "Kontrak panggung level 9–12") | `Scene` (dulu `Dragon`, diubah 2026-12-03) |
| `level 12` | 390 x 380 | `State Machine 1` | Properti `Scene` (lihat "Kontrak panggung level 9–12") | `Scene` |

Semua panggung level diperpanjang dari 390 x 280 menjadi 390 x 380 (2026-12-04, keputusan pemilik proyek "perpanjang artboard"). Isi adegan dibungkus grup yang digeser 100 ke bawah, dan langit diperpanjang ke atas. Langit 100 unit ini memuat status bar, bilah atas soal, dan balon ucapan, jadi tokoh tidak tertutup. Layar memakai artboard utuh dari tepi atas layar, tanpa pita warna langit tambahan. Cadangan sebelum perubahan: `rive-cadangan/pyt-sebelum-langit-2026-12-04.rev` (di luar repo).

View Model `Dragon` (instance `Pyt`, `Mira`, `Kai`, `Rin`):

| Properti | Tipe | Nilai |
| --- | --- | --- |
| `char` | Enum `char` | `pyt`, `mira`, `rin`, `kai` |
| `activity` | Enum `activity` | `idle`, `fly`, `jump`, `walk` |
| `expression` | Enum `Expression` | `neutral`, `excited`, `surprised`, `roar`, `confused` |

View Model `Scene` (instance `Instance`): properti `Pyt`, `Mira`, `Kai`, `Rin`, masing-masing bertipe View Model (bersarang).

Event: tetap tidak ada di kedua berkas.

### Perubahan dibanding versi 2026-11-28

| Hal | Dulu | Sekarang | Dampak ke aplikasi |
| --- | --- | --- | --- |
| Intro watermark "RIVE" | Ada di awal setiap artboard | **Hilang**. Artboard `Watermark`, `NuRiveBrandmark01`, `NuRiveWordmark01` sudah tidak ada. Frame pertama langsung adegan (`docs/rive-inspeksi/revisi_tanpa_watermark.png`) | Masalah Loading selesai |
| Panggung level 1–2 | `level1` | **`level1&2`** | **Wajib diubah** di `RiveKontrak`. Sampai diubah, panggung Puzzle dan Misi gagal memuat dan memakai cadangan PNG (tanpa crash) |
| `Dragon` | Satu instance `Instance`, satu properti `expression` | Instance `Pyt`/`Mira`/`Kai`/`Rin`, properti tambahan `char` dan `activity` | Instance yang terikat otomatis dan nilai `char`/`activity`-nya perlu dipastikan. Usulan: aplikasi mengatur `char=pyt` dan `activity=idle` secara eksplisit |
| `hatch` | Tanpa View Model | `Dragon` terikat | Tidak ada perubahan perilaku yang dibutuhkan |
| Artboard level 3–12 | Tidak ada | 9 artboard baru, `Scene` untuk level 6, 9, 12 | Belum dipakai di fase 1 (data level 3–12 belum ada) |
| Enum `Expression` | Urutan `excited, neutral, …` | Urutan `neutral, excited, …` (isi sama) | Tidak berdampak, aplikasi memakai nama nilai |

### Hal yang perlu dikonfirmasi pemilik Rive

- **Penamaan artboard tidak seragam**: `level3` dan `level4` tanpa spasi, `level 5`–`level 9` dan `level 12` dengan spasi, `level1&2` dan `level 10 & 11` dengan `&`. Aplikasi bisa memakai nama apa adanya, tetapi nama yang seragam (mis. `level3`, `level5`, `level10_11`) lebih aman.
- **Kemungkinan salah ketik di input**: `isRIght` (huruf I besar) di `level 5` dan `level 6`, serta `idMiddle` di `level4` (mungkin maksudnya `isMiddle`). Nama input peka huruf besar-kecil.
- Perilaku input level 3–12 belum diuji dinamis. Akan diuji saat level itu dikerjakan.
- **`hatch` tampil kosong** (persegi abu-abu gelap #282828) di berkas revisi, baik di aplikasi maupun di inspector, dengan atau tanpa `char`/`activity` diatur, sebelum dan sesudah `isOpen=true` (`docs/rive-inspeksi/revisi_hatch_kosong.png`). Di berkas 2026-11-28 artboard ini menampilkan telur menetas. Akibatnya Cerita 6 tampil hitam. **Diperbaiki 2026-12-02**: pemilik proyek menambahkan `hatch` yang berfungsi ke `story.riv` (bersama salinan `head`, `full`, `cloud`, dan View Model `Dragon`). Cerita 6 kini memakai `story/hatch`. `hatch` di `pyt.riv` masih kosong dan tidak dipakai.

## Perilaku panggung level 3–12 (uji di perangkat 2026-12-02)

Diuji dengan `RiveInspectorActivity` mode langsung (`--es artboard`). Setiap skenario dimulai dari artboard yang baru dimuat, lalu input dinyalakan satu per satu. Bukti: `docs/rive-inspeksi/level*_input.png`, `level9_12_activity.png`. Tidak ada event. Semua input hanya maju, dan kembali ke `false` belum diuji.

| Artboard | Adegan | Input / properti | Yang terlihat |
| --- | --- | --- | --- |
| `level3` | Padang rumput, tebing di kanan | `isForward` | Pyt berjalan maju ke tengah |
| | | `isRoar` | Pyt meraung (mulut lebar, tanda raung) |
| | | `isFinish` | Tiga balon berisi telur (merah muda, kuning, hijau) muncul di atas Pyt |
| `level4` | Hutan jamur yang gelap | `isWalking` | Pyt berjalan ke kanan sampai keluar layar |
| | | `isDark` | Hutan meredup, Pyt bingung (tanda tanya) |
| | | `idMiddle` | Hutan meredup, Pyt bingung (tampak sama dengan `isDark`) |
| | | `idMiddle` lalu `isWalking` | Pyt berjalan dan berhenti di tengah dekat jamur, hutan kembali terang |
| `level 5` | Persimpangan jalan, papan panah menunjuk ke kiri | `isLeft` | Pyt berjalan penuh ke jalan kiri sampai keluar layar, gembira |
| | | `isRIght` | Pyt berjalan penuh ke jalan kanan sampai keluar layar |
| | | `isHalfLeft` / `isHalfRight` | Pyt berjalan setengah jalan ke kiri/kanan lalu berhenti bingung |
| `level 6` | Tebing dengan tiga jalan, Mira di atas | `isMid` | Pyt naik jalan tengah sampai ke Mira, keduanya gembira |
| | | `isLeft` / `isRIght` | Pyt naik jalan kiri/kanan, tidak sampai ke Mira |
| | | `isStop` | Pyt diam di bawah, bingung |
| | | `isCorrect` | Tidak terlihat perubahan saat dinyalakan sendiri (mungkin dipakai bersama `isMid`) |
| `level 7` | Sungai dengan tiga batu pijakan | `step1`–`step3` | Pyt melompat ke batu 1, 2, 3 |
| | | `step4` | Pyt sampai di seberang, gembira |
| | | `isRoar` | Pyt meraung di seberang |
| `level 8` | Sama dengan `level 7`, batu bernomor 1–3 | sama dengan `level 7` | Sama dengan `level 7` |
| `level 9` | Kebun apel (tiga apel), Pyt dan naga hijau berkacamata | Tidak ada input. `Scene` bersarang (`Kai.activity`) | Statis. Perubahan `Kai.activity=jump` tidak terlihat jelas |
| `level 10 & 11` | Tebing saat senja, Pyt di atas batu | Tidak ada input. `Dragon.activity` | `fly`: Pyt terbang. `walk`/`jump`: tidak terlihat berubah |
| `level 12` | Tebing, naga kuning di atas, Pyt di bawah | Tidak ada input. `Scene` bersarang | `Rin.activity=fly`: Rin terbang. `Rin.expression`: ekspresi Rin berubah |

Properti bersarang `Scene` diatur lewat `viewModelInstance.getInstanceProperty("Rin").getEnumProperty("activity")`. Dari namanya, `Rin` adalah naga kuning, `Kai` naga hijau, `Mira` naga merah muda (perlu konfirmasi).

### Selisih dengan `docs/Alur 12 Level.md`

Isi level mengikuti `docs/Alur 12 Level.md` (rancangan pemilik proyek). Tabel ini membandingkan animasi yang dibutuhkan dokumen itu dengan yang tersedia di `pyt.riv`.

| Level | Dibutuhkan (Alur 12 Level) | Tersedia di Rive | Selisih |
| --- | --- | --- | --- |
| L03 | Jalan ke puncak bukit, lalu bicara (urutan dibalik 2026-12-02) | `isForward` (jalan maju), `isRoar`, `isFinish` (balon telur) | Saat Benar: `isRoar`, lalu `isFinish`. `isFinish` hanya berjalan setelah `isRoar` (dikonfirmasi pemilik proyek dan inspector), kamera mendekat dan tiga balon telur muncul |
| L04 | Jalan dari depan jamur ke balik jamur | `isWalking`, `isDark`, `idMiddle` | Jalan tersedia. Arti `isDark`/`idMiddle` terhadap `jamur_menyala` perlu ditetapkan |
| L05 | Belok kiri ke ujung kiri, belok kanan ke semak | `isLeft`, `isRIght`, `isHalfLeft`, `isHalfRight` | Cocok bila `isHalfRight` = berhenti di semak. Perlu konfirmasi |
| L06 | Kiri, lurus, kanan ke Mira (benar), mentok | `isLeft`, `isMid` (sampai ke Mira), `isRIght`, `isStop`, `isCorrect` | **Konflik**: di Rive Mira di jalan tengah, di Alur Mira di kanan. Mentok tidak ada |
| L07 | Lompat ke batu 1, batu 2, tepi kanan, darat setelah tepi | `step1`–`step4` (tiga batu lalu seberang) | **Konflik jumlah posisi**: Rive 3 batu + seberang, Alur 2 batu + tepi + darat |
| L08 | Lompat ke batu 1, 2, 3 | `step1`–`step3` (batu bernomor) | Cocok |
| L09 | Jalan ke pohon 1–3, sapa Kai, sapa kosong, mentok | `Scene.posisi`, `sapa`, `mentok` (2026-12-03) | Lengkap. Versi singkat "sapa Kai lagi" memakai animasi sapa Kai yang sama |
| L10, L11 | Kepak per tinggi 0→4, kepak di tempat, hinggap, terpental, kelewatan, hinggap di tanah | `Scene.posisi`, `hinggap`, `kepakDiTempat` (2026-12-03) | Lengkap. L11 memakai artboard yang sama |
| L12 | Seperti L10 + sapa Rin di tinggi 2, sapa kosong | `Scene.posisi`, `sapa`, `hinggap`, `kepakDiTempat` (2026-12-03) | Lengkap. Rin berdiri di rumput puncak tebing |
| Semua | Mulut bergerak saat bicara | Tidak ada | Sesuai keputusan fase 1 (balon tanpa gerak mulut) |

## Kontrak panggung level 9–12 (dibuat 2026-12-03, belum diuji di perangkat)

State machine level 9–12 dikerjakan Claude di editor Rive mengikuti `docs/Alur 12 Level.md`. Ketiga artboard memakai View Model `Scene` yang sama, dengan properti baru:

| Properti `Scene` | Tipe | Arti |
| --- | --- | --- |
| `posisi` | Number | L09: 0 awal, 1–3 pohon 1–3 (pohon 3 = Kai). L10–L12: tinggi 0–4. Naikkan satu per satu dan tunggu gerak selesai (±1 dtk). Mengatur `0` mengembalikan Pyt ke awal seketika (untuk Coba lagi) |
| `sapa` | Trigger | L09: `posisi=3` → sapa Kai (Kai ikut melompat), selain itu sapa kosong (Pyt melompat kecil dan bergoyang miring ±6°, "halo?"; sejak 2026-12-07 tidak lagi berbalik badan, karena di perulangan tampak bolak-balik). L12: `posisi=2` → sapa Rin (Rin di puncak ikut melompat), `posisi` 0, 1, 3, 4 di udara atau di tanah → sapa kosong. Sudah hinggap di puncak → sapa Rin, karena Rin ada di sebelahnya |
| `mentok` | Trigger | L09: jalan di tempat |
| `hinggap` | Trigger | L10–L12: `posisi=0` hinggap di tempat (di tanah); `1`–`2` terpental dari tebing; `3` hinggap di langkan (L10–11) / puncak (L12); `4` kelewatan lalu kembali melayang di tinggi 4. Setelah di langkan/puncak, `hinggap` lagi = hinggap di tempat di atas langkan |
| `kepakDiTempat` | Trigger | L10–L12: kepak di tempat, di udara maupun di langkan/puncak |
| `papanKiri`, `papanTengah`, `papanKanan` | String | Artboard `level 6` (L10), 2026-12-07: teks tiga papan jalan (kiri, tengah ke Mira, kanan), di-bind ke run teks `sign left 2`, `sign mid`, `sign right` (lebar tetap 60, rata tengah, ukuran huruf menyesuaikan). Nilai awal "7". Aplikasi mengisinya dari field soal `papan` (docs/05), atau "7" untuk misi dan soal tanpa `papan` |
| `Pyt`, `Kai`, `Rin` | View Model `Dragon` | Ekspresi dan `activity` tetap diatur aplikasi: `walk` saat berjalan (L09), `fly` saat di udara (L10–L12), `idle` saat diam |

Susunan di Rive: setiap panggung punya dua layer. `Layer 1` memindahkan grup `pyt_pos` (posisi/tinggi), `aksi` menggerakkan grup `pyt_aksi` di dalamnya (sapa, terpental, hinggap, mentok). Trigger yang datang saat aksi lain masih berjalan diabaikan, jadi aplikasi menunggu durasi aksi.

| Aksi | Durasi | Aksi | Durasi |
| --- | --- | --- | --- |
| Jalan ke pohon 1 | 1,0 dtk | Jalan ke pohon 2 / 3 | 1,2 dtk |
| Naik satu tinggi | 1,0 dtk | Sapa Kai / Rin | 1,2 / 1,0 dtk |
| Sapa kosong | 1,4 dtk | Mentok | 0,9 dtk |
| Terpental | 0,85 dtk | Kelewatan | 1,25 dtk |
| Hinggap di langkan / puncak | 0,95 dtk | Hinggap di tempat | 0,6 dtk |
| Kepak di tempat | 0,85 dtk | | |

Perubahan adegan:

- `level 12`: Rin berdiri di rumput puncak tebing, sisi kanan (`rin_pos` x 348, y 78), menghadap Pyt. Pyt hinggap di sisi kiri puncak (`pyt_aksi` x +105 dari posisi tinggi 3), jadi keduanya berdampingan. Pyt menyapa Rin dari tinggi 2, sebelum sampai di puncak.
- `level 10 & 11`: View Model diganti dari `Dragon` ke `Scene` (Pyt bersarang terikat ke `Scene.Pyt`), supaya ketiga panggung punya kontrak yang sama. Satu artboard dipakai untuk L10 dan L11. Meter tenaga L11 tetap dari Compose.
- Di aplikasi (M9): `AdeganScene` menerjemahkan perintah ke `posisi`/trigger sambil mengingat posisi Pyt (sudah di langkan/puncak: `kepak` = `kepakDiTempat`; tinggi 4: `kepak` = `kepakDiTempat`; pohon 3: `jalan` = `mentok`). Aplikasi menunggu durasi di tabel ditambah 200 ms. Ekspresi dan `activity` Pyt diatur lewat jalur `Pyt/expression` dan `Pyt/activity` (`RiveArtboard` menelusuri View Model bersarang). Coba lagi memuat ulang artboard.
- Diuji dengan simulator state machine di editor (semua jalur L10–L12, termasuk exit time). L09 diperiksa strukturnya karena simulator tertahan mode Animate di editor. Perlu uji dinamis di perangkat dengan `RiveInspectorActivity`.

## Artboard aset animasi (dibuat 2026-12-03, `Aset_Visual.md` P1)

| Artboard | Ukuran | Isi | Kontrol |
| --- | --- | --- | --- |
| `anim_pyt_idle` | 300 x 400 | Pyt (instance `Dragon/Pyt`) bernapas, sesekali menoleh atau menguap secara acak, berkedip dari `head` | Otomatis, berulang |
| `anim_pyt_rayakan` | 300 x 400 | Pyt (instance `Dragon/Pyt Happy`) melompat senang dengan semburan api kecil | Otomatis, berulang |
| `anim_fx_confetti` | 390 x 390, latar transparan | 16 kepingan confetti warna palet meledak lalu jatuh (1,7 dtk) | Main sekali saat dimuat. View Model `Efek`, trigger `mulai` untuk mengulang |
| `anim_fx_peti` | 256 x 256, latar transparan | Peti misi harian | `tertutup` (bergoyang sesekali). Trigger `Efek.mulai` → `buka` → `terbuka` (berkilau, berulang). Boolean `Efek.terbuka` = true → langsung `terbuka` tanpa `buka` (peti yang sudah diklaim, 2026-12-07) |
| `ikon apel` | 200 x 200, latar transparan | Apel (2026-12-07, dibuat dari acuan `Game Power Icons`): badan merah bergradasi, tangkai, daun, kilau | Animasi `goyang` berulang di state machine bawaan: bergoyang ±5°, naik-turun 4, kilau berkedip |

## Nama final versi 2026-11-28 (berkas lama, untuk riwayat)

Hasil `RiveInspectorActivity` dengan runtime `app.rive:rive-android:11.17.0` di Infinix X6880 (Android 15) pada 2026-11-28. Bukti visual ada di `docs/rive-inspeksi/`.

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
| Posisi kepala Pyt untuk balon ucapan | Koordinat relatif tetap untuk artboard `level1` | Diukur di perangkat (M3): kiri atas balon di (232, 18) dalam koordinat artboard 390 x 280. Diganti 2026-12-04: artboard 390 x 380 dan tempat balon per artboard. Diganti lagi 2026-12-07: balon menempel di kepala Pyt dan mengikuti geraknya (`TataPanggung.kepala`: letak kepala per artboard, per batu `step1`–`step4`, per `Scene.posisi`, dan saat hinggap), lalu dijepit ke dalam panggung. Papan nilai L10 (`angka`) di `level 6` (300, 330), digambar Compose (`PapanNilai`) |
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
| Loading | `pyt/head` | Lebar 300 dp, `expression=excited` (2026-12-02, sebelumnya `full` + `cloud`) |
| PilihMasuk, MasukEmail | `pyt/full` di depan `pyt/cloud` | Di bawah layar: awan selebar layar (FIT_WIDTH), Pyt 250 x 360 dp, `neutral` (2026-12-02, sebelumnya `head`) |
| Cerita 1 | `story/prolog1` | Fit COVER |
| Cerita 2–5 | `story/prolog2` (satu instance) | `isRaining` (bagian 3), `isGone` (bagian 4), `isMorning` (bagian 5), hanya maju |
| Cerita 6 | `story/hatch` | `isOpen=true` saat bagian dibuka (`pyt/hatch` kosong sejak revisi 2026-12-02) |
| Peta | `story/chapter1–4`, `pyt/cloud` di antaranya, `pyt/head` di node aktif | Fit FIT_WIDTH. Latar bab transparan, jadi gradien zona digambar Compose di bawahnya. Artboard di luar layar dijeda (`pause`). Pyt di node: `excited` setelah level baru selesai, selain itu `neutral` |
| Misi | Panggung level itu (`RiveKontrak.Artboard.PANGGUNG`) | Fit COVER memenuhi area atas (2026-12-02). Sisi yang terpotong: rata kiri, kecuali L05 dan L07 rata tengah (`rataMisi`), `neutral` |
| Puzzle | `pyt/level1&2` (dulu `level1`) | Fit FIT_WIDTH rata bawah. Ruang di atas diisi warna langit artboard (#A2D8FF, diukur ulang 2026-12-02). Tinggi panggung desain (300/330 dp) ditambah tinggi status bar. Saat petunjuk terbuka, artboard disembunyikan (alpha 0, instance tetap) |
| Ringkasan | `pyt/finish` | Selebar layar dengan rasio artboard (390 x 387), ikut tergulir bersama isi |

Semua artboard ber-View Model `Dragon` diberi `char=pyt` dan `activity=idle` secara eksplisit (`RiveKontrak.PYT_DIAM`), karena `Dragon` kini punya instance Pyt, Mira, Kai, Rin.

### Masalah di berkas: intro watermark "RIVE" (selesai di berkas revisi 2026-12-02)

Setiap artboard di kedua berkas diawali intro logo "RIVE" di latar hitam sekitar 0,75 detik, baru kemudian adegan tampil (`docs/rive-inspeksi/watermark_intro.png`). Ini berasal dari berkas (artboard `Watermark`, `NuRiveBrandmark01`, `NuRiveWordmark01`), kemungkinan dari ekspor Rive paket gratis. Aplikasi tidak menyembunyikan atau mengakalinya. Perlu berkas yang diekspor tanpa watermark.

### `achievement family` (Beranda, 2026-12-05)

| Nama | Tipe | Keterangan |
| --- | --- | --- |
| `collected` | Number (`Achievement`) | Jumlah naga yang tampil, 1–4 (`stage 1`–`stage 4`) |
| `ketukPyt`, `ketukMira`, `ketukRin`, `ketukKai` | Trigger (`Achievement`) | Tidak dipakai listener. Listener ketuk tiap naga menembak `lompat` di `Dragon` bersarang (`Pyt/lompat` dst.); aplikasi mendengarnya untuk suara lompat (2026-12-06) |
| `Pyt`, `Mira`, `Kai`, `Rin` | View Model `Dragon` | Instans bawaan berkas |

### `login screen` (layar Masuk/Daftar/Lupa sandi, 2026-12-05)

- Artboard 390 x 844: langit, awan, rumput, dan `full` bersarang. Ditandai component dan include in export. View Model `Dragon` (instance `Pyt`), diteruskan ke `full` dan `head` bersarang. State machine `State Machine 1`.
- Properti baru di View Model `Dragon` (berlaku di semua artboard ber-`Dragon`, nilai bawaan 0/false sehingga layar lain tidak berubah):
  - `lihatX`, `lihatY` (Number, −1..1): grup baru `lihat kiri` dan `lihat kanan` di `head` membungkus bola mata dan dua kilau tiap mata. Posisi grup di-bind ke properti lewat converter formula `dasar + clamp(Input) * 9` (x) dan `* 8` (y). Kunci posisi bola mata di animasi ekspresi tetap berjalan di dalam grup.
  - `pejam` (Boolean): layer baru `pejam` di state machine `head` (state `mata terbuka` kosong, state `pejam` memipihkan mata dalam 8 frame, lalu menyembunyikan bola mata dan menampilkan `left`/`right` (bentuk > < seperti `excited`) di frame 10). Kembali ke `mata terbuka` dengan durasi transisi 200 ms. Animasi `melek` dibuat tetapi belum dipakai (boleh dihapus di editor).
- Android: `RiveKontrak.Artboard.MASUK`, `ViewModel.LIHAT_X/LIHAT_Y/PEJAM`, `Ukuran.MASUK_*` (titik tengah mata 217, 195). Layar menggambar artboard Fit COVER layar penuh tanpa geser: Pyt di bagian atas, kartu isian menutup semak di bawah (artboard diperbarui pemilik proyek 2026-12-05).
- Saat keyboard terbuka, kartu diringkas (hanya isian, tombol utama, pesan) dan dimulai di 30% tinggi layar agar wajah Pyt tetap terlihat.
- Reaksi: jari di layar → mata melirik ke titik sentuh; mengetik → melirik ke isian, makin ke kanan seiring panjang teks; sandi tersembunyi diketik → `pejam`; berhasil → `excited` + `activity = jump` selama 1,1 detik lalu pindah layar; gagal → `sad` selama 1,8 detik lalu `neutral`.


### `feed pyt` (layar Beri Makan, 2026-12-05)

Artboard 390 x 844, View Model `Dragon`, berisi `full` bersarang di padang rumput dan node `Apple`. Dipakai layar penuh dengan `Fit.COVER`.

| Properti `Dragon` | Jenis | Fungsi |
| --- | --- | --- |
| `apelX`, `apelY` | Number | Geseran apel dari tempatnya (191.5, 183) dalam satuan artboard (converter `apel x`, `apel y`) |
| `apelMakan` | Number 0..1 | Mengecilkan apel sampai hilang (converter `apel skala`: `1.5588*max(0,1-x)`) |
| `lompat` | Trigger | Memainkan timeline `jump` milik `full` sekali (layer `ketuk lompat`), juga dipakai saat naga di `achievement family` diketuk |
| `lihatX`, `lihatY` | Number −1..1 | Mata mengikuti apel |

Titik acuan di `RiveKontrak.Ukuran`: mulut sekitar (236, 528), tengah mata sekitar (224, 460).

`achievement family` (2026-12-05): loop lompat dan hop dihapus; semua naga diam (`idle`) dan melompat sekali saat diketuk.

## Ikon beranimasi (2026-12-06)

| Artboard | Ukuran | Isi | Animasi (state machine bawaan) | Dipakai |
| --- | --- | --- | --- | --- |
| `ikon api` | 200 x 200, transparan | api tiga lapis, dua bara | `nyala`, berulang 1 detik | Layar pencapaian streak (`RiveKontrak.Artboard.IKON_API`) |
| `ikon petir` | 200 x 200, transparan | petir, kilau, empat percikan | `kilat`, berulang 1 detik | Layar pencapaian XP (`RiveKontrak.Artboard.IKON_PETIR`) |

Tanpa View Model dan input. Artboard `icons` (gambar raster) hanya acuan dan tidak dipakai aplikasi.

### Medali lencana (2026-12-06)

Sembilan artboard 235 x 235 dari pemilik proyek, latar transparan, komponen dan ikut export. Animasi `kedip` (2,5 detik, berulang, diputar state machine bawaan): lingkaran `kilatan` putih menyala sampai 35% sekilas dan tiga bintang empat sudut (`bintang a/b/c`) berkedip bergantian di tepi medali. Pemetaan kode lencana ada di `RiveKontrak.Artboard.MEDALI`:

| Artboard | Lencana |
| --- | --- |
| `medal1` | baru_menetas |
| `medal1 2` | bab1 |
| `medal1 3` | bab2 |
| `medal1 4` | tanpa_cela |
| `medal1 5` | bab3 |
| `medal1 6` | bab4 |
| `medal1 7` | reuni |
| `medal1 8` | streak3 |
| `medal1 9` | streak7 |

Lencana terkunci tetap memakai gambar diam abu-abu (`badge_*_terkunci`).
