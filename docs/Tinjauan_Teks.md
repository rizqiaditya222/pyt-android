# Tinjauan teks (2026-12-07)

Semua teks data level dan kamus ditulis ulang oleh Claude mengikuti docs/05 §Gaya teks. Tabel berikut hanya memuat teks yang berubah. Mohon ditinjau, terutama suara Pyt dan istilah yang dipakai. Kode, pilihan jawaban, `cocok`, `target`, `harapan`, dan placeholder `{x}` tidak diubah.

Jumlah teks yang berubah: 689.

## L01

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Seekor naga kecil menetas. Ia belum punya nama. | Seekor naga kecil baru saja menetas. Ia belum punya nama. |
| `adeganPembuka/1/teks` | Aku baru menetas! Bantu aku berlatih dulu, ya! | Halo! Aku baru menetas dan belum punya nama. Mau bantu aku? |
| `puzzle/0/misi/judul` | Namaku | Beri Aku Nama |
| `puzzle/0/misi/teks` | Beri naga kecil ini nama Pyt, lalu minta ia menyebutkan namanya. | Beri naga kecil ini nama Pyt, lalu minta dia menyebutkan namanya. |
| `puzzle/0/misi/perintahBaru/0/arti` | simpan nilai ke variabel | simpan sesuatu ke dalam variabel |
| `puzzle/0/misi/perintahBaru/1/arti` | Pyt menyebutkan | Pyt mengucapkan isinya |
| `puzzle/0/instruksi` | Beri Pyt nama, lalu suruh ia menyebutkannya | Beri Pyt nama, lalu suruh dia menyebutkannya |
| `puzzle/0/petunjuk/0` | Pyt harus menyebut isi variabel `nama`, bukan kata "nama". | Pyt harus menyebut isi `nama`, bukan kata "nama". |
| `puzzle/0/petunjuk/1` | 1. Isi variabel `nama` dulu.<br>2. Setelah itu, sebutkan isinya dengan `print`.<br>3. Nama variabel ditulis tanpa tanda kutip. | 1. Simpan dulu namanya ke `nama`.<br>2. Baru sebutkan dengan `print`.<br>3. Nama variabel ditulis tanpa tanda kutip. |
| `puzzle/0/umpanBalik/0/isi` | Baris 1 mengisi `nama` dengan "Pyt", lalu `print(nama)` membuat Pyt menyebut isinya. | Baris 1 menyimpan "Pyt" ke `nama`, lalu `print(nama)` membuat Pyt menyebutkannya. |
| `puzzle/0/umpanBalik/1/ucapan` | nama? Itu bukan namaku! | "nama"? Itu bukan namaku! |
| `puzzle/0/umpanBalik/1/isi` | Teks di dalam tanda kutip dibaca apa adanya. Untuk menyebut isi variabel, tulis `nama` tanpa tanda kutip. | Yang ada di dalam tanda kutip dibaca apa adanya. Tulis `nama` tanpa tanda kutip supaya yang disebut isinya. |
| `puzzle/0/umpanBalik/2/isi` | `nama` dipakai sebelum diisi, jadi Python tidak mengenalnya (`NameError`). Isi variabel dulu, baru sebutkan. | `nama` dipakai sebelum diisi, jadi Python belum kenal (`NameError`). Isi dulu, baru sebutkan. |
| `soal/L01-S1/bingkai` | Aku baru menetas. Kata pertama apa yang akan kuucapkan? | Aku baru menetas. Kira-kira kata pertamaku apa, ya? |
| `soal/L01-S1/umpanBalik` | Tanda kutip hanya penanda teks, jadi tidak ikut tampil. | Tanda kutip cuma penanda teks, jadi tidak ikut muncul. |
| `soal/L01-S2/bingkai` | Aku mau menyimpan namaku. Apa begini caranya? | Aku mau menyimpan namaku. Begini caranya? |
| `soal/L01-S2/pernyataan` | `nama = "Pyt"` menyimpan teks Pyt ke dalam variabel bernama `nama`. | `nama = "Pyt"` menyimpan teks `Pyt` ke dalam variabel `nama`. |
| `soal/L01-S2/umpanBalik` | Tanda `=` memberi nilai. Sisi kanan disimpan ke nama di sisi kiri. | Tanda `=` artinya "simpan": yang di kanan disimpan ke nama di kiri. |
| `soal/L01-S3/bingkai` | Namaku sudah disimpan. Sekarang apa yang kusebut? | Namaku sudah tersimpan. Sekarang aku menyebut apa? |
| `soal/L01-S3/umpanBalik` | Tanpa tanda kutip, `nama` dibaca sebagai variabel, jadi yang tampil isinya. | Tanpa tanda kutip, `nama` dianggap variabel, jadi yang muncul isinya. |
| `soal/L01-S3/templat/teks/bingkai` | Nama temanku sudah disimpan. Sekarang apa yang kusebut? | Nama temanku sudah tersimpan. Sekarang aku menyebut apa? |
| `soal/L01-S4/bingkai` | Eh, kali ini ada tanda kutipnya. Apa yang kusebut? | Eh, kali ini pakai tanda kutip. Aku menyebut apa? |
| `soal/L01-S4/umpanBalik` | Dengan tanda kutip, `"nama"` adalah teks biasa, bukan variabel. | Dengan tanda kutip, `"nama"` cuma teks biasa, bukan variabel. |
| `soal/L01-S4/templat/teks/umpanBalik` | Dengan tanda kutip, `"{v}"` adalah teks biasa, bukan variabel. | Dengan tanda kutip, `"{v}"` cuma teks biasa, bukan variabel. |
| `soal/L01-S5/pertanyaan` | Agar yang tampil `Pyt`, isi dengan: | Supaya yang muncul `Pyt`, isi dengan: |
| `soal/L01-S5/umpanBalik` | `Nama` dan `nama` berbeda bagi Python, jadi `Nama` menghasilkan `NameError`. | Bagi Python, `Nama` dan `nama` itu beda. Jadi `Nama` membuat `NameError`. |
| `soal/L01-S5/templat/teks/pertanyaan` | Agar yang tampil `{n}`, isi dengan: | Supaya yang muncul `{n}`, isi dengan: |
| `soal/L01-S5/templat/teks/umpanBalik` | `{V}` dan `{v}` berbeda bagi Python, jadi `{V}` menghasilkan `NameError`. | Bagi Python, `{V}` dan `{v}` itu beda. Jadi `{V}` membuat `NameError`. |
| `soal/L01-S6/bingkai` | Aku bingung, kenapa namaku tidak keluar? | Lho, kenapa namaku tidak muncul? |
| `soal/L01-S6/umpanBalik` | Python membaca dari atas. Variabel dipakai sebelum dibuat, jadi muncul `NameError`. Tukar urutan kedua baris. | Python membaca dari atas. Variabelnya dipakai sebelum diisi, jadi muncul `NameError`. Tukar kedua baris itu. |
| `soal/L01-S6/templat/teks/bingkai` | Aku bingung, kenapa {apa} tidak keluar? | Lho, kenapa {apa} tidak muncul? |

## L02

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Pyt ingin bersuara seperti naga dewasa. Suara pertamanya masih kecil. | Pyt ingin bersuara seperti naga dewasa. Tapi suara pertamanya masih kecil. |
| `adeganPembuka/1/teks` | Aku mau bersuara seperti naga dewasa! Bantu aku berlatih dulu, ya! | Aku mau meraung seperti naga dewasa! Temani aku latihan, ya? |
| `puzzle/0/misi/judul` | Cicit lalu raung | Cicit, lalu Raung |
| `puzzle/0/misi/teks` | Isi suara Pyt dengan "cicit" dan sebutkan. Lalu ganti isinya dengan "raung" dan sebutkan lagi. | Isi `suara` dengan "cicit" dan suruh Pyt menyebutnya. Lalu ganti isinya jadi "raung" dan sebut sekali lagi. |
| `puzzle/0/petunjuk/0` | Isi variabel bisa diganti. `print` menyebut isi yang ada saat baris itu dijalankan. | Isi variabel bisa diganti. `print` menyebut isi yang ada pada saat baris itu dijalankan. |
| `puzzle/0/petunjuk/1` | 1. Sebutkan suara pertama sebelum isinya diganti.<br>2. Ganti isi `suara`.<br>3. Sebutkan lagi agar suara kedua terdengar. | 1. Sebut suara pertama sebelum isinya diganti.<br>2. Ganti isi `suara`.<br>3. Sebut lagi supaya suara kedua terdengar. |
| `puzzle/0/umpanBalik/0/isi` | `suara` berisi "cicit" saat disebut pertama kali. Setelah diganti menjadi "raung", `print(suara)` menyebut isi yang baru. | Waktu disebut pertama kali, `suara` berisi "cicit". Setelah diganti jadi "raung", `print(suara)` menyebut isi yang baru. |
| `puzzle/0/umpanBalik/1/isi` | Saat `print` yang kedua dijalankan, `suara` masih berisi "cicit". Ganti isinya menjadi "raung" sebelum `print` yang kedua. | Saat `print` kedua jalan, `suara` masih "cicit". Ganti dulu isinya jadi "raung" sebelum `print` kedua. |
| `puzzle/0/umpanBalik/1/kesalahan` | Mengganti nilai setelah nilainya dipakai | Mengganti isi setelah isinya dipakai |
| `puzzle/0/umpanBalik/2/ucapan` | Raung… raung? | Raung… raung? Cicitku mana? |
| `puzzle/0/umpanBalik/2/isi` | Saat disebut pertama kali, `suara` sudah berisi "raung". Variabel hanya menyimpan isi terakhirnya, jadi "cicit" harus diisi dan disebut lebih dulu. | Waktu disebut pertama kali, `suara` sudah "raung". Variabel cuma menyimpan isi terakhirnya, jadi "cicit" harus diisi dan disebut lebih dulu. |
| `puzzle/0/umpanBalik/2/kesalahan` | Menganggap variabel menyimpan isi lama dan baru sekaligus | Mengira variabel menyimpan isi lama dan baru sekaligus |
| `puzzle/0/umpanBalik/3/isi` | Kode dijalankan dari atas ke bawah. Isi "cicit" harus diberikan lebih dulu. | Kode jalan dari atas ke bawah. Isi "cicit" harus datang lebih dulu. |
| `puzzle/0/umpanBalik/3/kesalahan` | Menganggap urutan baris tidak berpengaruh | Mengira urutan baris tidak berpengaruh |
| `puzzle/0/umpanBalik/4/ucapan` | Suara apa? | Suara apa, ya? |
| `puzzle/0/umpanBalik/4/isi` | `suara` dipakai sebelum diisi, jadi Python tidak mengenalnya (`NameError`). Isi variabel dulu, baru sebutkan. | `suara` dipakai sebelum diisi, jadi Python belum kenal (`NameError`). Isi dulu, baru sebutkan. |
| `soal/L02-S1/umpanBalik` | `print(suara)` menampilkan isi variabel `suara`. | `print(suara)` memunculkan isi variabel `suara`. |
| `soal/L02-S2/bingkai` | Aku berlatih bersuara lebih keras. Isinya jadi apa? | Aku latihan bersuara lebih keras. Isinya jadi apa? |
| `soal/L02-S2/umpanBalik` | Nilai baru menimpa nilai lama. Variabel hanya menyimpan satu nilai. | Isi baru menimpa isi lama. Satu variabel cuma bisa menyimpan satu isi. |
| `soal/L02-S3/bingkai` | Suaraku sudah berganti. Apa yang terdengar sekarang? | Suaraku sudah ganti. Sekarang apa yang terdengar? |
| `soal/L02-S3/umpanBalik` | Saat `print` berjalan, isi `suara` sudah berganti menjadi raung. | Waktu `print` jalan, isi `suara` sudah berganti jadi raung. |
| `soal/L02-S3/templat/teks/umpanBalik` | Saat `print` berjalan, isi `suara` sudah berganti menjadi {b}. | Waktu `print` jalan, isi `suara` sudah berganti jadi {b}. |
| `soal/L02-S4/umpanBalik` | Setiap `print` menampilkan isi variabel pada saat baris itu dijalankan. | Setiap `print` memunculkan isi variabel pada saat baris itu dijalankan. |
| `soal/L02-S5/petunjuk/0` | Keluaran pertama adalah raung, jadi isi `suara` dengan raung sebelum `print` yang pertama. | Yang muncul pertama itu raung, jadi isi `suara` dengan raung sebelum `print` pertama. |
| `soal/L02-S5/umpanBalik` | Beri nilai dulu, baru tampilkan. Urutan baris menentukan urutan output. | Isi dulu, baru sebutkan. Urutan baris menentukan urutan yang muncul. |
| `soal/L02-S6/bingkai` | Kalau suaraku diganti, apa suara lamanya masih ada? | Kalau suaraku diganti, suara lamanya masih ada, nggak? |
| `soal/L02-S6/pernyataan` | Saat variabel diberi nilai baru, nilai lamanya tetap tersimpan juga. | Setelah variabel diisi ulang, isi lamanya tetap tersimpan juga. |
| `soal/L02-S6/umpanBalik` | Nilai lama hilang dan diganti nilai baru. | Isi lama hilang, diganti isi yang baru. |

## L03

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/1/teks` | Aku mau menghitung hariku sendiri. Bantu aku berlatih dulu, ya! | Aku mau menghitung hariku sendiri. Kamu bantu, ya! |
| `puzzle/0/misi/teks` | Kemarin hari pertama Pyt. Tambah harinya satu, lalu suruh Pyt menyebut hari ini hari ke berapa. | Kemarin hari pertama Pyt. Tambahkan satu hari, lalu suruh Pyt menyebut sekarang hari ke berapa. |
| `puzzle/0/misi/perintahBaru/0/arti` | isi hari bertambah 1 | isi `hari` bertambah 1 |
| `puzzle/0/petunjuk/1` | 1. Isi `hari` dengan 1 lebih dulu.<br>2. Tambah isinya satu.<br>3. Baru sebut isi `hari`. | 1. Isi `hari` dengan 1 dulu.<br>2. Tambah isinya satu.<br>3. Baru sebut isi `hari`. |
| `puzzle/0/umpanBalik/0/isi` | `hari` mula-mula 1. Baris `hari = hari + 1` mengambil isi lama, menambah 1, lalu menyimpannya lagi. Isinya sekarang 2. | `hari` mula-mula 1. `hari = hari + 1` mengambil isi lama, menambah 1, lalu menyimpannya lagi. Sekarang isinya 2. |
| `puzzle/0/umpanBalik/1/ucapan` | Kok kata hari? | Kok aku bilang "hari"? |
| `puzzle/0/umpanBalik/1/isi` | `print("hari")` menampilkan teks *hari* apa adanya. Untuk menyebut isinya, tulis nama variabel tanpa tanda kutip. | `print("hari")` memunculkan tulisan hari apa adanya. Untuk menyebut isinya, tulis nama variabel tanpa tanda kutip. |
| `puzzle/0/umpanBalik/1/kesalahan` | Memakai tanda kutip pada nama variabel | Memberi tanda kutip pada nama variabel |
| `puzzle/0/umpanBalik/2/isi` | Pyt menyebut `hari` sebelum ditambah. Taruh `print(hari)` setelah `hari = hari + 1`. | Pyt menyebut `hari` sebelum ditambah. Pindahkan `print(hari)` ke bawah `hari = hari + 1`. |
| `puzzle/0/umpanBalik/2/kesalahan` | Menampilkan sebelum nilainya diubah | Menyebut isi sebelum isinya diubah |
| `puzzle/0/umpanBalik/3/ucapan` | hari itu apa? | "hari" itu apa? |
| `puzzle/0/umpanBalik/4/ucapan` | Hmm… | Hmm, belum hari kedua… |
| `soal/L03-S2/bingkai` | Angka juga bisa kusebut, lho. | Aku juga bisa menyebut angka, lho! |
| `soal/L03-S2/pernyataan` | `5` tanpa tanda kutip adalah angka, sedangkan `"5"` adalah teks. | `5` tanpa tanda kutip itu angka, sedangkan `"5"` itu teks. |
| `soal/L03-S2/umpanBalik` | Angka ditulis tanpa tanda kutip, jadi bisa dijumlahkan. `"5"` hanya teks. | Angka ditulis tanpa tanda kutip, jadi bisa dijumlahkan. `"5"` cuma teks. |
| `soal/L03-S3/bingkai` | Ayo ikuti isi `hari` baris demi baris. | Yuk, ikuti isi `hari` baris demi baris. |
| `soal/L03-S4/bingkai` | Aku ingin langsung melompat ke hari ketiga. | Aku mau langsung loncat ke hari ketiga! |
| `soal/L03-S4/pertanyaan` | Agar yang tampil 3, isi dengan: | Supaya yang muncul 3, isi dengan: |
| `soal/L03-S4/templat/teks/bingkai` | Aku ingin langsung melompat ke hari {ke}. | Aku mau langsung loncat ke hari {ke}! |
| `soal/L03-S4/templat/teks/pertanyaan` | Agar yang tampil {t}, isi dengan: | Supaya yang muncul {t}, isi dengan: |
| `soal/L03-S5/umpanBalik` | `print(hari)` berjalan sebelum `hari` ditambah. Tukar baris 2 dan 3. | `print(hari)` jalan sebelum `hari` ditambah. Tukar baris 2 dan 3. |
| `soal/L03-S6/bingkai` | Coba tebak apa yang kuucapkan. | Coba tebak, aku bilang apa? |
| `soal/L03-S6/umpanBalik` | `"umur"` bertanda kutip, jadi yang tampil teksnya, bukan isi variabelnya. | `"umur"` pakai tanda kutip, jadi yang muncul tulisannya, bukan isi variabelnya. |
| `soal/L03-S6/templat/teks/umpanBalik` | `"{v}"` bertanda kutip, jadi yang tampil teksnya, bukan isi variabelnya. | `"{v}"` pakai tanda kutip, jadi yang muncul tulisannya, bukan isi variabelnya. |

## L04

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Pyt menetas di Kepulauan Awan. Ia ingin punya nama lengkap seperti naga-naga dewasa. | Pyt berasal dari Kepulauan Awan. Ia ingin punya nama lengkap seperti naga-naga dewasa. |
| `adeganPembuka/1/teks` | Namaku Pyt, dan aku dari Awan! Bantu aku berlatih dulu, ya! | Namaku Pyt, dan aku dari Awan. Bantu aku menyusun nama lengkapku, ya! |
| `puzzle/0/misi/perintahBaru/0/arti` | menyambung teks, dengan spasi di tengah | menyambung teks, spasi di tengahnya |
| `puzzle/0/petunjuk/1` | 1. Isi nama depan dan nama belakang lebih dulu.<br>2. Sambung keduanya dengan `+`, jangan lupa spasinya.<br>3. Sebut hasil sambungannya. | 1. Isi nama depan dan nama belakang dulu.<br>2. Sambung keduanya dengan `+`, jangan lupa spasinya.<br>3. Sebut hasil sambungannya. |
| `puzzle/0/umpanBalik/0/isi` | `+` menyambung tiga teks: `"Pyt"`, spasi `" "`, dan `"Awan"`. Hasilnya "Pyt Awan". | `+` menyambung tiga teks: `"Pyt"`, spasi `" "`, dan `"Awan"`. Jadinya "Pyt Awan". |
| `puzzle/0/umpanBalik/1/ucapan` | PytAwan? Dempet! | PytAwan? Kok nempel? |
| `puzzle/0/umpanBalik/1/isi` | `+` menyambung teks persis apa adanya, tanpa spasi. Spasinya harus ditambahkan sendiri: `depan + " " + belakang`. | `+` menyambung teks persis apa adanya, tanpa spasi. Spasinya harus ditambah sendiri: `depan + " " + belakang`. |
| `puzzle/0/umpanBalik/2/ucapan` | Itu siapa? | Itu nama siapa? |
| `puzzle/0/umpanBalik/2/isi` | Variabel dipakai sebelum diisi (`NameError`). Isi `depan` dan `belakang` dulu, baru sambung dan sebut. | Variabelnya dipakai sebelum diisi (`NameError`). Isi `depan` dan `belakang` dulu, baru sambung dan sebut. |
| `puzzle/0/umpanBalik/3/ucapan` | Hmm… | Hmm, nama lengkapku mana? |
| `soal/L04-S1/umpanBalik` | `+` tidak menambah spasi. Teksnya langsung menempel. | `+` tidak menambah spasi, jadi teksnya langsung menempel. |
| `soal/L04-S2/pernyataan` | Tanda `+` di antara dua teks menyambungnya menjadi satu teks. | Tanda `+` di antara dua teks menyambung keduanya jadi satu teks. |
| `soal/L04-S3/pertanyaan` | Agar yang tampil `Aku Pyt`, isi dengan: | Supaya yang muncul `Aku Pyt`, isi dengan: |
| `soal/L04-S3/umpanBalik` | Tanpa tanda kutip, `nama` diganti isinya. `Nama` dengan huruf besar adalah variabel lain. | Tanpa tanda kutip, `nama` diganti isinya. `Nama` dengan huruf besar itu variabel lain. |
| `soal/L04-S3/templat/teks/pertanyaan` | Agar yang tampil `{sapa} {n}`, isi dengan: | Supaya yang muncul `{sapa} {n}`, isi dengan: |
| `soal/L04-S5/bingkai` | Namaku keluar menempel! | Lho, namaku muncul menempel! |
| `soal/L04-S5/umpanBalik` | Tambahkan `" "` di antara kedua nama agar ada spasinya. | Tambahkan `" "` di antara kedua nama supaya ada spasinya. |
| `soal/L04-S5/templat/teks/bingkai` | Nama temanku keluar menempel! | Lho, nama temanku muncul menempel! |
| `soal/L04-S6/bingkai` | Aku menyiapkan sapaan, lalu namanya berubah. | Aku menyiapkan sapaan, lalu namanya kuganti. |
| `soal/L04-S6/umpanBalik` | `sapa` dibuat saat `nama` masih "Pyt". Mengganti `nama` sesudahnya tidak mengubah `sapa`. | `sapa` dibuat waktu `nama` masih "Pyt". Mengganti `nama` sesudahnya tidak mengubah `sapa`. |
| `soal/L04-S6/templat/teks/umpanBalik` | `sapa` dibuat saat `nama` masih "{a}". Mengganti `nama` sesudahnya tidak mengubah `sapa`. | `sapa` dibuat waktu `nama` masih "{a}". Mengganti `nama` sesudahnya tidak mengubah `sapa`. |

## L05

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Pyt ingin naik ke puncak bukit, lalu menyapa sambil memperkenalkan diri. | Pyt ingin naik ke puncak bukit, lalu menyapa semua sambil memperkenalkan diri. |
| `adeganPembuka/1/teks` | Puncak bukitnya tinggi! Bantu aku berlatih dulu, ya! | Puncaknya tinggi sekali! Ayo, temani aku ke atas. |
| `puzzle/0/misi/judul` | Halo, aku Pyt | Halo, Aku Pyt |
| `puzzle/0/petunjuk/0` | Pyt berjalan ke puncak dulu, baru menyapa dengan kalimat yang memuat namanya. | Pyt jalan ke puncak dulu, baru menyapa dengan kalimat yang ada namanya. |
| `puzzle/0/petunjuk/1` | 1. Isi `nama` sebelum dipakai.<br>2. Sambung teks salam dengan isi `nama`. Variabel ditulis tanpa tanda kutip.<br>3. Suruh Pyt berjalan sebelum salamnya disebut. | 1. Isi `nama` sebelum dipakai.<br>2. Sambung teks salam dengan `nama`, tanpa tanda kutip.<br>3. Suruh Pyt berjalan sebelum salamnya disebut. |
| `puzzle/0/umpanBalik/0/isi` | Pyt berjalan ke puncak bukit dulu, lalu menyapa. `salam` dibentuk dari "Halo, aku " ditambah isi `nama`. | Pyt jalan ke puncak dulu, lalu menyapa. `salam` dibentuk dari "Halo, aku " ditambah isi `nama`. |
| `puzzle/0/umpanBalik/1/isi` | Teks di dalam tanda kutip dibaca apa adanya. Sambung dengan `nama` tanpa tanda kutip agar isinya yang ikut disebut. | Yang di dalam tanda kutip dibaca apa adanya. Sambung dengan `nama` tanpa tanda kutip supaya isinya yang disebut. |
| `puzzle/0/umpanBalik/2/ucapan` | Eh, aku belum menyapa. | Eh, aku lupa menyapa. |
| `puzzle/0/umpanBalik/3/ucapan` | Lalu aku ke mana? | Aku harus ke mana? |
| `puzzle/0/umpanBalik/3/isi` | Pyt perlu `pyt.jalan()` untuk naik ke puncak bukit sebelum menyapa. | Pyt butuh `pyt.jalan()` untuk naik ke puncak sebelum menyapa. |
| `puzzle/0/umpanBalik/4/ucapan` | Kok aku menyapa di bawah? | Lho, aku menyapa dari bawah? |
| `puzzle/0/umpanBalik/4/isi` | Kode dijalankan dari atas ke bawah. Taruh `pyt.jalan()` sebelum `print(salam)` agar Pyt sampai di puncak dulu. | Kode jalan dari atas ke bawah. Taruh `pyt.jalan()` sebelum `print(salam)` supaya Pyt sampai di puncak dulu. |
| `puzzle/0/umpanBalik/4/kesalahan` | Menganggap urutan baris tidak berpengaruh | Mengira urutan baris tidak berpengaruh |
| `puzzle/0/umpanBalik/5/ucapan` | Hmm… itu apa? | Hmm… itu siapa? |
| `puzzle/0/umpanBalik/5/isi` | Ada variabel yang dipakai sebelum diisi, jadi Python tidak mengenalnya (`NameError`). Isi `nama` dulu, lalu `salam`, baru sebutkan. | Ada variabel yang dipakai sebelum diisi (`NameError`). Isi `nama` dulu, lalu `salam`, baru sebutkan. |
| `soal/L05-S1/bingkai` | Aku berlatih menyapa sebelum naik bukit. | Aku latihan menyapa sebelum naik bukit. |
| `soal/L05-S2/bingkai` | Kali ini aku menyapa sambil menyebut namaku. | Sekarang aku menyapa sambil menyebut namaku. |
| `soal/L05-S2/umpanBalik` | `nama` tanpa tanda kutip diganti dengan isinya, yaitu Pyt. | `nama` tanpa tanda kutip diganti isinya, yaitu Pyt. |
| `soal/L05-S2/templat/teks/bingkai` | Kali ini aku menyapa temanku. | Sekarang aku menyapa temanku. |
| `soal/L05-S2/templat/teks/umpanBalik` | `nama` tanpa tanda kutip diganti dengan isinya, yaitu {n}. | `nama` tanpa tanda kutip diganti isinya, yaitu {n}. |
| `soal/L05-S3/bingkai` | Salamku harus tersambung. Tanda apa yang dipakai? | Salamku harus tersambung. Pakai tanda apa, ya? |
| `soal/L05-S3/pertanyaan` | Agar `salam` berisi `Halo, Pyt`, isi dengan: | Supaya `salam` berisi `Halo, Pyt`, isi dengan: |
| `soal/L05-S3/umpanBalik` | Teks hanya bisa disambung dengan `+`. Tanda `-` dan `*` di antara dua teks menghasilkan `TypeError`. | Teks cuma bisa disambung dengan `+`. Tanda `-` atau `*` di antara dua teks membuat `TypeError`. |
| `soal/L05-S3/templat/teks/pertanyaan` | Agar `salam` berisi `{s} {n}`, isi dengan: | Supaya `salam` berisi `{s} {n}`, isi dengan: |
| `soal/L05-S4/bingkai` | Isi nama berganti setelah salamku dibuat. Salamku ikut berubah? | Namaku diganti setelah salamnya jadi. Salamku ikut berubah? |
| `soal/L05-S4/pertanyaan` | Nilai `salam` di akhir: | Isi `salam` di akhir: |
| `soal/L05-S4/umpanBalik` | `salam` dibuat saat baris 2 berjalan. Mengganti `nama` sesudahnya tidak mengubah `salam`. | `salam` dibuat waktu baris 2 jalan. Mengganti `nama` sesudahnya tidak mengubah `salam`. |
| `soal/L05-S5/bingkai` | Aku jalan dulu atau menyapa dulu? | Aku jalan dulu, atau menyapa dulu? |
| `soal/L05-S5/umpanBalik` | Perintah dijalankan satu per satu dari atas ke bawah. | Perintah dijalankan satu per satu, dari atas ke bawah. |
| `soal/L05-S6/bingkai` | Kenapa salamku tidak keluar? | Kenapa salamku tidak muncul? |
| `soal/L05-S6/umpanBalik` | `Salam` tidak sama dengan `salam`. Huruf besar dan kecil dibedakan, jadi muncul `NameError`. | `Salam` beda dengan `salam`. Huruf besar dan kecil dibedakan, jadi muncul `NameError`. |
| `soal/L05-S6/templat/teks/umpanBalik` | `{V}` tidak sama dengan `{v}`. Huruf besar dan kecil dibedakan, jadi muncul `NameError`. | `{V}` beda dengan `{v}`. Huruf besar dan kecil dibedakan, jadi muncul `NameError`. |

## L06

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Jalan di Hutan Jamur gelap. Pyt hanya berani melangkah kalau jamurnya menyala. | Jalan di Hutan Jamur gelap sekali. Pyt hanya berani melangkah kalau jamurnya menyala. |
| `adeganPembuka/1/teks` | Hutannya gelap sekali. Bantu aku berlatih dulu, ya! | Gelap banget di sini… Kita cek jamurnya dulu, yuk! |
| `puzzle/0/misi/perintahBaru/0/arti` | jalankan baris di bawahnya kalau kondisinya benar | jalankan baris di bawahnya kalau syaratnya benar |
| `puzzle/0/misi/perintahBaru/1/arti` | benar | benar (lawannya `False`) |
| `puzzle/0/instruksi` | Geser baris ke kanan agar masuk ke dalam if | Geser baris ke kanan supaya masuk ke dalam `if` |
| `puzzle/0/petunjuk/1` | 1. Isi `jamur_menyala` lebih dulu.<br>2. Periksa dengan `if`.<br>3. Geser perintah yang mau dijalankan ke kanan agar masuk ke dalam `if`. | 1. Isi `jamur_menyala` dulu.<br>2. Periksa dengan `if`.<br>3. Geser perintah yang mau dijalankan ke kanan supaya masuk ke dalam `if`. |
| `puzzle/0/umpanBalik/1/ucapan` | Kodenya tidak bisa dibaca… | Kodenya tidak bisa kubaca… |
| `puzzle/0/umpanBalik/1/isi` | Tanda `=` dipakai untuk mengisi nilai, bukan untuk memeriksa. Di dalam `if` cukup tulis `if jamur_menyala:`. | `=` itu untuk mengisi, bukan memeriksa. Di `if` cukup tulis `if jamur_menyala:`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Memakai `=` untuk memeriksa nilai | Memakai `=` untuk memeriksa |
| `puzzle/0/umpanBalik/2/ucapan` | Barisnya berantakan… | Eh, barisnya miring-miring… |
| `puzzle/0/umpanBalik/2/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/3/isi` | `jamur_menyala` dipakai sebelum diisi, jadi Python tidak mengenalnya (`NameError`). Isi dulu, baru periksa. | `jamur_menyala` dipakai sebelum diisi, jadi Python belum kenal (`NameError`). Isi dulu, baru periksa. |
| `puzzle/0/umpanBalik/4/ucapan` | Kok aku diam saja? | Lho, kok aku diam saja? |
| `puzzle/0/umpanBalik/4/isi` | Pyt harus berjalan tepat satu kali, setelah jamurnya diperiksa menyala. | Pyt harus berjalan tepat sekali, setelah jamurnya ketahuan menyala. |
| `soal/L06-S1/bingkai` | Hutannya gelap. Aku perlu tahu jamurnya menyala atau tidak. | Hutannya gelap. Jamurnya menyala atau tidak, ya? |
| `soal/L06-S1/umpanBalik` | `true` (huruf kecil) dianggap nama variabel dan menghasilkan `NameError`. | `true` (huruf kecil) dianggap nama variabel, jadi muncul `NameError`. |
| `soal/L06-S2/bingkai` | Jamurnya menyala! Apa yang kukatakan? | Jamurnya menyala! Aku bilang apa? |
| `soal/L06-S2/umpanBalik` | Kondisinya `True`, jadi baris yang menjorok di bawah `if` dijalankan. | Syaratnya `True`, jadi baris yang digeser di bawah `if` dijalankan. |
| `soal/L06-S3/bingkai` | Jamurnya padam. Apa yang terjadi? | Jamurnya padam. Terus gimana? |
| `soal/L06-S3/umpanBalik` | Baris yang menjorok dilewati karena kondisinya `False`. Baris yang tidak menjorok tetap berjalan. | Baris yang digeser dilewati karena syaratnya `False`. Baris yang rata kiri tetap jalan. |
| `soal/L06-S4/bingkai` | Aku hanya berani jalan kalau jamurnya menyala. | Aku cuma berani jalan kalau jamurnya menyala. |
| `soal/L06-S4/pertanyaan` | Agar Pyt berjalan, isi dengan: | Supaya Pyt berjalan, isi dengan: |
| `soal/L06-S4/umpanBalik` | `if` hanya menjalankan isinya bila kondisinya `True`. | `if` hanya menjalankan isinya kalau syaratnya `True`. |
| `soal/L06-S4/templat/teks/bingkai` | Aku hanya berani jalan kalau `{v}` bernilai True. | Aku cuma berani jalan kalau `{v}` berisi `True`. |
| `soal/L06-S5/pertanyaan` | Lampunya menyala, jadi seharusnya tampil `Jalan!`. Baris mana yang salah? | Jamurnya menyala, jadi seharusnya muncul `Jalan!`. Baris mana yang salah? |
| `soal/L06-S5/umpanBalik` | Isi `if` harus menjorok 4 spasi. Tanpa itu muncul `IndentationError`. | Isi `if` harus digeser 4 spasi ke kanan. Kalau tidak, muncul `IndentationError`. |
| `soal/L06-S5/templat/teks/pertanyaan` | Seharusnya tampil `{s}`. Baris mana yang salah? | Seharusnya muncul `{s}`. Baris mana yang salah? |
| `soal/L06-S6/umpanBalik` | `=` hanya untuk memberi nilai, bukan di dalam `if`. Cukup tulis `if menyala:`. | `=` itu untuk mengisi, bukan untuk `if`. Cukup tulis `if menyala:`. |
| `soal/L06-S6/templat/teks/bingkai` | Kondisinya True, tapi aku diam saja. Kenapa? | Syaratnya `True`, tapi aku diam saja. Kenapa? |
| `soal/L06-S6/templat/teks/umpanBalik` | `=` hanya untuk memberi nilai, bukan di dalam `if`. Cukup tulis `if {v}:`. | `=` itu untuk mengisi, bukan untuk `if`. Cukup tulis `if {v}:`. |

## L07

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Di persimpangan ada papan penunjuk. Pyt harus berbelok sesuai papan. | Di persimpangan ada papan penunjuk jalan. Pyt harus berbelok sesuai papan itu. |
| `adeganPembuka/1/teks` | Kiri atau kanan, ya? Bantu aku berlatih dulu! | Kiri atau kanan, ya? Bantu aku membaca papannya! |
| `adeganPenutup/0/teks` | Papannya benar, aku tidak tersesat! | Aku ikut papannya, dan aku tidak tersesat! |
| `puzzle/0/misi/perintahBaru/0/arti` | jalankan baris di bawahnya kalau kondisi if tidak benar | kalau syarat `if` tidak benar, jalankan baris di bawahnya |
| `puzzle/0/misi/perintahBaru/1/arti` | sama dengan | sama dengan (untuk memeriksa) |
| `puzzle/0/instruksi` | Pilih tanda yang tepat, lalu susun if dan else | Pilih tanda yang tepat, lalu susun `if` dan `else` |
| `puzzle/0/petunjuk/1` | 1. Isi `papan` dulu.<br>2. Pilih tanda yang berarti "sama dengan".<br>3. Geser perintah di bawah `if` dan di bawah `else` ke kanan. | 1. Isi `papan` dulu.<br>2. Pilih tanda yang artinya "sama dengan".<br>3. Geser perintah di bawah `if` dan di bawah `else` ke kanan. |
| `puzzle/0/umpanBalik/1/isi` | `!=` berarti tidak sama. Karena papan berisi "kiri", kondisinya tidak benar, jadi yang dijalankan bagian `else`. Pakai `==` untuk "sama dengan". | `!=` artinya "tidak sama dengan". Papannya "kiri", jadi syaratnya tidak benar dan yang jalan bagian `else`. Pakai `==` untuk "sama dengan". |
| `puzzle/0/umpanBalik/1/kesalahan` | Tertukar antara `==` dan `!=` | Tertukar `==` dan `!=` |
| `puzzle/0/umpanBalik/2/ucapan` | Kodenya tidak bisa dibaca… | Kodenya tidak bisa kubaca… |
| `puzzle/0/umpanBalik/2/isi` | Tanda `=` dipakai untuk mengisi nilai. Untuk memeriksa apakah sama, pakai `==`. Lalu, `else:` harus tepat di bawah bagian `if`. | `=` itu untuk mengisi. Untuk memeriksa apakah sama, pakai `==`. Lalu `else:` harus tepat di bawah bagian `if`. |
| `puzzle/0/umpanBalik/2/kesalahan` | Memakai `=` untuk memeriksa nilai | Memakai `=` untuk memeriksa |
| `puzzle/0/umpanBalik/3/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/3/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/4/ucapan` | Papannya bilang apa? | Papannya tulisannya apa? |
| `puzzle/0/umpanBalik/5/isi` | Pyt harus belok kiri tepat satu kali, sesuai isi papan. | Pyt harus belok kiri tepat sekali, sesuai isi papan. |
| `soal/L07-S1/umpanBalik` | `==` membandingkan dua nilai dan menghasilkan `True` atau `False`. | `==` membandingkan dua isi, hasilnya `True` atau `False`. |
| `soal/L07-S2/bingkai` | Tulisan di papan ini berhuruf besar. Sama tidak, ya? | Tulisan di papan ini pakai huruf besar. Sama, nggak? |
| `soal/L07-S2/umpanBalik` | Huruf besar dan kecil dibedakan, jadi kedua teks tidak sama. | Huruf besar dan kecil dibedakan, jadi kedua teks itu tidak sama. |
| `soal/L07-S3/bingkai` | Aku sering tertukar dua tanda ini. Apa ini betul? | Aku sering tertukar dua tanda ini. Ini benar, nggak? |
| `soal/L07-S3/pernyataan` | `=` dipakai untuk memberi nilai, sedangkan `==` dipakai untuk membandingkan. | `=` dipakai untuk mengisi, sedangkan `==` dipakai untuk membandingkan. |
| `soal/L07-S3/umpanBalik` | Tertukar antara keduanya adalah salah satu kesalahan paling umum. | Benar. Tertukar `=` dan `==` itu salah satu kesalahan yang paling sering terjadi. |
| `soal/L07-S4/bingkai` | Papannya menunjuk ke kanan. Ke mana aku belok? | Papannya menunjuk ke kanan. Aku belok ke mana? |
| `soal/L07-S4/umpanBalik` | Kondisi `if` bernilai `False`, jadi yang berjalan bagian `else`. | Syarat `if` hasilnya `False`, jadi yang jalan bagian `else`. |
| `soal/L07-S4/templat/teks/bingkai` | Papannya menunjuk ke {p}. Ke mana aku belok? | Papannya menunjuk ke {p}. Aku belok ke mana? |
| `soal/L07-S5/bingkai` | Papannya bukan kiri. Bagaimana aku tahu jalannya aman? | Papannya bukan kiri. Gimana aku tahu jalannya aman? |
| `soal/L07-S5/pertanyaan` | Agar tampil `aman`, isi dengan: | Supaya muncul `aman`, isi dengan: |
| `soal/L07-S5/templat/teks/bingkai` | Papannya bukan {q}. Bagaimana aku tahu jalannya aman? | Papannya bukan {q}. Gimana aku tahu jalannya aman? |
| `soal/L07-S6/bingkai` | Aku tersandung di persimpangan. Baris mana yang salah? | Aku tersandung di persimpangan! |

## L08

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Di Hutan Jamur, Pyt baru melangkah kalau dua hal benar: jamurnya menyala dan ia sudah siap. | Di Hutan Jamur, Pyt baru mau melangkah kalau dua hal benar: jamurnya menyala dan ia sudah siap. |
| `adeganPembuka/1/teks` | Dua syarat sekaligus? Bantu aku berlatih dulu, ya! | Dua syarat sekaligus? Kita periksa satu-satu, ya! |
| `puzzle/0/misi/teks` | Jamur menyala dan Pyt sudah siap. Suruh Pyt berjalan hanya kalau kedua syarat itu benar. | Jamur menyala dan Pyt sudah siap. Suruh Pyt berjalan hanya kalau dua syarat itu benar. |
| `puzzle/0/misi/perintahBaru/0/arti` | if di dalam if: baris terdalam jalan kalau keduanya True | `if` di dalam `if`: baris terdalam jalan kalau dua-duanya `True` |
| `puzzle/0/petunjuk/0` | Pyt berjalan hanya kalau jamurnya menyala dan ia sudah siap. | Pyt berjalan hanya kalau jamurnya menyala dan dia sudah siap. |
| `puzzle/0/petunjuk/1` | 1. Isi kedua variabel lebih dulu.<br>2. Periksa jamur, lalu di dalamnya periksa Pyt.<br>3. Perintah jalan digeser paling dalam. | 1. Isi kedua variabel dulu.<br>2. Periksa jamur, lalu di dalamnya periksa Pyt.<br>3. Perintah jalan digeser paling dalam. |
| `puzzle/0/umpanBalik/0/ucapan` | Aku jalan! | Dua-duanya oke, aku jalan! |
| `puzzle/0/umpanBalik/0/isi` | Kedua kondisi `True`, jadi Python masuk ke `if` pertama, lalu ke `if` kedua, dan Pyt berjalan. | Kedua syarat `True`, jadi Python masuk ke `if` pertama, lalu ke `if` kedua, dan Pyt berjalan. |
| `puzzle/0/umpanBalik/1/ucapan` | Kok aku diam? | Lho, kok aku diam? |
| `puzzle/0/umpanBalik/1/isi` | Ada kondisi yang bernilai `False`, jadi baris terdalam dilewati. Pyt sudah siap, jadi `pyt_siap` harus `True`. | Ada syarat yang `False`, jadi baris terdalam dilewati. Pyt sudah siap, jadi `pyt_siap` harus `True`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Salah satu syarat bernilai False | Salah satu syarat berisi `False` |
| `puzzle/0/umpanBalik/2/ucapan` | Yang mana? | Yang mana, nih? |
| `puzzle/0/umpanBalik/2/isi` | Variabel diperiksa sebelum diisi (`NameError`). Isi `jamur_menyala` dan `pyt_siap` dulu, baru periksa. | Variabelnya diperiksa sebelum diisi (`NameError`). Isi `jamur_menyala` dan `pyt_siap` dulu, baru periksa. |
| `puzzle/0/umpanBalik/3/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/3/isi` | Baris sesudah `if` digeser satu langkah lebih dalam. `pyt.jalan()` ada di dalam dua `if`, jadi digeser dua langkah. | Setiap `if` membuat baris di bawahnya geser satu langkah lagi. `pyt.jalan()` ada di dalam dua `if`, jadi geser dua langkah. |
| `puzzle/0/umpanBalik/3/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/4/ucapan` | Hmm… | Hmm, aku belum jalan… |
| `puzzle/0/umpanBalik/4/isi` | Pyt harus berjalan tepat satu kali, setelah kedua syarat diperiksa. | Pyt harus berjalan tepat sekali, setelah kedua syarat diperiksa. |
| `soal/L08-S1/umpanBalik` | `if siap:` bernilai False, jadi `print("Jalan")` dilewati. `print("Selesai")` tidak menjorok, jadi tetap berjalan. | `if siap:` hasilnya `False`, jadi `print("Jalan")` dilewati. `print("Selesai")` rata kiri, jadi tetap jalan. |
| `soal/L08-S1/templat/teks/umpanBalik` | `if siap:` bernilai False, jadi `print("{x}")` dilewati. `print("{y}")` tidak menjorok, jadi tetap berjalan. | `if siap:` hasilnya `False`, jadi `print("{x}")` dilewati. `print("{y}")` rata kiri, jadi tetap jalan. |
| `soal/L08-S2/bingkai` | Barisnya menjorok makin dalam. | Barisnya geser makin ke kanan. |
| `soal/L08-S2/pernyataan` | Baris di dalam dua `if` bertingkat digeser dua langkah ke kanan. | Baris di dalam `if` yang ada di dalam `if` lain digeser dua langkah ke kanan. |
| `soal/L08-S3/bingkai` | Aku hanya jalan kalau siap. | Aku cuma jalan kalau sudah siap. |
| `soal/L08-S3/pertanyaan` | Agar Pyt berjalan, isi dengan: | Supaya Pyt berjalan, isi dengan: |
| `soal/L08-S3/umpanBalik` | Kedua kondisi harus `True`. `true` dengan huruf kecil dianggap nama variabel. | Kedua syarat harus `True`. `true` dengan huruf kecil dianggap nama variabel. |
| `soal/L08-S3/templat/teks/bingkai` | Aku hanya jalan kalau `{a}` dan `{b}` sama-sama True. | Aku cuma jalan kalau `{a}` dan `{b}` sama-sama `True`. |
| `soal/L08-S4/bingkai` | Aku belum siap. Apa yang terjadi? | Aku belum siap. Terus gimana? |
| `soal/L08-S4/umpanBalik` | Kondisinya False, jadi isi `if` dilewati dan tidak ada yang tampil. | Syaratnya `False`, jadi isi `if` dilewati dan tidak ada yang muncul. |
| `soal/L08-S4/templat/teks/bingkai` | Isi `{v}` False. Apa yang terjadi? | `{v}` berisi `False`. Terus gimana? |
| `soal/L08-S5/pertanyaan` | Lampu menyala dan aku siap, jadi seharusnya aku jalan. Baris mana yang salah? | Jamurnya menyala dan aku siap, jadi seharusnya aku jalan. Baris mana yang salah? |
| `soal/L08-S5/umpanBalik` | Isi `if siap:` harus digeser satu langkah lagi, jadi 8 spasi. | Isi `if siap:` harus geser satu langkah lagi, jadi 8 spasi. |
| `soal/L08-S5/templat/teks/umpanBalik` | Isi `if {b}:` harus digeser satu langkah lagi, jadi 8 spasi. | Isi `if {b}:` harus geser satu langkah lagi, jadi 8 spasi. |
| `soal/L08-S6/bingkai` | Jamurnya padam. Tebak yang kuucapkan. | Jamurnya padam. Coba tebak aku bilang apa. |
| `soal/L08-S6/umpanBalik` | `if menyala:` False, jadi semua baris di dalamnya (A dan B) dilewati. Hanya C yang tampil. | `if menyala:` hasilnya `False`, jadi semua baris di dalamnya (A dan B) dilewati. Cuma C yang muncul. |
| `soal/L08-S6/templat/teks/umpanBalik` | `if menyala:` False, jadi semua baris di dalamnya ({x} dan {y}) dilewati. Hanya {z} yang tampil. | `if menyala:` hasilnya `False`, jadi semua baris di dalamnya ({x} dan {y}) dilewati. Cuma {z} yang muncul. |

## L09

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/1/teks` | Kalau semaknya tidak aman, aku belok kiri. Bantu aku berlatih dulu, ya! | Kalau semaknya tidak aman, aku lewat kiri saja. Kita periksa, yuk! |
| `adeganPenutup/0/teks` | Aku tidak tertusuk duri! | Fiuh, aku tidak kena duri! |
| `puzzle/0/misi/teks` | Semak di kanan berduri. Kalau semaknya tidak aman, Pyt belok kiri. Selain itu, Pyt belok kanan. | Semak di kanan berduri. Kalau semaknya tidak aman, Pyt belok kiri. Kalau aman, Pyt belok kanan. |
| `puzzle/0/instruksi` | Pilih tanda perbandingan, lalu susun cabangnya | Pilih tanda pembanding, lalu susun `if` dan `else` |
| `puzzle/0/petunjuk/0` | Pyt belok kiri kalau semaknya *tidak sama dengan* aman. | Pyt belok kiri kalau isi `semak` tidak sama dengan "aman". |
| `puzzle/0/petunjuk/1` | 1. Isi `semak` lebih dulu.<br>2. Pilih tanda yang berarti tidak sama dengan.<br>3. Belok kiri di dalam `if`, belok kanan di dalam `else`. | 1. Isi `semak` dulu.<br>2. Pilih tanda yang artinya "tidak sama dengan".<br>3. Belok kiri di dalam `if`, belok kanan di dalam `else`. |
| `puzzle/0/umpanBalik/0/isi` | `semak` berisi "berduri", jadi `semak != "aman"` bernilai True dan Pyt belok kiri. | `semak` berisi "berduri", jadi `semak != "aman"` hasilnya `True` dan Pyt belok kiri. |
| `puzzle/0/umpanBalik/1/ucapan` | Aduh, berduri! | Aduh, durinya tajam! |
| `puzzle/0/umpanBalik/1/isi` | Kondisinya bernilai False, jadi `else` yang berjalan. `==` berarti sama dengan; untuk memeriksa *tidak aman*, pakai `!=`.  | Syaratnya `False`, jadi yang jalan bagian `else`. `==` artinya "sama dengan". Untuk memeriksa "tidak aman", pakai `!=`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Tanda perbandingan tertukar | Tanda pembanding tertukar |
| `puzzle/0/umpanBalik/2/ucapan` | Kodenya tidak bisa dibaca… | Kodenya tidak bisa kubaca… |
| `puzzle/0/umpanBalik/2/isi` | `else:` harus berada tepat setelah isi `if`, sejajar dengan `if`-nya. | `else:` harus tepat setelah isi `if`, sejajar dengan `if`-nya. |
| `puzzle/0/umpanBalik/3/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/3/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/4/ucapan` | semak itu apa? | Semaknya kenapa? |
| `puzzle/0/umpanBalik/5/ucapan` | Hmm… | Hmm, aku belum menghindar… |
| `puzzle/0/umpanBalik/5/isi` | Pyt harus belok tepat satu kali: ke kiri, karena semaknya berduri. | Pyt harus belok tepat sekali: ke kiri, karena semaknya berduri. |
| `soal/L09-S1/bingkai` | Cuacanya cerah. Apa kata Pyt? | Cuacanya cerah. Aku bilang apa? |
| `soal/L09-S1/umpanBalik` | "cerah" tidak sama dengan "hujan", jadi kondisinya True. | "cerah" tidak sama dengan "hujan", jadi syaratnya `True`. |
| `soal/L09-S1/templat/teks/bingkai` | Cuacanya {c}. Apa kata Pyt? | Cuacanya {c}. Aku bilang apa? |
| `soal/L09-S2/bingkai` | Ada tanda baru! | Ada tanda baru, nih! |
| `soal/L09-S2/pernyataan` | `!=` artinya tidak sama dengan. | `!=` artinya "tidak sama dengan". |
| `soal/L09-S2/umpanBalik` | `a != b` bernilai True kalau isi `a` dan `b` berbeda. | `a != b` hasilnya `True` kalau isi `a` dan `b` berbeda. |
| `soal/L09-S3/bingkai` | Jalannya licin, aku harus pelan. | Jalannya licin, aku harus pelan-pelan. |
| `soal/L09-S3/pertanyaan` | Agar yang tampil `Pelan-pelan`, isi dengan: | Supaya muncul `Pelan-pelan`, isi dengan: |
| `soal/L09-S3/templat/teks/bingkai` | Jalannya {j}, aku harus pelan. | Jalannya {j}, aku harus pelan-pelan. |
| `soal/L09-S4/umpanBalik` | Isinya sama, jadi `!=` bernilai False dan `else` yang berjalan. | Isinya sama, jadi `!=` hasilnya `False` dan yang jalan bagian `else`. |
| `soal/L09-S5/bingkai` | Semaknya berduri, tapi aku diam saja! | Semaknya berduri, tapi aku tidak menghindar! |
| `soal/L09-S5/umpanBalik` | `==` berarti "sama dengan". Aku harus menghindar kalau semaknya tidak aman, jadi pakai `!=`. | `==` artinya "sama dengan". Aku harus menghindar kalau semaknya tidak aman, jadi pakai `!=`. |
| `soal/L09-S5/templat/teks/bingkai` | Semaknya {s}, tapi aku diam saja! | Semaknya {s}, tapi aku tidak menghindar! |
| `soal/L09-S6/bingkai` | Angka juga bisa dibandingkan. | Angka juga bisa dibandingkan, lho. |
| `soal/L09-S6/umpanBalik` | 5 sama dengan 5, jadi `angka != 5` bernilai False. | 5 sama dengan 5, jadi `angka != 5` hasilnya `False`. |

## L10

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Ada tiga jalan di tebing dan angka 7 di papan. Hanya satu jalan yang menuju Mira. | Di tebing ada tiga jalan, dan papan di sana bertuliskan angka 7. Hanya satu jalan yang menuju Mira. |
| `adeganPembuka/1/teks` | Tiga jalan, satu papan. Bantu aku berlatih dulu, ya! | Tiga jalan, satu papan. Yang mana jalan ke Mira, ya? |
| `puzzle/0/misi/teks` | Angka di papan adalah 7. Kalau angkanya kurang dari 5, Pyt belok kiri. Kalau lebih dari 5, Pyt jalan lurus ke Mira. Selain itu, Pyt belok kanan. | Angka di papan 7. Kalau kurang dari 5, Pyt belok kiri. Kalau lebih dari 5, Pyt jalan lurus ke Mira. Selain itu, Pyt belok kanan. |
| `puzzle/0/misi/perintahBaru/0/arti` | kondisi berikutnya, diperiksa kalau kondisi sebelumnya tidak benar | syarat berikutnya, diperiksa kalau syarat sebelumnya tidak benar |
| `puzzle/0/instruksi` | Baris angka = 7 sudah ada. Susun if, elif, dan else di bawahnya | Baris `angka = 7` sudah ada. Susun `if`, `elif`, dan `else` di bawahnya |
| `puzzle/0/petunjuk/0` | Angkanya 7. Python memeriksa kondisi dari atas dan hanya menjalankan yang pertama benar. | Angkanya 7. Python memeriksa syarat dari atas, dan hanya menjalankan yang pertama benar. |
| `puzzle/0/petunjuk/1` | 1. Urutkan `if`, lalu `elif`, lalu `else`.<br>2. Setiap kondisi punya satu perintah yang digeser ke kanan.<br>3. Untuk `elif`, pilih tanda yang benar untuk angka 7. | 1. Urutkan `if`, lalu `elif`, lalu `else`.<br>2. Setiap syarat punya satu perintah yang digeser ke kanan.<br>3. Untuk `elif`, pilih tanda yang benar untuk angka 7. |
| `puzzle/0/umpanBalik/0/isi` | `angka < 5` tidak benar, jadi Python memeriksa `elif angka > 5`. Itu benar untuk 7, jadi Pyt jalan lurus ke Mira dan bagian `else` dilewati. | `angka < 5` tidak benar, jadi Python lanjut memeriksa `elif angka > 5`. Untuk 7 itu benar, jadi Pyt jalan lurus ke Mira dan `else` dilewati. |
| `puzzle/0/umpanBalik/1/ucapan` | Mira tidak di sini… | Mira nggak ada di sini… |
| `puzzle/0/umpanBalik/1/isi` | Untuk angka 7, kondisi yang benar adalah "lebih dari 5". Periksa tanda di `elif` dan perintah mana yang ada di bawah setiap kondisi. | Untuk angka 7, yang benar itu "lebih dari 5". Cek tanda di `elif` dan perintah di bawah tiap syarat. |
| `puzzle/0/umpanBalik/1/kesalahan` | Tertukar antara `<` dan `>` | Tertukar `<` dan `>` |
| `puzzle/0/umpanBalik/2/ucapan` | Bukan jalan ini… | Bukan jalan ini, deh… |
| `puzzle/0/umpanBalik/2/isi` | `else` hanya dijalankan kalau semua kondisi di atasnya tidak benar. Untuk angka 7, `elif angka > 5` sudah benar. | `else` cuma jalan kalau semua syarat di atasnya tidak benar. Untuk angka 7, `elif angka > 5` sudah benar. |
| `puzzle/0/umpanBalik/2/kesalahan` | Salah memilih kondisi yang benar | Salah memilih syarat yang benar |
| `puzzle/0/umpanBalik/3/ucapan` | Aku harus ke mana? | Aku harus lewat mana? |
| `puzzle/0/umpanBalik/3/isi` | Tidak ada perintah gerak yang dijalankan. Pastikan setiap kondisi punya satu perintah yang digeser ke kanan di bawahnya. | Tidak ada perintah gerak yang jalan. Pastikan tiap syarat punya satu perintah yang digeser ke kanan di bawahnya. |
| `puzzle/0/umpanBalik/3/kesalahan` | Perintah tidak masuk ke dalam kondisi | Perintah tidak masuk ke dalam syarat |
| `puzzle/0/umpanBalik/4/ucapan` | Kodenya tidak bisa dibaca… | Kodenya tidak bisa kubaca… |
| `puzzle/0/umpanBalik/4/isi` | `elif` dan `else` hanya boleh muncul tepat setelah bagian `if`. Untuk memeriksa nilai pakai `<`, `>`, atau `==`, bukan `=`. | `elif` dan `else` harus tepat setelah bagian `if`. Untuk membandingkan pakai `<`, `>`, atau `==`, bukan `=`. |
| `puzzle/0/umpanBalik/4/kesalahan` | Susunan if, elif, else tidak sesuai aturan | Susunan `if`, `elif`, `else` belum sesuai aturan |
| `puzzle/0/umpanBalik/5/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/5/isi` | Perintah di bawah `if`, `elif`, dan `else` digeser ke kanan satu langkah. Kondisinya sendiri tetap rata kiri. | Perintah di bawah `if`, `elif`, dan `else` digeser ke kanan satu langkah. Syaratnya sendiri tetap rata kiri. |
| `puzzle/0/umpanBalik/5/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/6/ucapan` | Aku jadi bingung arah… | Aduh, aku jadi bingung arah… |
| `puzzle/0/umpanBalik/6/isi` | Pyt cukup menjalankan satu perintah gerak, yaitu yang ada di bawah kondisi yang benar. | Pyt cukup menjalankan satu perintah gerak, yaitu yang ada di bawah syarat yang benar. |
| `puzzle/0/umpanBalik/6/kesalahan` | Perintah gerak ada di luar kondisi | Perintah gerak ada di luar syarat |
| `soal/L10-S1/bingkai` | Di tebing ada angka di papan. Aku bandingkan dulu. | Ada angka di papan. Aku bandingkan dulu, ya. |
| `soal/L10-S2/bingkai` | Ada tiga jalan. Bisakah aku lewat lebih dari satu? | Ada tiga jalan. Aku bisa lewat lebih dari satu, nggak? |
| `soal/L10-S2/pernyataan` | Pada `if`–`elif`–`else`, Python bisa menjalankan lebih dari satu cabang. | Pada `if`–`elif`–`else`, Python bisa menjalankan lebih dari satu bagian. |
| `soal/L10-S2/umpanBalik` | Python memeriksa dari atas dan hanya menjalankan cabang pertama yang kondisinya `True`. | Python memeriksa dari atas dan cuma menjalankan bagian pertama yang syaratnya `True`. |
| `soal/L10-S3/bingkai` | Papannya bertuliskan 3. Jalan mana yang kupilih? | Papannya bertuliskan 3. Aku lewat jalan mana? |
| `soal/L10-S3/umpanBalik` | `3 < 5` bernilai `True`, jadi cabang pertama yang berjalan. | `3 < 5` hasilnya `True`, jadi bagian pertama yang jalan. |
| `soal/L10-S3/templat/teks/bingkai` | Papannya bertuliskan {a}. Jalan mana yang kupilih? | Papannya bertuliskan {a}. Aku lewat jalan mana? |
| `soal/L10-S4/bingkai` | Sekarang papannya 5. Jalan mana yang kupilih? | Sekarang papannya 5. Aku lewat jalan mana? |
| `soal/L10-S4/umpanBalik` | 5 tidak lebih kecil dan tidak lebih besar dari 5, jadi yang berjalan `else`. | 5 tidak lebih kecil dan tidak lebih besar dari 5, jadi yang jalan `else`. |
| `soal/L10-S4/templat/teks/bingkai` | Sekarang papannya {a}. Jalan mana yang kupilih? | Sekarang papannya {a}. Aku lewat jalan mana? |
| `soal/L10-S4/templat/teks/umpanBalik` | {a} tidak lebih kecil dan tidak lebih besar dari {a}, jadi yang berjalan `else`. | {a} tidak lebih kecil dan tidak lebih besar dari {a}, jadi yang jalan `else`. |
| `soal/L10-S5/bingkai` | Papannya 7. Ayo periksa satu per satu. | Papannya 7. Yuk, periksa satu per satu. |
| `soal/L10-S5/umpanBalik` | Cabang `elif` berjalan, jadi Pyt belok kanan. | Bagian `elif` yang jalan, jadi Pyt belok kanan. |
| `soal/L10-S5/templat/teks/bingkai` | Papannya {a}. Ayo periksa satu per satu. | Papannya {a}. Yuk, periksa satu per satu. |
| `soal/L10-S6/bingkai` | Angka 9 cocok untuk dua jalan. Mana yang kupilih? | Angka 9 cocok untuk dua jalan. Aku pilih yang mana? |
| `soal/L10-S6/umpanBalik` | Kedua kondisi `True`, tetapi setelah cabang pertama berjalan, sisanya dilewati. | Dua syaratnya `True`, tapi begitu bagian pertama jalan, sisanya dilewati. |
| `soal/L10-S6/templat/teks/bingkai` | Angka {a} cocok untuk dua jalan. Mana yang kupilih? | Angka {a} cocok untuk dua jalan. Aku pilih yang mana? |

## L11

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/1/teks` | Sungainya deras! Ada tiga batu dan tepi seberang. Bantu aku berlatih dulu, ya! | Sungainya deras! Tiga batu, lalu tepi seberang. Hitung lompatanku, ya! |
| `adeganPenutup/0/teks` | Sampai! | Sampai juga! |
| `puzzle/0/misi/teks` | Suruh Pyt melompat empat kali, melewati tiga batu sampai ke seberang. Setelah sampai, Pyt berseru "Sampai!". | Suruh Pyt melompat empat kali, lewat tiga batu sampai ke seberang. Setelah sampai, Pyt berseru "Sampai!". |
| `puzzle/0/instruksi` | Pilih jumlah ulangan, lalu geser baris yang diulang | Pilih jumlah ulangan, lalu geser baris yang mau diulang |
| `puzzle/0/petunjuk/1` | 1. Isi `range` dengan jumlah lompatan.<br>2. Geser `pyt.lompat()` ke kanan agar diulang.<br>3. Baris yang cukup dijalankan sekali tidak digeser. | 1. Isi `range` dengan jumlah lompatan.<br>2. Geser `pyt.lompat()` ke kanan supaya diulang.<br>3. Baris yang cukup jalan sekali tidak digeser. |
| `puzzle/0/umpanBalik/1/isi` | `print("Sampai!")` ikut digeser, jadi ikut diulang. Ratakan ke kiri agar diucapkan sekali setelah perulangan. | `print("Sampai!")` ikut digeser, jadi ikut diulang. Ratakan ke kiri supaya diucapkan sekali di akhir. |
| `puzzle/0/umpanBalik/2/ucapan` | Belum sampai… | Belum sampai, nih… |
| `puzzle/0/umpanBalik/2/isi` | Pyt perlu empat lompatan: batu 1, batu 2, batu 3, lalu seberang. Periksa angka di dalam `range` dan urutan barisnya. | Pyt perlu empat lompatan: batu 1, batu 2, batu 3, lalu seberang. Cek angka di `range` dan urutan barisnya. |
| `puzzle/0/umpanBalik/3/ucapan` | Lompat tiga kali sekaligus? | Lompat tiga kali sekaligus? Nggak bisa! |
| `puzzle/0/umpanBalik/3/isi` | `pyt.lompat()` tidak menerima angka di dalam kurung (`TypeError`). Untuk melompat beberapa kali, ulangi dengan `for`. | `pyt.lompat()` tidak menerima angka di dalam kurung (`TypeError`). Untuk melompat berkali-kali, ulangi dengan `for`. |
| `puzzle/0/umpanBalik/4/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/4/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/5/ucapan` | Hmm, ada yang kurang pas… | Hmm, kok rasanya kurang pas… |
| `soal/L11-S1/umpanBalik` | `range(3)` membuat isi perulangan berjalan 3 kali. | `range(3)` membuat isi perulangan jalan 3 kali. |
| `soal/L11-S1/templat/teks/umpanBalik` | `range({n})` membuat isi perulangan berjalan {n} kali. | `range({n})` membuat isi perulangan jalan {n} kali. |
| `soal/L11-S2/bingkai` | Berapa kali aku melompat dengan angka ini? | Dengan angka ini, aku melompat berapa kali? |
| `soal/L11-S2/pernyataan` | `range(4)` membuat perulangan berjalan 4 kali. | `range(4)` membuat perulangan jalan 4 kali. |
| `soal/L11-S2/umpanBalik` | Angka di `range()` adalah jumlah putaran. | Angka di `range()` itu jumlah putarannya. |
| `soal/L11-S3/umpanBalik` | `print("Sampai!")` tidak menjorok, jadi hanya berjalan sekali setelah perulangan selesai. | `print("Sampai!")` rata kiri, jadi cuma jalan sekali setelah perulangan selesai. |
| `soal/L11-S4/bingkai` | Eh, seruanku ikut menjorok. Apa yang terjadi? | Eh, seruanku ikut digeser. Terus gimana? |
| `soal/L11-S4/umpanBalik` | Kedua baris menjorok, jadi keduanya ikut diulang. | Dua baris itu sama-sama digeser, jadi dua-duanya ikut diulang. |
| `soal/L11-S5/bingkai` | Tiga batu ditambah tepi seberang. Berapa kali aku harus melompat? | Tiga batu, lalu tepi seberang. Aku harus lompat berapa kali? |
| `soal/L11-S5/pertanyaan` | Agar `lompat` tampil 4 kali, isi dengan: | Supaya `lompat` muncul 4 kali, isi dengan: |
| `soal/L11-S5/umpanBalik` | `range(4)` berarti 4 putaran. | `range(4)` artinya 4 putaran. |
| `soal/L11-S5/templat/teks/bingkai` | {batu} batu ditambah tepi seberang. Berapa kali aku harus melompat? | {batu} batu, lalu tepi seberang. Aku harus lompat berapa kali? |
| `soal/L11-S5/templat/teks/pertanyaan` | Agar `lompat` tampil {n} kali, isi dengan: | Supaya `lompat` muncul {n} kali, isi dengan: |
| `soal/L11-S5/templat/teks/umpanBalik` | `range({n})` berarti {n} putaran. | `range({n})` artinya {n} putaran. |
| `soal/L11-S6/bingkai` | Aku cuma melompat sekali. Ada yang salah? | Lho, aku cuma lompat sekali? |
| `soal/L11-S6/pertanyaan` | Kode ini seharusnya membuat Pyt lompat 3 kali, tetapi Pyt hanya lompat sekali. | Seharusnya aku lompat 3 kali, tapi cuma sekali. Baris mana yang salah? |
| `soal/L11-S6/umpanBalik` | `pyt.lompat()` harus menjorok supaya masuk ke dalam perulangan. | `pyt.lompat()` harus digeser ke kanan supaya masuk ke dalam perulangan. |
| `soal/L11-S6/templat/teks/pertanyaan` | Kode ini seharusnya membuat Pyt lompat {n} kali, tetapi Pyt hanya lompat sekali. | Seharusnya aku lompat {n} kali, tapi cuma sekali. Baris mana yang salah? |

## L12

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Batu di sungai kini bernomor 1, 2, dan 3. Pyt ingin menyebut nomor setiap batu yang diinjaknya. | Batu-batu di sungai kini bernomor 1, 2, dan 3. Pyt ingin menyebut nomor setiap batu yang diinjaknya. |
| `adeganPembuka/1/teks` | Batunya sekarang bernomor! Bantu aku berlatih dulu, ya! | Batunya ada nomornya! Aku mau menyebut nomornya sambil lompat. |
| `adeganPenutup/0/teks` | Satu, dua, tiga! | Satu, dua, tiga! Hore! |
| `puzzle/0/misi/perintahBaru/0/arti` | angka 1 sampai 3 | angka 1 sampai 3 (4 tidak ikut) |
| `puzzle/0/misi/perintahBaru/1/arti` | menyebut isi i pada putaran itu | menyebut isi `i` di putaran itu |
| `puzzle/0/instruksi` | Pilih batas range, lalu susun isi perulangannya | Pilih batas `range`, lalu susun isi perulangannya |
| `puzzle/0/umpanBalik/0/isi` | `range(1, 4)` memberi `i` nilai 1, 2, lalu 3. Di setiap putaran Pyt melompat, lalu menyebut isi `i`. | `range(1, 4)` memberi `i` angka 1, 2, lalu 3. Di setiap putaran Pyt melompat, lalu menyebut isi `i`. |
| `puzzle/0/umpanBalik/1/ucapan` | Batu ketiga terlewat! | Batu ketiga kelewatan! |
| `puzzle/0/umpanBalik/1/judul` | Pyt hanya sampai batu 2 | Pyt cuma sampai batu 2 |
| `puzzle/0/umpanBalik/1/isi` | `range` berhenti sebelum angka batasnya. `range(1, 3)` hanya memberi 1 dan 2. Pakai batas 4. | `range` berhenti sebelum angka batasnya, jadi `range(1, 3)` cuma memberi 1 dan 2. Pakai batas 4. |
| `puzzle/0/umpanBalik/1/kesalahan` | Mengira range ikut menyertakan angka batas | Mengira `range` ikut menyertakan angka batas |
| `puzzle/0/umpanBalik/2/ucapan` | Batu nol? | Batu nol? Nggak ada batu nol! |
| `puzzle/0/umpanBalik/2/kesalahan` | Mengira range selalu mulai dari 1 | Mengira `range` selalu mulai dari 1 |
| `puzzle/0/umpanBalik/3/ucapan` | i itu apa? | `i` itu apa? |
| `puzzle/0/umpanBalik/3/isi` | `i` baru ada di dalam perulangan `for`. `print(i)` di atas perulangan belum mengenalnya (`NameError`). | `i` baru ada di dalam perulangan `for`. `print(i)` di atas perulangan belum kenal `i` (`NameError`). |
| `puzzle/0/umpanBalik/4/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/4/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/5/ucapan` | Urutannya aneh… | Urutannya kok aneh… |
| `puzzle/0/umpanBalik/5/isi` | Di setiap putaran, Pyt melompat dulu, baru menyebut nomor batu. Keduanya harus digeser masuk ke dalam `for`. | Di setiap putaran, Pyt lompat dulu, baru menyebut nomor batunya. Dua-duanya harus digeser masuk ke dalam `for`. |
| `soal/L12-S3/bingkai` | Batunya kuberi nomor mulai dari 1. Apa ini betul? | Batunya kuberi nomor mulai dari 1. Ini benar, nggak? |
| `soal/L12-S3/umpanBalik` | Batas akhir tidak ikut. Hasilnya 1, 2, 3. | Batas akhirnya tidak ikut, jadi hasilnya 1, 2, 3. |
| `soal/L12-S4/bingkai` | Ayo ikuti isi `i` di setiap putaran. | Yuk, ikuti isi `i` di setiap putaran. |
| `soal/L12-S4/umpanBalik` | Nilai `i` naik satu setiap putaran dan berhenti sebelum 5. | Isi `i` naik satu tiap putaran dan berhenti sebelum 5. |
| `soal/L12-S4/templat/teks/umpanBalik` | Nilai `i` naik satu setiap putaran dan berhenti sebelum {b}. | Isi `i` naik satu tiap putaran dan berhenti sebelum {b}. |
| `soal/L12-S5/pertanyaan` | Agar tampil 1 sampai 5, isi dengan: | Supaya muncul 1 sampai 5, isi dengan: |
| `soal/L12-S5/umpanBalik` | Batas akhir harus satu lebih besar dari angka terakhir yang ingin ditampilkan. | Batas akhirnya harus satu lebih besar dari angka terakhir yang mau dimunculkan. |
| `soal/L12-S5/templat/teks/pertanyaan` | Agar tampil 1 sampai {n}, isi dengan: | Supaya muncul 1 sampai {n}, isi dengan: |
| `soal/L12-S6/petunjuk/0` | Angka 1 sampai 3 datang dari `range` yang dimulai dari 1. `print("Selesai")` berjalan sekali, setelah perulangan. | Angka 1 sampai 3 datang dari `range` yang mulai dari 1. `print("Selesai")` jalan sekali, setelah perulangan. |
| `soal/L12-S6/umpanBalik` | `range(3)` dimulai dari 0, jadi tidak cocok untuk menghitung 1, 2, 3. | `range(3)` mulai dari 0, jadi tidak cocok untuk menghitung 1, 2, 3. |

## L13

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Masih ada tiga lompatan lagi ke seberang sungai. Pyt ingin menyebut sisa lompatannya sebelum melompat. | Tinggal tiga lompatan lagi ke seberang sungai. Pyt ingin menyebut sisa lompatannya sebelum melompat. |
| `adeganPembuka/1/teks` | Tiga, dua, satu… Bantu aku berlatih dulu, ya! | Tiga, dua, satu… Yuk, kita hitung mundur bareng! |
| `puzzle/0/misi/perintahBaru/0/arti` | isi sisa berkurang 1 | isi `sisa` berkurang 1 |
| `puzzle/0/instruksi` | Susun isi perulangan dan geser ke kanan | Susun isi perulangan, lalu geser ke kanan |
| `puzzle/0/umpanBalik/0/ucapan` | Sampai! | Sampai di seberang! |
| `puzzle/0/umpanBalik/1/ucapan` | Kok makin banyak? | Lho, kok makin banyak? |
| `puzzle/0/umpanBalik/1/isi` | `sisa = sisa + 1` menambah, bukan mengurangi. Untuk hitung mundur, pakai `sisa = sisa - 1`. | `sisa = sisa + 1` itu menambah, bukan mengurangi. Untuk hitung mundur, pakai `sisa = sisa - 1`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Menambah padahal seharusnya mengurangi | Menambah, padahal harusnya mengurangi |
| `puzzle/0/umpanBalik/2/ucapan` | Tiga terus? | Tiga… tiga… tiga terus? |
| `puzzle/0/umpanBalik/2/isi` | `sisa` tidak berubah di dalam perulangan. Geser `sisa = sisa - 1` ke dalam perulangan. | `sisa` tidak berubah di dalam perulangan. Geser `sisa = sisa - 1` masuk ke perulangan. |
| `puzzle/0/umpanBalik/3/ucapan` | Kurang satu! | Kok hitunganku kurang satu? |
| `puzzle/0/umpanBalik/4/ucapan` | sisa itu apa? | `sisa` itu apa? |
| `puzzle/0/umpanBalik/5/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/5/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/6/ucapan` | Hmm… | Hmm, hitungannya belum pas… |
| `soal/L13-S1/bingkai` | Aku menghitung mundur. | Aku menghitung mundur, nih. |
| `soal/L13-S2/bingkai` | Ikuti sisa kerikilku. | Ikuti sisa kerikilku, ya. |
| `soal/L13-S2/umpanBalik` | Setiap putaran `sisa` berkurang 1: 4, 3, lalu 2. | Tiap putaran `sisa` berkurang 1: 4, 3, lalu 2. |
| `soal/L13-S2/templat/teks/umpanBalik` | Setiap putaran `sisa` berkurang 1: {d1}, {d2}, lalu {d3}. | Tiap putaran `sisa` berkurang 1: {d1}, {d2}, lalu {d3}. |
| `soal/L13-S4/pertanyaan` | Agar yang tampil 0, isi dengan: | Supaya yang muncul 0, isi dengan: |
| `soal/L13-S5/bingkai` | Aku menyebut tiga terus! | Kok aku bilang tiga terus? |
| `soal/L13-S5/umpanBalik` | Baris 4 tidak menjorok, jadi baru berjalan setelah perulangan selesai. | Baris 4 tidak digeser, jadi baru jalan setelah perulangan selesai. |
| `soal/L13-S5/templat/teks/bingkai` | Aku menyebut {kata} terus! | Kok aku bilang {kata} terus? |
| `soal/L13-S6/bingkai` | Berapa sisanya di akhir? | Di akhir sisanya berapa? |
| `soal/L13-S6/umpanBalik` | Dua putaran, masing-masing mengurangi 1: 2, 1, 0. | Dua putaran, tiap putaran dikurangi 1: 2, 1, 0. |
| `soal/L13-S6/templat/teks/umpanBalik` | {kali} putaran, masing-masing mengurangi 1: {urut}. | {kali} putaran, tiap putaran dikurangi 1: {urut}. |

## L14

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/1/teks` | Berapa kerikil yang kukumpulkan nanti? Bantu aku berlatih dulu, ya! | Nanti kerikilku jadi berapa, ya? Bantu aku menghitungnya! |
| `puzzle/0/misi/teks` | Suruh Pyt melompat ke batu 1, 2, dan 3. Di setiap batu, tambahkan kerikil sebanyak nomor batunya. Setelah selesai, Pyt menyebut jumlahnya. | Suruh Pyt melompat ke batu 1, 2, dan 3. Di setiap batu, tambah kerikilnya sebanyak nomor batu itu. Setelah selesai, Pyt menyebut jumlahnya. |
| `puzzle/0/misi/perintahBaru/0/arti` | menambah isi i ke jumlah kerikil | menambah isi `i` ke jumlah kerikil |
| `puzzle/0/instruksi` | Pilih batas range, lalu susun isinya | Pilih batas `range`, lalu susun isinya |
| `puzzle/0/umpanBalik/0/isi` | `i` bernilai 1, 2, lalu 3. Setiap putaran `kerikil` bertambah sebanyak `i`: 1, 3, lalu 6. | `i` berisi 1, 2, lalu 3. Tiap putaran `kerikil` bertambah sebanyak `i`: 1, 3, lalu 6. |
| `puzzle/0/umpanBalik/1/isi` | Kerikilnya kurang. Tambah sebanyak nomor batu dengan `kerikil + i`, dan pakai `range(1, 4)` agar batu 3 ikut. | Kerikilnya kurang. Tambah sebanyak nomor batu dengan `kerikil + i`, dan pakai `range(1, 4)` supaya batu 3 ikut. |
| `puzzle/0/umpanBalik/2/ucapan` | Aku menyebut terus! | Aku menyebut terus-terusan! |
| `puzzle/0/umpanBalik/2/isi` | `print(kerikil)` ikut diulang. Taruh rata kiri, setelah perulangan, agar jumlahnya disebut sekali. | `print(kerikil)` ikut diulang. Taruh rata kiri setelah perulangan, supaya jumlahnya disebut sekali. |
| `puzzle/0/umpanBalik/3/ucapan` | kerikil itu apa? | `kerikil` itu apa? |
| `puzzle/0/umpanBalik/4/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/4/isi` | Baris yang diulang digeser ke kanan satu langkah di bawah `for`. `print` jumlahnya rata kiri. | Baris yang diulang digeser ke kanan satu langkah di bawah `for`. `print` jumlahnya tetap rata kiri. |
| `puzzle/0/umpanBalik/4/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/5/ucapan` | Hmm… | Hmm, kerikilnya belum pas… |
| `soal/L14-S3/bingkai` | Di mana aku mulai menghitung? | Aku mulai menghitung dari mana? |
| `soal/L14-S3/umpanBalik` | Kalau diisi 0 di dalam perulangan, jumlahnya kembali nol setiap putaran. | Kalau diisi 0 di dalam perulangan, jumlahnya balik ke nol di setiap putaran. |
| `soal/L14-S4/pertanyaan` | Agar yang tampil 10, isi dengan: | Supaya yang muncul 10, isi dengan: |
| `soal/L14-S4/templat/teks/pertanyaan` | Agar yang tampil {hasil}, isi dengan: | Supaya yang muncul {hasil}, isi dengan: |
| `soal/L14-S5/bingkai` | Kerikilku cuma tiga! | Lho, kerikilku cuma tiga! |
| `soal/L14-S5/umpanBalik` | `+ 1` hanya menghitung banyak putaran. Tambah `i` untuk menjumlahkan nomor batunya. | `+ 1` cuma menghitung banyaknya putaran. Tambahkan `i` supaya nomor batunya yang dijumlahkan. |
| `soal/L14-S5/templat/teks/bingkai` | Kerikilku cuma {kata}! | Lho, kerikilku cuma {kata}! |
| `soal/L14-S6/umpanBalik` | Tiga putaran, masing-masing menambah 2: 2, 4, 6. | Tiga putaran, tiap putaran menambah 2: 2, 4, 6. |
| `soal/L14-S6/templat/teks/umpanBalik` | {kali} putaran, masing-masing menambah {k}: {urut}. | {kali} putaran, tiap putaran menambah {k}: {urut}. |

## L15

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Di seberang sungai berdiri tiga pohon. Kai, saudara Pyt yang berkacamata, menunggu di pohon ketiga. | Di seberang sungai ada tiga pohon. Kai, saudara Pyt yang berkacamata, menunggu di pohon ketiga. |
| `adeganPembuka/1/teks` | Aku mau menghitung pohon sampai ke Kai. Bantu aku berlatih dulu, ya! | Aku mau menghitung pohon sampai ketemu Kai. Temani aku, ya! |
| `adeganPenutup/0/teks` | Tiga pohon, dan ini Kai! | Tiga pohon, dan itu Kai! |
| `puzzle/0/misi/perintahBaru/0/arti` | tambah satu ke isi jumlah | tambah satu ke isi `jumlah` |
| `puzzle/0/petunjuk/0` | Pyt berjalan ke tiga pohon. Hitungan dimulai dari 0 sekali saja, sebelum Pyt berjalan. | Pyt berjalan ke tiga pohon. Hitungannya mulai dari 0, cukup sekali, sebelum Pyt berjalan. |
| `puzzle/0/petunjuk/1` | 1. Isi `jumlah` dengan 0 paling atas.<br>2. Di dalam perulangan, Pyt berjalan lalu menambah hitungan.<br>3. Setelah perulangan, sebut `jumlah`, lalu sapa Kai. | 1. Isi `jumlah` dengan 0 paling atas.<br>2. Di dalam perulangan, Pyt berjalan lalu hitungannya ditambah.<br>3. Setelah perulangan, sebut `jumlah`, lalu sapa Kai. |
| `puzzle/0/umpanBalik/0/isi` | `jumlah` dimulai dari 0 dan bertambah 1 di setiap putaran, jadi setelah tiga putaran isinya 3. Pyt menyebutnya, lalu menyapa Kai. | `jumlah` mulai dari 0 dan bertambah 1 tiap putaran, jadi setelah tiga putaran isinya 3. Pyt menyebutnya, lalu menyapa Kai. |
| `puzzle/0/umpanBalik/1/judul` | Pyt hanya menyebut 1 | Pyt cuma menyebut 1 |
| `puzzle/0/umpanBalik/1/isi` | `jumlah = 0` di dalam perulangan membuat hitungan mulai dari nol lagi di setiap putaran. Taruh sekali saja di atas `for`. | `jumlah = 0` di dalam perulangan membuat hitungan balik ke nol tiap putaran. Taruh sekali saja di atas `for`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Nilai awal ditaruh di dalam perulangan | Isi awal ditaruh di dalam perulangan |
| `puzzle/0/umpanBalik/2/ucapan` | Kai mana, ya? | Kai di mana, ya? |
| `puzzle/0/umpanBalik/2/isi` | `range(2)` hanya mengulang dua kali. Pohonnya ada tiga, jadi pakai `range(3)`. | `range(2)` cuma mengulang dua kali. Pohonnya ada tiga, jadi pakai `range(3)`. |
| `puzzle/0/umpanBalik/3/ucapan` | Pohonnya sudah habis! | Lho, pohonnya sudah habis! |
| `puzzle/0/umpanBalik/3/isi` | `range(4)` membuat Pyt berjalan empat kali, padahal pohonnya hanya tiga. Pakai `range(3)`. | `range(4)` membuat Pyt berjalan empat kali, padahal pohonnya cuma tiga. Pakai `range(3)`. |
| `puzzle/0/umpanBalik/4/ucapan` | Jadi, berapa pohonnya? | Jadi, pohonnya ada berapa? |
| `puzzle/0/umpanBalik/4/judul` | Kai sudah disapa, hitungannya belum pas | Kai sudah disapa, tapi hitungannya belum pas |
| `puzzle/0/umpanBalik/4/kesalahan` | Posisi print belum pas | Letak `print` belum pas |
| `puzzle/0/umpanBalik/5/ucapan` | jumlah itu apa? | `jumlah` itu apa? |
| `puzzle/0/umpanBalik/6/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/6/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/7/ucapan` | Urutannya aneh… | Urutannya kok aneh… |
| `puzzle/0/umpanBalik/7/isi` | Di dalam perulangan Pyt berjalan dan menambah hitungan. Setelah perulangan selesai, Pyt menyebut `jumlah`, lalu menyapa Kai. | Di dalam perulangan Pyt berjalan dan hitungannya ditambah. Setelah perulangan selesai, Pyt menyebut `jumlah`, lalu menyapa Kai. |
| `soal/L15-S1/umpanBalik` | Sisi kanan dihitung dulu (0 + 1), lalu hasilnya disimpan kembali ke `jumlah`. | Yang di kanan dihitung dulu (0 + 1), lalu hasilnya disimpan lagi ke `jumlah`. |
| `soal/L15-S1/templat/teks/umpanBalik` | Sisi kanan dihitung dulu ({a} + {k}), lalu hasilnya disimpan kembali ke `jumlah`. | Yang di kanan dihitung dulu ({a} + {k}), lalu hasilnya disimpan lagi ke `jumlah`. |
| `soal/L15-S2/bingkai` | Setiap putaran, hitunganku bertambah. | Tiap putaran, hitunganku bertambah. |
| `soal/L15-S2/umpanBalik` | Setiap putaran menambah satu ke nilai sebelumnya. | Tiap putaran menambah satu ke isi sebelumnya. |
| `soal/L15-S2/templat/teks/umpanBalik` | Setiap putaran menambah {k} ke nilai sebelumnya. | Tiap putaran menambah {k} ke isi sebelumnya. |
| `soal/L15-S3/bingkai` | Kali ini aku menambah dua setiap putaran. | Kali ini aku menambah dua tiap putaran. |
| `soal/L15-S3/umpanBalik` | 4 putaran, masing-masing menambah 2. | 4 putaran, tiap putaran menambah 2. |
| `soal/L15-S3/templat/teks/bingkai` | Kali ini aku menambah {kata} setiap putaran. | Kali ini aku menambah {kata} tiap putaran. |
| `soal/L15-S3/templat/teks/umpanBalik` | {n} putaran, masing-masing menambah {k}. | {n} putaran, tiap putaran menambah {k}. |
| `soal/L15-S4/umpanBalik` | `print` ada di dalam perulangan, jadi nilai ditampilkan setiap putaran. | `print` ada di dalam perulangan, jadi isinya muncul di setiap putaran. |
| `soal/L15-S5/pertanyaan` | Kode ini seharusnya menghitung 3 pohon, tetapi hasilnya 1. | Seharusnya hasilnya 3 pohon, tapi yang muncul 1. Baris mana yang salah? |
| `soal/L15-S5/umpanBalik` | `jumlah = 0` di dalam perulangan mengulang hitungan dari nol setiap putaran. Pindahkan ke atas, sebelum `for`. | `jumlah = 0` di dalam perulangan membuat hitungan balik ke nol tiap putaran. Pindahkan ke atas, sebelum `for`. |
| `soal/L15-S5/templat/teks/pertanyaan` | Kode ini seharusnya menghitung {n} pohon, tetapi hasilnya 1. | Seharusnya hasilnya {n} pohon, tapi yang muncul 1. Baris mana yang salah? |
| `soal/L15-S6/umpanBalik` | Yang ditambahkan adalah nilai `i` di putaran itu: 3 + 3 = 6. | Yang ditambahkan itu isi `i` di putaran tersebut: 3 + 3 = 6. |
| `soal/L15-S6/templat/teks/bingkai` | Kai menambahkan nilai `i` ke total. | Kai menambahkan isi `i` ke total. |
| `soal/L15-S6/templat/teks/umpanBalik` | Yang ditambahkan adalah nilai `i` di putaran itu: {prev} + {i3} = {hasil}. | Yang ditambahkan itu isi `i` di putaran tersebut: {prev} + {i3} = {hasil}. |

## L16

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Di Tebing Angin ada langkan batu, tiga kepakan di atas tanah. Pyt belum pernah terbang setinggi itu. | Di Tebing Angin ada langkan batu, setinggi tiga kepakan dari tanah. Pyt belum pernah terbang setinggi itu. |
| `adeganPembuka/1/teks` | Aku akan terus mengepak selama belum cukup tinggi. Bantu aku berlatih dulu, ya! | Aku akan terus mengepak sampai cukup tinggi. Kamu yang atur, ya! |
| `puzzle/0/misi/perintahBaru/0/arti` | ulangi selama kondisinya True | ulangi terus selama syaratnya `True` |
| `puzzle/0/instruksi` | Pilih tanda perbandingan, lalu susun isi perulangan | Pilih tanda pembanding, lalu susun isi perulangan |
| `puzzle/0/petunjuk/0` | `while` mengulang selama kondisinya True. Setiap kepakan, `tinggi` harus bertambah supaya suatu saat kondisinya False dan perulangan berhenti. | `while` mengulang selama syaratnya `True`. Tiap kepakan, `tinggi` harus bertambah supaya suatu saat syaratnya `False` dan perulangannya berhenti. |
| `puzzle/0/umpanBalik/0/isi` | `tinggi` bertambah 1 di setiap kepakan. Saat `tinggi` bernilai 3, kondisi `3 < 3` False, perulangan berhenti, lalu Pyt hinggap tepat di langkan. | `tinggi` bertambah 1 tiap kepakan. Waktu `tinggi` sudah 3, `3 < 3` hasilnya `False`, perulangan berhenti, dan Pyt hinggap tepat di langkan. |
| `puzzle/0/umpanBalik/1/ucapan` | Kelewatan! | Wah, kelewatan! |
| `puzzle/0/umpanBalik/1/isi` | `<=` masih mengulang saat `tinggi` bernilai 3, jadi Pyt naik sampai tinggi 4, di atas langkan. Pakai `<`. | `<=` masih mengulang waktu `tinggi` sudah 3, jadi Pyt naik sampai tinggi 4, di atas langkan. Pakai `<`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Kondisi berhenti kelewatan | Syarat berhentinya kelewatan |
| `puzzle/0/umpanBalik/2/ucapan` | Kelewatan! | Kelewatan, dan aku belum hinggap! |
| `puzzle/0/umpanBalik/2/isi` | `<=` masih mengulang saat `tinggi` bernilai 3, jadi Pyt naik sampai tinggi 4. Pakai `<`, lalu jangan lupa hinggap. | `<=` masih mengulang waktu `tinggi` sudah 3, jadi Pyt naik sampai tinggi 4. Pakai `<`, lalu jangan lupa hinggap. |
| `puzzle/0/umpanBalik/2/kesalahan` | Kondisi berhenti kelewatan | Syarat berhentinya kelewatan |
| `puzzle/0/umpanBalik/4/judul` | Pyt hanya mengepak sekali | Pyt cuma mengepak sekali |
| `puzzle/0/umpanBalik/4/isi` | Yang diulang hanya `tinggi = tinggi + 1`, jadi tinggi sudah 3 tetapi Pyt baru mengepak sekali. Geser `pyt.kepak()` ke dalam perulangan. | Yang diulang cuma `tinggi = tinggi + 1`, jadi tingginya sudah 3 padahal Pyt baru mengepak sekali. Geser `pyt.kepak()` ke dalam perulangan. |
| `puzzle/0/umpanBalik/4/kesalahan` | Aksi tidak ikut diulang | Gerakannya tidak ikut diulang |
| `puzzle/0/umpanBalik/5/ucapan` | Belum sampai langkan… | Langkannya masih di atas… |
| `puzzle/0/umpanBalik/5/kesalahan` | Urutan aksi belum pas | Urutan gerakan belum pas |
| `puzzle/0/umpanBalik/6/ucapan` | tinggi itu apa? | `tinggi` itu apa? |
| `puzzle/0/umpanBalik/7/ucapan` | Kapan berhentinya? | Sayapku capek… kapan berhentinya? |
| `puzzle/0/umpanBalik/7/isi` | Kondisi `while` tidak pernah menjadi False, jadi Pyt terus mengulang sampai dihentikan. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan. | Syarat `while` tidak pernah jadi `False`, jadi Pyt terus mengulang sampai dihentikan. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan. |
| `puzzle/0/umpanBalik/8/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/8/isi` | Baris yang diulang digeser ke kanan satu langkah di bawah `while`. Baris sesudah `if` juga harus digeser. | Baris yang diulang digeser ke kanan satu langkah di bawah `while`. Baris di bawah `if` juga harus digeser. |
| `puzzle/0/umpanBalik/8/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/9/ucapan` | Aku belum sampai… | Aku belum sampai, nih… |
| `soal/L16-S1/bingkai` | Aku berlatih mengepak sambil menghitung. | Aku latihan mengepak sambil menghitung. |
| `soal/L16-S1/umpanBalik` | Perulangan berhenti saat `tinggi` mencapai 2. | Perulangannya berhenti waktu `tinggi` mencapai 2. |
| `soal/L16-S1/templat/teks/umpanBalik` | Perulangan berhenti saat `tinggi` mencapai {n}. | Perulangannya berhenti waktu `tinggi` mencapai {n}. |
| `soal/L16-S2/bingkai` | Aku akan terus mengepak selama belum cukup tinggi. | Aku terus mengepak selama belum cukup tinggi. |
| `soal/L16-S2/pernyataan` | `while` terus mengulang selama kondisinya bernilai True. | `while` terus mengulang selama syaratnya `True`. |
| `soal/L16-S2/umpanBalik` | Berbeda dengan `for range()`, jumlah putaran `while` ditentukan oleh kondisinya. | Beda dengan `for` dan `range()`, banyaknya putaran `while` ditentukan oleh syaratnya. |
| `soal/L16-S3/bingkai` | Berapa kali aku naik, ya? | Aku naik berapa kali, ya? |
| `soal/L16-S3/pertanyaan` | Berapa kali isi perulangan berjalan? | Isi perulangannya jalan berapa kali? |
| `soal/L16-S3/umpanBalik` | `tinggi` menjadi 1, 2, lalu 3. Saat 3 < 3 bernilai False, perulangan berhenti. | `tinggi` jadi 1, 2, lalu 3. Waktu `3 < 3` hasilnya `False`, perulangannya berhenti. |
| `soal/L16-S3/templat/teks/umpanBalik` | `tinggi` menjadi {urut}. Saat {n} < {n} bernilai False, perulangan berhenti. | `tinggi` jadi {urut}. Waktu `{n} < {n}` hasilnya `False`, perulangannya berhenti. |
| `soal/L16-S4/umpanBalik` | `<=` masih mengizinkan putaran saat `tinggi` bernilai 2, jadi akhirnya 3. | `<=` masih membolehkan satu putaran lagi waktu `tinggi` sudah 2, jadi akhirnya 3. |
| `soal/L16-S4/templat/teks/umpanBalik` | `<=` masih mengizinkan putaran saat `tinggi` bernilai {n}, jadi akhirnya {n1}. | `<=` masih membolehkan satu putaran lagi waktu `tinggi` sudah {n}, jadi akhirnya {n1}. |
| `soal/L16-S5/bingkai` | Sayapku pegal, aku tidak berhenti mengepak! | Sayapku pegal, aku tidak bisa berhenti mengepak! |
| `soal/L16-S5/pertanyaan` | Kode ini tidak pernah berhenti. | Seharusnya aku berhenti setelah cukup tinggi, tapi aku mengepak terus. Baris mana yang salah? |
| `soal/L16-S5/umpanBalik` | Baris 4 tidak menjorok, jadi `tinggi` tidak pernah bertambah di dalam perulangan dan kondisinya selalu True. | Baris 4 tidak digeser, jadi `tinggi` tidak pernah bertambah di dalam perulangan dan syaratnya selalu `True`. |
| `soal/L16-S6/pertanyaan` | Agar Pyt mengepak tepat 3 kali, isi dengan: | Supaya Pyt mengepak tepat 3 kali, isi dengan: |
| `soal/L16-S6/umpanBalik` | `<=` membuat 4 kepakan, dan `>` membuat perulangan tidak berjalan sama sekali. | `<=` membuat 4 kepakan, sedangkan `>` membuat perulangannya tidak jalan sama sekali. |
| `soal/L16-S6/templat/teks/pertanyaan` | Agar Pyt mengepak tepat {n} kali, isi dengan: | Supaya Pyt mengepak tepat {n} kali, isi dengan: |
| `soal/L16-S6/templat/teks/umpanBalik` | `<=` membuat {n1} kepakan, dan `>` membuat perulangan tidak berjalan sama sekali. | `<=` membuat {n1} kepakan, sedangkan `>` membuat perulangannya tidak jalan sama sekali. |

## L17

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/1/teks` | Tenagaku harus pas, jangan kurang dan jangan lebih. Kita berlatih dulu, ya! | Tenagaku harus pas: jangan kurang, jangan lebih. Kamu yang hitung, ya! |
| `puzzle/0/misi/teks` | Langkan atas berjarak tiga kepakan. Setiap kepakan memakai satu tenaga. Isi tenaga awal yang pas, suruh Pyt mengepak selama tenaganya masih ada, lalu hinggap. | Langkan atas berjarak tiga kepakan, dan tiap kepakan memakai satu tenaga. Isi tenaga awal yang pas, suruh Pyt mengepak selama tenaganya masih ada, lalu hinggap. |
| `puzzle/0/misi/perintahBaru/0/arti` | kurangi satu dari isi tenaga | kurangi satu dari isi `tenaga` |
| `puzzle/0/petunjuk/0` | Setiap putaran, Pyt mengepak dan tenaganya berkurang satu. Saat tenaga habis, perulangan berhenti. | Tiap putaran, Pyt mengepak dan tenaganya berkurang satu. Begitu tenaganya habis, perulangan berhenti. |
| `puzzle/0/petunjuk/1` | 1. Isi `tenaga` sebanyak kepakan yang dibutuhkan untuk sampai ke langkan.<br>2. Di dalam perulangan, Pyt mengepak lalu tenaga berkurang.<br>3. Setelah perulangan selesai, Pyt hinggap. | 1. Isi `tenaga` sebanyak kepakan yang dibutuhkan sampai ke langkan.<br>2. Di dalam perulangan, Pyt mengepak lalu tenaganya berkurang.<br>3. Setelah perulangan selesai, Pyt hinggap. |
| `puzzle/0/umpanBalik/0/isi` | `tenaga` dimulai dari 3 dan berkurang 1 di setiap kepakan. Setelah tiga kepakan, `0 > 0` False, perulangan berhenti, lalu Pyt hinggap di langkan atas. | `tenaga` mulai dari 3 dan berkurang 1 tiap kepakan. Setelah tiga kepakan, `0 > 0` hasilnya `False`, perulangan berhenti, dan Pyt hinggap di langkan atas. |
| `puzzle/0/umpanBalik/1/judul` | Pyt hanya mengepak dua kali | Pyt cuma mengepak dua kali |
| `puzzle/0/umpanBalik/1/isi` | Tenaga 2 hanya cukup untuk dua kepakan, jadi Pyt belum sampai langkan atas. Langkan berjarak tiga kepakan. | Tenaga 2 cuma cukup untuk dua kepakan, jadi Pyt belum sampai. Langkannya berjarak tiga kepakan. |
| `puzzle/0/umpanBalik/1/kesalahan` | Nilai awal kurang | Tenaga awalnya kurang |
| `puzzle/0/umpanBalik/2/ucapan` | Kelewatan! | Wah, kelewatan! |
| `puzzle/0/umpanBalik/2/isi` | Tenaga 4 membuat Pyt mengepak empat kali, melewati langkan. Langkan berjarak tiga kepakan. | Tenaga 4 membuat Pyt mengepak empat kali, melewati langkan. Langkannya berjarak tiga kepakan. |
| `puzzle/0/umpanBalik/2/kesalahan` | Nilai awal berlebih | Tenaga awalnya kelebihan |
| `puzzle/0/umpanBalik/3/ucapan` | Aduh, terpental lagi! | Aduh, aku terpental lagi! |
| `puzzle/0/umpanBalik/4/ucapan` | Lalu aku hinggap di mana? | Terus aku hinggap di mana? |
| `puzzle/0/umpanBalik/4/isi` | Pyt sudah sampai di depan langkan, tetapi `pyt.hinggap()` tidak ada setelah perulangan. | Pyt sudah sampai di depan langkan, tapi `pyt.hinggap()` tidak ada setelah perulangan. |
| `puzzle/0/umpanBalik/4/kesalahan` | Aksi terakhir terlewat | Gerakan terakhir terlewat |
| `puzzle/0/umpanBalik/5/ucapan` | Kok cuma sekali? | Lho, cuma sekali? |
| `puzzle/0/umpanBalik/5/judul` | Pyt hanya mengepak sekali | Pyt cuma mengepak sekali |
| `puzzle/0/umpanBalik/5/isi` | Yang diulang hanya pengurangan tenaga, jadi tenaga habis tetapi Pyt baru mengepak sekali. Geser `pyt.kepak()` ke dalam perulangan. | Yang diulang cuma pengurangan tenaga, jadi tenaganya habis padahal Pyt baru mengepak sekali. Geser `pyt.kepak()` ke dalam perulangan. |
| `puzzle/0/umpanBalik/5/kesalahan` | Aksi tidak ikut diulang | Gerakannya tidak ikut diulang |
| `puzzle/0/umpanBalik/6/ucapan` | tenaga itu apa? | `tenaga` itu apa? |
| `puzzle/0/umpanBalik/7/isi` | `tenaga` tidak pernah turun sampai 0 di dalam perulangan, jadi `tenaga > 0` selalu True. Kurangi tenaga di dalam perulangan dengan `tenaga = tenaga - 1`. | `tenaga` tidak pernah turun sampai 0 di dalam perulangan, jadi `tenaga > 0` selalu `True`. Kurangi tenaganya di dalam perulangan dengan `tenaga = tenaga - 1`. |
| `puzzle/0/umpanBalik/8/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/8/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/9/ucapan` | Aku belum sampai… | Langkan atasnya masih jauh… |
| `soal/L17-S1/umpanBalik` | 3 dikurangi 1, lalu hasilnya disimpan kembali ke `tenaga`. | 3 dikurangi 1, lalu hasilnya disimpan lagi ke `tenaga`. |
| `soal/L17-S1/templat/teks/umpanBalik` | {t} dikurangi {k}, lalu hasilnya disimpan kembali ke `tenaga`. | {t} dikurangi {k}, lalu hasilnya disimpan lagi ke `tenaga`. |
| `soal/L17-S2/bingkai` | Tenagaku berkurang di setiap putaran. | Tenagaku berkurang tiap putaran. |
| `soal/L17-S2/umpanBalik` | Saat `tenaga` 0, kondisi `0 > 0` bernilai False dan perulangan berhenti. | Waktu `tenaga` sudah 0, `0 > 0` hasilnya `False` dan perulangannya berhenti. |
| `soal/L17-S2/templat/teks/umpanBalik` | Saat `tenaga` {akhir}, kondisi `{akhir} > 0` bernilai False dan perulangan berhenti. | Waktu `tenaga` sudah {akhir}, `{akhir} > 0` hasilnya `False` dan perulangannya berhenti. |
| `soal/L17-S3/umpanBalik` | `print("hinggap")` di luar perulangan, jadi berjalan sekali di akhir. | `print("hinggap")` ada di luar perulangan, jadi jalan sekali di akhir. |
| `soal/L17-S4/pertanyaan` | Berapa kali Pyt mengepak? | Pyt mengepak berapa kali? |
| `soal/L17-S4/umpanBalik` | `tenaga` bernilai 4, 3, 2 saat diperiksa. Saat 1, kondisi `1 > 1` False. | Waktu diperiksa, `tenaga` berisi 4, 3, lalu 2. Begitu jadi 1, `1 > 1` hasilnya `False`. |
| `soal/L17-S4/templat/teks/umpanBalik` | `tenaga` bernilai {urut} saat diperiksa. Saat {b}, kondisi `{b} > {b}` False. | Waktu diperiksa, `tenaga` berisi {urut}. Begitu jadi {b}, `{b} > {b}` hasilnya `False`. |
| `soal/L17-S5/bingkai` | Aneh, tenagaku malah bertambah! | Aneh, tenagaku malah nambah! |
| `soal/L17-S5/pertanyaan` | Kode ini tidak pernah berhenti. | Seharusnya tenagaku habis lalu aku berhenti, tapi aku mengepak terus. Baris mana yang salah? |
| `soal/L17-S5/umpanBalik` | `tenaga` justru bertambah, jadi selalu lebih dari 0. Seharusnya `tenaga = tenaga - 1`. | `tenaga` malah bertambah, jadi selalu lebih dari 0. Seharusnya `tenaga = tenaga - 1`. |
| `soal/L17-S6/petunjuk/0` | Di setiap putaran, tampilkan tenaga dulu, baru kurangi. `print("Habis")` berjalan sekali, setelah perulangan. | Tiap putaran, sebut tenaganya dulu, baru kurangi. `print("Habis")` jalan sekali, setelah perulangan. |
| `soal/L17-S6/umpanBalik` | Tampilkan nilai dulu, baru kurangi. Kalau dibalik, outputnya menjadi 2 / 1 / 0. | Sebut isinya dulu, baru kurangi. Kalau dibalik, yang muncul jadi 2 / 1 / 0. |

## L18

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Angin Tebing makin kencang. Pyt ingin tahu sudah setinggi apa ia terbang. | Angin di tebing makin kencang. Pyt ingin tahu sudah setinggi apa dia terbang. |
| `adeganPembuka/1/teks` | Aku akan menyebut tinggiku setiap mengepak. Bantu aku berlatih dulu, ya! | Aku akan menyebut tinggiku setiap kali mengepak. Dengarkan, ya! |
| `puzzle/0/instruksi` | Susun isi perulangan dan geser ke kanan | Susun isi perulangan, lalu geser ke kanan |
| `puzzle/0/umpanBalik/0/isi` | Di setiap putaran Pyt mengepak, `tinggi` bertambah 1, lalu disebut. Saat `tinggi` 3, perulangan berhenti dan Pyt hinggap. | Tiap putaran Pyt mengepak, `tinggi` bertambah 1, lalu disebut. Waktu `tinggi` sudah 3, perulangan berhenti dan Pyt hinggap. |
| `puzzle/0/umpanBalik/1/ucapan` | Kurang satu! | Kok hitunganku kurang satu? |
| `puzzle/0/umpanBalik/1/isi` | Pyt menyebut tinggi sebelum ditambah. Taruh `print(tinggi)` setelah `tinggi = tinggi + 1`. | Pyt menyebut tinggi sebelum ditambah. Pindahkan `print(tinggi)` ke bawah `tinggi = tinggi + 1`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Menampilkan sebelum nilainya diubah | Menyebut isi sebelum isinya diubah |
| `puzzle/0/umpanBalik/2/ucapan` | Cuma sekali? | Aku cuma bilang sekali? |
| `puzzle/0/umpanBalik/2/judul` | Pyt hanya menyebut 3 | Pyt cuma menyebut 3 |
| `puzzle/0/umpanBalik/2/isi` | `print(tinggi)` berada di luar perulangan, jadi hanya berjalan sekali. Geser ke dalam perulangan. | `print(tinggi)` ada di luar perulangan, jadi cuma jalan sekali. Geser ke dalam perulangan. |
| `puzzle/0/umpanBalik/2/kesalahan` | Baris yang diulang berada di luar perulangan | Baris yang harus diulang ada di luar perulangan |
| `puzzle/0/umpanBalik/3/ucapan` | Kapan berhentinya? | Aku terbang terus… kapan berhentinya? |
| `puzzle/0/umpanBalik/3/isi` | Kondisi `while` tidak pernah menjadi False. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan. | Syarat `while` tidak pernah jadi `False`. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan. |
| `puzzle/0/umpanBalik/4/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/4/isi` | Baris yang diulang digeser ke kanan satu langkah di bawah `while`. `pyt.hinggap()` rata kiri. | Baris yang diulang digeser ke kanan satu langkah di bawah `while`. `pyt.hinggap()` tetap rata kiri. |
| `puzzle/0/umpanBalik/4/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/5/ucapan` | Hmm… | Hmm, terbangku belum pas… |
| `soal/L18-S3/bingkai` | Di mana `print` harus kutaruh? | `print`-nya harus kutaruh di mana? |
| `soal/L18-S3/pernyataan` | `print` yang ditaruh setelah perulangan `while` (rata kiri) hanya berjalan sekali. | `print` yang ditaruh setelah perulangan `while` (rata kiri) cuma jalan sekali. |
| `soal/L18-S3/umpanBalik` | Baris rata kiri berada di luar perulangan, jadi berjalan sekali setelah perulangan selesai. | Baris rata kiri ada di luar perulangan, jadi jalan sekali setelah perulangan selesai. |
| `soal/L18-S4/umpanBalik` | Setiap putaran menambah 2. Saat `tinggi` 6, kondisi `6 < 6` False dan perulangan berhenti. | Tiap putaran menambah 2. Waktu `tinggi` sudah 6, `6 < 6` hasilnya `False` dan perulangannya berhenti. |
| `soal/L18-S4/templat/teks/umpanBalik` | Setiap putaran menambah {k}. Saat `tinggi` {b}, kondisi `{b} < {b}` False dan perulangan berhenti. | Tiap putaran menambah {k}. Waktu `tinggi` sudah {b}, `{b} < {b}` hasilnya `False` dan perulangannya berhenti. |
| `soal/L18-S5/bingkai` | Aku menyebut 0, padahal sudah terbang! | Aku bilang 0, padahal sudah terbang! |
| `soal/L18-S5/umpanBalik` | `print(tinggi)` berjalan sebelum `tinggi` ditambah. Tukar baris 4 dan 5. | `print(tinggi)` jalan sebelum `tinggi` ditambah. Tukar baris 4 dan 5. |
| `soal/L18-S6/bingkai` | Aku hanya mau naik dua kali. | Aku cuma mau naik dua kali. |
| `soal/L18-S6/pertanyaan` | Agar yang tampil 1 lalu 2, isi dengan: | Supaya yang muncul 1 lalu 2, isi dengan: |
| `soal/L18-S6/umpanBalik` | `<=` membuat tiga putaran, dan `>` membuat perulangan tidak berjalan. | `<=` membuat tiga putaran, sedangkan `>` membuat perulangannya tidak jalan. |
| `soal/L18-S6/templat/teks/bingkai` | Aku hanya mau naik {kata} kali. | Aku cuma mau naik {kata} kali. |
| `soal/L18-S6/templat/teks/pertanyaan` | Agar yang tampil {urut}, isi dengan: | Supaya yang muncul {urut}, isi dengan: |
| `soal/L18-S6/templat/teks/umpanBalik` | `<=` membuat {n1} putaran, dan `>` membuat perulangan tidak berjalan. | `<=` membuat {n1} putaran, sedangkan `>` membuat perulangannya tidak jalan. |

## L19

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Langkan Tebing ada di tinggi 3. Pyt ingin berseru tepat saat sampai di sana, bukan sebelumnya. | Langkan di tebing ada di tinggi 3. Pyt ingin berseru tepat saat sampai di sana, bukan sebelumnya. |
| `adeganPembuka/1/teks` | Aku hanya berseru di tinggi 3. Bantu aku berlatih dulu, ya! | Aku cuma mau berseru di tinggi 3. Jangan kecepetan, ya! |
| `puzzle/0/instruksi` | Pilih tanda perbandingan, lalu susun dan geser isinya | Pilih tanda pembanding, lalu susun dan geser isinya |
| `puzzle/0/petunjuk/0` | Pyt berseru sekali saja, tepat saat tingginya 3. | Pyt berseru sekali saja, tepat waktu tingginya 3. |
| `puzzle/0/umpanBalik/0/ucapan` | Sampai! | Sampai di langkan! |
| `puzzle/0/umpanBalik/0/isi` | `if` diperiksa di setiap putaran. Baru di putaran ketiga `tinggi == 3` bernilai True, jadi Pyt berseru sekali, lalu hinggap. | `if` diperiksa di setiap putaran. Baru di putaran ketiga `tinggi == 3` hasilnya `True`, jadi Pyt berseru sekali, lalu hinggap. |
| `puzzle/0/umpanBalik/1/ucapan` | Kecepetan! | Eh, kecepetan! |
| `puzzle/0/umpanBalik/1/isi` | `tinggi < 3` bernilai True saat tinggi 1 dan 2, jadi Pyt berseru dua kali sebelum sampai. Pakai `==`. | `tinggi < 3` hasilnya `True` waktu tingginya 1 dan 2, jadi Pyt berseru dua kali sebelum sampai. Pakai `==`. |
| `puzzle/0/umpanBalik/1/kesalahan` | Tanda perbandingan belum pas | Tanda pembanding belum pas |
| `puzzle/0/umpanBalik/2/ucapan` | Lupa berseru! | Aku lupa berseru! |
| `puzzle/0/umpanBalik/2/isi` | Isi `if` tidak pernah berjalan. Periksa tingginya setelah ditambah, dan pastikan `if` ada di dalam perulangan. | Isi `if` tidak pernah jalan. Periksa tingginya setelah ditambah, dan pastikan `if` ada di dalam perulangan. |
| `puzzle/0/umpanBalik/2/kesalahan` | Pemeriksaan tidak pernah bernilai True | Pemeriksaannya tidak pernah `True` |
| `puzzle/0/umpanBalik/3/ucapan` | Kapan berhentinya? | Aku terbang terus… kapan berhentinya? |
| `puzzle/0/umpanBalik/3/isi` | Kondisi `while` tidak pernah menjadi False. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan. | Syarat `while` tidak pernah jadi `False`. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan. |
| `puzzle/0/umpanBalik/4/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/4/isi` | Isi `while` digeser satu langkah. Isi `if` di dalam perulangan digeser dua langkah. | Isi `while` digeser satu langkah. Isi `if` yang ada di dalam perulangan digeser dua langkah. |
| `puzzle/0/umpanBalik/4/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/5/ucapan` | Hmm… | Hmm, seruanku belum pas… |
| `puzzle/0/umpanBalik/5/isi` | Kepak tiga kali, berseru sekali saat tinggi 3, lalu hinggap. | Kepak tiga kali, berseru sekali waktu tinggi 3, lalu hinggap. |
| `soal/L19-S1/bingkai` | Aku hanya bersorak di angka dua. | Aku cuma bersorak di angka dua. |
| `soal/L19-S1/umpanBalik` | `if` diperiksa tiga kali, tetapi hanya saat `n` bernilai 2 kondisinya True. | `if` diperiksa tiga kali, tapi syaratnya cuma `True` waktu `n` berisi 2. |
| `soal/L19-S1/templat/teks/bingkai` | Aku hanya bersorak di angka {kata}. | Aku cuma bersorak di angka {kata}. |
| `soal/L19-S1/templat/teks/umpanBalik` | `if` diperiksa {kali} kali, tetapi hanya saat `n` bernilai {k} kondisinya True. | `if` diperiksa {kali} kali, tapi syaratnya cuma `True` waktu `n` berisi {k}. |
| `soal/L19-S2/bingkai` | Apa `if`-nya diperiksa sekali saja? | `if`-nya cuma diperiksa sekali, ya? |
| `soal/L19-S2/umpanBalik` | Semua baris di dalam perulangan, termasuk `if`, berjalan lagi di setiap putaran. | Semua baris di dalam perulangan, termasuk `if`, jalan lagi di setiap putaran. |
| `soal/L19-S3/bingkai` | Aku hanya menyebut angka kecil. | Aku cuma menyebut angka kecil. |
| `soal/L19-S3/umpanBalik` | `i` bernilai 0 sampai 3, dan hanya 0 dan 1 yang kurang dari 2. | `i` berisi 0 sampai 3, dan yang kurang dari 2 cuma 0 dan 1. |
| `soal/L19-S3/templat/teks/umpanBalik` | `i` bernilai 0 sampai {n0}, dan hanya {daftar} yang kurang dari {k}. | `i` berisi 0 sampai {n0}, dan yang kurang dari {k} cuma {daftar}. |
| `soal/L19-S4/bingkai` | Aku bersorak sekali di puncak. | Aku bersorak sekali, di puncak. |
| `soal/L19-S4/pertanyaan` | Agar `Puncak!` tampil sekali, isi dengan: | Supaya `Puncak!` muncul sekali, isi dengan: |
| `soal/L19-S4/umpanBalik` | `<` dan `!=` bernilai True saat `n` 1 dan 2, jadi sorakannya muncul dua kali. | `<` dan `!=` hasilnya `True` waktu `n` berisi 1 dan 2, jadi sorakannya muncul dua kali. |
| `soal/L19-S4/templat/teks/umpanBalik` | `<` dan `!=` bernilai True saat `n` {daftar}, jadi sorakannya muncul {kali} kali. | `<` dan `!=` hasilnya `True` waktu `n` berisi {daftar}, jadi sorakannya muncul {kali} kali. |
| `soal/L19-S5/bingkai` | Kodenya ditolak! | Yah, kodenya ditolak! |
| `soal/L19-S5/pertanyaan` | Seharusnya tampil `Puncak!` saat aku sampai di atas. Baris mana yang salah? | Seharusnya muncul `Puncak!` waktu aku sampai di atas. Baris mana yang salah? |
| `soal/L19-S5/umpanBalik` | Isi `if` di dalam perulangan digeser dua langkah, jadi 8 spasi. | Isi `if` yang ada di dalam perulangan digeser dua langkah, jadi 8 spasi. |
| `soal/L19-S6/bingkai` | Berapa kali aku berseru? | Aku berseru berapa kali? |
| `soal/L19-S6/pertanyaan` | Berapa kali `Tinggi!` tampil? | `Tinggi!` muncul berapa kali? |
| `soal/L19-S6/umpanBalik` | `n > 2` True saat `n` 3 dan 4, jadi dua kali. | `n > 2` hasilnya `True` waktu `n` berisi 3 dan 4, jadi dua kali. |
| `soal/L19-S6/templat/teks/umpanBalik` | `n > {k}` True saat `n` {daftar}, jadi {kali} kali. | `n > {k}` hasilnya `True` waktu `n` berisi {daftar}, jadi {kali} kali. |

## L20

| Letak | Sebelum | Sesudah |
|---|---|---|
| `adeganPembuka/0/teks` | Rin, saudara Pyt yang terakhir, menunggu di puncak Tebing Angin. Dari tinggi 2, Pyt sudah bisa melihatnya. | Rin, saudara Pyt yang terakhir, menunggu di puncak tebing. Dari tinggi 2, Pyt sudah bisa melihatnya. |
| `adeganPembuka/1/teks` | Aku mau menyapa Rin saat tinggiku 2, lalu terus terbang ke puncak. Kita berlatih dulu, ya! | Aku mau menyapa Rin waktu tinggiku 2, lalu terus terbang ke puncak. Ini latihan terakhir! |
| `puzzle/0/misi/teks` | Suruh Pyt mengepak sampai tinggi 3. Di setiap kepakan, periksa tingginya: saat tinggi 2, Pyt menyapa Rin. Setelah itu, Pyt hinggap di puncak. | Suruh Pyt mengepak sampai tinggi 3. Di setiap kepakan, periksa tingginya: waktu tingginya 2, Pyt menyapa Rin. Setelah itu, Pyt hinggap di puncak. |
| `puzzle/0/misi/perintahBaru/0/arti` | diperiksa di setiap putaran, baris di bawahnya digeser dua langkah | diperiksa di setiap putaran; baris di bawahnya digeser dua langkah |
| `puzzle/0/instruksi` | Pilih tanda perbandingan, lalu atur geseran dua tingkat | Pilih tanda pembanding, lalu atur geseran dua tingkat |
| `puzzle/0/petunjuk/0` | `if` di dalam perulangan diperiksa di setiap putaran. Baris di bawah `if` digeser dua langkah, jadi hanya berjalan saat kondisinya True. | `if` di dalam perulangan diperiksa di setiap putaran. Baris di bawah `if` digeser dua langkah, jadi cuma jalan waktu syaratnya `True`. |
| `puzzle/0/umpanBalik/0/isi` | `if` diperiksa di setiap putaran, tetapi hanya True saat `tinggi` bernilai 2. Pyt menyapa Rin sekali, terus naik ke tinggi 3, lalu hinggap di puncak. | `if` diperiksa di setiap putaran, tapi cuma `True` waktu `tinggi` berisi 2. Pyt menyapa Rin sekali, naik lagi ke tinggi 3, lalu hinggap di puncak. |
| `puzzle/0/umpanBalik/1/isi` | `>=` juga True saat `tinggi` bernilai 3, jadi Pyt menyapa lagi di atas Rin. Pakai `==` supaya hanya tinggi 2. | `>=` juga `True` waktu `tinggi` berisi 3, jadi Pyt menyapa lagi padahal sudah lewat Rin. Pakai `==` supaya cuma di tinggi 2. |
| `puzzle/0/umpanBalik/1/kesalahan` | Tanda perbandingan kurang tepat | Tanda pembanding kurang tepat |
| `puzzle/0/umpanBalik/2/ucapan` | Rin terlewat! | Yah, Rin kelewatan! |
| `puzzle/0/umpanBalik/2/isi` | `if` diperiksa sesudah perulangan selesai, saat `tinggi` sudah 3. Geser `if` ke dalam perulangan supaya diperiksa di setiap putaran. | `if` baru diperiksa setelah perulangan selesai, waktu `tinggi` sudah 3. Geser `if` ke dalam perulangan supaya diperiksa di setiap putaran. |
| `puzzle/0/umpanBalik/2/kesalahan` | if di luar perulangan | `if` ada di luar perulangan |
| `puzzle/0/umpanBalik/3/isi` | `pyt.sapa()` hanya digeser satu langkah, jadi ikut berjalan di setiap putaran. Geser dua langkah supaya masuk ke dalam `if`. | `pyt.sapa()` cuma digeser satu langkah, jadi ikut jalan di setiap putaran. Geser dua langkah supaya masuk ke dalam `if`. |
| `puzzle/0/umpanBalik/3/kesalahan` | Baris di bawah if kurang digeser | Baris di bawah `if` kurang digeser |
| `puzzle/0/umpanBalik/4/ucapan` | tinggi itu apa? | `tinggi` itu apa? |
| `puzzle/0/umpanBalik/5/ucapan` | Kapan berhentinya? | Aku terbang terus… kapan berhentinya? |
| `puzzle/0/umpanBalik/5/isi` | Kondisi `while` tidak pernah menjadi False, jadi Pyt terus mengulang sampai dihentikan. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan, bukan di dalam `if`. | Syarat `while` tidak pernah jadi `False`, jadi Pyt terus mengulang sampai dihentikan. Pastikan `tinggi = tinggi + 1` ada di dalam perulangan, bukan di dalam `if`. |
| `puzzle/0/umpanBalik/6/ucapan` | Isi atau bandingkan? | Mengisi atau membandingkan? |
| `puzzle/0/umpanBalik/6/isi` | `=` mengisi nilai, bukan membandingkan, jadi `if tinggi = 2:` ditolak sebelum berjalan (`SyntaxError`). Untuk membandingkan, pakai `==`. | `=` itu untuk mengisi, bukan membandingkan, jadi `if tinggi = 2:` ditolak sebelum jalan (`SyntaxError`). Untuk membandingkan, pakai `==`. |
| `puzzle/0/umpanBalik/6/kesalahan` | = dipakai untuk membandingkan | `=` dipakai untuk membandingkan |
| `puzzle/0/umpanBalik/7/ucapan` | Barisnya berantakan… | Eh, geseran barisnya kacau… |
| `puzzle/0/umpanBalik/7/kesalahan` | Geseran baris tidak pas | Geseran baris belum pas |
| `puzzle/0/umpanBalik/8/ucapan` | Aku kok diam saja? | Lho, kok aku diam saja? |
| `puzzle/0/umpanBalik/8/isi` | Tidak ada perintah Pyt yang berjalan. Biasanya perintahnya ikut masuk ke dalam `if`, padahal kondisinya belum pernah True. Geser `pyt.kepak()` satu langkah saja, di dalam perulangan. | Tidak ada perintah Pyt yang jalan. Biasanya perintahnya ikut masuk ke dalam `if`, padahal syaratnya belum pernah `True`. Geser `pyt.kepak()` satu langkah saja, di dalam perulangan. |
| `puzzle/0/umpanBalik/8/kesalahan` | Perintah terkurung di dalam if | Perintah terkurung di dalam `if` |
| `puzzle/0/umpanBalik/9/ucapan` | Aku belum sampai… | Puncaknya masih di atas… |
| `soal/L20-S1/bingkai` | Dari tiga tingkat, Rin hanya ada di satu. | Dari tiga tingkat, Rin cuma ada di satu. |
| `soal/L20-S1/umpanBalik` | Perulangan berjalan 3 kali, tetapi kondisi `if` hanya True saat `i` bernilai 2. | Perulangannya jalan 3 kali, tapi syarat `if` cuma `True` waktu `i` berisi 2. |
| `soal/L20-S1/templat/teks/bingkai` | Dari {kata} tingkat, Rin hanya ada di satu. | Dari {kata} tingkat, Rin cuma ada di satu. |
| `soal/L20-S1/templat/teks/umpanBalik` | Perulangan berjalan {b0} kali, tetapi kondisi `if` hanya True saat `i` bernilai {k}. | Perulangannya jalan {b0} kali, tapi syarat `if` cuma `True` waktu `i` berisi {k}. |
| `soal/L20-S2/bingkai` | Aku menyebut tinggiku di setiap kepakan. | Aku menyebut tinggiku tiap kepakan. |
| `soal/L20-S2/umpanBalik` | Di putaran kedua, `tinggi` sudah 2 sebelum `if` diperiksa, jadi `sapa` tampil sebelum angka 2. | Di putaran kedua, `tinggi` sudah 2 sebelum `if` diperiksa, jadi `sapa` muncul sebelum angka 2. |
| `soal/L20-S2/templat/teks/umpanBalik` | Di putaran {ke}, `tinggi` sudah {k} sebelum `if` diperiksa, jadi `sapa` tampil sebelum angka {k}. | Di putaran {ke}, `tinggi` sudah {k} sebelum `if` diperiksa, jadi `sapa` muncul sebelum angka {k}. |
| `soal/L20-S3/pernyataan` | Baris yang menjorok di bawah `if` (di dalam `while`) hanya berjalan saat kondisi `if` itu True. | Baris yang digeser di bawah `if` (di dalam `while`) cuma jalan waktu syarat `if` itu `True`. |
| `soal/L20-S3/umpanBalik` | Baris yang menjorok satu tingkat berjalan setiap putaran, sedangkan baris dua tingkat hanya saat `if` True. | Baris yang digeser satu langkah jalan di setiap putaran, sedangkan yang digeser dua langkah cuma jalan waktu `if`-nya `True`. |
| `soal/L20-S4/pertanyaan` | Agar Pyt menyapa tepat di tinggi 2, isi dengan: | Supaya Pyt menyapa tepat di tinggi 2, isi dengan: |
| `soal/L20-S4/templat/teks/pertanyaan` | Agar Pyt menyapa tepat di tinggi {k}, isi dengan: | Supaya Pyt menyapa tepat di tinggi {k}, isi dengan: |
| `soal/L20-S5/bingkai` | Di putaran mana kondisinya True? | Di putaran mana syaratnya `True`? |
| `soal/L20-S5/umpanBalik` | Pyt hanya menyapa sekali, yaitu di putaran 2. | Pyt cuma menyapa sekali, yaitu di putaran 2. |
| `soal/L20-S6/pertanyaan` | Pyt seharusnya menyapa sekali, tetapi menyapa di setiap putaran. | Seharusnya aku menyapa sekali, tapi aku menyapa di setiap putaran. Baris mana yang salah? |
| `soal/L20-S6/umpanBalik` | `pyt.sapa()` harus menjorok dua tingkat supaya masuk ke dalam `if`. | `pyt.sapa()` harus digeser dua langkah supaya masuk ke dalam `if`. |

## Kamus: akumulator

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | Untuk menghitung, mulai dari 0 lalu tambahkan 1 di setiap putaran. Nilai baru dihitung dari nilai lama. | Untuk menghitung, mulai dari 0, lalu tambah 1 di setiap putaran. Isi baru dihitung dari isi lama. |
| `ingat` | Tulis nilai awal (jumlah = 0) sebelum perulangan, bukan di dalamnya. | Tulis isi awalnya (jumlah = 0) sebelum perulangan, jangan di dalamnya. |

## Kamus: boolean

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Nilai benar atau salah | Benar atau salah |
| `penjelasan` | True (benar) dan False (salah) adalah nilai untuk jawaban ya atau tidak. Ditulis tanpa kutip dan diawali huruf besar. | True artinya benar dan False artinya salah. Dipakai untuk jawaban ya atau tidak. Ditulis tanpa tanda kutip dan diawali huruf besar. |
| `ingat` | "True" dengan kutip adalah teks, bukan nilai benar. | "True" pakai tanda kutip itu teks biasa, bukan nilai benar. |

## Kamus: elif

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Memeriksa kondisi berikutnya | Memeriksa syarat berikutnya |
| `penjelasan` | elif memeriksa kondisi lain bila kondisi sebelumnya False. Kondisi diperiksa dari atas, dan hanya cabang pertama yang True yang dijalankan. | elif memeriksa syarat lain kalau syarat sebelumnya False. Python memeriksa dari atas dan hanya menjalankan bagian pertama yang True. |
| `ingat` | Setelah satu cabang berjalan, cabang lain dilewati. | Begitu satu bagian jalan, bagian lainnya dilewati. |

## Kamus: else

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | else dijalankan saat kondisi if bernilai False. Hanya SATU dari dua blok yang dijalankan. | else jalan kalau syarat if hasilnya False. Dari dua bagian itu, hanya satu yang dijalankan. |
| `ingat` | else tidak punya kondisi, langsung diikuti titik dua. | else tidak punya syarat. Langsung tulis titik dua: else: |

## Kamus: for-range

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | for i in range(n) mengulang baris menjorok di bawahnya sebanyak n kali. | for i in range(n) mengulang baris yang digeser di bawahnya sebanyak n kali. |
| `ingat` | Baris yang tidak menjorok dijalankan sekali, setelah perulangan selesai. | Baris yang tidak digeser jalan sekali saja, setelah perulangan selesai. |

## Kamus: gabung-teks

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | Tanda + menyambung dua teks menjadi satu. Spasi tidak ditambahkan sendiri. | Tanda + menyambung dua teks jadi satu. Spasinya tidak ditambah otomatis. |
| `ingat` | Spasi harus ditulis di dalam kutip, misalnya "Hai, ". | Spasi harus ditulis sendiri di dalam tanda kutip, misalnya "Hai, ". |

## Kamus: ganti-nilai

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | Mengisi variabel yang sudah ada akan mengganti nilai lamanya. Yang dipakai adalah nilai terakhir. | Mengisi lagi variabel yang sudah ada berarti mengganti isi lamanya. Yang dipakai selalu isi terakhir. |
| `ingat` | Nilai lama hilang setelah diganti. | Isi lama hilang setelah diganti. |

## Kamus: huruf-besar-kecil

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Huruf besar dan kecil dibedakan | Huruf besar dan kecil itu beda |
| `penjelasan` | Bagi Python, huruf besar dan huruf kecil berbeda. nama dan Nama adalah dua variabel yang berbeda. | Bagi Python, huruf besar dan huruf kecil itu berbeda. nama dan Nama adalah dua variabel yang lain. |
| `ingat` | print ditulis dengan huruf kecil semua. Print() akan galat. | print ditulis huruf kecil semua. Print() akan membuat galat. |

## Kamus: if

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Jalankan bila kondisi benar | Jalankan kalau syaratnya benar |
| `penjelasan` | if memeriksa satu kondisi. Baris menjorok di bawahnya hanya dijalankan bila kondisinya True. | if memeriksa satu syarat. Baris yang digeser di bawahnya hanya jalan kalau syaratnya True. |

## Kamus: if-dalam-perulangan

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | if di dalam perulangan memeriksa kondisi di setiap putaran, jadi tiap putaran bisa menjalankan hal yang berbeda. | if di dalam perulangan memeriksa syaratnya lagi di setiap putaran, jadi tiap putaran bisa melakukan hal yang berbeda. |
| `ingat` | Isi if menjorok dua kali: sekali karena for, sekali lagi karena if. | Isi if digeser dua kali: sekali karena for atau while, sekali lagi karena if. |

## Kamus: indentasi

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Isi blok ditulis menjorok | Geser ke kanan untuk masuk ke dalam |
| `penjelasan` | Baris yang menjorok 4 spasi adalah isi blok di atasnya. Baris yang tidak menjorok berada di luar blok dan selalu dijalankan. | Baris yang digeser 4 spasi ke kanan adalah isi dari baris di atasnya. Baris yang rata kiri ada di luar, dan selalu dijalankan. |
| `ingat` | Baris setelah titik dua wajib menjorok. Tanpa menjorok, terjadi IndentationError. | Baris setelah titik dua wajib digeser. Kalau tidak, muncul IndentationError. |

## Kamus: perbandingan

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Operator perbandingan | Tanda pembanding |
| `penjelasan` | Perbandingan menghasilkan True atau False. == sama dengan, != tidak sama dengan, < kurang dari, > lebih dari. | Membandingkan dua hal hasilnya True atau False. == sama dengan, != tidak sama dengan, < kurang dari, > lebih dari. |

## Kamus: perintah-pyt

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Memberi perintah ke Pyt | Menyuruh Pyt bergerak |
| `penjelasan` | Perintah pyt. membuat Pyt bergerak. Tanda kurung () menjalankan perintahnya. | Perintah yang diawali pyt. membuat Pyt bergerak. Tanda kurung () yang menjalankan perintahnya. |

## Kamus: print

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Menampilkan teks ke layar | Memunculkan tulisan di layar |
| `penjelasan` | print() menampilkan isi di dalam kurung ke layar. Setiap print() membuat satu baris keluaran baru. | print() memunculkan isi di dalam kurung ke layar. Setiap print() membuat satu baris baru. |
| `ingat` | Tanda kurung harus berpasangan: buka ( lalu tutup ). | Tanda kurungnya harus berpasangan: buka ( lalu tutup ). |

## Kamus: range-awal-akhir

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Mulai dan berhenti | Mulai di sini, berhenti sebelum itu |
| `ingat` | Angka akhir tidak ikut. range(1, 4) berisi 1, 2, 3. | Angka akhirnya tidak ikut. range(1, 4) berisi 1, 2, 3. |

## Kamus: teks

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | Teks ditulis di antara tanda kutip. Tanpa kutip, Python mengira kata itu nama variabel. | Teks ditulis di antara tanda kutip. Tanpa tanda kutip, Python mengira kata itu nama variabel. |
| `ingat` | Kutip pembuka dan penutup harus sama: "Pyt", bukan "Pyt'. | Tanda kutip pembuka dan penutup harus sama: "Pyt", bukan "Pyt'. |

## Kamus: urutan

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Dijalankan dari atas ke bawah | Jalan dari atas ke bawah |
| `penjelasan` | Komputer menjalankan kode satu baris demi satu baris, dari atas ke bawah. Urutan baris menentukan hasilnya. | Kode dijalankan baris demi baris, dari atas ke bawah. Urutan baris menentukan hasilnya. |

## Kamus: variabel

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Kotak penyimpan nilai | Tempat menyimpan isi |
| `penjelasan` | Variabel adalah nama untuk menyimpan nilai. Tanda = berarti simpan nilai di kanan ke nama di kiri, bukan sama dengan. | Variabel adalah nama untuk menyimpan sesuatu. Tanda = artinya simpan yang di kanan ke nama di kiri, bukan "sama dengan". |
| `ingat` | Nama variabel ditulis tanpa kutip dan tidak boleh diawali angka. | Nama variabel ditulis tanpa tanda kutip dan tidak boleh diawali angka. |

## Kamus: variabel-perulangan

| Letak | Sebelum | Sesudah |
|---|---|---|
| `penjelasan` | Variabel i berisi nomor putaran. range(3) memberi i nilai 0, 1, lalu 2. Hitungannya dimulai dari 0. | Variabel i berisi nomor putaran. range(3) membuat i berisi 0, lalu 1, lalu 2. Hitungannya mulai dari 0. |

## Kamus: while

| Letak | Sebelum | Sesudah |
|---|---|---|
| `ringkas` | Mengulang selama kondisi benar | Mengulang selama syaratnya benar |
| `penjelasan` | while mengulang blok selama kondisinya True. Perulangan berhenti saat kondisinya menjadi False. | while terus mengulang selama syaratnya True, dan berhenti begitu syaratnya jadi False. |
| `ingat` | Pastikan ada nilai yang berubah di dalam blok. Kalau tidak, perulangan tidak pernah berhenti. | Harus ada yang berubah di dalam perulangan. Kalau tidak, perulangannya tidak akan berhenti. |
