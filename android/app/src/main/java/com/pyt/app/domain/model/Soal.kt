package com.pyt.app.domain.model

/**
 * Satu soal dalam level (docs/05 §Soal latihan). S1–S6 adalah soal latihan, S7 misi.
 * Teks soal boleh memuat kode bertanda backtick (lihat [pecahTeksBerkode]).
 */
sealed interface Soal {
    val id: String
}

/** Misi cerita (S7): puzzle yang sudah ada, dengan peragaan Rive. */
data class SoalMisi(override val id: String, val puzzleId: String) : Soal

/** Soal latihan S1–S6. Setelah diperiksa, kodenya bisa diperagakan Pyt ("Lihat Pyt menjalankannya"). */
sealed interface SoalLatihan : Soal {
    /** Kode konsep dari daftar tetap di docs/05 §Konsep. */
    val konsep: String

    /** Kalimat Pyt yang mengaitkan soal dengan cerita, tampil di balon ucapan. Opsional. */
    val bingkai: String?

    /** Satu kalimat penjelasan yang tampil setelah menjawab, benar maupun salah. */
    val umpanBalik: String

    /**
     * Isi papan jalan panggung (kiri, tengah, kanan), dihitung dari cabang kode soal (data `papan`, L10).
     * Kosong bila soal tidak memakainya.
     */
    val papan: List<String> get() = emptyList()
}

/** Soal yang dijawab dengan memilih satu dari [pilihan]. */
sealed interface SoalPilihan : SoalLatihan {
    val pilihan: List<String>

    /** Indeks pilihan yang benar. */
    val jawaban: Int

    fun benar(indeks: Int): Boolean = indeks == jawaban
}

/**
 * Tebak output. Pilihan berisi keluaran (beberapa baris dipisah `\n`), atau label khusus
 * seperti `Galat`, `NameError`, `(tidak ada output)`. [pertanyaan] diisi bila bukan "Apa outputnya?".
 */
data class SoalTebakOutput(
    override val id: String,
    override val konsep: String,
    override val bingkai: String?,
    val pertanyaan: String?,
    val kode: String,
    override val pilihan: List<String>,
    override val jawaban: Int,
    override val umpanBalik: String,
    override val papan: List<String> = emptyList(),
) : SoalPilihan

data class SoalBenarSalah(
    override val id: String,
    override val konsep: String,
    override val bingkai: String?,
    val pernyataan: String,
    val jawaban: Boolean,
    override val umpanBalik: String,
) : SoalLatihan

/** Isi rumpang: [kode] memuat satu penanda [RUMPANG_SOAL] yang diisi salah satu [pilihan]. */
data class SoalIsiRumpang(
    override val id: String,
    override val konsep: String,
    override val bingkai: String?,
    val pertanyaan: String,
    val kode: String,
    override val pilihan: List<String>,
    override val jawaban: Int,
    override val umpanBalik: String,
    override val papan: List<String> = emptyList(),
) : SoalPilihan

/** Lacak variabel: isi sel kosong di [tabel] (atau jawab [pertanyaan] bila tanpa tabel) dengan chip [pilihan]. */
data class SoalLacakVariabel(
    override val id: String,
    override val konsep: String,
    override val bingkai: String?,
    val pertanyaan: String?,
    val kode: String,
    val tabel: TabelLacak?,
    override val pilihan: List<String>,
    override val jawaban: Int,
    override val umpanBalik: String,
    override val papan: List<String> = emptyList(),
) : SoalPilihan

/** Tabel putaran. Tepat satu sel bernilai null: sel yang diisi pemain. */
data class TabelLacak(val kolom: List<String>, val baris: List<List<String?>>) {
    /** Posisi (baris, kolom) sel kosong, mulai dari 0. */
    val selKosong: Pair<Int, Int>
        get() = baris.withIndex().firstNotNullOf { (i, row) -> row.indexOf(null).takeIf { it >= 0 }?.let { i to it } }
}

/**
 * Cari bug: ketuk salah satu [barisSalah] (mulai dari 1), lalu tampilkan [perbaikan] (kode utuh yang sudah benar).
 * Lebih dari satu baris berarti baris-baris itu tertukar, dan semuanya jawaban benar.
 */
data class SoalCariBug(
    override val id: String,
    override val konsep: String,
    override val bingkai: String?,
    val pertanyaan: String?,
    val kode: String,
    val barisSalah: Set<Int>,
    val perbaikan: String,
    override val umpanBalik: String,
    override val papan: List<String> = emptyList(),
) : SoalLatihan {
    fun benar(baris: Int): Boolean = baris in barisSalah
}

/** Susun blok tanpa peragaan. Dinilai lewat jejak precompute di [JejakLevel.latihan]. */
data class SoalSusunBlok(
    override val id: String,
    override val konsep: String,
    override val bingkai: String?,
    val jumlahBaris: Int,
    val indentMaksimal: Int,
    val blok: List<Blok>,
    val pengecoh: List<Blok>,
    val target: Target,
    /** Petunjuk latihan (satu tingkat). Soal latihan lain tidak punya petunjuk. */
    val petunjuk: List<String>,
    override val umpanBalik: String,
) : SoalLatihan {
    /** Blok yang tersedia: blok benar lalu pengecoh, urutan sama dengan precompute. */
    val semuaBlok: List<Blok> get() = blok + pengecoh
}

/** Penanda bagian kosong di kode soal isi rumpang, sama dengan rumpang blok misi. */
const val RUMPANG_SOAL = "__"
