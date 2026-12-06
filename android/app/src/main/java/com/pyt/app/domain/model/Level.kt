package com.pyt.app.domain.model

/** Spesifikasi level dari data/spec (docs/05 §Spesifikasi level). */
data class Level(
    val id: String,
    val bab: Int,
    val urutan: Int,
    val judul: String,
    val konsep: String,
    val adeganPembuka: List<Adegan>,
    val adeganPenutup: List<Adegan>,
    val puzzle: List<Puzzle>,
    /** Tujuh soal berurutan (S1–S6 latihan, S7 misi). Kosong untuk level yang belum punya soal latihan. */
    val soal: List<Soal> = emptyList(),
    /**
     * Varian soal latihan per id soal (docs/05 §Varian soal). Elemen ke-i = varian i+1; varian 0 = soal asli
     * di [soal]. Setiap varian ber-id sama dengan soal aslinya.
     */
    val varianSoal: Map<String, List<SoalLatihan>> = emptyMap(),
) {
    /** Soal [id] dalam varian [varian], atau null bila varian itu tidak ada. */
    fun soalVarian(id: String, varian: Int): SoalLatihan? =
        if (varian == 0) soal.filterIsInstance<SoalLatihan>().firstOrNull { it.id == id } else varianSoal[id]?.getOrNull(varian - 1)

    /** Jumlah soal yang dimainkan: tujuh untuk level bersoal latihan, selain itu jumlah puzzle. */
    val jumlahSoal: Int get() = soal.size.takeIf { it > 0 } ?: puzzle.size
}

data class Adegan(val pembicara: String, val teks: String)

data class Puzzle(
    val id: String,
    val misi: Misi,
    val instruksi: String,
    /** Baris tetap dari lingkungan yang dijalankan sebelum susunan (mis. `angka = 7`). Nomor baris 0 di jejak. */
    val kodeAwal: List<String> = emptyList(),
    val jumlahBaris: Int,
    val indentMaksimal: Int,
    val blok: List<Blok>,
    val pengecoh: List<Blok>,
    val target: Target,
    /** Tiga tingkat: arah umum, lebih spesifik, contoh kode. */
    val petunjuk: List<String>,
    /** Urutan sama dengan data. Indeksnya dirujuk [Jejak.umpanBalik]. */
    val umpanBalik: List<UmpanBalik>,
) {
    /** Blok yang tersedia untuk pemain: blok benar lalu pengecoh, urutan sama dengan precompute. */
    val semuaBlok: List<Blok> get() = blok + pengecoh
}

data class Misi(val judul: String, val teks: String, val perintahBaru: List<PerintahBaru>)

data class PerintahBaru(val kode: String, val arti: String)

data class Blok(
    val id: String,
    val kode: String,
    val indent: Int = 0,
    /** Diisi untuk blok kembar agar menukar keduanya menghasilkan kunci yang sama. */
    val kunci: String? = null,
    val rumpang: Rumpang? = null,
    /** Hanya untuk pengecoh. */
    val miskonsepsi: String? = null,
    /** Pengecoh yang selalu ditolak Python (`if tinggi = 2:`, K22): dinilai lokal sebagai SyntaxError. */
    val sintaksSalah: Boolean = false,
) {
    /** Kunci blok = `kunci` bila ada, selain itu `id` (docs/05 §Kunci susunan). */
    val kunciBlok: String get() = kunci ?: id
}

/** Blok dengan isian `__` yang dipilih pemain. Belum dipakai L01 dan L02. */
data class Rumpang(val pilihan: List<String>, val jawaban: String)

data class Target(val keluaran: List<String>? = null, val aksi: List<String>? = null)

/**
 * Aturan umpan balik. Aplikasi tidak mencocokkan ulang karena precompute sudah
 * menyimpan indeks aturannya di setiap jejak.
 * Teks boleh memuat `{baris}` dan kode bertanda backtick (lihat [pecahTeksBerkode]).
 */
data class UmpanBalik(
    val ekspresi: String,
    val ucapan: String,
    val judul: String,
    val isi: String,
    val kesalahan: String? = null,
    /** Kriteria `cocok` yang dibutuhkan aplikasi: hasil dan galat (untuk IndentationError yang dinilai lokal). */
    val cocokHasil: String? = null,
    val cocokGalat: String? = null,
)
