# Alur 12 Level

> **Penomoran lama (12 level, 3 per bab).** Sejak 2026-12-06 ada 20 level; nomor di dokumen ini adalah nomor lama. Peta nomor: lama 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 → baru L01, L02, L05, L06, L07, L10, L11, L12, L15, L16, L17, L20. Level baru L03, L04, L08, L09, L13, L14, L18, L19 hanya ada di `data/spec` (lihat docs/CATATAN.md).

Satu level berisi satu puzzle. Untuk setiap level ada adegan, blok, jawaban benar, semua kemungkinan hasil precompute, dan animasi yang dibutuhkan.

## Cara membaca

Urutan blok ditulis dengan nomor blok dari atas ke bawah. Tanda ▸ berarti baris itu menjorok satu tingkat, ▸▸ dua tingkat. Isi dalam kurung siku, misalnya \[<\], adalah pilihan isian rumpang. Satu baris tabel mewakili semua susunan yang tampil sama persis di adegan. Kolom Urutan blok memberi satu sampai tiga contoh, dan tanda … berarti masih ada susunan lain dengan hasil yang sama.

Empat ekspresi Pyt dipakai sebagai berikut.

| Ekspresi | Kapan dipakai |
| --- | --- |
| neutral | Selama kode berjalan, di antara dua aksi |
| excited | Akhir peragaan yang benar |
| surprised | Akhir peragaan yang salah, yaitu program selesai tetapi hasilnya tidak sesuai misi |
| bingung | Galat saat berjalan, galat sebelum berjalan, dan perulangan yang tidak berhenti |

Selain ekspresi, setiap level memakai animasi aksi yang tercantum di bagian Animasi yang dibutuhkan. Pemberian nilai seperti `nama = "Pyt"` tidak punya animasi karena peti sudah dihapus, jadi baris itu hanya tersorot di jendela kode.

Dua level berbeda dari tab utama. Level 2 memakai soal cicit lalu raung dengan empat blok tanpa pengecoh, karena pengecoh lama `"cicit", "raung"` membentuk tuple yang di luar cakupan materi. Level 4 memakai versi jamur menyala.

Semua angka dihitung dengan pelacak yang sama. Peragaan dinilai benar bila urutan gerak dan ucapan Pyt sama dengan jawaban benar.

## Level 1 · Menetas

Adegan: Pyt baru menetas dan mencoba menyebut namanya.

Blok:

1. `nama = "Pyt"`
2. `print(nama)`
3. `print("nama")`

Jawaban benar:

```python
nama = "Pyt"
print(nama)
```

Precompute: 6 susunan.

| No | Urutan blok | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- |
| 1 | 1, 2 | bicara "Pyt" | excited | Benar |
| 2 | 1, 3 | bicara "nama" | surprised | Salah |
| 3 | 3, 1 | bicara "nama" | surprised | Salah |
| 4 | 2, 1 | berhenti (NameError) | bingung | Galat |
| 5 | 2, 3 | berhenti (NameError) | bingung | Galat |
| 6 | 3, 2 | bicara "nama" → berhenti (NameError) | bingung | Galat |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Bicara: mulut bergerak bersama balon ucapan.
- Tidak ada gerak pindah tempat.

## Level 2 · Suara Pertama

Adegan: Pyt mencoba bersuara. Yang keluar cicit dulu, lalu raung.

Blok:

1. `suara = "cicit"`
2. `print(suara)`, tersedia dua buah
3. `suara = "raung"`

Jawaban benar:

```python
suara = "cicit"
print(suara)
suara = "raung"
print(suara)
```

Precompute: 12 susunan.

| No | Urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, 2, 3, 2 | 1 | bicara "cicit" → bicara "raung" | excited | Benar |
| 2 | 1, 2, 2, 3 … | 2 | bicara "cicit" ×2 | surprised | Salah |
| 3 | 1, 3, 2, 2 … | 2 | bicara "raung" ×2 | surprised | Salah |
| 4 | 3, 2, 1, 2 | 1 | bicara "raung" → bicara "cicit" | surprised | Salah |
| 5 | 2, 1, 3, 2 … | 6 | berhenti (NameError) | bingung | Galat |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Bicara: mulut bergerak bersama balon ucapan.
- Tidak ada gerak pindah tempat.&#32;

## Level 3 · Salam

> **Diubah 2026-12-02 (pemilik proyek):** Pyt berjalan ke puncak bukit dulu, baru menyapa. Jawaban di `data/spec/L03.json`: `nama = "Pyt"`, `pyt.jalan()`, `salam = "Halo, aku " + nama`, `print(salam)` (3 susunan benar karena `pyt.jalan()` boleh di mana saja sebelum `print(salam)`). Saat Benar, Pyt meraung (`isRoar`) lalu tiga balon telur muncul (`isFinish`). Tabel di bawah masih urutan lama.

Adegan: Pyt menyapa "Halo, aku Pyt", lalu berjalan ke puncak bukit.

Blok:

1. `nama = "Pyt"`
2. `salam = "Halo, aku " + nama`
3. `print(salam)`
4. `pyt.jalan()`
5. `salam = "Halo, aku " + "nama"`

Jawaban benar:

```python
nama = "Pyt"
salam = "Halo, aku " + nama
print(salam)
pyt.jalan()
```

Precompute: 120 susunan.

| No | Urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, 2, 3, 4 | 1 | bicara "Halo, aku Pyt" → jalan ke puncak bukit | excited | Benar |
| 2 | 1, 2, 4, 5 … | 12 | jalan ke puncak bukit | surprised | Salah |
| 3 | 1, 4, 5, 3 … | 12 | jalan ke puncak bukit → bicara "Halo, aku nama" | surprised | Salah |
| 4 | 1, 2, 5, 3 … | 4 | bicara "Halo, aku nama" | surprised | Salah |
| 5 | 1, 2, 3, 5 … | 3 | bicara "Halo, aku Pyt" | surprised | Salah |
| 6 | 1, 2, 4, 3 … | 3 | jalan ke puncak bukit → bicara "Halo, aku Pyt" | surprised | Salah |
| 7 | 1, 3, 2, 4 … | 60 | berhenti (NameError) | bingung | Galat |
| 8 | 1, 4, 3, 2 … | 20 | jalan ke puncak bukit → berhenti (NameError) | bingung | Galat |
| 9 | 4, 5, 3, 2 … | 3 | jalan ke puncak bukit → bicara "Halo, aku nama" → berhenti (NameError) | bingung | Galat |
| 10 | 5, 3, 2, 1 … | 2 | bicara "Halo, aku nama" → berhenti (NameError) | bingung | Galat |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Bicara: mulut bergerak bersama balon ucapan.
- Gerak: jalan dari sarang ke puncak bukit.

## Level 4 · Jamur yang Menyala

Adegan: Jalan di depan Pyt gelap. Pyt hanya melangkah kalau jamur menyala.

Blok:

1. `jamur_menyala = True`
2. `if jamur_menyala:`
3. `pyt.jalan()`
4. `if jamur_menyala = True:`

Jawaban benar:

```python
jamur_menyala = True
if jamur_menyala:
    pyt.jalan()
```

Precompute: 12 susunan dengan indentasi sah, ditambah 180 kombinasi indentasi tidak sah.

| No | Urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, 2, ▸3 | 1 | jalan melewati jamur | excited | Benar |
| 2 | 2, ▸1, 3 … | 4 | berhenti (NameError) | bingung | Galat |
| 3 | 3, 2, ▸1 | 1 | jalan melewati jamur → berhenti (NameError) | bingung | Galat |
| 4 | 1, 4, ▸3 … | 6 | Pyt tidak bergerak, kode ditolak (SyntaxError) | bingung | Galat sebelum berjalan |
| 5 | indentasi tidak sah | 180 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, bingung.
- Gerak: jalan dari depan jamur ke balik jamur.

## Level 5 · Kiri atau Kanan

Adegan: Papan di persimpangan menunjuk ke kiri. Pyt harus berbelok sesuai papan.

### Lingkungan

Satu panggung di Hutan Jamur (Bab 2): jalan setapak bercabang dua di depan Pyt, dengan papan penunjuk di tengah percabangan. Cabang kiri menuju tempat aman, cabang kanan buntu di semak berduri.

| Titik | Letak di panggung | Isi visual | Peran |
| --- | --- | --- | --- |
| Persimpangan | tengah bawah | ujung jalan setapak tempat Pyt mulai berdiri, menghadap ke depan | posisi awal |
| Papan penunjuk | tengah, sedikit di atas Pyt | tiang kayu dengan papan berbentuk panah ke kiri bertuliskan "kiri" | wujud nilai variabel `papan` |
| Ujung kiri | kiri atas | jalan berlanjut ke area terang dengan jamur bercahaya | tujuan benar |
| Ujung kanan (semak) | kanan atas | jalan tertutup semak berduri yang lebat | tujuan salah |

Suasana mengikuti latar peta `chapter2`: pohon tinggi, jamur besar, cahaya redup kehijauan, dan spora melayang pelan sebagai animasi latar yang berulang.

Gerak dan keadaan yang dibutuhkan:

- Pyt diam di persimpangan (neutral) selama pemain menyusun kode.
- Belok kiri: Pyt berputar ke kiri lalu berjalan dari persimpangan ke ujung kiri. Dipakai di hasil Benar dan di Galat no 4.
- Belok kanan: Pyt berputar ke kanan lalu berjalan sampai berhenti di depan semak. Dipakai di hasil Salah dan di Galat no 5.
- Tanpa gerak: Pyt tetap di persimpangan untuk Galat no 3 dan galat sebelum berjalan.
- Ekspresi akhir dari artboard `head`: excited di ujung kiri, surprised di depan semak, confused saat galat di titik mana pun.
- Reaksi lingkungan (opsional): jamur di ujung kiri menyala lebih terang saat Pyt tiba, semak bergoyang saat Pyt tiba di kanan.

Usulan kontrak Rive: trigger `keKiri` dan `keKanan`, Event `selesai` setelah tiap gerak, dan teks papan sebagai text run agar bisa diganti dari data. Level 6 juga berlatar persimpangan, jadi satu artboard dengan jalan tengah yang bisa disembunyikan bisa dipakai untuk Level 5 dan 6 \[tentukan\].

Blok:

1. `papan = "kiri"`
2. `if papan … "kiri":`
3. `pyt.ke_kiri()`
4. `else:`
5. `pyt.ke_kanan()`
6. `if papan = "kiri":`

Isian rumpang (…): `==` atau `!=`

Jawaban benar:

```python
papan = "kiri"
if papan == "kiri":
    pyt.ke_kiri()
else:
    pyt.ke_kanan()
```

Precompute: 300 susunan dengan indentasi sah, ditambah 41.940 kombinasi indentasi tidak sah.

| No | Urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, 2 \[==\], ▸3, 4, ▸5 … | 2 | belok kiri ke ujung kiri | excited | Benar |
| 2 | 1, 2 \[!=\], ▸3, 4, ▸5 … | 2 | belok kanan ke ujung kanan (semak) | surprised | Salah |
| 3 | 2 \[==\], ▸1, ▸3, 4, ▸5 … | 36 | berhenti (NameError) | bingung | Galat |
| 4 | 3, 2 \[==\], ▸1, 4, ▸5 … | 4 | belok kiri ke ujung kiri → berhenti (NameError) | bingung | Galat |
| 5 | 5, 2 \[==\], ▸1, 4, ▸3 … | 4 | belok kanan ke ujung kanan (semak) → berhenti (NameError) | bingung | Galat |
| 6 | 1, 2 \[==\], ▸3, 6, ▸5 … | 252 | Pyt tidak bergerak, kode ditolak (SyntaxError) | bingung | Galat sebelum berjalan |
| 7 | indentasi tidak sah | 41.940 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Gerak: belok kiri dari persimpangan ke ujung kiri.
- Gerak: belok kanan dari persimpangan ke ujung kanan (semak).

## Level 6 · Tiga Jalan

Adegan: Ada tiga jalan dan angka 7 di papan. Hanya satu jalan menuju Mira. Saat Pyt sampai, ia menyapa Mira.

Baris tetap dari lingkungan: `angka = 7`

Blok:

1. `if angka < 5:`
2. `pyt.ke_kiri()`, tersedia dua buah
3. `elif angka … 5:`
4. `pyt.ke_kanan()`
5. `else:`
6. `pyt.jalan()`
7. `if angka = 5:`

Isian rumpang (…): `>` atau `<`

Jawaban benar:

```python
angka = 7
if angka < 5:
    pyt.ke_kiri()
elif angka > 5:
    pyt.ke_kanan()
else:
    pyt.jalan()
```

Precompute: 3.744 susunan dengan indentasi sah, ditambah 1.171.296 kombinasi indentasi tidak sah.

| No | Urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, ▸2, 3 \[>\], ▸4, 5, ▸6 … | 24 | belok kanan ke ujung kanan, Pyt menyapa Mira | excited | Benar |
| 2 | 1, ▸2, 3 \[<\], ▸4, 5, ▸2 … | 174 | belok kiri ke ujung kiri | surprised | Salah |
| 3 | 1, ▸2, 3 \[<\], ▸4, ▸6, ▸2 … | 36 | Pyt tidak bergerak | surprised | Salah |
| 4 | 1, ▸2, 3 \[<\], ▸4, 5, ▸6 … | 87 | jalan lurus ke ujung lurus | surprised | Salah |
| 5 | 1, ▸2, 3 \[>\], ▸4, 6, 2 … | 63 | belok kanan ke ujung kanan → mentok di tempat | surprised | Salah |
| 6 | 1, ▸2, 3 \[>\], ▸4, 7, ▸6 … | 3.360 | Pyt tidak bergerak, kode ditolak (SyntaxError) | bingung | Galat sebelum berjalan |
| 7 | indentasi tidak sah | 1.171.296 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Gerak: belok kiri dari persimpangan ke ujung kiri.
- Gerak: jalan lurus dari persimpangan ke ujung lurus.
- Gerak: belok kanan dari persimpangan ke ujung kanan, tempat Mira, lalu menyapa Mira (hanya di hasil Benar).
- Gerak: mentok di tempat, dipakai di ketiga ujung jalan bila Pyt diberi perintah jalan atau belok lagi.

## Level 7 · Menyeberangi Batu

Adegan: Pyt melompati tiga batu sungai, lalu berseru "Sampai!".

Blok:

1. `for i in range(…):`
2. `pyt.lompat()`
3. `print("Sampai!")`
4. `pyt.lompat(3)`

Isian rumpang (…): `2`, `3`, `4`

Jawaban benar:

```python
for i in range(3):
    pyt.lompat()
print("Sampai!")
```

Precompute: 60 susunan dengan indentasi sah, ditambah 420 kombinasi indentasi tidak sah.

| No | Urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1 \[3\], ▸2, 3 | 1 | lompat ke batu 1 → lompat ke batu 2 → lompat ke tepi kanan → bicara "Sampai!" | excited | Benar |
| 2 | 1 \[2\], ▸2, 3 … | 2 | lompat ke batu 1 → lompat ke batu 2 → bicara "Sampai!" | surprised | Salah |
| 3 | 1 \[2\], ▸2, ▸3 … | 2 | lompat ke batu 1 → bicara "Sampai!" → lompat ke batu 2 → bicara "Sampai!" | surprised | Salah |
| 4 | 1 \[3\], ▸2, ▸3 … | 2 | lompat ke batu 1 → bicara "Sampai!" → lompat ke batu 2 → bicara "Sampai!" → lompat ke tepi kanan → bicara "Sampai!" | surprised | Salah |
| 5 | 1 \[4\], ▸2, 3 … | 2 | lompat ke batu 1 → lompat ke batu 2 → lompat ke tepi kanan → lompat ke darat setelah tepi → bicara "Sampai!" | surprised | Salah |
| 6 | 1 \[4\], ▸2, ▸3 … | 2 | lompat dan bicara "Sampai!" bergantian sebanyak 4 kali, sampai darat setelah tepi | surprised | Salah |
| 7 | 1 \[2\], ▸3, 2 … | 2 | bicara "Sampai!" ×2 → lompat ke batu 1 | surprised | Salah |
| 8 | 1 \[3\], ▸3, 2 … | 4 | bicara "Sampai!" ×3 → lompat ke batu 1 | surprised | Salah |
| 9 | 3, 1 \[3\], ▸2 | 1 | bicara "Sampai!" → lompat ke batu 1 → lompat ke batu 2 → lompat ke tepi kanan | surprised | Salah |
| 10 | 1 \[2\], ▸4, 2 … | 20 | berhenti (TypeError) | bingung | Galat |
| 11 | 1 \[2\], ▸2, ▸4 … | 7 | lompat ke batu 1 → berhenti (TypeError) | bingung | Galat |
| 12 | 1 \[2\], ▸3, ▸4 … | 7 | bicara "Sampai!" → berhenti (TypeError) | bingung | Galat |
| 13 | 2, 3, 4 … | 2 | lompat ke batu 1 → bicara "Sampai!" → berhenti (TypeError) | bingung | Galat |
| 14 | 1 \[2\], ▸2, 4 | 1 | lompat ke batu 1 → lompat ke batu 2 → berhenti (TypeError) | bingung | Galat |
| 15 | 1 \[3\], ▸2, 4 | 1 | lompat ke batu 1 → lompat ke batu 2 → lompat ke tepi kanan → berhenti (TypeError) | bingung | Galat |
| 16 | 1 \[4\], ▸2, 4 | 1 | lompat ke batu 1 → lompat ke batu 2 → lompat ke tepi kanan → lompat ke darat setelah tepi → berhenti (TypeError) | bingung | Galat |
| 17 | 1 \[2\], ▸3, 4 | 1 | bicara "Sampai!" ×2 → berhenti (TypeError) | bingung | Galat |
| 18 | 1 \[3\], ▸3, 4 … | 2 | bicara "Sampai!" ×3 → berhenti (TypeError) | bingung | Galat |
| 19 | indentasi tidak sah | 420 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Bicara: mulut bergerak bersama balon ucapan.
- Gerak: lompat dari tepi kiri ke batu 1.
- Gerak: lompat dari batu 1 ke batu 2.
- Gerak: lompat dari batu 2 ke tepi kanan.
- Gerak: lompat dari tepi kanan ke darat setelah tepi.

## Level 8 · Batu Bernomor

Adegan: Pyt melompat sambil menyebut nomor batu 1, 2, 3.

Blok:

1. `for i in range(1, …):`
2. `pyt.lompat()`
3. `print(i)`
4. `for i in range(3):`

Isian rumpang (…): `3`, `4`

Jawaban benar:

```python
for i in range(1, 4):
    pyt.lompat()
    print(i)
```

Precompute: 18 susunan dengan indentasi sah, ditambah 318 kombinasi indentasi tidak sah.

| No | Urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1 \[4\], ▸2, ▸3 | 1 | lompat ke batu 1 → bicara "1" → lompat ke batu 2 → bicara "2" → lompat ke batu 3 → bicara "3" | excited | Benar |
| 2 | 1 \[3\], ▸2, ▸3 … | 2 | lompat ke batu 1 → bicara "1" → lompat ke batu 2 → bicara "2" | surprised | Salah |
| 3 | 1 \[3\], ▸3, 2 … | 2 | bicara "1" → bicara "2" → lompat ke batu 1 | surprised | Salah |
| 4 | 1 \[4\], ▸3, 2 … | 2 | bicara "1" → bicara "2" → bicara "3" → lompat ke batu 1 | surprised | Salah |
| 5 | 2, 4, ▸3 … | 2 | lompat ke batu 1 → bicara "0" → bicara "1" → bicara "2" | surprised | Salah |
| 6 | 4, ▸2, ▸3 … | 2 | lompat ke batu 1 → bicara "0" → lompat ke batu 2 → bicara "1" → lompat ke batu 3 → bicara "2" | surprised | Salah |
| 7 | 1 \[3\], ▸2, 3 | 1 | lompat ke batu 1 → lompat ke batu 2 → bicara "2" | surprised | Salah |
| 8 | 1 \[4\], ▸2, 3 | 1 | lompat ke batu 1 → lompat ke batu 2 → lompat ke batu 3 → bicara "3" | surprised | Salah |
| 9 | 1 \[4\], ▸3, ▸2 | 1 | bicara "1" → lompat ke batu 1 → bicara "2" → lompat ke batu 2 → bicara "3" → lompat ke batu 3 | surprised | Salah |
| 10 | 4, ▸2, 3 | 1 | lompat ke batu 1 → lompat ke batu 2 → lompat ke batu 3 → bicara "2" | surprised | Salah |
| 11 | 3, 1 \[3\], ▸2 … | 3 | berhenti (NameError) | bingung | Galat |
| 12 | indentasi tidak sah | 318 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Bicara: mulut bergerak bersama balon ucapan.
- Gerak: lompat dari tepi ke batu 1.
- Gerak: lompat dari batu 1 ke batu 2.
- Gerak: lompat dari batu 2 ke batu 3.

## Level 9 · Menghitung Pohon

Adegan: Pyt berjalan melewati tiga pohon sambil menghitung, lalu menyapa Kai.

Blok:

1. `jumlah = 0`, tersedia dua buah (yang kedua jadi pengecoh bila ditaruh di dalam perulangan)
2. `for i in range(…):`
3. `pyt.jalan()`
4. `jumlah = jumlah + 1`
5. `print(jumlah)`
6. `pyt.sapa()`

Isian rumpang (…): `2`, `3`, `4`

Jawaban benar:

```python
jumlah = 0
for i in range(3):
    pyt.jalan()
    jumlah = jumlah + 1
print(jumlah)
pyt.sapa()
```

Precompute: 16.560 susunan dengan indentasi sah, ditambah 421.200 kombinasi indentasi tidak sah. Jumlahnya besar karena 6 dari 7 blok dipakai, jadi tabel di bawah dikelompokkan menurut yang terlihat di adegan.

| No | Contoh urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, 2 \[3\], ▸3, ▸4, 5, 6 … | 2 | jalan ke pohon 1 → jalan ke pohon 2 → jalan ke pohon 3 (Kai) → bicara "3" → sapa Kai | excited | Benar |
| 2 | 1, 2 \[2\], ▸4, 3, 6, 1 … | 3.780 | jalan ke pohon 1 → sapa, tidak ada siapa-siapa | surprised | Salah |
| 3 | 1, 2 \[2\], ▸4, 6, 1, 5 … | 1.350 | sapa, tidak ada siapa-siapa → bicara "0" | surprised | Salah |
| 4 | 1, 2 \[2\], ▸3, 4, 6, 1 … | 1.050 | jalan ke pohon 1 → jalan ke pohon 2 → sapa, tidak ada siapa-siapa | surprised | Salah |
| 5 | 1, 2 \[3\], ▸3, 4, 6, 1 … | 2.098 | jalan sampai pohon 3 (Kai) dan menyapa Kai, tapi hitungan tidak disebut atau disebut di tempat yang salah | surprised | Salah |
| 6 | 2 \[2\], ▸4, 1, 3, 5, 6 … | 6.624 | berhenti (NameError) | bingung | Galat |
| 7 | 2 \[2\], ▸3, ▸4, 1, 5, 6 … | 1.512 | jalan ke pohon 1 → berhenti (NameError) | bingung | Galat |
| 8 | 2 \[2\], ▸3, 4, 1, 5, 6 … | 48 | jalan ke pohon 1 → jalan ke pohon 2 → berhenti (NameError) | bingung | Galat |
| 9 | 2 \[3\], ▸3, 4, 1, 5, 6 … | 96 | jalan sampai pohon 3 (Kai), kadang sempat menyapa Kai → berhenti (NameError) | bingung | Galat |
| 10 | indentasi tidak sah | 421.200 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Bicara: mulut bergerak bersama balon ucapan.
- Gerak: jalan dari awal ke pohon 1.
- Gerak: jalan dari pohon 1 ke pohon 2.
- Gerak: jalan dari pohon 2 ke pohon 3 (Kai).
- Gerak: sapa Kai di pohon 3, dan versi singkat "sapa Kai lagi" bila disapa lebih dari sekali.
- Gerak: sapa, tidak ada siapa-siapa, dipakai di awal, pohon 1, dan pohon 2.
- Gerak: jalan di tempat (mentok) di pohon 3.

## Level 10 · Belajar Terbang

Adegan: Pyt mengepak sampai tinggi 3, lalu hinggap di langkan.

Blok:

1. `tinggi = 0`
2. `while tinggi … 3:`
3. `pyt.kepak()`
4. `tinggi = tinggi + 1`
5. `pyt.hinggap()`
6. `if tinggi < 3:`
7. `tinggi = tinggi - 1`

Isian rumpang (…): `<`, `<=`

Jawaban benar:

```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
pyt.hinggap()
```

Precompute: 4.920 susunan dengan indentasi sah, ditambah 133.320 kombinasi indentasi tidak sah. Tinggi maksimum di adegan adalah 4, di atasnya Pyt hanya mengepak di tempat.

| No | Contoh urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, 2 \[<\], ▸3, ▸4, 5 … | 2 | kepak naik ke tinggi 1 → tinggi 2 → tinggi 3 → hinggap di langkan | excited | Benar |
| 2 | 1, 2 \[<\], ▸4, 3, 5 … | 236 | kepak naik ke tinggi 1 → hinggap gagal, terpental dari tebing | surprised | Salah |
| 3 | 1, 2 \[<\], ▸4, 5, 7 … | 76 | hinggap di tempat, masih di tanah | surprised | Salah |
| 4 | 1, 2 \[<=\], ▸3, ▸4, 7 … | 12 | kepak naik sampai tinggi 4, melewati langkan | surprised | Salah |
| 5 | 1, 5, 2 \[<\], ▸3, ▸4 … | 9 | hinggap di tempat → kepak naik sampai tinggi 3, tidak hinggap | surprised | Salah |
| 6 | 1, 2 \[<\], ▸3, ▸4, ▸5 … | 9 | kepak naik ke tinggi 1 → terpental → tinggi 2 → terpental → tinggi 3 → hinggap di langkan | surprised | Salah |
| 7 | 2 \[<\], ▸1, 3, 4, 5 … | 3.792 | berhenti (NameError) | bingung | Galat |
| 8 | 3, 2 \[<\], ▸1, 4, 5 … | 488 | kepak naik ke tinggi 1 → berhenti (NameError) | bingung | Galat |
| 9 | 1, 2 \[<\], ▸3, 4, 5 … | 88 | kepak naik sampai tinggi 4 → kepak di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 10 | 1, 2 \[<\], ▸4, ▸5, ▸7 … | 114 | hinggap di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 11 | 1, 3, 2 \[<\], ▸5, 4 … | 66 | kepak naik ke tinggi 1 → terpental dari tebing terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 12 | 1, 2 \[<\], ▸3, ▸5, 4 … | 28 | kepak dan terpental sampai hinggap di langkan → kepak di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 13 | indentasi tidak sah | 133.320 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Gerak: kepak naik tinggi 0 ke 1, 1 ke 2, 2 ke 3, dan 3 ke 4.
- Gerak: kepak di tempat, di tinggi 4 dan di langkan.
- Gerak: hinggap di langkan dari tinggi 3.
- Gerak: hinggap gagal, terpental dari tebing, di tinggi 1 dan 2.
- Gerak: hinggap gagal, kelewatan di tinggi 4 (di atas langkan).
- Gerak: hinggap di tempat, masih di tanah (tinggi 0).

## Level 11 · Tenaga Sayap

Adegan: Tenaga Pyt 3 dan berkurang setiap kepakan. Pyt harus sampai di langkan atas.

Blok:

1. `tenaga = …`
2. `while tenaga > 0:`
3. `pyt.kepak()`
4. `tenaga = tenaga - 1`
5. `pyt.hinggap()`
6. `tenaga = tenaga + 1`

Isian rumpang (…): `2`, `3`, `4`

Jawaban benar:

```python
tenaga = 3
while tenaga > 0:
    pyt.kepak()
    tenaga = tenaga - 1
pyt.hinggap()
```

Precompute: 3.480 susunan dengan indentasi sah, ditambah 57.960 kombinasi indentasi tidak sah.

| No | Contoh urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1 \[3\], 2, ▸3, ▸4, 5 … | 2 | kepak naik ke tinggi 1 → tinggi 2 → tinggi 3 → hinggap di langkan atas | excited | Benar |
| 2 | 1 \[2\], 2, ▸4, 3, 5 … | 198 | kepak naik ke tinggi 1 → hinggap gagal, terpental dari tebing | surprised | Salah |
| 3 | 1 \[2\], 2, ▸4, 5, 6 … | 36 | hinggap di tempat, masih di langkan bawah | surprised | Salah |
| 4 | 1 \[3\], 2, ▸3, ▸4, 6 … | 11 | kepak naik sampai tinggi 3, tidak hinggap | surprised | Salah |
| 5 | 1 \[4\], 2, ▸3, ▸4, 6 … | 12 | kepak naik sampai tinggi 4, melewati langkan | surprised | Salah |
| 6 | 1 \[2\], 5, 2, ▸3, ▸4 … | 14 | hinggap di tempat → kepak naik sampai tinggi 2 | surprised | Salah |
| 7 | 1 \[3\], 2, ▸3, ▸4, ▸5 … | 9 | kepak naik ke tinggi 1 → terpental → tinggi 2 → terpental → tinggi 3 → hinggap di langkan atas | surprised | Salah |
| 8 | 2, ▸1 \[2\], 3, 4, 5 … | 2.412 | berhenti (NameError) | bingung | Galat |
| 9 | 3, 2, ▸1 \[2\], 4, 5 … | 396 | kepak naik ke tinggi 1 → berhenti (NameError) | bingung | Galat |
| 10 | 1 \[2\], 2, ▸3, 4, 5 … | 114 | kepak naik sampai tinggi 4 → kepak di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 11 | 1 \[2\], 2, ▸4, ▸5, ▸6 … | 141 | hinggap di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 12 | 1 \[2\], 3, 2, ▸5, 4 … | 93 | kepak naik ke tinggi 1 → terpental dari tebing terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 13 | 1 \[2\], 2, ▸3, ▸5, 4 … | 42 | kepak dan terpental sampai hinggap di langkan atas → kepak di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 14 | indentasi tidak sah | 57.960 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Gerak: semua gerak Level 10 dipakai ulang, dengan latar langkan bawah dan langkan atas.
- Tambahan di layar: meter tenaga yang berkurang setiap kepakan (dari Compose, mengikuti nilai variabel `tenaga`).

## Level 12 · Rin di Tebing

Adegan: Pyt terbang ke puncak dan menyapa Rin di tinggi 2 dalam perjalanan.

Blok:

1. `tinggi = 0`
2. `while tinggi < 3:`
3. `pyt.kepak()`
4. `tinggi = tinggi + 1`
5. `if tinggi … 2:`
6. `pyt.sapa()`
7. `pyt.hinggap()`
8. `if tinggi = 2:`

Isian rumpang (…): `==`, `>=`

Jawaban benar:

```python
tinggi = 0
while tinggi < 3:
    pyt.kepak()
    tinggi = tinggi + 1
    if tinggi == 2:
        pyt.sapa()
pyt.hinggap()
```

Precompute: 257.040 susunan dengan indentasi sah, ditambah 165.080.160 kombinasi indentasi tidak sah. Ini terlalu banyak untuk disimpan per susunan, jadi aplikasi cukup menyimpan hasil per kelompok di bawah dan menjalankan pelacak saat itu juga untuk susunan pemain.

| No | Contoh urutan blok | Jumlah | Yang terjadi di adegan | Ekspresi akhir | Hasil |
| --- | --- | --- | --- | --- | --- |
| 1 | 1, 2, ▸3, ▸4, ▸5 \[==\], ▸▸6, 7 … | 6 | kepak naik ke tinggi 1 → tinggi 2 (depan Rin) → sapa Rin → tinggi 3 → hinggap di puncak | excited | Benar |
| 2 | 1, 2, ▸4, 5 \[==\], ▸3, ▸6, ▸7 … | 1.688 | Pyt tidak bergerak | surprised | Salah |
| 3 | 1, 2, ▸4, 3, 5 \[==\], ▸6, ▸7 … | 1.616 | kepak naik ke tinggi 1 | surprised | Salah |
| 4 | 1, 5 \[==\], ▸6, 7, 2, ▸3, ▸4 … | 206 | hinggap di tempat → kepak naik sampai tinggi 3, Rin terlewat | surprised | Salah |
| 5 | 1, 2, ▸3, ▸4, ▸7, ▸5 \[==\], ▸▸6 … | 108 | kepak dan terpental bergantian → sapa Rin → tinggi 3 → hinggap di puncak | surprised | Salah |
| 6 | 1, 6, 2, ▸4, ▸7, ▸5 \[>=\], ▸▸3 … | 72 | sapa, tidak ada siapa-siapa → hinggap di tempat ×2 → kepak ke tinggi 1 → terpental → kepak ke tinggi 2 | surprised | Salah |
| 7 | 2, ▸1, 3, 4, 5 \[==\], ▸6, 7 … | 38.688 | berhenti (NameError) | bingung | Galat |
| 8 | 3, 2, ▸1, 4, 5 \[==\], ▸6, 7 … | 5.160 | kepak naik ke tinggi 1 → berhenti (NameError) | bingung | Galat |
| 9 | 1, 2, ▸5 \[==\], ▸▸3, 4, 6, 7 … | 1.280 | Pyt tidak bergerak → dihentikan aplikasi | bingung | Tidak berhenti |
| 10 | 1, 2, ▸3, 4, 5 \[==\], ▸6, 7 … | 668 | kepak naik sampai tinggi 4 → kepak di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 11 | 1, 3, 2, ▸5 \[==\], ▸▸4, ▸6, 7 … | 680 | kepak naik ke tinggi 1 → sapa, tidak ada siapa-siapa terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 12 | 1, 2, ▸3, ▸5 \[==\], ▸▸4, ▸▸6, ▸7 … | 192 | kepak dan terpental sampai hinggap di puncak → kepak di tempat terus → dihentikan aplikasi | bingung | Tidak berhenti |
| 13 | 1, 2, ▸5 \[==\], ▸▸4, ▸6, ▸7, ▸3 … | 36 | sapa kosong, hinggap di tempat, kepak, terpental, sapa Rin, berulang → dihentikan aplikasi | bingung | Tidak berhenti |
| 14 | 1, 2, ▸3, 4, 5 \[==\], ▸8, ▸▸6 … | 206.640 | Pyt tidak bergerak, kode ditolak (SyntaxError) | bingung | Galat sebelum berjalan |
| 15 | indentasi tidak sah | 165.080.160 | Pyt tidak bergerak, kode ditolak (IndentationError) | bingung | Galat sebelum berjalan |

Animasi yang dibutuhkan:

- Ekspresi: neutral, excited, surprised, bingung.
- Gerak: kepak naik tinggi 0 ke 1, 1 ke 2 (depan Rin), 2 ke 3, dan 3 ke 4.
- Gerak: kepak di tempat, di tinggi 4 dan di puncak.
- Gerak: hinggap di puncak dari tinggi 3.
- Gerak: hinggap gagal, terpental dari tebing, di tinggi 1 dan 2.
- Gerak: hinggap di tempat, di tanah dan di puncak.
- Gerak: sapa Rin di tinggi 2 (Rin berada di langkan kecil di sisi tebing).
- Gerak: sapa, tidak ada siapa-siapa, dipakai di tinggi 0, 1, 3, 4, dan puncak.

## Rekap animasi lintas level

| Kelompok | Animasi | Dipakai di level |
| --- | --- | --- |
| Ekspresi | neutral, excited, surprised, bingung | 1–12 |
| Bicara | mulut bergerak bersama balon ucapan | 1–3, 7–9 |
| Jalan | jalan, belok kiri, belok kanan, mentok di tempat | 3–6, 9 |
| Lompat | lompat antar batu, lompat ke darat setelah tepi | 7–8 |
| Terbang | kepak naik, kepak di tempat, hinggap, terpental, kelewatan | 10–12 |
| Sapa | sapa saudara, sapa tanpa ada yang disapa | 9, 12 |
