# Susunan Soal 12 Level

> **Penomoran lama (12 level, 3 per bab).** Sejak 2026-12-06 ada 20 level; nomor di dokumen ini adalah nomor lama. Peta nomor: lama 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 → baru L01, L02, L05, L06, L07, L10, L11, L12, L15, L16, L17, L20. Level baru L03, L04, L08, L09, L13, L14, L18, L19 hanya ada di `data/spec` (lihat docs/CATATAN.md).

Pendamping `Alur_12_Level.md`. Satu level kini berisi 7 soal: 6 soal latihan, lalu puzzle dari `Alur_12_Level.md` sebagai **misi cerita** di akhir. Total 84 soal.

## Aturan penyusunan

1. **Urutan dalam level:** pemanasan (S1–S2) → inti (S3–S4) → tantangan (S5–S6) → misi cerita (S7).
2. **Cakupan:** soal hanya memakai konsep yang sudah dikenalkan di level itu atau sebelumnya. Perintah `pyt.*` hanya muncul setelah dikenalkan di misi levelnya (`jalan` L3, `ke_kiri`/`ke_kanan` L5, `lompat` L7, `sapa` L9, `kepak`/`hinggap` L10).
3. **Animasi:** soal latihan tidak memakai animasi aksi. Pyt cukup bereaksi dengan ekspresi yang sudah ada: benar → `excited`, salah → `surprised`. Adegan dan animasi aksi hanya ada di misi cerita.
4. **Soal yang salah** dimasukkan lagi ke antrean dan diulang sebelum misi cerita, sampai dijawab benar.
5. **Penilaian:**
   - Tebak output, benar/salah, isi rumpang, cari bug, dan lacak variabel memakai kunci jawaban statis.
   - Susun blok latihan (tanpa adegan) diproses `precompute.py` seperti misi, dengan `target.keluaran` sebagai syarat benar dan tanpa `aksi`. Aplikasi tidak menjalankan Python di perangkat.
   - Semua kode soal diperiksa `tools/verifikasi_soal/` dengan Python sebelum masuk data.
6. **Umpan balik:** setiap soal punya satu kalimat penjelasan yang tampil setelah menjawab, baik benar maupun salah.

## Tipe soal

| Tipe | Kode | Bentuk jawaban |
| --- | --- | --- |
| Tebak output | `tebak_output` | Pilih satu dari 3–4 pilihan output |
| Benar/salah | `benar_salah` | Pilih Benar atau Salah |
| Isi rumpang | `isi_rumpang` | Pilih satu token untuk bagian kosong |
| Lacak variabel | `lacak_variabel` | Isi nilai yang kosong di tabel putaran |
| Cari bug | `cari_bug` | Ketuk baris yang salah, lalu lihat perbaikannya |
| Susun blok | `susun_blok` | Susun blok sampai output sama dengan target |
| Misi cerita | `misi` | Puzzle dari `Alur_12_Level.md`, dengan adegan Rive |

## Sebaran tipe per level

| Level | Tebak output | Benar/salah | Isi rumpang | Lacak variabel | Cari bug | Susun blok |
| --- | --- | --- | --- | --- | --- | --- |
| 1 · Menetas | 3 | 1 | 1 | – | 1 | – |
| 2 · Suara Pertama | 3 | 1 | – | 1 | – | 1 |
| 3 · Salam | 3 | – | 1 | 1 | 1 | – |
| 4 · Jamur yang Menyala | 2 | 1 | 1 | – | 2 | – |
| 5 · Kiri atau Kanan | 3 | 1 | 1 | – | 1 | – |
| 6 · Tiga Jalan | 4 | 1 | – | 1 | – | – |
| 7 · Menyeberangi Batu | 3 | 1 | 1 | – | 1 | – |
| 8 · Batu Bernomor | 2 | 1 | 1 | 1 | – | 1 |
| 9 · Menghitung Pohon | 3 | – | – | 2 | 1 | – |
| 10 · Belajar Terbang | 2 | 1 | 1 | 1 | 1 | – |
| 11 · Tenaga Sayap | 3 | – | – | 1 | 1 | 1 |
| 12 · Rin di Tebing | 2 | 1 | 1 | 1 | 1 | – |

Tanda ✔ menandai jawaban benar. Output beberapa baris ditulis dengan ` / ` sebagai pemisah baris.

---

## Level 1 · Menetas

Konsep: `print()`, teks dalam tanda kutip, variabel.

**S1 · Tebak output**

```python
print("Halo")
```

Pilihan: `Halo` ✔ · `"Halo"` · `print Halo` · Galat
Umpan balik: Tanda kutip hanya penanda teks, jadi tidak ikut tampil.

**S2 · Benar/salah**

`nama = "Pyt"` menyimpan teks Pyt ke dalam variabel bernama `nama`.
Jawaban: Benar ✔
Umpan balik: Tanda `=` memberi nilai. Sisi kanan disimpan ke nama di sisi kiri.

**S3 · Tebak output**

```python
nama = "Pyt"
print(nama)
```

Pilihan: `Pyt` ✔ · `nama` · `"Pyt"` · NameError
Umpan balik: Tanpa tanda kutip, `nama` dibaca sebagai variabel, jadi yang tampil isinya.

**S4 · Tebak output**

```python
nama = "Pyt"
print("nama")
```

Pilihan: `nama` ✔ · `Pyt` · `"nama"` · NameError
Umpan balik: Dengan tanda kutip, `"nama"` adalah teks biasa, bukan variabel.

**S5 · Isi rumpang**

```python
nama = "Pyt"
print(___)
```

Agar yang tampil `Pyt`, isi dengan: `nama` ✔ · `"nama"` · `Nama`
Umpan balik: `Nama` dan `nama` berbeda bagi Python, jadi `Nama` menghasilkan NameError.

**S6 · Cari bug**

```python
print(nama)
nama = "Pyt"
```

Baris salah: 1 ✔
Umpan balik: Python membaca dari atas. Variabel dipakai sebelum dibuat, jadi muncul NameError. Tukar urutan kedua baris.

**S7 · Misi cerita:** Level 1 di `Alur_12_Level.md`.

---

## Level 2 · Suara Pertama

Konsep: mengganti nilai variabel, urutan eksekusi.

**S1 · Tebak output**

```python
suara = "cicit"
print(suara)
```

Pilihan: `cicit` ✔ · `suara` · `"cicit"`
Umpan balik: `print(suara)` menampilkan isi variabel `suara`.

**S2 · Lacak variabel**

```python
suara = "cicit"
suara = "raung"
```

| Setelah baris | suara |
| --- | --- |
| 1 | cicit |
| 2 | ? |

Jawaban: `raung` ✔
Umpan balik: Nilai baru menimpa nilai lama. Variabel hanya menyimpan satu nilai.

**S3 · Tebak output**

```python
suara = "cicit"
suara = "raung"
print(suara)
```

Pilihan: `raung` ✔ · `cicit` · `cicit raung` · `cicit / raung`
Umpan balik: Saat `print` berjalan, isi `suara` sudah berganti menjadi raung.

**S4 · Tebak output**

```python
suara = "cicit"
print(suara)
suara = "raung"
print(suara)
```

Pilihan: `cicit / raung` ✔ · `raung / raung` · `cicit / cicit` · `raung`
Umpan balik: Setiap `print` menampilkan isi variabel pada saat baris itu dijalankan.

**S5 · Susun blok**

Target output: `raung / cicit`
Blok: `suara = "raung"` · `print(suara)` (dua buah) · `suara = "cicit"`
Jawaban:

```python
suara = "raung"
print(suara)
suara = "cicit"
print(suara)
```

Umpan balik: Beri nilai dulu, baru tampilkan. Urutan baris menentukan urutan output.

**S6 · Benar/salah**

Saat variabel diberi nilai baru, nilai lamanya tetap tersimpan juga.
Jawaban: Salah ✔
Umpan balik: Nilai lama hilang dan diganti nilai baru.

**S7 · Misi cerita:** Level 2 di `Alur_12_Level.md`.

---

## Level 3 · Salam

Konsep: menggabungkan teks dengan `+`, variabel di dalam gabungan, perintah aksi `pyt.jalan()`.

**S1 · Tebak output**

```python
print("Halo, " + "Pyt")
```

Pilihan: `Halo, Pyt` ✔ · `Halo,Pyt` · `"Halo, " + "Pyt"` · Galat
Umpan balik: `+` menyambung dua teks persis apa adanya, termasuk spasi di dalam tanda kutip.

**S2 · Tebak output**

```python
nama = "Pyt"
print("Halo, aku " + nama)
```

Pilihan: `Halo, aku Pyt` ✔ · `Halo, aku nama` · `Halo, akuPyt`
Umpan balik: `nama` tanpa tanda kutip diganti dengan isinya, yaitu Pyt.

**S3 · Isi rumpang**

```python
nama = "Pyt"
salam = "Halo, " ___ nama
```

Isi dengan: `+` ✔ · `-` · `*`
Umpan balik: Teks hanya bisa disambung dengan `+`. Tanda `-` dan `*` di antara dua teks menghasilkan TypeError.

**S4 · Lacak variabel**

```python
nama = "Pyt"
salam = "Hai " + nama
nama = "Mira"
```

Nilai `salam` di akhir: `Hai Pyt` ✔ · `Hai Mira` · `Hai nama`
Umpan balik: `salam` dibuat saat baris 2 berjalan. Mengganti `nama` sesudahnya tidak mengubah `salam`.

**S5 · Tebak urutan**

```python
pyt.jalan()
print("Halo")
```

Apa yang terjadi? Pyt berjalan, lalu berkata Halo ✔ · Pyt berkata Halo, lalu berjalan · Keduanya bersamaan
Umpan balik: Perintah dijalankan satu per satu dari atas ke bawah.

**S6 · Cari bug**

```python
nama = "Pyt"
salam = "Halo, aku " + nama
print(Salam)
```

Baris salah: 3 ✔
Umpan balik: `Salam` tidak sama dengan `salam`. Huruf besar dan kecil dibedakan, jadi muncul NameError.

**S7 · Misi cerita:** Level 3 di `Alur_12_Level.md` (versi 2026-12-02).

---

## Level 4 · Jamur yang Menyala

Konsep: nilai `True`/`False`, `if`, titik dua, indentasi.

**S1 · Benar/salah**

`True` dan `False` ditulis tanpa tanda kutip dan diawali huruf besar.
Jawaban: Benar ✔
Umpan balik: `true` (huruf kecil) dianggap nama variabel dan menghasilkan NameError.

**S2 · Tebak output**

```python
menyala = True
if menyala:
    print("Jalan!")
```

Pilihan: `Jalan!` ✔ · (tidak ada output) · `True`
Umpan balik: Kondisinya True, jadi baris yang menjorok di bawah `if` dijalankan.

**S3 · Tebak output**

```python
menyala = False
if menyala:
    print("Jalan!")
print("Selesai")
```

Pilihan: `Selesai` ✔ · `Jalan! / Selesai` · `Jalan!` · (tidak ada output)
Umpan balik: Baris yang menjorok dilewati karena kondisinya False. Baris yang tidak menjorok tetap berjalan.

**S4 · Isi rumpang**

```python
jamur_menyala = ___
if jamur_menyala:
    pyt.jalan()
```

Agar Pyt berjalan, isi dengan: `True` ✔ · `False` · `true`
Umpan balik: `if` hanya menjalankan isinya bila kondisinya True.

**S5 · Cari bug**

```python
menyala = True
if menyala:
print("Jalan!")
```

Baris salah: 3 ✔
Umpan balik: Isi `if` harus menjorok 4 spasi. Tanpa itu muncul IndentationError.

**S6 · Cari bug**

```python
menyala = True
if menyala = True:
    pyt.jalan()
```

Baris salah: 2 ✔
Umpan balik: `=` hanya untuk memberi nilai, bukan di dalam `if`. Cukup tulis `if menyala:`.

**S7 · Misi cerita:** Level 4 di `Alur_12_Level.md`.

---

## Level 5 · Kiri atau Kanan

Konsep: `==`, `!=`, `else`.

**S1 · Tebak output**

```python
print("kiri" == "kiri")
```

Pilihan: `True` ✔ · `False` · `kiri` · Galat
Umpan balik: `==` membandingkan dua nilai dan menghasilkan True atau False.

**S2 · Tebak output**

```python
print("Kiri" == "kiri")
```

Pilihan: `False` ✔ · `True` · Galat
Umpan balik: Huruf besar dan kecil dibedakan, jadi kedua teks tidak sama.

**S3 · Benar/salah**

`=` dipakai untuk memberi nilai, sedangkan `==` dipakai untuk membandingkan.
Jawaban: Benar ✔
Umpan balik: Tertukar antara keduanya adalah salah satu kesalahan paling umum.

**S4 · Tebak output**

```python
papan = "kanan"
if papan == "kiri":
    print("belok kiri")
else:
    print("belok kanan")
```

Pilihan: `belok kanan` ✔ · `belok kiri` · `belok kiri / belok kanan`
Umpan balik: Kondisi `if` False, jadi yang berjalan bagian `else`.

**S5 · Isi rumpang**

```python
papan = "kanan"
if papan ___ "kiri":
    print("aman")
```

Agar tampil `aman`, isi dengan: `!=` ✔ · `==` · `=`
Umpan balik: `!=` artinya "tidak sama dengan". `kanan` memang tidak sama dengan `kiri`.

**S6 · Cari bug**

```python
papan = "kiri"
if papan == "kiri":
    pyt.ke_kiri()
else
    pyt.ke_kanan()
```

Baris salah: 4 ✔
Umpan balik: `else` juga harus diakhiri titik dua: `else:`.

**S7 · Misi cerita:** Level 5 di `Alur_12_Level.md`.

---

## Level 6 · Tiga Jalan

Konsep: `<`, `>`, `elif`, hanya satu cabang yang berjalan.

**S1 · Tebak output**

```python
print(7 > 5)
```

Pilihan: `True` ✔ · `False` · `7`
Umpan balik: 7 memang lebih besar dari 5.

**S2 · Benar/salah**

Pada `if`–`elif`–`else`, Python bisa menjalankan lebih dari satu cabang.
Jawaban: Salah ✔
Umpan balik: Python memeriksa dari atas dan hanya menjalankan cabang pertama yang kondisinya True.

**S3 · Tebak output**

```python
angka = 3
if angka < 5:
    print("kiri")
elif angka > 5:
    print("kanan")
else:
    print("lurus")
```

Pilihan: `kiri` ✔ · `kanan` · `lurus`
Umpan balik: 3 < 5 bernilai True, jadi cabang pertama yang berjalan.

**S4 · Tebak output**

Kode yang sama dengan S3, tetapi `angka = 5`.
Pilihan: `lurus` ✔ · `kiri` · `kanan`
Umpan balik: 5 tidak lebih kecil dan tidak lebih besar dari 5, jadi yang berjalan `else`.

**S5 · Lacak variabel**

Kode yang sama dengan S3, tetapi `angka = 7`.

| Kondisi | Hasil |
| --- | --- |
| `angka < 5` | False |
| `angka > 5` | ? |

Jawaban: `True` ✔
Umpan balik: Cabang `elif` berjalan, jadi Pyt belok kanan.

**S6 · Tebak output**

```python
angka = 9
if angka > 5:
    print("besar")
elif angka > 8:
    print("sangat besar")
```

Pilihan: `besar` ✔ · `sangat besar` · `besar / sangat besar`
Umpan balik: Kedua kondisi True, tetapi setelah cabang pertama berjalan, sisanya dilewati.

**S7 · Misi cerita:** Level 6 di `Alur_12_Level.md`.

---

## Level 7 · Menyeberangi Batu

Konsep: `for` dengan `range(n)`, isi perulangan menjorok.

**S1 · Tebak output**

```python
for i in range(3):
    print("lompat")
```

Pilihan: `lompat / lompat / lompat` ✔ · `lompat` · `lompat / lompat`
Umpan balik: `range(3)` membuat isi perulangan berjalan 3 kali.

**S2 · Benar/salah**

`range(4)` membuat perulangan berjalan 4 kali.
Jawaban: Benar ✔
Umpan balik: Angka di `range()` adalah jumlah putaran.

**S3 · Tebak output**

```python
for i in range(2):
    print("lompat")
print("Sampai!")
```

Pilihan: `lompat / lompat / Sampai!` ✔ · `lompat / Sampai! / lompat / Sampai!` · `lompat / lompat`
Umpan balik: `print("Sampai!")` tidak menjorok, jadi hanya berjalan sekali setelah perulangan selesai.

**S4 · Tebak output**

```python
for i in range(2):
    print("lompat")
    print("Sampai!")
```

Pilihan: `lompat / Sampai! / lompat / Sampai!` ✔ · `lompat / lompat / Sampai!` · `lompat / Sampai!`
Umpan balik: Kedua baris menjorok, jadi keduanya ikut diulang.

**S5 · Isi rumpang**

```python
for i in range(___):
    print("lompat")
```

Agar `lompat` tampil 4 kali, isi dengan: `4` ✔ · `3` · `5`
Umpan balik: `range(4)` berarti 4 putaran.

**S6 · Cari bug**

Kode ini seharusnya membuat Pyt lompat 3 kali, tetapi Pyt hanya lompat sekali.

```python
for i in range(3):
    print("siap")
pyt.lompat()
```

Baris salah: 3 ✔
Umpan balik: `pyt.lompat()` harus menjorok supaya masuk ke dalam perulangan.

**S7 · Misi cerita:** Level 7 di `Alur_12_Level.md`.

---

## Level 8 · Batu Bernomor

Konsep: variabel perulangan `i`, `range(awal, akhir)`.

**S1 · Tebak output**

```python
for i in range(3):
    print(i)
```

Pilihan: `0 / 1 / 2` ✔ · `1 / 2 / 3` · `0 / 1 / 2 / 3`
Umpan balik: `range(3)` dimulai dari 0 dan berhenti sebelum 3.

**S2 · Tebak output**

```python
for i in range(1, 4):
    print(i)
```

Pilihan: `1 / 2 / 3` ✔ · `1 / 2 / 3 / 4` · `0 / 1 / 2 / 3`
Umpan balik: `range(1, 4)` dimulai dari 1 dan berhenti sebelum 4.

**S3 · Benar/salah**

`range(1, 4)` menghasilkan 1, 2, 3, 4.
Jawaban: Salah ✔
Umpan balik: Batas akhir tidak ikut. Hasilnya 1, 2, 3.

**S4 · Lacak variabel**

```python
for i in range(2, 5):
    print(i)
```

| Putaran | i |
| --- | --- |
| 1 | 2 |
| 2 | 3 |
| 3 | ? |

Jawaban: `4` ✔
Umpan balik: Nilai `i` naik satu setiap putaran dan berhenti sebelum 5.

**S5 · Isi rumpang**

```python
for i in range(1, ___):
    print(i)
```

Agar tampil 1 sampai 5, isi dengan: `6` ✔ · `5` · `4`
Umpan balik: Batas akhir harus satu lebih besar dari angka terakhir yang ingin ditampilkan.

**S6 · Susun blok**

Target output: `1 / 2 / 3 / Selesai`
Blok: `for i in range(1, 4):` · `print(i)` · `print("Selesai")` · pengecoh `for i in range(3):`
Jawaban:

```python
for i in range(1, 4):
    print(i)
print("Selesai")
```

Umpan balik: `range(3)` dimulai dari 0, jadi tidak cocok untuk menghitung 1, 2, 3.

**S7 · Misi cerita:** Level 8 di `Alur_12_Level.md`.

---

## Level 9 · Menghitung Pohon

Konsep: pola akumulator (`jumlah = jumlah + 1`), posisi nilai awal.

**S1 · Tebak output**

```python
jumlah = 0
jumlah = jumlah + 1
print(jumlah)
```

Pilihan: `1` ✔ · `0` · `jumlah + 1`
Umpan balik: Sisi kanan dihitung dulu (0 + 1), lalu hasilnya disimpan kembali ke `jumlah`.

**S2 · Lacak variabel**

```python
jumlah = 0
for i in range(3):
    jumlah = jumlah + 1
```

| Putaran | jumlah |
| --- | --- |
| 1 | 1 |
| 2 | 2 |
| 3 | ? |

Jawaban: `3` ✔
Umpan balik: Setiap putaran menambah satu ke nilai sebelumnya.

**S3 · Tebak output**

```python
jumlah = 0
for i in range(4):
    jumlah = jumlah + 2
print(jumlah)
```

Pilihan: `8` ✔ · `2` · `6` · `4`
Umpan balik: 4 putaran, masing-masing menambah 2.

**S4 · Tebak output**

```python
jumlah = 0
for i in range(3):
    jumlah = jumlah + 1
    print(jumlah)
```

Pilihan: `1 / 2 / 3` ✔ · `3` · `0 / 1 / 2`
Umpan balik: `print` ada di dalam perulangan, jadi nilai ditampilkan setiap putaran.

**S5 · Cari bug**

Kode ini seharusnya menghitung 3 pohon, tetapi hasilnya 1.

```python
for i in range(3):
    jumlah = 0
    jumlah = jumlah + 1
print(jumlah)
```

Baris salah: 2 ✔
Umpan balik: `jumlah = 0` di dalam perulangan mengulang hitungan dari nol setiap putaran. Pindahkan ke atas, sebelum `for`.

**S6 · Lacak variabel**

```python
total = 0
for i in range(1, 4):
    total = total + i
```

| Putaran | i | total |
| --- | --- | --- |
| 1 | 1 | 1 |
| 2 | 2 | 3 |
| 3 | 3 | ? |

Jawaban: `6` ✔
Umpan balik: Yang ditambahkan adalah nilai `i` di putaran itu: 3 + 3 = 6.

**S7 · Misi cerita:** Level 9 di `Alur_12_Level.md`.

---

## Level 10 · Belajar Terbang

Konsep: `while`, kondisi berhenti, perulangan yang tidak berhenti.

**S1 · Tebak output**

```python
tinggi = 0
while tinggi < 2:
    print("kepak")
    tinggi = tinggi + 1
```

Pilihan: `kepak / kepak` ✔ · `kepak` · `kepak / kepak / kepak`
Umpan balik: Perulangan berhenti saat `tinggi` mencapai 2.

**S2 · Benar/salah**

`while` terus mengulang selama kondisinya bernilai True.
Jawaban: Benar ✔
Umpan balik: Berbeda dengan `for range()`, jumlah putaran `while` ditentukan oleh kondisinya.

**S3 · Lacak variabel**

```python
tinggi = 0
while tinggi < 3:
    tinggi = tinggi + 1
```

Berapa kali isi perulangan berjalan? `3` ✔ · `2` · `4`
Umpan balik: `tinggi` menjadi 1, 2, lalu 3. Saat 3 < 3 bernilai False, perulangan berhenti.

**S4 · Tebak output**

```python
tinggi = 0
while tinggi <= 2:
    tinggi = tinggi + 1
print(tinggi)
```

Pilihan: `3` ✔ · `2` · `0`
Umpan balik: `<=` masih mengizinkan putaran saat `tinggi` bernilai 2, jadi akhirnya 3.

**S5 · Cari bug**

Kode ini tidak pernah berhenti.

```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
tinggi = tinggi + 1
```

Baris salah: 4 ✔
Umpan balik: Baris 4 tidak menjorok, jadi `tinggi` tidak pernah bertambah di dalam perulangan dan kondisinya selalu True.

**S6 · Isi rumpang**

```python
tinggi = 0
while tinggi ___ 3:
    pyt.kepak()
    tinggi = tinggi + 1
```

Agar Pyt mengepak tepat 3 kali, isi dengan: `<` ✔ · `<=` · `>`
Umpan balik: `<=` membuat 4 kepakan, dan `>` membuat perulangan tidak berjalan sama sekali.

**S7 · Misi cerita:** Level 10 di `Alur_12_Level.md`.

---

## Level 11 · Tenaga Sayap

Konsep: `while` dengan nilai yang berkurang.

**S1 · Tebak output**

```python
tenaga = 3
tenaga = tenaga - 1
print(tenaga)
```

Pilihan: `2` ✔ · `3` · `tenaga - 1`
Umpan balik: 3 dikurangi 1, lalu hasilnya disimpan kembali ke `tenaga`.

**S2 · Lacak variabel**

```python
tenaga = 3
while tenaga > 0:
    tenaga = tenaga - 1
```

| Putaran | tenaga |
| --- | --- |
| 1 | 2 |
| 2 | 1 |
| 3 | ? |

Jawaban: `0` ✔
Umpan balik: Saat `tenaga` 0, kondisi `0 > 0` bernilai False dan perulangan berhenti.

**S3 · Tebak output**

```python
tenaga = 2
while tenaga > 0:
    print("kepak")
    tenaga = tenaga - 1
print("hinggap")
```

Pilihan: `kepak / kepak / hinggap` ✔ · `kepak / hinggap / kepak / hinggap` · `kepak / kepak`
Umpan balik: `print("hinggap")` di luar perulangan, jadi berjalan sekali di akhir.

**S4 · Tebak output (jumlah aksi)**

```python
tenaga = 4
while tenaga > 1:
    pyt.kepak()
    tenaga = tenaga - 1
```

Berapa kali Pyt mengepak? `3` ✔ · `4` · `1` · Tidak berhenti
Umpan balik: `tenaga` bernilai 4, 3, 2 saat diperiksa. Saat 1, kondisi `1 > 1` False.

**S5 · Cari bug**

Kode ini tidak pernah berhenti.

```python
tenaga = 3
while tenaga > 0:
    pyt.kepak()
    tenaga = tenaga + 1
```

Baris salah: 4 ✔
Umpan balik: `tenaga` justru bertambah, jadi selalu lebih dari 0. Seharusnya `tenaga = tenaga - 1`.

**S6 · Susun blok**

Target output: `3 / 2 / 1 / Habis`
Blok: `tenaga = 3` · `while tenaga > 0:` · `print(tenaga)` · `tenaga = tenaga - 1` · `print("Habis")` · pengecoh `tenaga = tenaga + 1`
Jawaban:

```python
tenaga = 3
while tenaga > 0:
    print(tenaga)
    tenaga = tenaga - 1
print("Habis")
```

Umpan balik: Tampilkan nilai dulu, baru kurangi. Kalau dibalik, outputnya menjadi 2 / 1 / 0.

**S7 · Misi cerita:** Level 11 di `Alur_12_Level.md`.

---

## Level 12 · Rin di Tebing

Konsep: `if` di dalam perulangan, indentasi dua tingkat.

**S1 · Tebak output**

```python
for i in range(1, 4):
    if i == 2:
        print("Rin!")
```

Pilihan: `Rin!` ✔ · `Rin! / Rin! / Rin!` · (tidak ada output)
Umpan balik: Perulangan berjalan 3 kali, tetapi kondisi `if` hanya True saat `i` bernilai 2.

**S2 · Tebak output**

```python
tinggi = 0
while tinggi < 3:
    tinggi = tinggi + 1
    if tinggi == 2:
        print("sapa")
    print(tinggi)
```

Pilihan: `1 / sapa / 2 / 3` ✔ · `1 / 2 / sapa / 3` · `sapa / 1 / 2 / 3`
Umpan balik: Di putaran kedua, `tinggi` sudah 2 sebelum `if` diperiksa, jadi `sapa` tampil sebelum angka 2.

**S3 · Benar/salah**

Baris yang menjorok di bawah `if` (di dalam `while`) hanya berjalan saat kondisi `if` itu True.
Jawaban: Benar ✔
Umpan balik: Baris yang menjorok satu tingkat berjalan setiap putaran, sedangkan baris dua tingkat hanya saat `if` True.

**S4 · Isi rumpang**

```python
tinggi = 0
while tinggi < 3:
    tinggi = tinggi + 1
    if tinggi ___ 2:
        pyt.sapa()
```

Agar Pyt menyapa tepat di tinggi 2, isi dengan: `==` ✔ · `>=` · `!=`
Umpan balik: `>=` menyapa di tinggi 2 dan 3, sedangkan `!=` menyapa di tinggi 1 dan 3.

**S5 · Lacak variabel**

Kode yang sama dengan S4 (jawaban `==`).

| Putaran | tinggi | `tinggi == 2` |
| --- | --- | --- |
| 1 | 1 | False |
| 2 | 2 | True |
| 3 | 3 | ? |

Jawaban: `False` ✔
Umpan balik: Pyt hanya menyapa sekali, yaitu di putaran 2.

**S6 · Cari bug**

Pyt seharusnya menyapa sekali, tetapi menyapa di setiap putaran.

```python
tinggi = 0
while tinggi < 3:
    tinggi = tinggi + 1
    if tinggi == 2:
        print("Rin terlihat")
    pyt.sapa()
```

Baris salah: 6 ✔
Umpan balik: `pyt.sapa()` harus menjorok dua tingkat supaya masuk ke dalam `if`.

**S7 · Misi cerita:** Level 12 di `Alur_12_Level.md`.

---

## Usulan format data

Satu file per level, misi tetap merujuk ke spec yang sudah ada.

```json
{
  "level": 3,
  "judul": "Salam",
  "soal": [
    {
      "id": "L03-S1",
      "tipe": "tebak_output",
      "kode": "print(\"Halo, \" + \"Pyt\")",
      "pilihan": ["Halo, Pyt", "Halo,Pyt", "\"Halo, \" + \"Pyt\"", "Galat"],
      "jawaban": 0,
      "umpan_balik": "`+` menyambung dua teks persis apa adanya, termasuk spasi di dalam tanda kutip."
    },
    {
      "id": "L03-S4",
      "tipe": "lacak_variabel",
      "kode": "nama = \"Pyt\"\nsalam = \"Hai \" + nama\nnama = \"Mira\"",
      "pertanyaan": "Nilai salam di akhir",
      "pilihan": ["Hai Pyt", "Hai Mira", "Hai nama"],
      "jawaban": 0,
      "umpan_balik": "salam dibuat saat baris 2 berjalan. Mengganti nama sesudahnya tidak mengubah salam."
    },
    {
      "id": "L03-S7",
      "tipe": "misi",
      "spec": "data/spec/L03.json"
    }
  ]
}
```

Tipe lain menambah field sesuai kebutuhan: `isi_rumpang` memakai `kode` dengan penanda `___` dan `pilihan`; `cari_bug` memakai `baris_salah` dan `perbaikan`; `susun_blok` memakai `blok`, `pengecoh`, dan `output_target`; `lacak_variabel` versi tabel memakai `tabel` dengan sel `null` untuk bagian yang diisi.

## Cara menambah soal

- Tambah soal baru di posisi S1–S6 tanpa mengubah misi. Jaga urutan mudah ke sulit.
- Cek cakupan: soal baru hanya boleh memakai konsep dan perintah `pyt.*` yang sudah dikenalkan di level itu atau sebelumnya.
- Jalankan setiap kode soal dengan Python sungguhan untuk memastikan output kunci jawaban benar.
- Untuk menambah level 13 dan seterusnya, buat puzzle misi dulu di `Alur_12_Level.md` (adegan, blok, precompute, animasi), lalu susun 6 soal latihan yang mengarah ke misi itu.
