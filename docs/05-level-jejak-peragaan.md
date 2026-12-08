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
  "adeganPembuka": [{"pembicara": "Narator", "teks": "..."}, {"pembicara": "Pyt", "teks": "..."}],  // kalimat Pyt terakhir = balon di Pembuka level (M8)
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

### Gaya teks (2026-12-07)

Semua teks dari data level (adegan, misi, petunjuk, umpan balik, soal, kartu kamus) mengikuti aturan ini:

- **Suara Pyt:** Pyt bicara sebagai "aku" kepada pemain ("kamu"), hangat dan santai, seperti teman. Narator memakai "Pyt" sebagai orang ketiga. `bingkai`, `ucapan`, dan baris `Pyt` di adegan selalu suara Pyt.
- **Pendek:** `ucapan` dan `bingkai` maksimal sekitar 60 karakter dan satu ide. `isi` umpan balik paling banyak dua kalimat: apa yang terjadi, lalu cara membetulkannya.
- **Kata sehari-hari dulu:** istilah Python dipakai seperlunya dan selalu dengan arti sehari-harinya, mis. "syarat" untuk kondisi, "geser ke kanan" untuk indentasi, "putaran" untuk iterasi, "isi" untuk nilai variabel. Hindari "bernilai", "cabang", "menjorok", dan kalimat pasif yang panjang.
- **Kode dalam backtick:** nama variabel, potongan kode, `True`/`False`, dan nama galat (`NameError`) selalu di dalam backtick. Teks biasa tidak memakai markdown lain.
- **Tidak berulang:** kalimat yang sama persis tidak dipakai di banyak level (mis. penutup "Bantu aku berlatih dulu, ya!").
- **Tujuan selalu tertulis:** soal yang meminta pemain menemukan kesalahan menyebut hasil yang seharusnya.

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
          "peristiwa": [1, ["PE-02", 1, "nama='Pyt'"], 2, ["PE-04", 2, "Pyt"]],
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

   Precompute tidak menyimpan susunan yang melanggar aturan ini, tetapi menghitungnya di `statistik.indentasiTidakSah`. Precompute berhenti dengan galat bila ada susunan yang lolos aturan ini tetapi tetap ditolak Python karena indentasi. Unit test memastikan aturan Kotlin menerima tepat kunci yang ada di tabel dan menolak sejumlah `indentasiTidakSah`. Precompute hanya membangkitkan indentasi yang sah dan menghitung sisanya (L12 punya 165 juta kombinasi tidak sah). Untuk L12, test memeriksa sampel kelompok susunan.
2. Blok `sintaksSalah` (K22, pengecoh `if tinggi = 2:` di L12): susunan berindentasi sah yang memakainya tidak disimpan, tetapi dihitung di `statistik.sintaksSalah`. Aplikasi menilainya lokal: `GALAT_AWAL` dengan `SyntaxError` di baris blok itu, memakai aturan pertama yang `cocok.galat`-nya `SyntaxError`. Precompute memastikan Python memang menolaknya dengan SyntaxError tepat di baris itu.
3. Selain itu: bug data. Catat galat, tampilkan pesan umum, jangan crash.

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

Di berkas jejak, peristiwa ditulis ringkas (M9, agar L09–L12 tidak membengkak): BARIS cukup nomor barisnya (`3`), peristiwa lain `[kode, baris, nilai]` dengan `nilai` dihilangkan bila kosong (`["PE-11", 4]`). Berkas ditulis tanpa indentasi.

Perulangan tanpa akhir (`BATAS_LANGKAH`): precompute hanya menyimpan peristiwa sampai 5 putaran (`PUTARAN_DISIMPAN`, putaran baru = BARIS yang nomornya ≤ BARIS sebelumnya), lalu PE-11. Aplikasi memeragakan 3 putaran (`PUTARAN_TIDAK_BERHENTI`).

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

## Soal latihan

Fase 2 (docs/08 M7). Satu level berisi 7 soal di array `soal` pada `data/spec/Lxx.json`: S1–S6 soal latihan, S7 misi (puzzle di atas). Isi dan urutannya mengikuti `docs/Susunan_Soal_12_Level.md`. Format datanya memakai camelCase dan `jenis`, sama dengan spec, bukan usulan `tipe`/`umpan_balik` di dokumen itu.

```jsonc
"soal": [
  {"id": "L01-S1", "jenis": "tebak_output", "konsep": "print",
   "kode": "print(\"Halo\")", "pilihan": ["Halo", "\"Halo\"", "print Halo", "Galat"], "jawaban": 0,
   "umpanBalik": "Tanda kutip hanya penanda teks, jadi tidak ikut tampil."},
  {"id": "L01-S7", "jenis": "misi", "puzzle": "L01-P1"}
]
```

Field umum soal latihan: `id` (`Lxx-Sn`, berurutan), `jenis`, `konsep` (§Konsep), `umpanBalik` (satu kalimat, tampil setelah menjawab benar maupun salah), `bingkai` (opsional, kalimat Pyt yang mengaitkan soal dengan cerita, belum diisi), dan `pertanyaan` (opsional, mis. "Agar yang tampil `Pyt`, isi dengan:"; bila kosong aplikasi memakai teks bawaan per jenis). Kode di teks ditandai backtick seperti umpan balik misi.

| Jenis | Field | Jawaban |
| --- | --- | --- |
| `tebak_output` | `kode`, `pilihan`, `jawaban` | indeks pilihan. Keluaran beberapa baris dipisah `\n`. Label khusus: `Galat`, nama galat (`NameError`), `(tidak ada output)`, `Tidak berhenti` |
| `benar_salah` | `pernyataan`, `jawaban` | `true`/`false` |
| `isi_rumpang` | `kode` dengan satu `__`, `pilihan`, `jawaban` | indeks pilihan |
| `lacak_variabel` | `kode`, `tabel` (opsional), `pilihan`, `jawaban` | indeks pilihan (chip, tanpa keyboard). `tabel` = `{jenis, kolom, baris}` dengan tepat satu sel `null` |
| `cari_bug` | `kode`, `barisSalah` (mulai 1; satu baris. Untuk salah urutan: baris yang dijalankan terlalu cepat), `perbaikan` (kode utuh yang sudah benar), `pertanyaan` wajib menyebut hasil yang seharusnya dan jenis kesalahan yang dicari, mis. "dijalankan terlalu cepat", "belum digeser ke dalam `if`" (2026-12-08) | nomor baris |
| `susun_blok` | `jumlahBaris`, `indentMaksimal`, `blok`, `pengecoh`, `target.keluaran` | dinilai lewat jejak precompute, sama dengan misi |
| `misi` | `puzzle` (id puzzle di level itu) | – |

Urutan `pilihan` di data mengikuti Susunan Soal, yang selalu meletakkan kunci di depan. Aplikasi harus mengacak urutan tampilnya (M8).

Field khusus alat verifikasi, diabaikan aplikasi:
- `harapan` (`isi_rumpang`, `cari_bug`): `{keluaran: [...]}`, `{aksi: [...]}`, atau `{variabel: {nama: nilai}}`, yaitu syarat kode yang benar.
- `verifikasi` (`tebak_output`, `lacak_variabel` tanpa tabel): `{urutan: ["aksi:jalan", "bicara:Halo"]}` untuk pilihan berupa kalimat (L03-S5), `{jumlahAksi: n}`, `{ekspresi: "salam"}` (nilai di akhir program), atau `{hitungBaris: n}` (berapa kali baris n berjalan).
- `kalimat` (`tebak_output` dengan `verifikasi.urutan`, 2026-12-07): cara menulis urutan menjadi kalimat pilihan, mis. `{"aksi:jalan": "Pyt berjalan", "bicara": "Pyt berkata {ucapan}", "kosong": "Pyt diam saja"}`. Kunci lain: `ulang` (bawaan `"{teks} {kali} kali"`, langkah sama yang berurutan digabung) dan `gabung` (bawaan `", lalu "`). Huruf pertama dikapitalkan. `verifikasi_soal` memeriksa bahwa kunci jawaban sama dengan kalimat dari urutan hasil eksekusi dan tidak ada pengecoh yang sama. `varian_soal` memakainya untuk menghitung jawaban varian.

Field yang dibaca aplikasi:
- `papan` (opsional, hanya L10, panggung `level 6`, 2026-12-07): isi tiga papan jalan (kiri, tengah, kanan), mis. `["< 5", "> 5", "lainnya"]`. Cabang ke-n kode tingkat atas → papan ke-n: `if/elif angka OP N` → `"OP N"`, `else` → `"lainnya"`, cabang yang tidak ada → `"–"`. `verifikasi_soal` menolak `papan` yang tidak cocok dengan kode, dan `varian_soal` menghitung ulang `papan` setiap varian, jadi angkanya ikut berganti. Soal tanpa `papan` dan misi menampilkan "7" (angka di cerita L10). Aplikasi menulisnya ke properti `papanKiri`, `papanTengah`, `papanKanan` (docs/04).
- `tabel.jenis`: cara menghitung isi tabel. `setelahBaris` (kolom pertama nomor baris), `putaran` (kolom pertama nomor putaran, keadaan saat kepala perulangan diperiksa berikutnya), atau `kondisi` (kolom pertama ekspresi, dinilai di akhir program). Judul kolom lain adalah ekspresi Python.

### Verifikasi

`tools/verifikasi_soal/verifikasi_soal.py` menjalankan kode setiap soal dengan Python dan stub `pyt.*` (batas 1.000 langkah untuk perulangan yang tidak berhenti), lalu gagal dengan pesan per soal bila:
- kunci `tebak_output` tidak sama dengan hasil eksekusi, atau ada pengecoh yang sama;
- kunci `isi_rumpang` tidak memenuhi `harapan`, atau ada pengecoh yang memenuhinya;
- ada sel tabel `lacak_variabel` (termasuk yang sudah terisi) yang berbeda dari hasil eksekusi, kunci tidak sama dengan nilai sel kosong, atau ada pengecoh yang sama;
- kode `cari_bug` tidak salah, `perbaikan` tidak memenuhi `harapan`, perbaikan mengubah baris lain selain `barisSalah` (bila perbaikan hanya menukar baris, `barisSalah` harus satu baris di antara baris yang berpindah), `cari_bug` tanpa `pertanyaan`, atau galat kode asli tidak di `barisSalah`;
- blok `susun_blok` yang disusun sesuai urutan data tidak menghasilkan `target.keluaran`;
- bentuk level salah (bukan 7 soal, id tidak berurutan, misi tidak di S7, konsep tidak dikenal).

### Jejak susun blok latihan

`precompute.py` memproses `susun_blok` dengan kunci susunan dan aturan indentasi yang sama, lalu menulisnya ke kunci `latihan` di berkas jejak. Kunci itu hanya ada bila level punya soal susun blok (L02, L12, L17). Isinya tanpa aturan umpan balik. Sejak 2026-12-06 setiap jejak juga membawa `peristiwa` (bentuk ringkas, perulangan tanpa akhir dipotong seperti puzzle) untuk peragaan soal latihan. `keluaran` tetap dari jejak lengkap:

```jsonc
"latihan": {
  "L02-S5": {
    "susunan": {"b1:0|b2:0|b3:0|b2:0": "j1"},
    "jejak": {"j1": {"hasil": "BENAR", "peristiwa": [1, ["PE-02", 1, "suara='raung'"], 2, ["PE-04", 2, "raung"]],
                     "keluaran": ["raung", "cicit"], "galat": null, "barisGalat": null, "barisPenyebab": null}},
    "statistik": {"susunan": 12, "jejakBerbeda": 7, "susunanBenar": 1, "indentasiTidakSah": 0}
  }
}
```

Susun blok latihan tidak boleh memakai perintah `pyt.*` (precompute berhenti dengan galat).

### Peragaan soal latihan

Setelah soal diperiksa, lembar Benar/Salah menampilkan tombol "Lihat Pyt menjalankannya" (keputusan 2026-12-06: tombol saja, tidak otomatis). Jendela kode menggantikan lembar soal, Pyt memperagakan kode di panggung level asal soal, lalu lembar hasil muncul lagi. Lanjut menghentikan peragaan.

`precompute.py` menulis kunci `peragaanSoal`: id soal → daftar entri per varian (indeks 0 = soal asli di spec, berikutnya dari `<level>.varian.json` bila ada). Soal latihan tidak punya target, jadi `hasil` di sini `SELESAI`, `GALAT`, `GALAT_AWAL`, atau `BATAS_LANGKAH`:

```jsonc
"peragaanSoal": {
  "L07-S6": [{
    "utama":     {"hasil": "GALAT_AWAL", "peristiwa": [["PE-10", 4, "SyntaxError"]], "keluaran": [], "galat": "SyntaxError", "barisGalat": 4},
    "perbaikan": {"hasil": "SELESAI", "peristiwa": [1, ["PE-02", 1, "papan='kiri'"], 2, 3, ["PE-01", 3, "ke_kiri"]], "keluaran": [], "galat": null, "barisGalat": null}
  }]
}
```

| Jenis | Yang diperagakan |
| --- | --- |
| `tebak_output`, `lacak_variabel` | `utama` = `kode` |
| `isi_rumpang` | `perPilihan[i]` = `kode` dengan pilihan ke-i (pilihan pemain yang diperagakan); `utama` = pilihan benar |
| `cari_bug` | `utama` = kode berbug (tombol "Jalankan kode awal"), `perbaikan` = kode yang diperbaiki (tombol "Jalankan perbaikan") |
| `susun_blok` | jejak susunan pemain dari `latihan`; susunan yang ditolak aturan indentasi tidak diperagakan |
| `benar_salah` | tidak ada (tanpa kode) |

Gerak di soal latihan (2026-12-07): `print` yang isinya nama aksi diganti method `pyt.*` dan pertanyaannya menjadi "Apa yang dilakukan Pyt?"; `print` nilai hitungan tetap, dengan method ditambahkan di sampingnya. Method baru di sebuah level hanya dipakai di S5–S6 level itu. Jumlah putaran dibatasi kemampuan panggung (mis. `lompat` maksimal 4). `susun_blok` latihan tetap tanpa `pyt.*`, karena dinilai hanya dari `target.keluaran`.

Ekspresi akhir Pyt: `confused` bila kode galat atau tidak berhenti, `excited` bila jawaban benar atau kode perbaikan, selain itu `surprised` (termasuk kode berbug cari bug). Tidak ada ucapan akhir; balon terakhir (keluaran) dibiarkan. Aksi `pyt.*` memakai input panggung level asal (`RiveKontrak.inputAksi` / adegan `Scene`); perintah tanpa animasi tetap diperagakan dengan durasi cadangan.

### Varian soal

Soal berkode boleh punya field `templat`. `tools/varian_soal/varian_soal.py` membuat varian darinya secara offline, dan aplikasi tidak pernah membuat soal sendiri. Varian dipakai saat level yang sudah selesai diulang, di Review, dan di Tantangan Harian; main pertama selalu memakai soal asli (keputusan 2026-12-06). Semua soal berkode di L01–L20 bertemplat (98 dari 120 soal latihan, masing-masing 3 varian; benar/salah dan susun blok tidak bervarian), kecuali L05-S5 dan L20-S5 (pilihan hanya True/False). Sejak 2026-12-07 `tebak_output` dengan `verifikasi.urutan` bervarian bila punya `kalimat`: jawaban varian = kalimat dari urutan hasil eksekusi, dan `verifikasi.urutan` varian ditulis dari eksekusi itu.

```jsonc
"templat": {
  "param": [{"n": 4, "n1": 3}, {"n": 5, "n1": 4}, {"n": 6, "n1": 5}],    // set nilai eksplisit, tanpa eval
  "kode": "for i in range({n}):
    print(\"lompat\")",
  "pengecoh": [{"kode": "print(\"lompat\")"}, {"kode": "for i in range({n1}):
    print(\"lompat\")"}],
  "teks": {"umpanBalik": "`range({n})` membuat isi perulangan berjalan {n} kali."}
}
```

| Field | Dipakai | Isi |
| --- | --- | --- |
| `param` | semua | Daftar set nilai. `{nama}` di semua teks templat diganti nilainya; kurung kurawal lain dibiarkan. |
| `kode` | semua | Kode soal. Jawaban dihitung dengan menjalankannya. |
| `pengecoh` | tebak_output, lacak_variabel | Pilihan salah: `{"kode": ...}` (keluaran kode yang mewakili miskonsepsi) atau `{"teks": ...}`. |
| `pilihan` | isi_rumpang | Token per pilihan, indeks 0 = jawaban. `harapan` dihitung dari pilihan 0 dengan kunci yang sama seperti soal asli. |
| `perbaikan` | cari_bug | Kode yang diperbaiki. `harapan` dihitung darinya; `barisSalah` dari baris yang berubah. Bila perbaikan hanya menukar urutan baris (mis. L18-S5), `barisSalah` satu baris yang ikut berpindah, yaitu yang dijalankan terlalu cepat. |
| `tabel` | lacak_variabel | `{"jenis", "kolom", "baris": [[kolom pertama]], "kosong": [baris, kolom]}`. Semua sel dihitung, lalu satu dikosongkan. |
| `teks` | semua | Field teks yang ikut berubah (`bingkai`, `pertanyaan`, `umpanBalik`). |

`benar_salah` dan `susun_blok` tidak bervarian. Varian ditolak bila pilihannya kembar, sama dengan soal asli atau varian lain, atau tidak lolos `verifikasi_soal` untuk jenisnya. Skrip gagal bila satu soal menghasilkan kurang dari 3 varian sah.

Keluaran `data/generated/<level>.varian.json` berisi soal utuh (bentuk sama dengan spec, tanpa `templat`) ditambah nomor `varian` mulai 1. Soal asli adalah varian 0:

```jsonc
{"level": "L12", "soal": {"L12-S1": [{"id": "L12-S1", "jenis": "tebak_output", "kode": "for i in range(2):
    print(i)",
                                      "pilihan": ["0
1", "1
2", "0
1
2"], "jawaban": 0, "varian": 1, ...}, ...]}}
```

Urutan pipeline: `varian_soal.py` → `precompute.py` (juga membuat `peragaanSoal` untuk setiap varian) → `verifikasi_soal.py`.

### Backend

Soal ikut tersimpan di kolom JSONB spesifikasi level, tanpa tabel baru. `npm run seed` memeriksa bentuknya (7 soal, id berurutan, misi di S7 yang merujuk puzzle level itu, dan jejak latihan BENAR untuk setiap `susun_blok`). Isi soal diperiksa oleh `verifikasi_soal`, tidak oleh seed.

### Konsep

Daftar tetap kode `konsep` (konstanta `KONSEP` di `verifikasi_soal.py`). Dipakai Review, penguasaan per konsep di Profil, dan 20 kartu Kamus (M12). Status: **draf**, menunggu review pemilik proyek.

| Kode | Konsep | Dikenalkan |
| --- | --- | --- |
| `print` | Menampilkan dengan `print()` | L01 |
| `teks` | Teks dalam tanda kutip | L01 |
| `variabel` | Variabel dan isinya | L01 |
| `urutan` | Urutan eksekusi dari atas ke bawah | L01 |
| `ganti-nilai` | Mengganti nilai variabel | L02 |
| `gabung-teks` | Menyambung teks dengan `+` | L03 |
| `huruf-besar-kecil` | Huruf besar dan kecil dibedakan | L03 |
| `perintah-pyt` | Perintah aksi `pyt.*` | L03 |
| `boolean` | `True` dan `False` | L04 |
| `if` | `if` dan titik dua | L04 |
| `indentasi` | Baris menjorok di dalam blok | L04 |
| `perbandingan` | `==`, `!=`, `<`, `>` | L05 |
| `else` | `else` | L05 |
| `elif` | `elif`, hanya satu cabang yang berjalan | L06 |
| `for-range` | `for` dengan `range(n)` | L07 |
| `variabel-perulangan` | Variabel perulangan `i` | L08 |
| `range-awal-akhir` | `range(awal, akhir)` | L08 |
| `akumulator` | Pola `jumlah = jumlah + 1` | L09 |
| `while` | `while` dan kondisi berhenti | L10 |
| `if-dalam-perulangan` | `if` di dalam perulangan | L12 |
