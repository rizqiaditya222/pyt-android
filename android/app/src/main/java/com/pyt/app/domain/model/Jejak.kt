package com.pyt.app.domain.model

/** Isi data/generated/<level>.jejak.json (docs/05 §Jejak). */
data class JejakLevel(
    val levelId: String,
    val puzzle: Map<String, JejakPuzzle>,
    /** Jejak soal latihan susun_blok, per id soal. */
    val latihan: Map<String, JejakLatihan> = emptyMap(),
    /** Jejak peragaan soal latihan berkode, per id soal lalu per varian (indeks 0 = soal asli). */
    val peragaanSoal: Map<String, List<PeragaanSoal>> = emptyMap(),
)

/**
 * Jejak peragaan satu soal latihan (docs/05 §Peragaan soal latihan).
 *
 * [utama]: kode soal (isi_rumpang: kode dengan jawaban benar; cari_bug: kode berbug).
 * [perPilihan]: isi_rumpang saja, satu jejak per pilihan dalam urutan data.
 * [perbaikan]: cari_bug saja, kode yang sudah diperbaiki.
 */
data class PeragaanSoal(
    val utama: JejakSoal,
    val perPilihan: List<JejakSoal> = emptyList(),
    val perbaikan: JejakSoal? = null,
)

/** Jejak satu program soal latihan. Tanpa target, jadi tanpa BENAR/SALAH. */
data class JejakSoal(
    val hasil: HasilJalan,
    val peristiwa: List<Peristiwa>,
    val keluaran: List<String>,
    val galat: String?,
    val barisGalat: Int?,
)

enum class HasilJalan { SELESAI, GALAT, GALAT_AWAL, BATAS_LANGKAH }

/** Jejak soal latihan susun_blok: tanpa aturan umpan balik (docs/05 §Soal latihan). */
data class JejakLatihan(
    val soalId: String,
    /** Kunci susunan -> id jejak. */
    val susunan: Map<String, String>,
    val jejak: Map<String, JejakSusunLatihan>,
    val statistik: StatistikPuzzle,
)

data class JejakSusunLatihan(
    val id: String,
    val hasil: Hasil,
    val keluaran: List<String>,
    val galat: String?,
    val barisGalat: Int?,
    val barisPenyebab: Int?,
    /** Untuk peragaan; kosong pada jejak lama sebelum peragaan soal latihan. */
    val peristiwa: List<Peristiwa> = emptyList(),
) {
    /** Bentuk peragaan susunan ini. */
    fun keJejakSoal() = JejakSoal(
        hasil = when (hasil) {
            Hasil.BENAR, Hasil.SALAH -> HasilJalan.SELESAI
            Hasil.GALAT -> HasilJalan.GALAT
            Hasil.GALAT_AWAL -> HasilJalan.GALAT_AWAL
            Hasil.BATAS_LANGKAH -> HasilJalan.BATAS_LANGKAH
        },
        peristiwa = peristiwa,
        keluaran = keluaran,
        galat = galat,
        barisGalat = barisGalat,
    )
}

data class JejakPuzzle(
    val puzzleId: String,
    /** Kunci susunan -> id jejak. */
    val susunan: Map<String, String>,
    val jejak: Map<String, Jejak>,
    val statistik: StatistikPuzzle,
)

data class StatistikPuzzle(
    val susunan: Int,
    val jejakBerbeda: Int,
    val susunanBenar: Int,
    val indentasiTidakSah: Int,
    /** Susunan berindentasi sah yang memakai blok `sintaksSalah` (tidak disimpan di tabel). */
    val sintaksSalah: Int = 0,
)

enum class Hasil { BENAR, SALAH, GALAT, GALAT_AWAL, BATAS_LANGKAH }

data class Jejak(
    val id: String,
    val hasil: Hasil,
    val peristiwa: List<Peristiwa>,
    val keluaran: List<String>,
    val galat: String?,
    val barisGalat: Int?,
    val barisPenyebab: Int?,
    /** Indeks aturan di [Puzzle.umpanBalik]. */
    val umpanBalik: Int,
)

data class Peristiwa(val jenis: JenisPeristiwa, val baris: Int?, val nilai: String?)

/** Jenis peristiwa beserta kodenya di berkas jejak (docs/05 §Peristiwa). */
enum class JenisPeristiwa(val kode: String) {
    BARIS("BARIS"),
    PERINTAH("PE-01"),
    VARIABEL_BARU("PE-02"),
    VARIABEL_BERUBAH("PE-03"),
    KELUARAN("PE-04"),
    GALAT_JALAN("PE-09"),
    GALAT_AWAL("PE-10"),
    BATAS_LANGKAH("PE-11"),
    ;

    companion object {
        private val perKode = entries.associateBy { it.kode }

        fun dariKode(kode: String): JenisPeristiwa =
            perKode[kode] ?: throw IllegalArgumentException("Jenis peristiwa tidak dikenal: $kode")
    }
}
