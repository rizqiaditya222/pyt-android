# Bank Soal Pyt

Diekspor otomatis dari `data/spec/L01–L20.json` oleh `tools/ekspor_soal/ekspor_soal.py`. Jangan diedit manual; jalankan ulang skripnya.

Catatan: di aplikasi, urutan pilihan dan blok diacak. Di dokumen ini kunci ditulis sesuai urutan di data. Soal varian (`data/generated/*.varian.json`) tidak dimuat.

Total **140 soal** dalam 20 level.

| Level | Tebak output | Benar/salah | Isi rumpang | Lacak variabel | Cari bug | Susun blok | Misi cerita | Jumlah |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| L01 · Menetas | 3 | 1 | 1 | – | 1 | – | 1 | 7 |
| L02 · Suara Pertama | 3 | 1 | – | 1 | – | 1 | 1 | 7 |
| L03 · Hari Kedua | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| L04 · Nama Lengkap | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| L05 · Salam | 3 | – | 1 | 1 | 1 | – | 1 | 7 |
| L06 · Jamur yang Menyala | 2 | 1 | 1 | – | 2 | – | 1 | 7 |
| L07 · Kiri atau Kanan | 3 | 1 | 1 | – | 1 | – | 1 | 7 |
| L08 · Siap Melangkah | 3 | 1 | 1 | – | 1 | – | 1 | 7 |
| L09 · Semak Berduri | 3 | 1 | 1 | – | 1 | – | 1 | 7 |
| L10 · Tiga Jalan | 4 | 1 | – | 1 | – | – | 1 | 7 |
| L11 · Menyeberangi Batu | 3 | 1 | 1 | – | 1 | – | 1 | 7 |
| L12 · Batu Bernomor | 2 | 1 | 1 | 1 | – | 1 | 1 | 7 |
| L13 · Hitung Mundur | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| L14 · Kumpulkan Kerikil | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| L15 · Menghitung Pohon | 3 | – | – | 2 | 1 | – | 1 | 7 |
| L16 · Belajar Terbang | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| L17 · Tenaga Sayap | 3 | – | – | 1 | 1 | 1 | 1 | 7 |
| L18 · Hitung Kepakan | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| L19 · Seru di Langkan | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| L20 · Rin di Tebing | 2 | 1 | 1 | 1 | 1 | – | 1 | 7 |
| **Total** | **51** | **17** | **16** | **15** | **18** | **3** | **20** | **140** |

## Daftar isi

- L01 · Menetas — Variabel dan print
- L02 · Suara Pertama — Mengganti nilai variabel
- L03 · Hari Kedua — Mengubah nilai angka
- L04 · Nama Lengkap — Menggabung teks
- L05 · Salam — Menyambung teks
- L06 · Jamur yang Menyala — Percabangan if
- L07 · Kiri atau Kanan — Percabangan if dan else
- L08 · Siap Melangkah — if di dalam if
- L09 · Semak Berduri — Perbandingan !=
- L10 · Tiga Jalan — Percabangan if, elif, else
- L11 · Menyeberangi Batu — Perulangan for
- L12 · Batu Bernomor — Variabel perulangan
- L13 · Hitung Mundur — Mengubah nilai di dalam for
- L14 · Kumpulkan Kerikil — Menjumlahkan di dalam for
- L15 · Menghitung Pohon — Pola akumulator
- L16 · Belajar Terbang — Perulangan while
- L17 · Tenaga Sayap — Perulangan while dengan nilai berkurang
- L18 · Hitung Kepakan — while dan print
- L19 · Seru di Langkan — if di dalam while
- L20 · Rin di Tebing — if di dalam perulangan

## L01 · Menetas — Variabel dan print

Bab 1, urutan 1.

### L01-S1 · Tebak output (konsep: print)

> _Pyt:_ Aku baru menetas. Kira-kira kata pertamaku apa, ya?

Apa yang muncul?
```python
print("Halo")
```
- **A.** `Halo`
- **B.** `"Halo"`
- **C.** `print Halo`
- **D.** `Galat`

**Kunci:** A — `Halo`

**Umpan balik:** Tanda kutip cuma penanda teks, jadi tidak ikut muncul.

### L01-S2 · Benar/salah (konsep: variabel)

> _Pyt:_ Aku mau menyimpan namaku. Begini caranya?

Pernyataan: `nama = "Pyt"` menyimpan teks `Pyt` ke dalam variabel `nama`.

**Kunci:** Benar

**Umpan balik:** Tanda `=` artinya "simpan": yang di kanan disimpan ke nama di kiri.

### L01-S3 · Tebak output (konsep: variabel)

> _Pyt:_ Namaku sudah tersimpan. Sekarang aku menyebut apa?

Apa yang muncul?
```python
nama = "Pyt"
print(nama)
```
- **A.** `Pyt`
- **B.** `nama`
- **C.** `"Pyt"`
- **D.** `NameError`

**Kunci:** A — `Pyt`

**Umpan balik:** Tanpa tanda kutip, `nama` dianggap variabel, jadi yang muncul isinya.

### L01-S4 · Tebak output (konsep: teks)

> _Pyt:_ Eh, kali ini pakai tanda kutip. Aku menyebut apa?

Apa yang muncul?
```python
nama = "Pyt"
print("nama")
```
- **A.** `nama`
- **B.** `Pyt`
- **C.** `"nama"`
- **D.** `NameError`

**Kunci:** A — `nama`

**Umpan balik:** Dengan tanda kutip, `"nama"` cuma teks biasa, bukan variabel.

### L01-S5 · Isi rumpang (konsep: variabel)

> _Pyt:_ Bantu aku menyebut namaku sendiri!

Supaya yang muncul `Pyt`, isi dengan:
```python
nama = "Pyt"
print(__)
```
- **A.** `nama`
- **B.** `"nama"`
- **C.** `Nama`

**Kunci:** A — `nama`

**Umpan balik:** Bagi Python, `Nama` dan `nama` itu beda. Jadi `Nama` membuat `NameError`.

### L01-S6 · Cari bug (konsep: urutan)

> _Pyt:_ Lho, kenapa namaku tidak muncul?

Seharusnya muncul `Pyt`. Baris mana yang dijalankan terlalu cepat, sebelum bahannya siap?
```python
1 | print(nama)
2 | nama = "Pyt"
```

**Kunci:** baris 1. Perbaikan:
```python
nama = "Pyt"
print(nama)
```

**Umpan balik:** Python membaca dari atas. Variabelnya dipakai sebelum diisi, jadi muncul `NameError`. Tukar kedua baris itu.

### L01-S7 · Misi cerita

**Misi: Beri Aku Nama** — Beri naga kecil ini nama Pyt, lalu minta dia menyebutkan namanya.

Perintah baru:
- `nama = nilai` — simpan sesuatu ke dalam variabel
- `print()` — Pyt mengucapkan isinya

Instruksi: Beri Pyt nama, lalu suruh dia menyebutkannya

Jumlah baris: 2, indentasi maksimal: 0

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `nama = "Pyt"`
- `print(nama)`
- `print("nama")` _(pengecoh, miskonsepsi M-01)_

Target: keluaran: `Pyt`

**Kunci (susunan benar):**
```python
nama = "Pyt"
print(nama)
```

Urutan wajib: b1 sebelum b2

Petunjuk bertingkat:
1. Pyt harus menyebut isi `nama`, bukan kata "nama".
2. 1. Simpan dulu namanya ke `nama`. / 2. Baru sebutkan dengan `print`. / 3. Nama variabel ditulis tanpa tanda kutip.
3. warna = "biru" / print(warna)

**Umpan balik (benar):** Baris 1 menyimpan "Pyt" ke `nama`, lalu `print(nama)` membuat Pyt menyebutkannya.

Kesalahan umum yang ditangani:
- Menulis `"nama"` dengan tanda kutip → Yang ada di dalam tanda kutip dibaca apa adanya. Tulis `nama` tanpa tanda kutip supaya yang disebut isinya.
- Menyebut variabel sebelum diisi → `nama` dipakai sebelum diisi, jadi Python belum kenal (`NameError`). Isi dulu, baru sebutkan.

## L02 · Suara Pertama — Mengganti nilai variabel

Bab 1, urutan 2.

### L02-S1 · Tebak output (konsep: variabel)

> _Pyt:_ Suaraku masih kecil. Apa yang terdengar?

Apa yang muncul?
```python
suara = "cicit"
print(suara)
```
- **A.** `cicit`
- **B.** `suara`
- **C.** `"cicit"`

**Kunci:** A — `cicit`

**Umpan balik:** `print(suara)` memunculkan isi variabel `suara`.

### L02-S2 · Lacak variabel (konsep: ganti-nilai)

> _Pyt:_ Aku latihan bersuara lebih keras. Isinya jadi apa?

```python
1 | suara = "cicit"
2 | suara = "raung"
```

| Setelah baris | suara |
| --- | --- |
| 1 | cicit |
| 2 | ? |

Isi sel `?`:
- **A.** `raung`
- **B.** `cicit`
- **C.** `cicit raung`

**Kunci:** A — `raung`

**Umpan balik:** Isi baru menimpa isi lama. Satu variabel cuma bisa menyimpan satu isi.

### L02-S3 · Tebak output (konsep: ganti-nilai)

> _Pyt:_ Suaraku sudah ganti. Sekarang apa yang terdengar?

Apa yang muncul?
```python
suara = "cicit"
suara = "raung"
print(suara)
```
- **A.** `raung`
- **B.** `cicit`
- **C.** `cicit raung`
- **D.** `cicit
raung`

**Kunci:** A — `raung`

**Umpan balik:** Waktu `print` jalan, isi `suara` sudah berganti jadi raung.

### L02-S4 · Tebak output (konsep: urutan)

> _Pyt:_ Aku bersuara dua kali. Apa saja yang terdengar?

Apa yang muncul?
```python
suara = "cicit"
print(suara)
suara = "raung"
print(suara)
```
- **A.** `cicit
raung`
- **B.** `raung
raung`
- **C.** `cicit
cicit`
- **D.** `raung`

**Kunci:** A — `cicit
raung`

**Umpan balik:** Setiap `print` memunculkan isi variabel pada saat baris itu dijalankan.

### L02-S5 · Susun blok (konsep: urutan)

> _Pyt:_ Aku mau meraung dulu, baru mencicit!

Jumlah baris: 4, indentasi maksimal: 0

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `suara = "raung"`
- `print(suara)`
- `suara = "cicit"`
- `print(suara)`

Target: keluaran: `raung`, `cicit`

**Kunci (susunan benar):**
```python
suara = "raung"
print(suara)
suara = "cicit"
print(suara)
```

Petunjuk bertingkat:
1. Yang muncul pertama itu raung, jadi isi `suara` dengan raung sebelum `print` pertama.

**Umpan balik:** Isi dulu, baru sebutkan. Urutan baris menentukan urutan yang muncul.

### L02-S6 · Benar/salah (konsep: ganti-nilai)

> _Pyt:_ Kalau suaraku diganti, suara lamanya masih ada, nggak?

Pernyataan: Setelah variabel diisi ulang, isi lamanya tetap tersimpan juga.

**Kunci:** Salah

**Umpan balik:** Isi lama hilang, diganti isi yang baru.

### L02-S7 · Misi cerita

**Misi: Cicit, lalu Raung** — Isi `suara` dengan "cicit" dan suruh Pyt menyebutnya. Lalu ganti isinya jadi "raung" dan sebut sekali lagi.

Perintah baru:
- `suara = nilai baru` — mengganti isi variabel

Instruksi: Pyt bercicit dulu, lalu meraung

Jumlah baris: 4, indentasi maksimal: 0

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `suara = "cicit"`
- `print(suara)`
- `suara = "raung"`
- `print(suara)`

Target: keluaran: `cicit`, `raung`

**Kunci (susunan benar):**
```python
suara = "cicit"
print(suara)
suara = "raung"
print(suara)
```

Urutan wajib: b1 sebelum b2; b2 sebelum b3; b3 sebelum b4

Petunjuk bertingkat:
1. Isi variabel bisa diganti. `print` menyebut isi yang ada pada saat baris itu dijalankan.
2. 1. Sebut suara pertama sebelum isinya diganti. / 2. Ganti isi `suara`. / 3. Sebut lagi supaya suara kedua terdengar.
3. makanan = "apel" / print(makanan) / makanan = "ikan" / print(makanan)

**Umpan balik (benar):** Waktu disebut pertama kali, `suara` berisi "cicit". Setelah diganti jadi "raung", `print(suara)` menyebut isi yang baru.

Kesalahan umum yang ditangani:
- Mengganti isi setelah isinya dipakai → Saat `print` kedua jalan, `suara` masih "cicit". Ganti dulu isinya jadi "raung" sebelum `print` kedua.
- Mengira variabel menyimpan isi lama dan baru sekaligus → Waktu disebut pertama kali, `suara` sudah "raung". Variabel cuma menyimpan isi terakhirnya, jadi "cicit" harus diisi dan disebut lebih dulu.
- Mengira urutan baris tidak berpengaruh → Kode jalan dari atas ke bawah. Isi "cicit" harus datang lebih dulu.
- Menyebut variabel sebelum diisi → `suara` dipakai sebelum diisi, jadi Python belum kenal (`NameError`). Isi dulu, baru sebutkan.

## L03 · Hari Kedua — Mengubah nilai angka

Bab 1, urutan 3.

### L03-S1 · Tebak output (konsep: ganti-nilai)

> _Pyt:_ Aku menghitung telur di sarang.

Apa yang muncul?
```python
telur = 3
telur = telur + 1
print(telur)
```
- **A.** `4`
- **B.** `3`
- **C.** `telur + 1`

**Kunci:** A — `4`

**Umpan balik:** `telur + 1` dihitung dulu (3 + 1), lalu hasilnya disimpan lagi ke `telur`.

### L03-S2 · Benar/salah (konsep: teks)

> _Pyt:_ Aku juga bisa menyebut angka, lho!

Pernyataan: `5` tanpa tanda kutip itu angka, sedangkan `"5"` itu teks.

**Kunci:** Benar

**Umpan balik:** Angka ditulis tanpa tanda kutip, jadi bisa dijumlahkan. `"5"` cuma teks.

### L03-S3 · Lacak variabel (konsep: ganti-nilai)

> _Pyt:_ Yuk, ikuti isi `hari` baris demi baris.

```python
1 | hari = 1
2 | hari = hari + 1
3 | hari = hari + 1
```

| Setelah baris | hari |
| --- | --- |
| 1 | 1 |
| 2 | 2 |
| 3 | ? |

Isi sel `?`:
- **A.** `3`
- **B.** `2`
- **C.** `4`

**Kunci:** A — `3`

**Umpan balik:** Setiap `hari = hari + 1` menambah isi `hari` satu.

### L03-S4 · Isi rumpang (konsep: ganti-nilai)

> _Pyt:_ Aku mau langsung loncat ke hari ketiga!

Supaya yang muncul 3, isi dengan:
```python
hari = 1
hari = hari + __
print(hari)
```
- **A.** `2`
- **B.** `1`
- **C.** `3`

**Kunci:** A — `2`

**Umpan balik:** 1 + 2 = 3, jadi `hari` berisi 3.

### L03-S5 · Cari bug (konsep: urutan)

> _Pyt:_ Aku bilang 1, padahal sudah hari kedua!

Seharusnya aku bilang `2`, karena hariku sudah bertambah. Baris mana yang dijalankan terlalu cepat?
```python
1 | hari = 1
2 | print(hari)
3 | hari = hari + 1
```

**Kunci:** baris 2. Perbaikan:
```python
hari = 1
hari = hari + 1
print(hari)
```

**Umpan balik:** `print(hari)` jalan sebelum `hari` ditambah. Tukar baris 2 dan 3.

### L03-S6 · Tebak output (konsep: teks)

> _Pyt:_ Coba tebak, aku bilang apa?

Apa yang muncul?
```python
umur = 2
umur = umur + 1
print("umur")
```
- **A.** `umur`
- **B.** `3`
- **C.** `2`

**Kunci:** A — `umur`

**Umpan balik:** `"umur"` pakai tanda kutip, jadi yang muncul tulisannya, bukan isi variabelnya.

### L03-S7 · Misi cerita

**Misi: Hitung Hari** — Kemarin hari pertama Pyt. Tambahkan satu hari, lalu suruh Pyt menyebut sekarang hari ke berapa.

Perintah baru:
- `hari = hari + 1` — isi `hari` bertambah 1

Instruksi: Susun dari atas ke bawah

Jumlah baris: 3, indentasi maksimal: 0

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `hari = 1`
- `hari = hari + 1`
- `print(hari)`
- `print("hari")` _(pengecoh, miskonsepsi M-01)_

Target: keluaran: `2`

**Kunci (susunan benar):**
```python
hari = 1
hari = hari + 1
print(hari)
```

Petunjuk bertingkat:
1. Pyt harus menyebut angka 2, yaitu isi `hari` setelah ditambah.
2. 1. Isi `hari` dengan 1 dulu. / 2. Tambah isinya satu. / 3. Baru sebut isi `hari`.
3. kue = 5 / kue = kue + 1 / print(kue)

**Umpan balik (benar):** `hari` mula-mula 1. `hari = hari + 1` mengambil isi lama, menambah 1, lalu menyimpannya lagi. Sekarang isinya 2.

Kesalahan umum yang ditangani:
- Memberi tanda kutip pada nama variabel → `print("hari")` memunculkan tulisan hari apa adanya. Untuk menyebut isinya, tulis nama variabel tanpa tanda kutip.
- Menyebut isi sebelum isinya diubah → Pyt menyebut `hari` sebelum ditambah. Pindahkan `print(hari)` ke bawah `hari = hari + 1`.
- Variabel dipakai sebelum diisi → `hari` dipakai sebelum diisi (`NameError`). Taruh `hari = 1` paling atas.
- Urutan baris belum pas → Isi `hari`, tambah satu, lalu sebut isinya.

## L04 · Nama Lengkap — Menggabung teks

Bab 1, urutan 4.

### L04-S1 · Tebak output (konsep: gabung-teks)

> _Pyt:_ Aku menyambung dua kata.

Apa yang muncul?
```python
a = "Halo"
b = "Pyt"
print(a + b)
```
- **A.** `HaloPyt`
- **B.** `Halo Pyt`
- **C.** `a + b`

**Kunci:** A — `HaloPyt`

**Umpan balik:** `+` tidak menambah spasi, jadi teksnya langsung menempel.

### L04-S2 · Benar/salah (konsep: gabung-teks)

> _Pyt:_ Teks bisa disambung, ya?

Pernyataan: Tanda `+` di antara dua teks menyambung keduanya jadi satu teks.

**Kunci:** Benar

**Umpan balik:** `"Pyt" + "Awan"` menjadi `"PytAwan"`.

### L04-S3 · Isi rumpang (konsep: gabung-teks)

> _Pyt:_ Aku mau memperkenalkan diri.

Supaya yang muncul `Aku Pyt`, isi dengan:
```python
nama = "Pyt"
print("Aku " + __)
```
- **A.** `nama`
- **B.** `"nama"`
- **C.** `Nama`

**Kunci:** A — `nama`

**Umpan balik:** Tanpa tanda kutip, `nama` diganti isinya. `Nama` dengan huruf besar itu variabel lain.

### L04-S4 · Lacak variabel (konsep: gabung-teks)

> _Pyt:_ Kataku makin panjang!

Apa isi `kata` di akhir?
```python
1 | kata = "Ha"
2 | kata = kata + "lo"
```
- **A.** `Halo`
- **B.** `Ha`
- **C.** `lo`

**Kunci:** A — `Halo`

**Umpan balik:** Isi lama `"Ha"` disambung dengan `"lo"`, lalu disimpan lagi ke `kata`.

### L04-S5 · Cari bug (konsep: gabung-teks)

> _Pyt:_ Lho, namaku muncul menempel!

Seharusnya tampil `Pyt Awan`, pakai spasi di tengah. Baris mana yang salah?
```python
1 | depan = "Pyt"
2 | belakang = "Awan"
3 | print(depan + belakang)
```

**Kunci:** baris 3. Perbaikan:
```python
depan = "Pyt"
belakang = "Awan"
print(depan + " " + belakang)
```

**Umpan balik:** Tambahkan `" "` di antara kedua nama supaya ada spasinya.

### L04-S6 · Tebak output (konsep: urutan)

> _Pyt:_ Aku menyiapkan sapaan, lalu namanya kuganti.

Apa yang muncul?
```python
nama = "Pyt"
sapa = "Hai " + nama
nama = "Mira"
print(sapa)
```
- **A.** `Hai Pyt`
- **B.** `Hai Mira`
- **C.** `Hai nama`

**Kunci:** A — `Hai Pyt`

**Umpan balik:** `sapa` dibuat waktu `nama` masih "Pyt". Mengganti `nama` sesudahnya tidak mengubah `sapa`.

### L04-S7 · Misi cerita

**Misi: Pyt Awan** — Gabungkan nama depan dan nama belakang dengan satu spasi di tengahnya, lalu suruh Pyt menyebut nama lengkapnya.

Perintah baru:
- `depan + " " + belakang` — menyambung teks, spasi di tengahnya

Instruksi: Susun dari atas ke bawah

Jumlah baris: 4, indentasi maksimal: 0

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `depan = "Pyt"`
- `belakang = "Awan"`
- `nama = depan + " " + belakang`
- `print(nama)`
- `nama = depan + belakang` _(pengecoh)_

Target: keluaran: `Pyt Awan`

**Kunci (susunan benar):**
```python
depan = "Pyt"
belakang = "Awan"
nama = depan + " " + belakang
print(nama)
```

Petunjuk bertingkat:
1. Pyt harus menyebut "Pyt Awan", dengan spasi di antara dua nama.
2. 1. Isi nama depan dan nama belakang dulu. / 2. Sambung keduanya dengan `+`, jangan lupa spasinya. / 3. Sebut hasil sambungannya.
3. kota = "Batu" / negeri = "Awan" / alamat = kota + " " + negeri / print(alamat)

**Umpan balik (benar):** `+` menyambung tiga teks: `"Pyt"`, spasi `" "`, dan `"Awan"`. Jadinya "Pyt Awan".

Kesalahan umum yang ditangani:
- Lupa menambahkan spasi → `+` menyambung teks persis apa adanya, tanpa spasi. Spasinya harus ditambah sendiri: `depan + " " + belakang`.
- Variabel dipakai sebelum diisi → Variabelnya dipakai sebelum diisi (`NameError`). Isi `depan` dan `belakang` dulu, baru sambung dan sebut.
- Urutan baris belum pas → Isi kedua nama, sambung dengan spasi, lalu sebut `nama`.

## L05 · Salam — Menyambung teks

Bab 1, urutan 5.

### L05-S1 · Tebak output (konsep: gabung-teks)

> _Pyt:_ Aku latihan menyapa sebelum naik bukit.

Apa yang muncul?
```python
print("Halo, " + "Pyt")
```
- **A.** `Halo, Pyt`
- **B.** `Halo,Pyt`
- **C.** `"Halo, " + "Pyt"`
- **D.** `Galat`

**Kunci:** A — `Halo, Pyt`

**Umpan balik:** `+` menyambung dua teks persis apa adanya, termasuk spasi di dalam tanda kutip.

### L05-S2 · Tebak output (konsep: gabung-teks)

> _Pyt:_ Sekarang aku menyapa sambil menyebut namaku.

Apa yang muncul?
```python
nama = "Pyt"
print("Halo, aku " + nama)
```
- **A.** `Halo, aku Pyt`
- **B.** `Halo, aku nama`
- **C.** `Halo, akuPyt`

**Kunci:** A — `Halo, aku Pyt`

**Umpan balik:** `nama` tanpa tanda kutip diganti isinya, yaitu Pyt.

### L05-S3 · Isi rumpang (konsep: gabung-teks)

> _Pyt:_ Salamku harus tersambung. Pakai tanda apa, ya?

Supaya `salam` berisi `Halo, Pyt`, isi dengan:
```python
nama = "Pyt"
salam = "Halo, " __ nama
```
- **A.** `+`
- **B.** `-`
- **C.** `*`

**Kunci:** A — `+`

**Umpan balik:** Teks cuma bisa disambung dengan `+`. Tanda `-` atau `*` di antara dua teks membuat `TypeError`.

### L05-S4 · Lacak variabel (konsep: variabel)

> _Pyt:_ Namaku diganti setelah salamnya jadi. Salamku ikut berubah?

Isi `salam` di akhir:
```python
1 | nama = "Pyt"
2 | salam = "Hai " + nama
3 | nama = "Mira"
```
- **A.** `Hai Pyt`
- **B.** `Hai Mira`
- **C.** `Hai nama`

**Kunci:** A — `Hai Pyt`

**Umpan balik:** `salam` dibuat waktu baris 2 jalan. Mengganti `nama` sesudahnya tidak mengubah `salam`.

### L05-S5 · Tebak output (konsep: perintah-pyt)

> _Pyt:_ Aku jalan dulu, atau menyapa dulu?

Apa yang muncul?
```python
pyt.jalan()
print("Halo")
```
- **A.** `Pyt berjalan, lalu berkata Halo`
- **B.** `Pyt berkata Halo, lalu berjalan`
- **C.** `Keduanya bersamaan`

**Kunci:** A — `Pyt berjalan, lalu berkata Halo`

**Umpan balik:** Perintah dijalankan satu per satu, dari atas ke bawah.

### L05-S6 · Cari bug (konsep: huruf-besar-kecil)

> _Pyt:_ Kenapa salamku tidak muncul?

Seharusnya aku jalan, lalu bilang `Halo, aku Pyt`. Python menolak salah satu baris dengan `NameError`. Baris mana yang memakai nama yang tidak dikenal?
```python
1 | nama = "Pyt"
2 | salam = "Halo, aku " + nama
3 | pyt.jalan()
4 | print(Salam)
```

**Kunci:** baris 4. Perbaikan:
```python
nama = "Pyt"
salam = "Halo, aku " + nama
pyt.jalan()
print(salam)
```

**Umpan balik:** `Salam` beda dengan `salam`. Huruf besar dan kecil dibedakan, jadi muncul `NameError`.

### L05-S7 · Misi cerita

**Misi: Halo, Aku Pyt** — Bantu Pyt berjalan ke puncak bukit, lalu menyapa "Halo, aku Pyt".

Perintah baru:
- `"teks" + nama` — menyambung teks
- `pyt.jalan()` — Pyt berjalan

Instruksi: Suruh Pyt berjalan, lalu susun salamnya

Jumlah baris: 4, indentasi maksimal: 0

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `nama = "Pyt"`
- `pyt.jalan()`
- `salam = "Halo, aku " + nama`
- `print(salam)`
- `salam = "Halo, aku " + "nama"` _(pengecoh, miskonsepsi M-01)_

Target: urutan: `aksi:jalan` → `bicara:Halo, aku Pyt`

**Kunci (susunan benar):**
```python
nama = "Pyt"
pyt.jalan()
salam = "Halo, aku " + nama
print(salam)
```

Petunjuk bertingkat:
1. Pyt jalan ke puncak dulu, baru menyapa dengan kalimat yang ada namanya.
2. 1. Isi `nama` sebelum dipakai. / 2. Sambung teks salam dengan `nama`, tanpa tanda kutip. / 3. Suruh Pyt berjalan sebelum salamnya disebut.
3. warna = "biru" / pesan = "Sisikku " + warna / print(pesan)

**Umpan balik (benar):** Pyt jalan ke puncak dulu, lalu menyapa. `salam` dibentuk dari "Halo, aku " ditambah isi `nama`.

Kesalahan umum yang ditangani:
- Menyambung `"nama"` dengan tanda kutip → Yang di dalam tanda kutip dibaca apa adanya. Sambung dengan `nama` tanpa tanda kutip supaya isinya yang disebut.
- Lupa menyebut salam → Salam baru terdengar kalau disebut dengan `print(salam)`.
- Lupa menyuruh Pyt berjalan → Pyt butuh `pyt.jalan()` untuk naik ke puncak sebelum menyapa.
- Mengira urutan baris tidak berpengaruh → Kode jalan dari atas ke bawah. Taruh `pyt.jalan()` sebelum `print(salam)` supaya Pyt sampai di puncak dulu.
- Menyebut variabel sebelum diisi → Ada variabel yang dipakai sebelum diisi (`NameError`). Isi `nama` dulu, lalu `salam`, baru sebutkan.

## L06 · Jamur yang Menyala — Percabangan if

Bab 2, urutan 6.

### L06-S1 · Benar/salah (konsep: boolean)

> _Pyt:_ Hutannya gelap. Jamurnya menyala atau tidak, ya?

Pernyataan: `True` dan `False` ditulis tanpa tanda kutip dan diawali huruf besar.

**Kunci:** Benar

**Umpan balik:** `true` (huruf kecil) dianggap nama variabel, jadi muncul `NameError`.

### L06-S2 · Tebak output (konsep: if)

> _Pyt:_ Jamurnya menyala! Aku ngapain?

Apa yang muncul?
```python
menyala = True
if menyala:
    pyt.jalan()
```
- **A.** `Pyt berjalan`
- **B.** `Pyt diam saja`
- **C.** `Pyt berkata True`

**Kunci:** A — `Pyt berjalan`

**Umpan balik:** Syaratnya `True`, jadi baris yang digeser di bawah `if` dijalankan.

### L06-S3 · Tebak output (konsep: indentasi)

> _Pyt:_ Jamurnya padam. Terus gimana?

Apa yang muncul?
```python
menyala = False
if menyala:
    pyt.jalan()
print("Selesai")
```
- **A.** `Pyt berkata Selesai`
- **B.** `Pyt berjalan, lalu Pyt berkata Selesai`
- **C.** `Pyt berjalan`
- **D.** `Pyt diam saja`

**Kunci:** A — `Pyt berkata Selesai`

**Umpan balik:** Baris yang digeser dilewati karena syaratnya `False`, jadi Pyt tidak berjalan. Baris yang rata kiri tetap jalan.

### L06-S4 · Isi rumpang (konsep: if)

> _Pyt:_ Aku cuma berani jalan kalau jamurnya menyala.

Supaya Pyt berjalan, isi dengan:
```python
jamur_menyala = __
if jamur_menyala:
    pyt.jalan()
```
- **A.** `True`
- **B.** `False`
- **C.** `true`

**Kunci:** A — `True`

**Umpan balik:** `if` hanya menjalankan isinya kalau syaratnya `True`.

### L06-S5 · Cari bug (konsep: indentasi)

> _Pyt:_ Aku tidak jalan sama sekali. Ada yang salah?

Jamurnya menyala, jadi seharusnya muncul `Jalan!`. Baris mana yang belum digeser ke dalam `if`?
```python
1 | menyala = True
2 | if menyala:
3 | print("Jalan!")
```

**Kunci:** baris 3. Perbaikan:
```python
menyala = True
if menyala:
    print("Jalan!")
```

**Umpan balik:** Isi `if` harus digeser 4 spasi ke kanan. Kalau tidak, muncul `IndentationError`.

### L06-S6 · Cari bug (konsep: if)

> _Pyt:_ Jamurnya menyala, tapi aku diam saja. Kenapa?

Jamurnya menyala, jadi seharusnya aku jalan. Baris mana yang salah?
```python
1 | menyala = True
2 | if menyala = True:
3 |     pyt.jalan()
```

**Kunci:** baris 2. Perbaikan:
```python
menyala = True
if menyala:
    pyt.jalan()
```

**Umpan balik:** `=` itu untuk mengisi, bukan untuk `if`. Cukup tulis `if menyala:`.

### L06-S7 · Misi cerita

**Misi: Jamur yang Menyala** — Jamur di depan Pyt menyala. Suruh Pyt berjalan hanya kalau jamurnya menyala.

Perintah baru:
- `if kondisi:` — jalankan baris di bawahnya kalau syaratnya benar
- `True` — benar (lawannya `False`)

Instruksi: Geser baris ke kanan supaya masuk ke dalam `if`

Jumlah baris: 3, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `jamur_menyala = True`
- `if jamur_menyala:`
- `pyt.jalan()`
- `if jamur_menyala = True:` _(pengecoh, miskonsepsi M-04)_

Target: urutan: `aksi:jalan`

**Kunci (susunan benar):**
```python
jamur_menyala = True
if jamur_menyala:
    pyt.jalan()
```

Petunjuk bertingkat:
1. Pyt hanya boleh berjalan kalau jamurnya menyala.
2. 1. Isi `jamur_menyala` dulu. / 2. Periksa dengan `if`. / 3. Geser perintah yang mau dijalankan ke kanan supaya masuk ke dalam `if`.
3. lapar = True / if lapar: /     print("Makan!")

**Umpan balik (benar):** `jamur_menyala` berisi `True`, jadi baris di dalam `if` dijalankan dan Pyt berjalan melewati jamur.

Kesalahan umum yang ditangani:
- Memakai `=` untuk memeriksa → `=` itu untuk mengisi, bukan memeriksa. Di `if` cukup tulis `if jamur_menyala:`.
- Geseran baris belum pas → Baris yang mau dijalankan di dalam `if` harus digeser ke kanan satu langkah. Baris lain tetap rata kiri.
- Memeriksa variabel sebelum diisi → `jamur_menyala` dipakai sebelum diisi, jadi Python belum kenal (`NameError`). Isi dulu, baru periksa.
- Pyt tidak berjalan sesuai misi → Pyt harus berjalan tepat sekali, setelah jamurnya ketahuan menyala.

## L07 · Kiri atau Kanan — Percabangan if dan else

Bab 2, urutan 7.

### L07-S1 · Tebak output (konsep: perbandingan)

> _Pyt:_ Ada papan di persimpangan. Aku cocokkan dulu tulisannya.

Apa yang muncul?
```python
print("kiri" == "kiri")
```
- **A.** `True`
- **B.** `False`
- **C.** `kiri`
- **D.** `Galat`

**Kunci:** A — `True`

**Umpan balik:** `==` membandingkan dua isi, hasilnya `True` atau `False`.

### L07-S2 · Tebak output (konsep: huruf-besar-kecil)

> _Pyt:_ Tulisan di papan ini pakai huruf besar. Sama, nggak?

Apa yang muncul?
```python
print("Kiri" == "kiri")
```
- **A.** `False`
- **B.** `True`
- **C.** `Galat`

**Kunci:** A — `False`

**Umpan balik:** Huruf besar dan kecil dibedakan, jadi kedua teks itu tidak sama.

### L07-S3 · Benar/salah (konsep: perbandingan)

> _Pyt:_ Aku sering tertukar dua tanda ini. Ini benar, nggak?

Pernyataan: `=` dipakai untuk mengisi, sedangkan `==` dipakai untuk membandingkan.

**Kunci:** Benar

**Umpan balik:** Benar. Tertukar `=` dan `==` itu salah satu kesalahan yang paling sering terjadi.

### L07-S4 · Tebak output (konsep: else)

> _Pyt:_ Papannya menunjuk ke kanan. Aku belok ke mana?

Apa yang muncul?
```python
papan = "kanan"
if papan == "kiri":
    print("belok kiri")
else:
    print("belok kanan")
```
- **A.** `belok kanan`
- **B.** `belok kiri`
- **C.** `belok kiri
belok kanan`

**Kunci:** A — `belok kanan`

**Umpan balik:** Syarat `if` hasilnya `False`, jadi yang jalan bagian `else`.

### L07-S5 · Isi rumpang (konsep: perbandingan)

> _Pyt:_ Papannya bukan kiri. Gimana aku tahu jalannya aman?

Supaya muncul `aman`, isi dengan:
```python
papan = "kanan"
if papan __ "kiri":
    print("aman")
```
- **A.** `!=`
- **B.** `==`
- **C.** `=`

**Kunci:** A — `!=`

**Umpan balik:** `!=` artinya "tidak sama dengan". `kanan` memang tidak sama dengan `kiri`.

### L07-S6 · Cari bug (konsep: else)

> _Pyt:_ Aku tersandung di persimpangan!

Papannya bilang `kiri`, jadi seharusnya aku belok kiri. Baris mana yang salah?
```python
1 | papan = "kiri"
2 | if papan == "kiri":
3 |     pyt.ke_kiri()
4 | else
5 |     pyt.ke_kanan()
```

**Kunci:** baris 4. Perbaikan:
```python
papan = "kiri"
if papan == "kiri":
    pyt.ke_kiri()
else:
    pyt.ke_kanan()
```

**Umpan balik:** `else` juga harus diakhiri titik dua: `else:`.

### L07-S7 · Misi cerita

**Misi: Ikuti Papan** — Papan menunjuk ke kiri. Kalau papannya "kiri", Pyt belok kiri. Kalau bukan, Pyt belok kanan.

Perintah baru:
- `else:` — kalau syarat `if` tidak benar, jalankan baris di bawahnya
- `==` — sama dengan (untuk memeriksa)
- `pyt.ke_kiri()` — Pyt belok kiri

Instruksi: Pilih tanda yang tepat, lalu susun `if` dan `else`

Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `papan = "kiri"`
- `if papan __ "kiri":    # __ dipilih dari: ==, !=`
- `pyt.ke_kiri()`
- `else:`
- `pyt.ke_kanan()`
- `if papan = "kiri":` _(pengecoh, miskonsepsi M-04)_

Target: urutan: `aksi:ke_kiri`

**Kunci (susunan benar):**
```python
papan = "kiri"
if papan == "kiri":
    pyt.ke_kiri()
else:
    pyt.ke_kanan()
```

Petunjuk bertingkat:
1. Pyt belok kiri hanya kalau papan bertuliskan "kiri". Selain itu, Pyt belok kanan.
2. 1. Isi `papan` dulu. / 2. Pilih tanda yang artinya "sama dengan". / 3. Geser perintah di bawah `if` dan di bawah `else` ke kanan.
3. cuaca = "hujan" / if cuaca == "hujan": /     print("Bawa payung") / else: /     print("Main di luar")

**Umpan balik (benar):** `papan == "kiri"` benar, jadi Pyt menjalankan baris di bawah `if` dan belok kiri. Baris di bawah `else` dilewati.

Kesalahan umum yang ditangani:
- Tertukar `==` dan `!=` → `!=` artinya "tidak sama dengan". Papannya "kiri", jadi syaratnya tidak benar dan yang jalan bagian `else`. Pakai `==` untuk "sama dengan".
- Memakai `=` untuk memeriksa → `=` itu untuk mengisi. Untuk memeriksa apakah sama, pakai `==`. Lalu `else:` harus tepat di bawah bagian `if`.
- Geseran baris belum pas → Baris di dalam `if` dan `else` digeser ke kanan satu langkah. `if` dan `else` sendiri tetap rata kiri.
- Memeriksa variabel sebelum diisi → `papan` dipakai sebelum diisi (`NameError`). Isi `papan` dulu di baris paling atas.
- Pyt tidak bergerak sesuai misi → Pyt harus belok kiri tepat sekali, sesuai isi papan.

## L08 · Siap Melangkah — if di dalam if

Bab 2, urutan 8.

### L08-S1 · Tebak output (konsep: if)

> _Pyt:_ Jamurnya menyala, tapi aku belum siap.

Apa yang muncul?
```python
menyala = True
siap = False
if menyala:
    if siap:
        pyt.jalan()
print("Selesai")
```
- **A.** `Pyt berkata Selesai`
- **B.** `Pyt berjalan, lalu Pyt berkata Selesai`
- **C.** `Pyt berjalan`

**Kunci:** A — `Pyt berkata Selesai`

**Umpan balik:** `if siap:` hasilnya `False`, jadi `pyt.jalan()` dilewati. `print("Selesai")` rata kiri, jadi tetap jalan.

### L08-S2 · Benar/salah (konsep: indentasi)

> _Pyt:_ Barisnya geser makin ke kanan.

Pernyataan: Baris di dalam `if` yang ada di dalam `if` lain digeser dua langkah ke kanan.

**Kunci:** Benar

**Umpan balik:** Setiap `if` menambah satu langkah geseran untuk baris di dalamnya.

### L08-S3 · Isi rumpang (konsep: boolean)

> _Pyt:_ Aku cuma jalan kalau sudah siap.

Supaya Pyt berjalan, isi dengan:
```python
menyala = True
siap = __
if menyala:
    if siap:
        pyt.jalan()
```
- **A.** `True`
- **B.** `False`
- **C.** `true`

**Kunci:** A — `True`

**Umpan balik:** Kedua syarat harus `True`. `true` dengan huruf kecil dianggap nama variabel.

### L08-S4 · Tebak output (konsep: if)

> _Pyt:_ Aku belum siap. Terus gimana?

Apa yang muncul?
```python
siap = False
if siap:
    pyt.jalan()
```
- **A.** `Pyt diam saja`
- **B.** `Pyt berjalan`
- **C.** `Pyt berkata False`

**Kunci:** A — `Pyt diam saja`

**Umpan balik:** Syaratnya `False`, jadi isi `if` dilewati dan Pyt tidak berjalan.

### L08-S5 · Cari bug (konsep: indentasi)

> _Pyt:_ Kodenya ditolak. Barisnya kenapa?

Jamurnya menyala dan aku siap, jadi seharusnya aku jalan. Baris mana yang belum digeser cukup jauh?
```python
1 | menyala = True
2 | siap = True
3 | if menyala:
4 |     if siap:
5 |     pyt.jalan()
```

**Kunci:** baris 5. Perbaikan:
```python
menyala = True
siap = True
if menyala:
    if siap:
        pyt.jalan()
```

**Umpan balik:** Isi `if siap:` harus geser satu langkah lagi, jadi 8 spasi.

### L08-S6 · Tebak output (konsep: indentasi)

> _Pyt:_ Jamurnya padam. Coba tebak aku bilang apa.

Apa yang muncul?
```python
menyala = False
siap = True
if menyala:
    if siap:
        print("A")
    print("B")
print("C")
```
- **A.** `C`
- **B.** `B
C`
- **C.** `A
B
C`

**Kunci:** A — `C`

**Umpan balik:** `if menyala:` hasilnya `False`, jadi semua baris di dalamnya (A dan B) dilewati. Cuma C yang muncul.

### L08-S7 · Misi cerita

**Misi: Dua Syarat** — Jamur menyala dan Pyt sudah siap. Suruh Pyt berjalan hanya kalau dua syarat itu benar.

Perintah baru:
- `if a:
    if b:` — `if` di dalam `if`: baris terdalam jalan kalau dua-duanya `True`

Instruksi: Geser baris ke kanan sesuai tingkatnya

Jumlah baris: 5, indentasi maksimal: 2

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `jamur_menyala = True`
- `pyt_siap = True`
- `if jamur_menyala:`
- `if pyt_siap:`
- `pyt.jalan()`
- `pyt_siap = False` _(pengecoh)_

Target: urutan: `aksi:jalan`

**Kunci (susunan benar):**
```python
jamur_menyala = True
pyt_siap = True
if jamur_menyala:
    if pyt_siap:
        pyt.jalan()
```

Petunjuk bertingkat:
1. Pyt berjalan hanya kalau jamurnya menyala dan dia sudah siap.
2. 1. Isi kedua variabel dulu. / 2. Periksa jamur, lalu di dalamnya periksa Pyt. / 3. Perintah jalan digeser paling dalam.
3. lapar = True / ada_apel = True / if lapar: /     if ada_apel: /         print("Makan!")

**Umpan balik (benar):** Kedua syarat `True`, jadi Python masuk ke `if` pertama, lalu ke `if` kedua, dan Pyt berjalan.

Kesalahan umum yang ditangani:
- Salah satu syarat berisi `False` → Ada syarat yang `False`, jadi baris terdalam dilewati. Pyt sudah siap, jadi `pyt_siap` harus `True`.
- Memeriksa variabel sebelum diisi → Variabelnya diperiksa sebelum diisi (`NameError`). Isi `jamur_menyala` dan `pyt_siap` dulu, baru periksa.
- Geseran baris belum pas → Setiap `if` membuat baris di bawahnya geser satu langkah lagi. `pyt.jalan()` ada di dalam dua `if`, jadi geser dua langkah.
- Urutan atau geseran belum pas → Pyt harus berjalan tepat sekali, setelah kedua syarat diperiksa.

## L09 · Semak Berduri — Perbandingan !=

Bab 2, urutan 9.

### L09-S1 · Tebak output (konsep: perbandingan)

> _Pyt:_ Cuacanya cerah. Aku bilang apa?

Apa yang muncul?
```python
cuaca = "cerah"
if cuaca != "hujan":
    print("Terbang")
else:
    print("Berteduh")
```
- **A.** `Terbang`
- **B.** `Berteduh`
- **C.** `Terbang
Berteduh`

**Kunci:** A — `Terbang`

**Umpan balik:** "cerah" tidak sama dengan "hujan", jadi syaratnya `True`.

### L09-S2 · Benar/salah (konsep: perbandingan)

> _Pyt:_ Ada tanda baru, nih!

Pernyataan: `!=` artinya "tidak sama dengan".

**Kunci:** Benar

**Umpan balik:** `a != b` hasilnya `True` kalau isi `a` dan `b` berbeda.

### L09-S3 · Isi rumpang (konsep: perbandingan)

> _Pyt:_ Jalannya licin, aku harus pelan-pelan.

Supaya muncul `Pelan-pelan`, isi dengan:
```python
jalan = "licin"
if jalan __ "aman":
    print("Pelan-pelan")
```
- **A.** `!=`
- **B.** `==`
- **C.** `=`

**Kunci:** A — `!=`

**Umpan balik:** "licin" tidak sama dengan "aman", jadi pakai `!=`. `=` di dalam `if` membuat galat.

### L09-S4 · Tebak output (konsep: else)

> _Pyt:_ Kali ini semaknya aman.

Apa yang muncul?
```python
semak = "aman"
if semak != "aman":
    pyt.ke_kiri()
else:
    pyt.ke_kanan()
```
- **A.** `Pyt belok kanan`
- **B.** `Pyt belok kiri`
- **C.** `Pyt belok kiri, lalu Pyt belok kanan`

**Kunci:** A — `Pyt belok kanan`

**Umpan balik:** Isinya sama, jadi `!=` hasilnya `False` dan yang jalan bagian `else`.

### L09-S5 · Cari bug (konsep: perbandingan)

> _Pyt:_ Semaknya berduri, tapi aku tidak menghindar!

Aturanku: kalau semaknya tidak `aman`, aku belok kiri. Baris mana yang salah?
```python
1 | semak = "berduri"
2 | if semak == "aman":
3 |     pyt.ke_kiri()
```

**Kunci:** baris 2. Perbaikan:
```python
semak = "berduri"
if semak != "aman":
    pyt.ke_kiri()
```

**Umpan balik:** `==` artinya "sama dengan". Aku harus menghindar kalau semaknya tidak aman, jadi pakai `!=`.

### L09-S6 · Tebak output (konsep: perbandingan)

> _Pyt:_ Angka juga bisa dibandingkan, lho.

Apa yang muncul?
```python
angka = 5
if angka != 5:
    print("Beda")
else:
    print("Sama")
```
- **A.** `Sama`
- **B.** `Beda`
- **C.** `(tidak ada output)`

**Kunci:** A — `Sama`

**Umpan balik:** 5 sama dengan 5, jadi `angka != 5` hasilnya `False`.

### L09-S7 · Misi cerita

**Misi: Hindari Duri** — Semak di kanan berduri. Kalau semaknya tidak aman, Pyt belok kiri. Kalau aman, Pyt belok kanan.

Perintah baru:
- `!=` — tidak sama dengan

Instruksi: Pilih tanda pembanding, lalu susun `if` dan `else`

Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `semak = "berduri"`
- `if semak __ "aman":    # __ dipilih dari: !=, ==`
- `pyt.ke_kiri()`
- `else:`
- `pyt.ke_kanan()`

Target: urutan: `aksi:ke_kiri`

**Kunci (susunan benar):**
```python
semak = "berduri"
if semak != "aman":
    pyt.ke_kiri()
else:
    pyt.ke_kanan()
```

Petunjuk bertingkat:
1. Pyt belok kiri kalau isi `semak` tidak sama dengan "aman".
2. 1. Isi `semak` dulu. / 2. Pilih tanda yang artinya "tidak sama dengan". / 3. Belok kiri di dalam `if`, belok kanan di dalam `else`.
3. cuaca = "hujan" / if cuaca != "cerah": /     print("Bawa payung") / else: /     print("Main di luar")

**Umpan balik (benar):** `semak` berisi "berduri", jadi `semak != "aman"` hasilnya `True` dan Pyt belok kiri.

Kesalahan umum yang ditangani:
- Tanda pembanding tertukar → Syaratnya `False`, jadi yang jalan bagian `else`. `==` artinya "sama dengan". Untuk memeriksa "tidak aman", pakai `!=`.
- `else` tidak di tempatnya → `else:` harus tepat setelah isi `if`, sejajar dengan `if`-nya.
- Geseran baris belum pas → Baris di dalam `if` dan `else` digeser ke kanan satu langkah. `if` dan `else` sejajar di kiri.
- Memeriksa variabel sebelum diisi → `semak` diperiksa sebelum diisi (`NameError`). Isi `semak` dulu, baru periksa.
- Urutan atau geseran belum pas → Pyt harus belok tepat sekali: ke kiri, karena semaknya berduri.

## L10 · Tiga Jalan — Percabangan if, elif, else

Bab 2, urutan 10.

### L10-S1 · Tebak output (konsep: perbandingan)

> _Pyt:_ Ada angka di papan. Aku bandingkan dulu, ya.

Apa yang muncul?
```python
print(7 > 5)
```
- **A.** `True`
- **B.** `False`
- **C.** `7`

**Kunci:** A — `True`

**Umpan balik:** 7 memang lebih besar dari 5.

### L10-S2 · Benar/salah (konsep: elif)

> _Pyt:_ Ada tiga jalan. Aku bisa lewat lebih dari satu, nggak?

Pernyataan: Pada `if`–`elif`–`else`, Python bisa menjalankan lebih dari satu bagian.

**Kunci:** Salah

**Umpan balik:** Python memeriksa dari atas dan cuma menjalankan bagian pertama yang syaratnya `True`.

### L10-S3 · Tebak output (konsep: elif)

> _Pyt:_ Papannya bertuliskan 3. Aku lewat jalan mana?

Apa yang muncul?
```python
angka = 3
if angka < 5:
    pyt.ke_kiri()
elif angka > 5:
    pyt.jalan()
else:
    pyt.ke_kanan()
```
- **A.** `Pyt belok kiri`
- **B.** `Pyt jalan lurus`
- **C.** `Pyt belok kanan`

**Kunci:** A — `Pyt belok kiri`

**Umpan balik:** `3 < 5` hasilnya `True`, jadi bagian pertama yang jalan.

### L10-S4 · Tebak output (konsep: elif)

> _Pyt:_ Sekarang papannya 5. Aku lewat jalan mana?

Apa yang muncul?
```python
angka = 5
if angka < 5:
    pyt.ke_kiri()
elif angka > 5:
    pyt.jalan()
else:
    pyt.ke_kanan()
```
- **A.** `Pyt belok kanan`
- **B.** `Pyt belok kiri`
- **C.** `Pyt jalan lurus`

**Kunci:** A — `Pyt belok kanan`

**Umpan balik:** 5 tidak lebih kecil dan tidak lebih besar dari 5, jadi yang jalan `else`.

### L10-S5 · Lacak variabel (konsep: perbandingan)

> _Pyt:_ Papannya 7. Yuk, periksa satu per satu.

```python
1 | angka = 7
2 | if angka < 5:
3 |     pyt.ke_kiri()
4 | elif angka > 5:
5 |     pyt.jalan()
6 | else:
7 |     pyt.ke_kanan()
```

| Kondisi | Hasil |
| --- | --- |
| angka < 5 | False |
| angka > 5 | ? |

Isi sel `?`:
- **A.** `True`
- **B.** `False`

**Kunci:** A — `True`

**Umpan balik:** Bagian `elif` yang jalan, jadi Pyt jalan lurus ke Mira.

### L10-S6 · Tebak output (konsep: elif)

> _Pyt:_ Angka 9 cocok untuk dua jalan. Aku pilih yang mana?

Apa yang muncul?
```python
angka = 9
if angka > 5:
    print("besar")
elif angka > 8:
    print("sangat besar")
```
- **A.** `besar`
- **B.** `sangat besar`
- **C.** `besar
sangat besar`

**Kunci:** A — `besar`

**Umpan balik:** Dua syaratnya `True`, tapi begitu bagian pertama jalan, sisanya dilewati.

### L10-S7 · Misi cerita

**Misi: Jalan ke Mira** — Angka di papan 7. Kalau kurang dari 5, Pyt belok kiri. Kalau lebih dari 5, Pyt jalan lurus ke Mira. Selain itu, Pyt belok kanan.

Perintah baru:
- `elif kondisi:` — syarat berikutnya, diperiksa kalau syarat sebelumnya tidak benar
- `< >` — kurang dari, lebih dari

Instruksi: Baris `angka = 7` sudah ada. Susun `if`, `elif`, dan `else` di bawahnya

Kode awal (sudah tersedia):
```python
angka = 7
```
Jumlah baris: 6, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `if angka < 5:`
- `pyt.ke_kiri()`
- `elif angka __ 5:    # __ dipilih dari: >, <`
- `pyt.jalan()`
- `else:`
- `pyt.ke_kanan()`
- `pyt.ke_kiri()`
- `if angka = 5:` _(pengecoh, miskonsepsi M-04)_

Target: urutan: `aksi:jalan`

**Kunci (susunan benar):**
```python
if angka < 5:
    pyt.ke_kiri()
elif angka > 5:
    pyt.jalan()
else:
    pyt.ke_kanan()
    pyt.ke_kiri()
```

Petunjuk bertingkat:
1. Angkanya 7. Python memeriksa syarat dari atas, dan hanya menjalankan yang pertama benar.
2. 1. Urutkan `if`, lalu `elif`, lalu `else`. / 2. Setiap syarat punya satu perintah yang digeser ke kanan. / 3. Untuk `elif`, pilih tanda yang benar untuk angka 7.
3. nilai = 80 / if nilai < 60: /     print("Belajar lagi") / elif nilai > 60: /     print("Lulus") / else: /     print("Pas sekali")

**Umpan balik (benar):** `angka < 5` tidak benar, jadi Python lanjut memeriksa `elif angka > 5`. Untuk 7 itu benar, jadi Pyt jalan lurus ke Mira dan `else` dilewati.

Kesalahan umum yang ditangani:
- Tertukar `<` dan `>` → Untuk angka 7, yang benar itu "lebih dari 5". Cek tanda di `elif` dan perintah di bawah tiap syarat.
- Salah memilih syarat yang benar → `else` cuma jalan kalau semua syarat di atasnya tidak benar. Untuk angka 7, `elif angka > 5` sudah benar.
- Perintah tidak masuk ke dalam syarat → Tidak ada perintah gerak yang jalan. Pastikan tiap syarat punya satu perintah yang digeser ke kanan di bawahnya.
- Susunan `if`, `elif`, `else` belum sesuai aturan → `elif` dan `else` harus tepat setelah bagian `if`. Untuk membandingkan pakai `<`, `>`, atau `==`, bukan `=`.
- Geseran baris belum pas → Perintah di bawah `if`, `elif`, dan `else` digeser ke kanan satu langkah. Syaratnya sendiri tetap rata kiri.
- Perintah gerak ada di luar syarat → Pyt cukup menjalankan satu perintah gerak, yaitu yang ada di bawah syarat yang benar.

## L11 · Menyeberangi Batu — Perulangan for

Bab 3, urutan 11.

### L11-S1 · Tebak output (konsep: for-range)

> _Pyt:_ Aku pemanasan dulu sebelum menyeberang.

Apa yang muncul?
```python
for i in range(3):
    print("lompat")
```
- **A.** `lompat
lompat
lompat`
- **B.** `lompat`
- **C.** `lompat
lompat`

**Kunci:** A — `lompat
lompat
lompat`

**Umpan balik:** `range(3)` membuat isi perulangan jalan 3 kali.

### L11-S2 · Benar/salah (konsep: for-range)

> _Pyt:_ Dengan angka ini, aku melompat berapa kali?

Pernyataan: `range(4)` membuat perulangan jalan 4 kali.

**Kunci:** Benar

**Umpan balik:** Angka di `range()` itu jumlah putarannya.

### L11-S3 · Tebak output (konsep: indentasi)

> _Pyt:_ Setelah melompat, aku berseru sekali saja.

Apa yang muncul?
```python
for i in range(2):
    print("lompat")
print("Sampai!")
```
- **A.** `lompat
lompat
Sampai!`
- **B.** `lompat
Sampai!
lompat
Sampai!`
- **C.** `lompat
lompat`

**Kunci:** A — `lompat
lompat
Sampai!`

**Umpan balik:** `print("Sampai!")` rata kiri, jadi cuma jalan sekali setelah perulangan selesai.

### L11-S4 · Tebak output (konsep: indentasi)

> _Pyt:_ Eh, seruanku ikut digeser. Terus gimana?

Apa yang muncul?
```python
for i in range(2):
    print("lompat")
    print("Sampai!")
```
- **A.** `lompat
Sampai!
lompat
Sampai!`
- **B.** `lompat
lompat
Sampai!`
- **C.** `lompat
Sampai!`

**Kunci:** A — `lompat
Sampai!
lompat
Sampai!`

**Umpan balik:** Dua baris itu sama-sama digeser, jadi dua-duanya ikut diulang.

### L11-S5 · Isi rumpang (konsep: for-range)

> _Pyt:_ Tiga batu, lalu tepi seberang. Aku harus lompat berapa kali?

Supaya Pyt lompat 4 kali, isi dengan:
```python
for i in range(__):
    pyt.lompat()
```
- **A.** `4`
- **B.** `3`
- **C.** `5`

**Kunci:** A — `4`

**Umpan balik:** `range(4)` artinya 4 putaran, jadi Pyt lompat 4 kali.

### L11-S6 · Cari bug (konsep: indentasi)

> _Pyt:_ Lho, aku cuma lompat sekali?

Seharusnya aku lompat 3 kali, tapi cuma sekali. Baris mana yang belum digeser ke dalam perulangan?
```python
1 | for i in range(3):
2 |     print("siap")
3 | pyt.lompat()
```

**Kunci:** baris 3. Perbaikan:
```python
for i in range(3):
    print("siap")
    pyt.lompat()
```

**Umpan balik:** `pyt.lompat()` harus digeser ke kanan supaya masuk ke dalam perulangan.

### L11-S7 · Misi cerita

**Misi: Lompat ke Seberang** — Suruh Pyt melompat empat kali, lewat tiga batu sampai ke seberang. Setelah sampai, Pyt berseru "Sampai!".

Perintah baru:
- `for i in range(n):` — ulangi baris di bawahnya sebanyak n kali
- `pyt.lompat()` — Pyt melompat satu kali

Instruksi: Pilih jumlah ulangan, lalu geser baris yang mau diulang

Jumlah baris: 3, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `for i in range(__):    # __ dipilih dari: 2, 3, 4`
- `pyt.lompat()`
- `print("Sampai!")`
- `pyt.lompat(3)` _(pengecoh, miskonsepsi M-07)_

Target: urutan: `aksi:lompat` → `aksi:lompat` → `aksi:lompat` → `aksi:lompat` → `bicara:Sampai!`

**Kunci (susunan benar):**
```python
for i in range(4):
    pyt.lompat()
print("Sampai!")
```

Petunjuk bertingkat:
1. Pyt melompat ke batu 1, batu 2, batu 3, lalu ke seberang. Hitung lompatannya.
2. 1. Isi `range` dengan jumlah lompatan. / 2. Geser `pyt.lompat()` ke kanan supaya diulang. / 3. Baris yang cukup jalan sekali tidak digeser.
3. for i in range(2): /     print("Hop!") / print("Selesai")

**Umpan balik (benar):** `range(4)` mengulang `pyt.lompat()` empat kali. `print("Sampai!")` tidak digeser, jadi diucapkan sekali setelah perulangan selesai.

Kesalahan umum yang ditangani:
- Menggeser baris yang tidak perlu diulang → `print("Sampai!")` ikut digeser, jadi ikut diulang. Ratakan ke kiri supaya diucapkan sekali di akhir.
- Salah menghitung jumlah ulangan → Pyt perlu empat lompatan: batu 1, batu 2, batu 3, lalu seberang. Cek angka di `range` dan urutan barisnya.
- Memberi angka ke perintah yang tidak menerimanya → `pyt.lompat()` tidak menerima angka di dalam kurung (`TypeError`). Untuk melompat berkali-kali, ulangi dengan `for`.
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `for`. Baris lain rata kiri.
- Urutan lompat dan seruan belum pas → Pyt harus melompat empat kali dulu, baru berseru "Sampai!" sekali.

## L12 · Batu Bernomor — Variabel perulangan

Bab 3, urutan 12.

### L12-S1 · Tebak output (konsep: variabel-perulangan)

> _Pyt:_ Aku menghitung batu. Angka berapa saja yang kusebut?

Apa yang muncul?
```python
for i in range(3):
    pyt.lompat()
    print(i)
```
- **A.** `0
1
2`
- **B.** `1
2
3`
- **C.** `0
1
2
3`

**Kunci:** A — `0
1
2`

**Umpan balik:** `range(3)` dimulai dari 0 dan berhenti sebelum 3.

### L12-S2 · Tebak output (konsep: range-awal-akhir)

> _Pyt:_ Sekarang hitunganku dimulai dari 1.

Apa yang muncul?
```python
for i in range(1, 4):
    pyt.lompat()
    print(i)
```
- **A.** `1
2
3`
- **B.** `1
2
3
4`
- **C.** `0
1
2
3`

**Kunci:** A — `1
2
3`

**Umpan balik:** `range(1, 4)` dimulai dari 1 dan berhenti sebelum 4.

### L12-S3 · Benar/salah (konsep: range-awal-akhir)

> _Pyt:_ Batunya kuberi nomor mulai dari 1. Ini benar, nggak?

Pernyataan: `range(1, 4)` menghasilkan 1, 2, 3, 4.

**Kunci:** Salah

**Umpan balik:** Batas akhirnya tidak ikut, jadi hasilnya 1, 2, 3.

### L12-S4 · Lacak variabel (konsep: variabel-perulangan)

> _Pyt:_ Yuk, ikuti isi `i` di setiap putaran.

```python
1 | for i in range(2, 5):
2 |     pyt.lompat()
3 |     print(i)
```

| Putaran | i |
| --- | --- |
| 1 | 2 |
| 2 | 3 |
| 3 | ? |

Isi sel `?`:
- **A.** `4`
- **B.** `5`
- **C.** `3`

**Kunci:** A — `4`

**Umpan balik:** Isi `i` naik satu tiap putaran dan berhenti sebelum 5.

### L12-S5 · Isi rumpang (konsep: range-awal-akhir)

> _Pyt:_ Aku mau melompat sambil menyebut angka 1 sampai 4.

Supaya muncul 1 sampai 4, isi dengan:
```python
for i in range(1, __):
    pyt.lompat()
    print(i)
```
- **A.** `5`
- **B.** `4`
- **C.** `3`

**Kunci:** A — `5`

**Umpan balik:** Batas akhirnya harus satu lebih besar dari angka terakhir yang mau dimunculkan.

### L12-S6 · Susun blok (konsep: range-awal-akhir)

> _Pyt:_ Aku mau menghitung batu, lalu bilang selesai!

Jumlah baris: 3, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `for i in range(1, 4):`
- `print(i)`
- `print("Selesai")`
- `for i in range(3):` _(pengecoh, miskonsepsi M-08)_

Target: keluaran: `1`, `2`, `3`, `Selesai`

**Kunci (susunan benar):**
```python
for i in range(1, 4):
    print(i)
print("Selesai")
```

Petunjuk bertingkat:
1. Angka 1 sampai 3 datang dari `range` yang mulai dari 1. `print("Selesai")` jalan sekali, setelah perulangan.

**Umpan balik:** `range(3)` mulai dari 0, jadi tidak cocok untuk menghitung 1, 2, 3.

### L12-S7 · Misi cerita

**Misi: Hitung Sambil Melompat** — Suruh Pyt melompat ke batu 1, 2, dan 3. Setiap mendarat, Pyt menyebut nomor batunya.

Perintah baru:
- `range(1, 4)` — angka 1 sampai 3 (4 tidak ikut)
- `print(i)` — menyebut isi `i` di putaran itu

Instruksi: Pilih batas `range`, lalu susun isi perulangannya

Jumlah baris: 3, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `for i in range(1, __):    # __ dipilih dari: 3, 4`
- `pyt.lompat()`
- `print(i)`
- `for i in range(3):` _(pengecoh, miskonsepsi M-08)_

Target: urutan: `aksi:lompat` → `bicara:1` → `aksi:lompat` → `bicara:2` → `aksi:lompat` → `bicara:3`

**Kunci (susunan benar):**
```python
for i in range(1, 4):
    pyt.lompat()
    print(i)
```

Petunjuk bertingkat:
1. Pyt menyebut nomor batu 1, 2, 3. `range` berhenti sebelum angka batasnya.
2. 1. `range` dimulai dari 1. / 2. Pilih batas yang satu lebih besar dari nomor terakhir. / 3. Geser kedua perintah ke kanan: lompat dulu, baru sebut nomornya.
3. for i in range(1, 6): /     print(i)

**Umpan balik (benar):** `range(1, 4)` memberi `i` angka 1, 2, lalu 3. Di setiap putaran Pyt melompat, lalu menyebut isi `i`.

Kesalahan umum yang ditangani:
- Mengira `range` ikut menyertakan angka batas → `range` berhenti sebelum angka batasnya, jadi `range(1, 3)` cuma memberi 1 dan 2. Pakai batas 4.
- Mengira `range` selalu mulai dari 1 → `range(3)` mulai dari 0. Nomor batunya mulai dari 1, jadi pakai `range(1, 4)`.
- Memakai variabel perulangan di luar perulangan → `i` baru ada di dalam perulangan `for`. `print(i)` di atas perulangan belum kenal `i` (`NameError`).
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `for`.
- Urutan atau geseran isi perulangan belum pas → Di setiap putaran, Pyt lompat dulu, baru menyebut nomor batunya. Dua-duanya harus digeser masuk ke dalam `for`.

## L13 · Hitung Mundur — Mengubah nilai di dalam for

Bab 3, urutan 13.

### L13-S1 · Tebak output (konsep: for-range)

> _Pyt:_ Aku menghitung mundur, nih.

Apa yang muncul?
```python
n = 3
for i in range(3):
    print(n)
    pyt.lompat()
    n = n - 1
```
- **A.** `3
2
1`
- **B.** `3
3
3`
- **C.** `2
1
0`

**Kunci:** A — `3
2
1`

**Umpan balik:** `n` disebut dulu, baru dikurangi, jadi 3, 2, 1.

### L13-S2 · Lacak variabel (konsep: akumulator)

> _Pyt:_ Ikuti sisa kerikilku, ya.

```python
1 | sisa = 5
2 | for i in range(3):
3 |     pyt.lompat()
4 |     sisa = sisa - 1
```

| Putaran | sisa |
| --- | --- |
| 1 | 4 |
| 2 | 3 |
| 3 | ? |

Isi sel `?`:
- **A.** `2`
- **B.** `3`
- **C.** `1`

**Kunci:** A — `2`

**Umpan balik:** Tiap putaran `sisa` berkurang 1: 4, 3, lalu 2.

### L13-S3 · Benar/salah (konsep: akumulator)

> _Pyt:_ Bisa berkurang juga, ya?

Pernyataan: `sisa = sisa - 1` mengurangi isi `sisa` sebanyak 1.

**Kunci:** Benar

**Umpan balik:** Isi lama dikurangi 1, lalu hasilnya disimpan lagi ke `sisa`.

### L13-S4 · Isi rumpang (konsep: akumulator)

> _Pyt:_ Lompatanku harus habis.

Supaya yang muncul 0, isi dengan:
```python
sisa = 3
for i in range(3):
    pyt.lompat()
    sisa = sisa __ 1
print(sisa)
```
- **A.** `-`
- **B.** `+`
- **C.** `*`

**Kunci:** A — `-`

**Umpan balik:** Tiga kali dikurangi 1: 3, 2, 1, 0.

### L13-S5 · Cari bug (konsep: indentasi)

> _Pyt:_ Kok aku bilang tiga terus?

Seharusnya aku menghitung mundur `3`, `2`, `1` sambil melompat. Baris mana yang belum digeser ke dalam perulangan?
```python
1 | sisa = 3
2 | for i in range(3):
3 |     print(sisa)
4 |     pyt.lompat()
5 | sisa = sisa - 1
```

**Kunci:** baris 5. Perbaikan:
```python
sisa = 3
for i in range(3):
    print(sisa)
    pyt.lompat()
    sisa = sisa - 1
```

**Umpan balik:** Baris 5 tidak digeser, jadi baru jalan setelah perulangan selesai.

### L13-S6 · Tebak output (konsep: for-range)

> _Pyt:_ Di akhir sisanya berapa?

Apa yang muncul?
```python
sisa = 2
for i in range(2):
    pyt.lompat()
    sisa = sisa - 1
print(sisa)
```
- **A.** `0`
- **B.** `1`
- **C.** `2`

**Kunci:** A — `0`

**Umpan balik:** Dua putaran, tiap putaran dikurangi 1: 2, 1, 0.

### L13-S7 · Misi cerita

**Misi: Sisa Lompatan** — Di setiap putaran, Pyt menyebut sisa lompatannya, melompat, lalu sisanya berkurang satu.

Perintah baru:
- `sisa = sisa - 1` — isi `sisa` berkurang 1

Instruksi: Susun isi perulangan, lalu geser ke kanan

Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `sisa = 3`
- `for i in range(3):`
- `print(sisa)`
- `pyt.lompat()`
- `sisa = sisa - 1`
- `sisa = sisa + 1` _(pengecoh)_

Target: urutan: `bicara:3` → `aksi:lompat` → `bicara:2` → `aksi:lompat` → `bicara:1` → `aksi:lompat`

**Kunci (susunan benar):**
```python
sisa = 3
for i in range(3):
    print(sisa)
    pyt.lompat()
    sisa = sisa - 1
```

Petunjuk bertingkat:
1. Pyt menyebut 3, 2, 1. Isi `sisa` harus berkurang di setiap putaran.
2. 1. Isi `sisa` sebelum perulangan. / 2. Di dalam perulangan: sebut sisa, lompat, lalu kurangi sisanya. / 3. Ketiga baris itu digeser ke kanan.
3. kue = 4 / for i in range(2): /     print(kue) /     kue = kue - 2

**Umpan balik (benar):** `sisa` mulai dari 3. Di setiap putaran Pyt menyebutnya, melompat, lalu `sisa = sisa - 1` menguranginya.

Kesalahan umum yang ditangani:
- Menambah, padahal harusnya mengurangi → `sisa = sisa + 1` itu menambah, bukan mengurangi. Untuk hitung mundur, pakai `sisa = sisa - 1`.
- Pengurangan tidak ikut diulang → `sisa` tidak berubah di dalam perulangan. Geser `sisa = sisa - 1` masuk ke perulangan.
- Urutan isi perulangan tertukar → `sisa` dikurangi sebelum disebut. Sebut dulu, baru kurangi.
- Variabel dipakai sebelum diisi → `sisa` dipakai sebelum diisi (`NameError`). Taruh `sisa = 3` paling atas, sebelum `for`.
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `for`.
- Urutan atau geseran belum pas → Di setiap putaran: sebut sisa, lompat, lalu kurangi sisanya.

## L14 · Kumpulkan Kerikil — Menjumlahkan di dalam for

Bab 3, urutan 14.

### L14-S1 · Tebak output (konsep: akumulator)

> _Pyt:_ Aku menjumlahkan 1, 2, dan 3.

Apa yang muncul?
```python
total = 0
for i in range(1, 4):
    pyt.lompat()
    total = total + i
print(total)
```
- **A.** `6`
- **B.** `3`
- **C.** `10`

**Kunci:** A — `6`

**Umpan balik:** 1 + 2 + 3 = 6.

### L14-S2 · Lacak variabel (konsep: akumulator)

> _Pyt:_ Ikuti isi `total` di setiap putaran.

```python
1 | total = 0
2 | for i in range(1, 4):
3 |     pyt.lompat()
4 |     total = total + i
```

| Putaran | total |
| --- | --- |
| 1 | 1 |
| 2 | 3 |
| 3 | ? |

Isi sel `?`:
- **A.** `6`
- **B.** `5`
- **C.** `4`

**Kunci:** A — `6`

**Umpan balik:** Putaran ketiga menambah `i` = 3, jadi 3 + 3 = 6.

### L14-S3 · Benar/salah (konsep: akumulator)

> _Pyt:_ Aku mulai menghitung dari mana?

Pernyataan: Variabel penjumlah diisi 0 sebelum perulangan, bukan di dalamnya.

**Kunci:** Benar

**Umpan balik:** Kalau diisi 0 di dalam perulangan, jumlahnya balik ke nol di setiap putaran.

### L14-S4 · Isi rumpang (konsep: range-awal-akhir)

> _Pyt:_ Kali ini sampai batu 4.

Supaya yang muncul 10, isi dengan:
```python
total = 0
for i in range(1, __):
    pyt.lompat()
    total = total + i
print(total)
```
- **A.** `5`
- **B.** `4`
- **C.** `6`

**Kunci:** A — `5`

**Umpan balik:** `range(1, 5)` memberi 1, 2, 3, 4, dan jumlahnya 10.

### L14-S5 · Cari bug (konsep: akumulator)

> _Pyt:_ Lho, kerikilku cuma tiga!

Seharusnya nomor setiap batu dijumlahkan: 1 + 2 + 3 = `6`. Baris mana yang salah?
```python
1 | total = 0
2 | for i in range(1, 4):
3 |     pyt.lompat()
4 |     total = total + 1
5 | print(total)
```

**Kunci:** baris 4. Perbaikan:
```python
total = 0
for i in range(1, 4):
    pyt.lompat()
    total = total + i
print(total)
```

**Umpan balik:** `+ 1` cuma menghitung banyaknya putaran. Tambahkan `i` supaya nomor batunya yang dijumlahkan.

### L14-S6 · Tebak output (konsep: variabel-perulangan)

> _Pyt:_ Setiap batu kuberi dua kerikil.

Apa yang muncul?
```python
jumlah = 0
for i in range(3):
    pyt.lompat()
    jumlah = jumlah + 2
print(jumlah)
```
- **A.** `6`
- **B.** `2`
- **C.** `5`

**Kunci:** A — `6`

**Umpan balik:** Tiga putaran, tiap putaran menambah 2: 2, 4, 6.

### L14-S7 · Misi cerita

**Misi: Hitung Kerikil** — Suruh Pyt melompat ke batu 1, 2, dan 3. Di setiap batu, tambah kerikilnya sebanyak nomor batu itu. Setelah selesai, Pyt menyebut jumlahnya.

Perintah baru:
- `kerikil = kerikil + i` — menambah isi `i` ke jumlah kerikil

Instruksi: Pilih batas `range`, lalu susun isinya

Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `kerikil = 0`
- `for i in range(1, __):    # __ dipilih dari: 3, 4`
- `pyt.lompat()`
- `kerikil = kerikil + i`
- `print(kerikil)`
- `kerikil = kerikil + 1` _(pengecoh)_

Target: urutan: `aksi:lompat` → `aksi:lompat` → `aksi:lompat` → `bicara:6`

**Kunci (susunan benar):**
```python
kerikil = 0
for i in range(1, 4):
    pyt.lompat()
    kerikil = kerikil + i
print(kerikil)
```

Petunjuk bertingkat:
1. Pyt mengumpulkan 1 + 2 + 3 kerikil, lalu menyebut jumlahnya sekali.
2. 1. Mulai dari 0 kerikil. / 2. Di setiap putaran, lompat lalu tambah kerikil sebanyak nomor batu. / 3. Sebut jumlahnya setelah perulangan.
3. total = 0 / for i in range(1, 3): /     total = total + i / print(total)

**Umpan balik (benar):** `i` berisi 1, 2, lalu 3. Tiap putaran `kerikil` bertambah sebanyak `i`: 1, 3, lalu 6.

Kesalahan umum yang ditangani:
- Jumlah yang ditambahkan belum pas → Kerikilnya kurang. Tambah sebanyak nomor batu dengan `kerikil + i`, dan pakai `range(1, 4)` supaya batu 3 ikut.
- Baris sesudah perulangan ikut diulang → `print(kerikil)` ikut diulang. Taruh rata kiri setelah perulangan, supaya jumlahnya disebut sekali.
- Variabel dipakai sebelum diisi → `kerikil` dipakai sebelum diisi (`NameError`). Taruh `kerikil = 0` paling atas, sebelum `for`.
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `for`. `print` jumlahnya tetap rata kiri.
- Urutan atau geseran belum pas → Lompat ke batu 1, 2, dan 3, tambah kerikil sebanyak nomor batunya, lalu sebut jumlahnya.

## L15 · Menghitung Pohon — Pola akumulator

Bab 3, urutan 15.

### L15-S1 · Tebak output (konsep: akumulator)

> _Pyt:_ Aku mulai menghitung dari nol.

Apa yang muncul?
```python
jumlah = 0
pyt.jalan()
jumlah = jumlah + 1
print(jumlah)
```
- **A.** `1`
- **B.** `0`
- **C.** `jumlah + 1`

**Kunci:** A — `1`

**Umpan balik:** Yang di kanan dihitung dulu (0 + 1), lalu hasilnya disimpan lagi ke `jumlah`.

### L15-S2 · Lacak variabel (konsep: akumulator)

> _Pyt:_ Tiap putaran, hitunganku bertambah.

```python
1 | jumlah = 0
2 | for i in range(3):
3 |     pyt.jalan()
4 |     jumlah = jumlah + 1
```

| Putaran | jumlah |
| --- | --- |
| 1 | 1 |
| 2 | 2 |
| 3 | ? |

Isi sel `?`:
- **A.** `3`
- **B.** `2`
- **C.** `4`

**Kunci:** A — `3`

**Umpan balik:** Tiap putaran menambah satu ke isi sebelumnya.

### L15-S3 · Tebak output (konsep: akumulator)

> _Pyt:_ Kali ini aku menambah dua tiap putaran.

Apa yang muncul?
```python
jumlah = 0
for i in range(4):
    pyt.jalan()
    jumlah = jumlah + 2
print(jumlah)
```
- **A.** `8`
- **B.** `2`
- **C.** `6`
- **D.** `4`

**Kunci:** A — `8`

**Umpan balik:** 4 putaran, tiap putaran menambah 2.

### L15-S4 · Tebak output (konsep: akumulator)

> _Pyt:_ Sekarang aku menyebut hitungan di setiap pohon.

Apa yang muncul?
```python
jumlah = 0
for i in range(3):
    pyt.jalan()
    jumlah = jumlah + 1
    print(jumlah)
```
- **A.** `1
2
3`
- **B.** `3`
- **C.** `0
1
2`

**Kunci:** A — `1
2
3`

**Umpan balik:** `print` ada di dalam perulangan, jadi isinya muncul di setiap putaran.

### L15-S5 · Cari bug (konsep: akumulator)

> _Pyt:_ Pohonnya tiga, tapi hitunganku cuma 1.

Seharusnya hasilnya 3 pohon, tapi yang muncul 1. Baris mana yang salah?
```python
1 | for i in range(3):
2 |     jumlah = 0
3 |     pyt.jalan()
4 |     jumlah = jumlah + 1
5 | print(jumlah)
6 | pyt.sapa()
```

**Kunci:** baris 2. Perbaikan:
```python
jumlah = 0
for i in range(3):
    pyt.jalan()
    jumlah = jumlah + 1
print(jumlah)
pyt.sapa()
```

**Umpan balik:** `jumlah = 0` di dalam perulangan membuat hitungan balik ke nol tiap putaran. Pindahkan ke atas, sebelum `for`.

### L15-S6 · Lacak variabel (konsep: akumulator)

> _Pyt:_ Kai menambahkan nomor putaran ke total.

```python
1 | total = 0
2 | for i in range(1, 4):
3 |     pyt.jalan()
4 |     total = total + i
5 | pyt.sapa()
```

| Putaran | i | total |
| --- | --- | --- |
| 1 | 1 | 1 |
| 2 | 2 | 3 |
| 3 | 3 | ? |

Isi sel `?`:
- **A.** `6`
- **B.** `5`
- **C.** `3`

**Kunci:** A — `6`

**Umpan balik:** Yang ditambahkan itu isi `i` di putaran tersebut: 3 + 3 = 6.

### L15-S7 · Misi cerita

**Misi: Hitung Sampai Kai** — Suruh Pyt berjalan melewati tiga pohon sambil menghitung. Setelah sampai, Pyt menyebut jumlah pohonnya, lalu menyapa Kai.

Perintah baru:
- `jumlah = jumlah + 1` — tambah satu ke isi `jumlah`
- `pyt.sapa()` — Pyt menyapa

Instruksi: Pilih jumlah ulangan, lalu susun hitungan di dalam perulangan

Jumlah baris: 6, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `jumlah = 0`
- `for i in range(__):    # __ dipilih dari: 2, 3, 4`
- `pyt.jalan()`
- `jumlah = jumlah + 1`
- `print(jumlah)`
- `pyt.sapa()`
- `jumlah = 0` _(pengecoh)_

Target: urutan: `aksi:jalan` → `aksi:jalan` → `aksi:jalan` → `bicara:3` → `aksi:sapa`

**Kunci (susunan benar):**
```python
jumlah = 0
for i in range(3):
    pyt.jalan()
    jumlah = jumlah + 1
print(jumlah)
pyt.sapa()
```

Petunjuk bertingkat:
1. Pyt berjalan ke tiga pohon. Hitungannya mulai dari 0, cukup sekali, sebelum Pyt berjalan.
2. 1. Isi `jumlah` dengan 0 paling atas. / 2. Di dalam perulangan, Pyt berjalan lalu hitungannya ditambah. / 3. Setelah perulangan, sebut `jumlah`, lalu sapa Kai.
3. apel = 0 / for i in range(2): /     apel = apel + 1 / print(apel)

**Umpan balik (benar):** `jumlah` mulai dari 0 dan bertambah 1 tiap putaran, jadi setelah tiga putaran isinya 3. Pyt menyebutnya, lalu menyapa Kai.

Kesalahan umum yang ditangani:
- Isi awal ditaruh di dalam perulangan → `jumlah = 0` di dalam perulangan membuat hitungan balik ke nol tiap putaran. Taruh sekali saja di atas `for`.
- Jumlah ulangan kurang → `range(2)` cuma mengulang dua kali. Pohonnya ada tiga, jadi pakai `range(3)`.
- Jumlah ulangan berlebih → `range(4)` membuat Pyt berjalan empat kali, padahal pohonnya cuma tiga. Pakai `range(3)`.
- Letak `print` belum pas → Pyt menyebut `jumlah` sekali saja, setelah perulangan selesai dan sebelum menyapa Kai.
- Variabel dipakai sebelum diisi → `jumlah` dipakai sebelum diisi (`NameError`). Taruh `jumlah = 0` paling atas, sebelum perulangan.
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `for`.
- Urutan atau geseran belum pas → Di dalam perulangan Pyt berjalan dan hitungannya ditambah. Setelah perulangan selesai, Pyt menyebut `jumlah`, lalu menyapa Kai.

## L16 · Belajar Terbang — Perulangan while

Bab 4, urutan 16.

### L16-S1 · Tebak output (konsep: while)

> _Pyt:_ Aku latihan mengepak sambil menghitung.

Apa yang muncul?
```python
tinggi = 0
while tinggi < 2:
    print("kepak")
    tinggi = tinggi + 1
```
- **A.** `kepak
kepak`
- **B.** `kepak`
- **C.** `kepak
kepak
kepak`

**Kunci:** A — `kepak
kepak`

**Umpan balik:** Perulangannya berhenti waktu `tinggi` mencapai 2.

### L16-S2 · Benar/salah (konsep: while)

> _Pyt:_ Aku terus mengepak selama belum cukup tinggi.

Pernyataan: `while` terus mengulang selama syaratnya `True`.

**Kunci:** Benar

**Umpan balik:** Beda dengan `for` dan `range()`, banyaknya putaran `while` ditentukan oleh syaratnya.

### L16-S3 · Lacak variabel (konsep: while)

> _Pyt:_ Aku naik berapa kali, ya?

Isi perulangannya jalan berapa kali?
```python
1 | tinggi = 0
2 | while tinggi < 3:
3 |     tinggi = tinggi + 1
```
- **A.** `3`
- **B.** `2`
- **C.** `4`

**Kunci:** A — `3`

**Umpan balik:** `tinggi` jadi 1, 2, lalu 3. Waktu `3 < 3` hasilnya `False`, perulangannya berhenti.

### L16-S4 · Tebak output (konsep: while)

> _Pyt:_ Kalau tandanya `<=`, aku naik sampai mana?

Apa yang muncul?
```python
tinggi = 0
while tinggi <= 2:
    tinggi = tinggi + 1
print(tinggi)
```
- **A.** `3`
- **B.** `2`
- **C.** `0`

**Kunci:** A — `3`

**Umpan balik:** `<=` masih membolehkan satu putaran lagi waktu `tinggi` sudah 2, jadi akhirnya 3.

### L16-S5 · Cari bug (konsep: while)

> _Pyt:_ Sayapku pegal, aku tidak bisa berhenti mengepak!

Seharusnya aku berhenti setelah cukup tinggi, tapi aku mengepak terus. Baris mana yang belum digeser ke dalam perulangan?
```python
1 | tinggi = 0
2 | while tinggi < 3:
3 |     pyt.kepak()
4 | tinggi = tinggi + 1
```

**Kunci:** baris 4. Perbaikan:
```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
```

**Umpan balik:** Baris 4 tidak digeser, jadi `tinggi` tidak pernah bertambah di dalam perulangan dan syaratnya selalu `True`.

### L16-S6 · Isi rumpang (konsep: while)

> _Pyt:_ Aku mau mengepak tepat tiga kali.

Supaya Pyt mengepak tepat 3 kali, isi dengan:
```python
tinggi = 0
while tinggi __ 3:
    pyt.kepak()
    tinggi = tinggi + 1
```
- **A.** `<`
- **B.** `<=`
- **C.** `>`

**Kunci:** A — `<`

**Umpan balik:** `<=` membuat 4 kepakan, sedangkan `>` membuat perulangannya tidak jalan sama sekali.

### L16-S7 · Misi cerita

**Misi: Terbang ke Langkan** — Suruh Pyt mengepak selama tingginya masih di bawah 3. Setiap kepakan menambah tinggi 1. Setelah itu, Pyt hinggap di langkan.

Perintah baru:
- `while tinggi < 3:` — ulangi terus selama syaratnya `True`
- `pyt.kepak()` — Pyt mengepak naik satu tingkat
- `pyt.hinggap()` — Pyt hinggap

Instruksi: Pilih tanda pembanding, lalu susun isi perulangan

Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `tinggi = 0`
- `while tinggi __ 3:    # __ dipilih dari: <, <=`
- `pyt.kepak()`
- `tinggi = tinggi + 1`
- `pyt.hinggap()`
- `if tinggi < 3:` _(pengecoh)_
- `tinggi = tinggi - 1` _(pengecoh)_

Target: aksi Pyt: `kepak` → `kepak` → `kepak` → `hinggap`

**Kunci (susunan benar):**
```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
pyt.hinggap()
```

Petunjuk bertingkat:
1. `while` mengulang selama syaratnya `True`. Tiap kepakan, `tinggi` harus bertambah supaya suatu saat syaratnya `False` dan perulangannya berhenti.
2. 1. Isi `tinggi` dengan 0 paling atas. / 2. Di dalam perulangan, Pyt mengepak lalu `tinggi` bertambah. / 3. Setelah perulangan selesai, Pyt hinggap.
3. langkah = 0 / while langkah < 2: /     print("maju") /     langkah = langkah + 1 / print("sampai")

**Umpan balik (benar):** `tinggi` bertambah 1 tiap kepakan. Waktu `tinggi` sudah 3, `3 < 3` hasilnya `False`, perulangan berhenti, dan Pyt hinggap tepat di langkan.

Kesalahan umum yang ditangani:
- Syarat berhentinya kelewatan → `<=` masih mengulang waktu `tinggi` sudah 3, jadi Pyt naik sampai tinggi 4, di atas langkan. Pakai `<`.
- Syarat berhentinya kelewatan → `<=` masih mengulang waktu `tinggi` sudah 3, jadi Pyt naik sampai tinggi 4. Pakai `<`, lalu jangan lupa hinggap.
- Baris sesudah perulangan ikut diulang → `pyt.hinggap()` ikut digeser ke dalam perulangan, jadi Pyt mencoba hinggap sebelum cukup tinggi. Taruh di luar, setelah perulangan.
- Gerakannya tidak ikut diulang → Yang diulang cuma `tinggi = tinggi + 1`, jadi tingginya sudah 3 padahal Pyt baru mengepak sekali. Geser `pyt.kepak()` ke dalam perulangan.
- Urutan gerakan belum pas → Pyt harus mengepak tiga kali dulu, baru hinggap. Taruh `pyt.hinggap()` setelah perulangan selesai.
- Variabel dipakai sebelum diisi → `tinggi` dipakai sebelum diisi (`NameError`). Taruh `tinggi = 0` paling atas, sebelum `while`.
- Perulangan tidak berhenti → Syarat `while` tidak pernah jadi `False`, jadi Pyt terus mengulang sampai dihentikan. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan.
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `while`. Baris di bawah `if` juga harus digeser.
- Urutan atau geseran belum pas → Pyt harus mengepak tiga kali, lalu hinggap. Di dalam perulangan, Pyt mengepak dan `tinggi` bertambah 1.

## L17 · Tenaga Sayap — Perulangan while dengan nilai berkurang

Bab 4, urutan 17.

### L17-S1 · Tebak output (konsep: while)

> _Pyt:_ Satu kepakan memakai satu tenaga.

Apa yang muncul?
```python
tenaga = 3
tenaga = tenaga - 1
print(tenaga)
```
- **A.** `2`
- **B.** `3`
- **C.** `tenaga - 1`

**Kunci:** A — `2`

**Umpan balik:** 3 dikurangi 1, lalu hasilnya disimpan lagi ke `tenaga`.

### L17-S2 · Lacak variabel (konsep: while)

> _Pyt:_ Tenagaku berkurang tiap putaran.

```python
1 | tenaga = 3
2 | while tenaga > 0:
3 |     pyt.kepak()
4 |     tenaga = tenaga - 1
```

| Putaran | tenaga |
| --- | --- |
| 1 | 2 |
| 2 | 1 |
| 3 | ? |

Isi sel `?`:
- **A.** `0`
- **B.** `1`
- **C.** `-1`

**Kunci:** A — `0`

**Umpan balik:** Waktu `tenaga` sudah 0, `0 > 0` hasilnya `False` dan perulangannya berhenti.

### L17-S3 · Tebak output (konsep: while)

> _Pyt:_ Setelah tenaga habis, aku hinggap.

Apa yang muncul?
```python
tenaga = 2
while tenaga > 0:
    pyt.kepak()
    tenaga = tenaga - 1
pyt.hinggap()
```
- **A.** `Pyt mengepak 2 kali, lalu Pyt hinggap`
- **B.** `Pyt mengepak lalu hinggap, diulang 2 kali`
- **C.** `Pyt mengepak 2 kali`

**Kunci:** A — `Pyt mengepak 2 kali, lalu Pyt hinggap`

**Umpan balik:** `pyt.hinggap()` ada di luar perulangan, jadi jalan sekali di akhir.

### L17-S4 · Tebak output (konsep: while)

> _Pyt:_ Aku berhenti sebelum tenagaku benar-benar habis.

Apa yang muncul?
```python
tenaga = 4
while tenaga > 1:
    pyt.kepak()
    tenaga = tenaga - 1
```
- **A.** `3`
- **B.** `4`
- **C.** `1`
- **D.** `Tidak berhenti`

**Kunci:** A — `3`

**Umpan balik:** Waktu diperiksa, `tenaga` berisi 4, 3, lalu 2. Begitu jadi 1, `1 > 1` hasilnya `False`.

### L17-S5 · Cari bug (konsep: while)

> _Pyt:_ Aneh, tenagaku malah nambah!

Seharusnya tenagaku habis lalu aku berhenti, tapi aku mengepak terus. Baris mana yang salah?
```python
1 | tenaga = 3
2 | while tenaga > 0:
3 |     pyt.kepak()
4 |     tenaga = tenaga + 1
```

**Kunci:** baris 4. Perbaikan:
```python
tenaga = 3
while tenaga > 0:
    pyt.kepak()
    tenaga = tenaga - 1
```

**Umpan balik:** `tenaga` malah bertambah, jadi selalu lebih dari 0. Seharusnya `tenaga = tenaga - 1`.

### L17-S6 · Susun blok (konsep: while)

> _Pyt:_ Aku mau menyebut sisa tenagaku sampai habis.

Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `tenaga = 3`
- `while tenaga > 0:`
- `print(tenaga)`
- `tenaga = tenaga - 1`
- `print("Habis")`
- `tenaga = tenaga + 1` _(pengecoh)_

Target: keluaran: `3`, `2`, `1`, `Habis`

**Kunci (susunan benar):**
```python
tenaga = 3
while tenaga > 0:
    print(tenaga)
    tenaga = tenaga - 1
print("Habis")
```

Petunjuk bertingkat:
1. Tiap putaran, sebut tenaganya dulu, baru kurangi. `print("Habis")` jalan sekali, setelah perulangan.

**Umpan balik:** Sebut isinya dulu, baru kurangi. Kalau dibalik, yang muncul jadi 2 / 1 / 0.

### L17-S7 · Misi cerita

**Misi: Tenaga yang Pas** — Langkan atas berjarak tiga kepakan, dan tiap kepakan memakai satu tenaga. Isi tenaga awal yang pas, suruh Pyt mengepak selama tenaganya masih ada, lalu hinggap.

Perintah baru:
- `tenaga = tenaga - 1` — kurangi satu dari isi `tenaga`
- `while tenaga > 0:` — ulangi selama tenaga masih lebih dari 0

Instruksi: Pilih tenaga awal, lalu susun isi perulangan

Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `tenaga = __    # __ dipilih dari: 2, 3, 4`
- `while tenaga > 0:`
- `pyt.kepak()`
- `tenaga = tenaga - 1`
- `pyt.hinggap()`
- `tenaga = tenaga + 1` _(pengecoh)_

Target: aksi Pyt: `kepak` → `kepak` → `kepak` → `hinggap`

**Kunci (susunan benar):**
```python
tenaga = 3
while tenaga > 0:
    pyt.kepak()
    tenaga = tenaga - 1
pyt.hinggap()
```

Petunjuk bertingkat:
1. Tiap putaran, Pyt mengepak dan tenaganya berkurang satu. Begitu tenaganya habis, perulangan berhenti.
2. 1. Isi `tenaga` sebanyak kepakan yang dibutuhkan sampai ke langkan. / 2. Di dalam perulangan, Pyt mengepak lalu tenaganya berkurang. / 3. Setelah perulangan selesai, Pyt hinggap.
3. air = 2 / while air > 0: /     print("siram") /     air = air - 1 / print("selesai")

**Umpan balik (benar):** `tenaga` mulai dari 3 dan berkurang 1 tiap kepakan. Setelah tiga kepakan, `0 > 0` hasilnya `False`, perulangan berhenti, dan Pyt hinggap di langkan atas.

Kesalahan umum yang ditangani:
- Tenaga awalnya kurang → Tenaga 2 cuma cukup untuk dua kepakan, jadi Pyt belum sampai. Langkannya berjarak tiga kepakan.
- Tenaga awalnya kelebihan → Tenaga 4 membuat Pyt mengepak empat kali, melewati langkan. Langkannya berjarak tiga kepakan.
- Baris sesudah perulangan ikut diulang → `pyt.hinggap()` ikut digeser ke dalam perulangan, jadi Pyt mencoba hinggap sebelum sampai. Taruh di luar, setelah perulangan.
- Gerakan terakhir terlewat → Pyt sudah sampai di depan langkan, tapi `pyt.hinggap()` tidak ada setelah perulangan.
- Gerakannya tidak ikut diulang → Yang diulang cuma pengurangan tenaga, jadi tenaganya habis padahal Pyt baru mengepak sekali. Geser `pyt.kepak()` ke dalam perulangan.
- Variabel dipakai sebelum diisi → `tenaga` dipakai sebelum diisi (`NameError`). Taruh `tenaga = 3` paling atas, sebelum `while`.
- Perulangan tidak berhenti → `tenaga` tidak pernah turun sampai 0 di dalam perulangan, jadi `tenaga > 0` selalu `True`. Kurangi tenaganya di dalam perulangan dengan `tenaga = tenaga - 1`.
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `while`.
- Urutan atau geseran belum pas → Pyt harus mengepak tiga kali, lalu hinggap. Di dalam perulangan, Pyt mengepak dan tenaganya berkurang 1.

## L18 · Hitung Kepakan — while dan print

Bab 4, urutan 18.

### L18-S1 · Tebak output (konsep: while)

> _Pyt:_ Aku menyebut angka setelah menambahnya.

Apa yang muncul?
```python
n = 0
while n < 3:
    pyt.kepak()
    n = n + 1
    print(n)
```
- **A.** `1
2
3`
- **B.** `0
1
2`
- **C.** `1
2`

**Kunci:** A — `1
2
3`

**Umpan balik:** `n` ditambah dulu, baru disebut, jadi 1, 2, 3.

### L18-S2 · Tebak output (konsep: while)

> _Pyt:_ Sekarang aku menyebut sebelum menambah.

Apa yang muncul?
```python
n = 0
while n < 3:
    pyt.kepak()
    print(n)
    n = n + 1
```
- **A.** `0
1
2`
- **B.** `1
2
3`
- **C.** `0
1
2
3`

**Kunci:** A — `0
1
2`

**Umpan balik:** `n` disebut sebelum ditambah, jadi 0, 1, 2.

### L18-S3 · Benar/salah (konsep: while)

> _Pyt:_ `print`-nya harus kutaruh di mana?

Pernyataan: `print` yang ditaruh setelah perulangan `while` (rata kiri) cuma jalan sekali.

**Kunci:** Benar

**Umpan balik:** Baris rata kiri ada di luar perulangan, jadi jalan sekali setelah perulangan selesai.

### L18-S4 · Lacak variabel (konsep: while)

> _Pyt:_ Kali ini aku naik dua-dua.

```python
1 | tinggi = 0
2 | while tinggi < 6:
3 |     pyt.kepak()
4 |     tinggi = tinggi + 2
```

| Putaran | tinggi |
| --- | --- |
| 1 | 2 |
| 2 | 4 |
| 3 | ? |

Isi sel `?`:
- **A.** `6`
- **B.** `5`
- **C.** `8`

**Kunci:** A — `6`

**Umpan balik:** Tiap putaran menambah 2. Waktu `tinggi` sudah 6, `6 < 6` hasilnya `False` dan perulangannya berhenti.

### L18-S5 · Cari bug (konsep: urutan)

> _Pyt:_ Aku bilang 0, padahal sudah terbang!

Seharusnya aku menyebut tinggiku sesudah mengepak: `1`, `2`, `3`. Baris mana yang dijalankan terlalu cepat?
```python
1 | tinggi = 0
2 | while tinggi < 3:
3 |     pyt.kepak()
4 |     print(tinggi)
5 |     tinggi = tinggi + 1
```

**Kunci:** baris 4. Perbaikan:
```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
    print(tinggi)
```

**Umpan balik:** `print(tinggi)` jalan sebelum `tinggi` ditambah. Tukar baris 4 dan 5.

### L18-S6 · Isi rumpang (konsep: while)

> _Pyt:_ Aku cuma mau naik dua kali.

Supaya yang muncul 1 lalu 2, isi dengan:
```python
n = 0
while n __ 2:
    pyt.kepak()
    n = n + 1
    print(n)
```
- **A.** `<`
- **B.** `<=`
- **C.** `>`

**Kunci:** A — `<`

**Umpan balik:** `<=` membuat tiga putaran, sedangkan `>` membuat perulangannya tidak jalan.

### L18-S7 · Misi cerita

**Misi: Sebut Tinggimu** — Selama tinggi Pyt di bawah 3, Pyt mengepak, tingginya bertambah 1, lalu Pyt menyebut tingginya. Setelah itu, Pyt hinggap.

Perintah baru:
- `print(tinggi)` — menyebut tinggi di setiap putaran

Instruksi: Susun isi perulangan, lalu geser ke kanan

Kode awal (sudah tersedia):
```python
tinggi = 0
```
Jumlah baris: 5, indentasi maksimal: 1

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `while tinggi < 3:`
- `pyt.kepak()`
- `tinggi = tinggi + 1`
- `print(tinggi)`
- `pyt.hinggap()`

Target: urutan: `aksi:kepak` → `bicara:1` → `aksi:kepak` → `bicara:2` → `aksi:kepak` → `bicara:3` → `aksi:hinggap`

**Kunci (susunan benar):**
```python
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
    print(tinggi)
pyt.hinggap()
```

Petunjuk bertingkat:
1. Pyt menyebut 1, 2, 3: tingginya setelah setiap kepakan.
2. 1. Di dalam perulangan: kepak, tambah tinggi, lalu sebut tinggi. / 2. Ketiga baris itu digeser ke kanan. / 3. Hinggap setelah perulangan selesai.
3. langkah = 0 / while langkah < 2: /     langkah = langkah + 1 /     print(langkah) / print("sampai")

**Umpan balik (benar):** Tiap putaran Pyt mengepak, `tinggi` bertambah 1, lalu disebut. Waktu `tinggi` sudah 3, perulangan berhenti dan Pyt hinggap.

Kesalahan umum yang ditangani:
- Menyebut isi sebelum isinya diubah → Pyt menyebut tinggi sebelum ditambah. Pindahkan `print(tinggi)` ke bawah `tinggi = tinggi + 1`.
- Baris yang harus diulang ada di luar perulangan → `print(tinggi)` ada di luar perulangan, jadi cuma jalan sekali. Geser ke dalam perulangan.
- Perulangan tidak berhenti → Syarat `while` tidak pernah jadi `False`. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan.
- Geseran baris belum pas → Baris yang diulang digeser ke kanan satu langkah di bawah `while`. `pyt.hinggap()` tetap rata kiri.
- Urutan atau geseran belum pas → Di setiap putaran: kepak, tambah tinggi, sebut tinggi. Setelah itu, hinggap.

## L19 · Seru di Langkan — if di dalam while

Bab 4, urutan 19.

### L19-S1 · Tebak output (konsep: if-dalam-perulangan)

> _Pyt:_ Aku cuma bersorak di angka dua.

Apa yang muncul?
```python
n = 0
while n < 3:
    pyt.kepak()
    n = n + 1
    if n == 2:
        print("Dua!")
```
- **A.** `Dua!`
- **B.** `Dua!
Dua!`
- **C.** `(tidak ada output)`

**Kunci:** A — `Dua!`

**Umpan balik:** `if` diperiksa tiga kali, tapi syaratnya cuma `True` waktu `n` berisi 2.

### L19-S2 · Benar/salah (konsep: if-dalam-perulangan)

> _Pyt:_ `if`-nya cuma diperiksa sekali, ya?

Pernyataan: `if` di dalam perulangan diperiksa ulang di setiap putaran.

**Kunci:** Benar

**Umpan balik:** Semua baris di dalam perulangan, termasuk `if`, jalan lagi di setiap putaran.

### L19-S3 · Tebak output (konsep: if-dalam-perulangan)

> _Pyt:_ Aku cuma menyebut angka kecil.

Apa yang muncul?
```python
for i in range(4):
    if i < 2:
        print(i)
```
- **A.** `0
1`
- **B.** `0
1
2`
- **C.** `1`

**Kunci:** A — `0
1`

**Umpan balik:** `i` berisi 0 sampai 3, dan yang kurang dari 2 cuma 0 dan 1.

### L19-S4 · Isi rumpang (konsep: if-dalam-perulangan)

> _Pyt:_ Aku bersorak sekali, di puncak.

Supaya `Puncak!` muncul sekali, isi dengan:
```python
n = 0
while n < 3:
    pyt.kepak()
    n = n + 1
    if n __ 3:
        print("Puncak!")
```
- **A.** `==`
- **B.** `<`
- **C.** `!=`

**Kunci:** A — `==`

**Umpan balik:** `<` dan `!=` hasilnya `True` waktu `n` berisi 1 dan 2, jadi sorakannya muncul dua kali.

### L19-S5 · Cari bug (konsep: indentasi)

> _Pyt:_ Yah, kodenya ditolak!

Seharusnya muncul `Puncak!` waktu aku sampai di atas. Baris mana yang belum digeser cukup jauh?
```python
1 | n = 0
2 | while n < 3:
3 |     pyt.kepak()
4 |     n = n + 1
5 |     if n == 3:
6 |     print("Puncak!")
```

**Kunci:** baris 6. Perbaikan:
```python
n = 0
while n < 3:
    pyt.kepak()
    n = n + 1
    if n == 3:
        print("Puncak!")
```

**Umpan balik:** Isi `if` yang ada di dalam perulangan digeser dua langkah, jadi 8 spasi.

### L19-S6 · Lacak variabel (konsep: if-dalam-perulangan)

> _Pyt:_ Aku berseru berapa kali?

`Tinggi!` muncul berapa kali?
```python
1 | n = 0
2 | while n < 4:
3 |     pyt.kepak()
4 |     n = n + 1
5 |     if n > 2:
6 |         print("Tinggi!")
```
- **A.** `2`
- **B.** `1`
- **C.** `4`

**Kunci:** A — `2`

**Umpan balik:** `n > 2` hasilnya `True` waktu `n` berisi 3 dan 4, jadi dua kali.

### L19-S7 · Misi cerita

**Misi: Seru di Puncak** — Pyt mengepak selama tingginya di bawah 3. Di setiap putaran, kalau tingginya sudah 3, Pyt berseru "Sampai!". Setelah itu, Pyt hinggap.

Perintah baru:
- `if tinggi == 3:` — diperiksa ulang di setiap putaran

Instruksi: Pilih tanda pembanding, lalu susun dan geser isinya

Kode awal (sudah tersedia):
```python
tinggi = 0
```
Jumlah baris: 6, indentasi maksimal: 2

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `while tinggi < 3:`
- `pyt.kepak()`
- `tinggi = tinggi + 1`
- `if tinggi __ 3:    # __ dipilih dari: ==, <`
- `print("Sampai!")`
- `pyt.hinggap()`

Target: urutan: `aksi:kepak` → `aksi:kepak` → `aksi:kepak` → `bicara:Sampai!` → `aksi:hinggap`

**Kunci (susunan benar):**
```python
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
    if tinggi == 3:
        print("Sampai!")
pyt.hinggap()
```

Petunjuk bertingkat:
1. Pyt berseru sekali saja, tepat waktu tingginya 3.
2. 1. Di dalam perulangan: kepak, lalu tambah tinggi. / 2. Masih di dalam perulangan, periksa tingginya dan berseru di dalam `if`. / 3. Hinggap setelah perulangan.
3. n = 0 / while n < 4: /     n = n + 1 /     if n == 2: /         print("Dua!")

**Umpan balik (benar):** `if` diperiksa di setiap putaran. Baru di putaran ketiga `tinggi == 3` hasilnya `True`, jadi Pyt berseru sekali, lalu hinggap.

Kesalahan umum yang ditangani:
- Tanda pembanding belum pas → `tinggi < 3` hasilnya `True` waktu tingginya 1 dan 2, jadi Pyt berseru dua kali sebelum sampai. Pakai `==`.
- Pemeriksaannya tidak pernah `True` → Isi `if` tidak pernah jalan. Periksa tingginya setelah ditambah, dan pastikan `if` ada di dalam perulangan.
- Perulangan tidak berhenti → Syarat `while` tidak pernah jadi `False`. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan.
- Geseran baris belum pas → Isi `while` digeser satu langkah. Isi `if` yang ada di dalam perulangan digeser dua langkah.
- Urutan atau geseran belum pas → Kepak tiga kali, berseru sekali waktu tinggi 3, lalu hinggap.

## L20 · Rin di Tebing — if di dalam perulangan

Bab 4, urutan 20.

### L20-S1 · Tebak output (konsep: if-dalam-perulangan)

> _Pyt:_ Dari tiga tingkat, Rin cuma ada di satu.

Apa yang muncul?
```python
for i in range(1, 4):
    pyt.kepak()
    if i == 2:
        print("Rin!")
```
- **A.** `Rin!`
- **B.** `Rin!
Rin!
Rin!`
- **C.** `(tidak ada output)`

**Kunci:** A — `Rin!`

**Umpan balik:** Perulangannya jalan 3 kali, tapi syarat `if` cuma `True` waktu `i` berisi 2.

### L20-S2 · Tebak output (konsep: if-dalam-perulangan)

> _Pyt:_ Kapan aku menyapa Rin?

Apa yang muncul?
```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
    if tinggi == 2:
        pyt.sapa()
```
- **A.** `Pyt mengepak 2 kali, lalu Pyt menyapa, lalu Pyt mengepak`
- **B.** `Pyt mengepak 3 kali, lalu Pyt menyapa`
- **C.** `Pyt menyapa, lalu Pyt mengepak 3 kali`

**Kunci:** A — `Pyt mengepak 2 kali, lalu Pyt menyapa, lalu Pyt mengepak`

**Umpan balik:** Di putaran kedua, `tinggi` sudah 2 sebelum `if` diperiksa, jadi Pyt menyapa setelah kepakan kedua.

### L20-S3 · Benar/salah (konsep: indentasi)

> _Pyt:_ Geseran dua langkah itu penting!

Pernyataan: Baris yang digeser di bawah `if` (di dalam `while`) cuma jalan waktu syarat `if` itu `True`.

**Kunci:** Benar

**Umpan balik:** Baris yang digeser satu langkah jalan di setiap putaran, sedangkan yang digeser dua langkah cuma jalan waktu `if`-nya `True`.

### L20-S4 · Isi rumpang (konsep: if-dalam-perulangan)

> _Pyt:_ Aku mau menyapa tepat di tinggi 2.

Supaya Pyt menyapa tepat di tinggi 2, isi dengan:
```python
tinggi = 0
while tinggi < 3:
    tinggi = tinggi + 1
    pyt.kepak()
    if tinggi __ 2:
        pyt.sapa()
```
- **A.** `==`
- **B.** `>=`
- **C.** `!=`

**Kunci:** A — `==`

**Umpan balik:** `>=` menyapa di tinggi 2 dan 3, sedangkan `!=` menyapa di tinggi 1 dan 3.

### L20-S5 · Lacak variabel (konsep: if-dalam-perulangan)

> _Pyt:_ Di putaran mana syaratnya `True`?

```python
1 | tinggi = 0
2 | while tinggi < 3:
3 |     tinggi = tinggi + 1
4 |     pyt.kepak()
5 |     if tinggi == 2:
6 |         pyt.sapa()
```

| Putaran | tinggi | tinggi == 2 |
| --- | --- | --- |
| 1 | 1 | False |
| 2 | 2 | True |
| 3 | 3 | ? |

Isi sel `?`:
- **A.** `False`
- **B.** `True`

**Kunci:** A — `False`

**Umpan balik:** Pyt cuma menyapa sekali, yaitu di putaran 2.

### L20-S6 · Cari bug (konsep: if-dalam-perulangan)

> _Pyt:_ Aku menyapa terus, padahal Rin cuma di satu tempat.

Seharusnya aku menyapa sekali, tapi aku menyapa di setiap putaran. Baris mana yang belum digeser ke dalam `if`?
```python
1 | tinggi = 0
2 | while tinggi < 3:
3 |     tinggi = tinggi + 1
4 |     pyt.kepak()
5 |     if tinggi == 2:
6 |         print("Rin terlihat")
7 |     pyt.sapa()
```

**Kunci:** baris 7. Perbaikan:
```python
tinggi = 0
while tinggi < 3:
    tinggi = tinggi + 1
    pyt.kepak()
    if tinggi == 2:
        print("Rin terlihat")
        pyt.sapa()
```

**Umpan balik:** `pyt.sapa()` harus digeser dua langkah supaya masuk ke dalam `if`.

### L20-S7 · Misi cerita

**Misi: Sapa Rin di Jalan** — Suruh Pyt mengepak sampai tinggi 3. Di setiap kepakan, periksa tingginya: waktu tingginya 2, Pyt menyapa Rin. Setelah itu, Pyt hinggap di puncak.

Perintah baru:
- `if tinggi == 2:` — diperiksa di setiap putaran; baris di bawahnya digeser dua langkah

Instruksi: Pilih tanda pembanding, lalu atur geseran dua tingkat

Jumlah baris: 7, indentasi maksimal: 2

Blok yang tersedia (tanpa indentasi, diacak di aplikasi):
- `tinggi = 0`
- `while tinggi < 3:`
- `pyt.kepak()`
- `tinggi = tinggi + 1`
- `if tinggi __ 2:    # __ dipilih dari: ==, >=`
- `pyt.sapa()`
- `pyt.hinggap()`
- `if tinggi = 2:` _(pengecoh)_

Target: aksi Pyt: `kepak` → `kepak` → `sapa` → `kepak` → `hinggap`

**Kunci (susunan benar):**
```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
    if tinggi == 2:
        pyt.sapa()
pyt.hinggap()
```

Petunjuk bertingkat:
1. `if` di dalam perulangan diperiksa di setiap putaran. Baris di bawah `if` digeser dua langkah, jadi cuma jalan waktu syaratnya `True`.
2. 1. Di dalam perulangan, Pyt mengepak lalu `tinggi` bertambah. / 2. Masih di dalam perulangan, periksa apakah `tinggi` sudah 2. / 3. Sapa Rin di dalam `if`, lalu hinggap setelah perulangan.
3. hitung = 0 / while hitung < 4: /     hitung = hitung + 1 /     if hitung == 3: /         print("tiga!") / print("selesai")

**Umpan balik (benar):** `if` diperiksa di setiap putaran, tapi cuma `True` waktu `tinggi` berisi 2. Pyt menyapa Rin sekali, naik lagi ke tinggi 3, lalu hinggap di puncak.

Kesalahan umum yang ditangani:
- Tanda pembanding kurang tepat → `>=` juga `True` waktu `tinggi` berisi 3, jadi Pyt menyapa lagi padahal sudah lewat Rin. Pakai `==` supaya cuma di tinggi 2.
- `if` ada di luar perulangan → `if` baru diperiksa setelah perulangan selesai, waktu `tinggi` sudah 3. Geser `if` ke dalam perulangan supaya diperiksa di setiap putaran.
- Baris di bawah `if` kurang digeser → `pyt.sapa()` cuma digeser satu langkah, jadi ikut jalan di setiap putaran. Geser dua langkah supaya masuk ke dalam `if`.
- Variabel dipakai sebelum diisi → `tinggi` dipakai sebelum diisi (`NameError`). Taruh `tinggi = 0` paling atas, sebelum `while`.
- Perulangan tidak berhenti → Syarat `while` tidak pernah jadi `False`, jadi Pyt terus mengulang sampai dihentikan. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan, bukan di dalam `if`.
- `=` dipakai untuk membandingkan → `=` itu untuk mengisi, bukan membandingkan, jadi `if tinggi = 2:` ditolak sebelum jalan (`SyntaxError`). Untuk membandingkan, pakai `==`.
- Geseran baris belum pas → Baris di bawah `while` digeser satu langkah, dan baris di bawah `if` digeser satu langkah lagi.
- Perintah terkurung di dalam `if` → Tidak ada perintah Pyt yang jalan. Biasanya perintahnya ikut masuk ke dalam `if`, padahal syaratnya belum pernah `True`. Geser `pyt.kepak()` satu langkah saja, di dalam perulangan.
- Urutan atau geseran belum pas → Di setiap putaran, Pyt mengepak, `tinggi` bertambah, lalu `if` memeriksa apakah tingginya 2. Pyt hinggap setelah perulangan selesai.
