package com.pyt.app.presentation.navigation

import kotlinx.serialization.Serializable

/** Rute navigasi (docs/02 §Navigasi). Nama properti = kunci argumen di SavedStateHandle. */
sealed interface Rute {
    @Serializable data object Loading : Rute
    /** Masuk, Daftar, dan Lupa sandi dalam satu layar (MasukScreen, 2026-12-05). */
    @Serializable data object PilihMasuk : Rute
    @Serializable data object Cerita : Rute
    @Serializable data object Peta : Rute
    // Tab bilah bawah (K15). Tab Latihan = Mode Review (M12), Peringkat = peringkat mingguan (M13).
    @Serializable data object Beranda : Rute
    @Serializable data object LatihanTab : Rute
    @Serializable data object Peringkat : Rute
    @Serializable data object Profil : Rute
    @Serializable data object Lencana : Rute
    @Serializable data object Pengaturan : Rute
    /** Memberi makan Pyt dengan apel (2026-12-05). */
    @Serializable data object BeriMakan : Rute
    /** Target harian (K24). [keLevelPertama] = datang dari Cerita, lanjut ke Pembuka L01. */
    @Serializable data class Onboarding(val keLevelPertama: Boolean = false) : Rute
    /** Pembuka level (PembukaLevel.dc.html), lalu soal latihan S1–S6 (docs/08 M8). */
    @Serializable data class Pembuka(val levelId: String) : Rute
    /** Materi pengantar (kartu Kamus) sebelum soal level (2026-12-06). [keMisi] = level tanpa soal latihan. */
    @Serializable data class Materi(val levelId: String, val keMisi: Boolean = false) : Rute
    @Serializable data class Latihan(val levelId: String) : Rute
    @Serializable data class Misi(val levelId: String, val soal: Int = 0) : Rute
    @Serializable data class Puzzle(val levelId: String, val soal: Int) : Rute
    @Serializable data class Ringkasan(val levelId: String) : Rute
    // M12: Tantangan Harian, Kamus, dan sesi soal Review/Tantangan (jenis = JenisSesi).
    @Serializable data object Tantangan : Rute
    @Serializable data object Kamus : Rute
    @Serializable data class KartuKamus(val konsep: String) : Rute
    @Serializable data class SesiSoal(val jenis: String, val bab: Int = 0, val konsep: String = "") : Rute

    companion object {
        const val ARG_LEVEL = "levelId"
        const val ARG_SOAL = "soal"
        const val ARG_KE_MISI = "keMisi"
        const val LEVEL_PERTAMA = "L01"
        const val ARG_JENIS = "jenis"
        const val ARG_BAB = "bab"
        const val ARG_KONSEP = "konsep"
    }
}
