# 05 · Level, jejak, dan peragaan

## Alur data

1. `data/spec/Lxx.json` ditulis manusia: misi, blok, pengecoh, target, petunjuk, aturan umpan balik.
2. `tools/precompute/precompute.py` membangkitkan semua susunan, menjalankannya dengan `pelacak.py`, lalu menulis `data/generated/Lxx.jejak.json`.
3. Backend mengimpor keduanya. Aplikasi mengunduhnya sekali per level dan menyimpannya di Room. Untuk L01 dan L02, salinan juga dibundel di `assets/levels/`.

Data level fase 1:

| Level | Susunan | Jejak berbeda | Benar |
| --- | --- | --- | --- |
| L01 Menetas | 6 | 5 | 1 |
| L02 Suara Pertama | 12 | 7 | 1 |

## Spesifikasi level (`data/spec`)

```jsonc
{
  "id": "L01", "bab": 1, "urutan": 1, "judul": "Menetas", "konsep": "Variabel dan print",
  "adeganPembuka": [{"pembicara": "Narator", "teks": "..."}],
  "adeganPenutup": [{"pembicara": "Pyt", "teks": "..."}],
  "puzzle": [{
    "id": "L01-P1",
    "misi": {"judul": "...", "teks": "...", "perintahBaru": [{"kode": "...", "arti": "..."}]},
    "instruksi": "teks kecil di atas area susun",
    "jumlahBaris": 2,
    "indentMaksimal": 0,
    "blok": [{"id": "b1", "kode": "nama = \"Pyt\"", "indent": 0}],
    "pengecoh": [{"id": "d1", "kode": "print(\"nama\")", "miskonsepsi": "M-01"}],
    "ketergantungan": [["b1", "b2"]],
    "target": {"keluaran": ["Pyt"]},            // atau "aksi": [...]
    "petunjuk": ["arah umum", "langkah bernomor", "contoh serupa"],
    "umpanBalik": [{
      "cocok": {"hasil": "SALAH", "keluaranMemuat": "nama"},
      "ekspresi": "surprised",
      "ucapan": "balon Pyt di akhir",
      "judul": "judul lembar hasil, boleh memuat {baris}",
      "isi": "penjelasan",
      "kesalahan": "label untuk ringkasan (opsional)"
    }]
  }]
}
```

Catatan field:

- `blok[].kunci`: opsional. Blok kembar (teks sama) memakai kunci yang sama agar susunan yang hanya menukar dua blok kembar dianggap sama. Contoh: `b4` di L02 berkunci `b2`.
- `blok[].rumpang`: dipakai mulai L05. Bentuknya `{"pilihan": ["2","3","4"], "jawaban": "3"}`, dan kode memuat `__`. Di layar, rumpang tampil sebagai kotak "?" yang diketuk untuk memilih isian. Tombol Jalankan baru aktif bila semua rumpang di baris sudah dipilih.
- `kodeAwal`: opsional, daftar baris tetap dari lingkungan yang dijalankan sebelum susunan (mis. `["angka = 7"]` di L06). Baris ini tampil tanpa nomor dan tidak bisa dipindah. Nomor baris di jejak tetap dihitung dari baris susunan. Peristiwa dari baris tetap tercatat di baris 0.
- `target`: `keluaran` (daftar teks print), `aksi` (daftar perintah Pyt), atau `urutan` (gerak dan ucapan dalam satu urutan, mis. `["bicara:Halo, aku Pyt", "aksi:jalan"]`). `urutan` dipakai bila urutan antara gerak dan ucapan ikut dinilai.
- `umpanBalik[].cocok`: kriteria `hasil`, `galat`, `keluaran`, `keluaranMemuat`, `aksi` (daftar perintah persis), `aksiMemuat`, dan `urutan`. Aturan dengan `galat: "IndentationError"` juga dipakai aplikasi untuk indentasi yang ditolak lokal (lihat §Kunci susunan).
- `umpanBalik`: aturan pertama yang cocok dipakai. Precompute sudah menyimpan indeks aturannya di setiap jejak, jadi aplikasi tidak perlu mencocokkan ulang.
- `{baris}` di `judul` atau `isi` diganti dengan `barisPenyebab` dari jejak.
- Bagian kode di dalam `isi`, `petunjuk`, dan `kesalahan` ditandai eksplisit dengan backtick di data, mis. "`nama` dipakai sebelum diisi (`NameError`)", lalu ditampilkan dengan font mono (`pecahTeksBerkode`). Diputuskan di M0: deteksi token dari blok tidak cukup karena `NameError` tidak ada di blok mana pun. Petunjuk tingkat 3 seluruhnya kode, jadi tidak perlu backtick.

## Jejak (`data/generated`)

```jsonc
{
  "level": "L01",
  "puzzle": {
    "L01-P1": {
      "susunan": {"b1:0|b2:0": "j1", "b1:0|d1:0": "j2"},
      "jejak": {
        "j1": {
          "hasil": "BENAR",                 // BENAR | SALAH | GALAT | GALAT_AWAL | BATAS_LANGKAH
          "peristiwa": [
            {"jenis": "BARIS", "baris": 1, "nilai": null},
            {"jenis": "PE-02", "baris": 1, "nilai": "nama='Pyt'"},
            {"jenis": "BARIS", "baris": 2, "nilai": null},
            {"jenis": "PE-04", "baris": 2, "nilai": "Pyt"}
          ],
          "keluaran": ["Pyt"],
          "galat": null, "barisGalat": null,
          "barisPenyebab": null,
          "umpanBalik": 0
        }
      },
      "statistik": {"susunan": 6, "jejakBerbeda": 5, "susunanBenar": 1, "indentasiTidakSah": 0}
    }
  }
}
```

### Kunci susunan

Per baris: `<kunci blok>:<indent>` ditambah `:<token>` bila blok punya rumpang. Baris digabung dengan `|`, berurutan dari atas. Kunci blok = `kunci` bila ada, selain itu `id`. Implementasi Kotlin harus menghasilkan string yang sama persis dengan `precompute.py`. Uji dengan semua kunci di berkas jejak.

Kalau kunci tidak ditemukan di tabel:

1. Indentasi tidak sah (mulai level 4): validasi lokal, hasil `GALAT_AWAL` dengan `IndentationError` dan baris pertama yang salah. Umpan baliknya aturan pertama yang `cocok.galat`-nya `IndentationError`. Aturan strukturalnya (sama persis di `precompute.py` `indentasi_sah` dan Kotlin `ValidasiIndentasi`):
   - baris 1 rata kiri;
   - baris sesudah baris berakhiran `:` bergeser tepat satu langkah dari baris itu;
   - baris lain tidak boleh bergeser lebih jauh dari baris sebelumnya;
   - baris terakhir tidak boleh berakhiran `:`.

   Precompute tidak menyimpan susunan yang melanggar aturan ini, tetapi menghitungnya di `statistik.indentasiTidakSah`. Precompute berhenti dengan galat bila ada susunan yang lolos aturan ini tetapi tetap ditolak Python karena indentasi. Unit test memastikan aturan Kotlin menerima tepat kunci yang ada di tabel dan menolak sejumlah `indentasiTidakSah`.
2. Selain itu: bug data. Catat galat, tampilkan pesan umum, jangan crash.

### Peristiwa

| Jenis | Arti | Nilai |
| --- | --- | --- |
| BARIS | Baris akan dijalankan | – |
| PE-01 | Perintah karakter | `jalan`, `lompat`, dst. |
| PE-02 | Variabel baru | `nama='Pyt'` (repr Python) |
| PE-03 | Nilai variabel berubah | `suara='raung'` |
| PE-04 | Keluaran print | teks |
| PE-09 | Galat saat berjalan | `NameError`, `TypeError`, … |
| PE-10 | Galat sebelum berjalan | `SyntaxError`, `IndentationError` |
| PE-11 | Batas langkah (perulangan tanpa akhir) | – |

Perhatikan urutannya. PE-02 dan PE-03 dicatat setelah baris penugasan selesai, dengan `baris` milik penugasan itu. PE-04 dicatat dengan `baris` milik baris print.

## Dari jejak ke langkah peragaan

Use case `SusunLangkahPeragaan` mengubah peristiwa menjadi daftar `Langkah` yang diputar `PemutarPeragaan` satu per satu.

| Peristiwa | Langkah | Tampilan | Rive |
| --- | --- | --- | --- |
| BARIS n | `Sorot(n)` | Baris n berstatus "berjalan", baris sebelumnya kembali biasa | – |
| PE-02 / PE-03 | `Nilai(n, nama, teks)` | Chip `nama = Pyt` di kanan baris n. Ubah repr Python menjadi teks tampilan: `'Pyt'` → `Pyt` | – (tidak ada peti) |
| PE-04 | `Bicara(teks)` | Balon ucapan berisi teks | `bicara` aktif selama balon tampil [cek] |
| PE-01 | `Aksi(perintah)` | – | aksi Rive, tunggu event selesai |
| PE-09 | `Berhenti(n, galat)` | Baris n berstatus "berhenti", baris sesudahnya redup | – |
| PE-10 | `DitolakSebelumJalan(n, galat)` | Baris n "berhenti", tanpa peragaan | – |
| PE-11 | `TidakBerhenti` | Hanya putaran awal yang diputar [tentukan jumlahnya] | – |

Setelah langkah terakhir: set ekspresi dari `umpanBalik.ekspresi`, tampilkan `umpanBalik.ucapan` di balon, tandai `barisPenyebab` (Salah: "penyebab", Galat: "berhenti"), lalu munculkan lembar hasil.

Durasi cadangan (dipakai bila Rive tidak mengirim event), simpan di `DurasiPeragaan` [tentukan setelah dicoba di perangkat]: sorot baris ±500 ms, balon ±1200 ms, jeda sebelum lembar hasil ±600 ms. Sediakan tombol lewati peragaan [tentukan apakah perlu].

## Contoh lengkap L01

| Susunan | Hasil | Yang terlihat | Penyebab | Ekspresi akhir |
| --- | --- | --- | --- | --- |
| `nama = "Pyt"` / `print(nama)` | Benar | sorot 1, chip `nama = Pyt`, sorot 2, balon "Pyt" | – | excited, balon "Namaku Pyt!" |
| `nama = "Pyt"` / `print("nama")` | Salah | sorot 1, chip, sorot 2, balon "nama" | baris 2 | surprised |
| `print("nama")` / `nama = "Pyt"` | Salah | sorot 1, balon "nama", sorot 2, chip | baris 1 | surprised |
| `print(nama)` / `nama = "Pyt"` | Galat | sorot 1, berhenti | baris 1 | confused |
| `print(nama)` / `print("nama")` | Galat | sorot 1, berhenti | baris 1 | confused |
| `print("nama")` / `print(nama)` | Galat | sorot 1, balon "nama", sorot 2, berhenti | baris 2 | confused |

L02 punya 12 susunan. Lihat `data/generated/L02.jejak.json`.

## Petunjuk

Tiga tingkat dari `puzzle.petunjuk` (format diputuskan pemilik proyek 2026-12-02):

1. **Arah umum**: satu kalimat pendek tentang apa yang harus terjadi atau konsepnya.
2. **Langkah**: 2–3 butir bernomor, satu butir per baris (`1. …
2. …`). Mengarahkan tanpa menyebut pilihan kunci (mis. tanda `==` atau angka `range`) secara langsung.
3. **Contoh serupa**: kode dengan pola yang sama tetapi nama dan nilai berbeda, **bukan jawaban**. Harus Python yang sah dan bisa dijalankan. Aplikasi menambahkan keterangan "Polanya sama dengan soalmu, tapi nama dan isinya berbeda."

Tingkat berikutnya baru bisa dibuka setelah tingkat sebelumnya. Tingkat yang sudah terbuka tetap terbuka selama puzzle itu. Catat jumlah tingkat yang dibuka di data percobaan.

## Ringkasan level

- Jumlah soal: jumlah puzzle di level.
- Percobaan: jumlah Jalankan di level ini.
- Kesalahan diatasi: label `kesalahan` unik dari umpan balik yang muncul sebelum puzzle itu akhirnya benar.
- Yang dipelajari: `misi.perintahBaru` dari semua puzzle, ditambah `konsep` level.
- Judul: "Level n selesai!" dengan subjudul dari `adeganPenutup` [tentukan].
