package com.pyt.app.domain.model

/**
 * Aturan XP (docs/08 M10). Di M8 XP hanya perkiraan lokal; nilai resminya dihitung server di M10
 * (keputusan K17). Combo dan batas mengulang level belum dihitung di perkiraan ini.
 */
object AturanXp {
    const val LATIHAN_BENAR = 1
    const val MISI = 10
    const val TANPA_SALAH = 5

    /** XP terbesar satu level: semua latihan benar, misi berhasil, tanpa salah. */
    fun maksimal(jumlahLatihan: Int): Int = jumlahLatihan * LATIHAN_BENAR + MISI + TANPA_SALAH
}

/** Perkiraan lama satu level untuk layar pembuka [tentukan setelah uji pengguna]. */
const val PERKIRAAN_MENIT_LEVEL = 5
