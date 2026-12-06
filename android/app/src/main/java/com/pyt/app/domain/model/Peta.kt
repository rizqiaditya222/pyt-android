package com.pyt.app.domain.model

/** Bab di peta (docs/01 §Cerita). */
data class Bab(val urutan: Int, val judul: String, val konsep: String)

/** Ringkasan satu level untuk peta. [tersedia] = datanya sudah ada (assets atau server). */
data class InfoLevel(
    val id: String,
    val bab: Int,
    /** Nomor 1..12 di peta. */
    val nomor: Int,
    val judul: String?,
    val tersedia: Boolean,
)

enum class StatusLevel { TERKUNCI, TERBUKA, SELESAI }

/** Hasil `SusunPeta`: semua yang dibutuhkan layar Peta. */
data class Peta(
    val bab: List<Bab>,
    val level: List<LevelPeta>,
    /** Level yang disorot di kartu bawah: level terbuka pertama yang tersedia, atau level terakhir yang selesai. */
    val levelAktif: LevelPeta,
    val babAktif: Bab,
    /** Level selesai di bab aktif (telur, docs/06: dihitung, tidak disimpan). */
    val telurDitemukan: Int,
    val telurTotal: Int,
    val levelSelesai: Int,
    val levelTotal: Int,
    /**
     * Naga di keluarga Pyt (Beranda, Rive `achievement family`): Pyt, lalu satu saudara per bab 2–4 yang
     * tuntas, yaitu Mira (level 6), Kai (level 9), dan Rin (level 12). Rentang 1..4.
     */
    val keluarga: Int = 1,
)

data class LevelPeta(
    val info: InfoLevel,
    val status: StatusLevel,
    /** Puzzle di level ini, bila datanya sudah dimuat. */
    val jumlahSoal: Int?,
) {
    /** Bisa dimainkan: terbuka atau selesai, dan datanya ada. */
    val bisaDimainkan: Boolean get() = info.tersedia && status != StatusLevel.TERKUNCI
}
