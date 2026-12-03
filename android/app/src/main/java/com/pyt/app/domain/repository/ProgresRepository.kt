package com.pyt.app.domain.repository

import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.StatusLevel
import kotlinx.coroutines.flow.Flow

/**
 * Progres pemain (M5): status dari `GET /peta` yang di-cache di Room, ditambah hasil di antrean
 * yang belum terkirim. Percobaan level yang sedang dimainkan disimpan di memori.
 */
interface ProgresRepository {
    val status: Flow<Map<String, StatusLevel>>

    /** Level yang baru saja selesai dan belum dilanjutkan (Pyt di peta tampil gembira). */
    val levelBaruSelesai: Flow<String?>

    /** Mulai (ulang) satu level: kosongkan percobaan sesi level itu. */
    suspend fun mulaiLevel(levelId: String)
    suspend fun catatPercobaan(levelId: String, percobaan: Percobaan)
    suspend fun percobaan(levelId: String): List<Percobaan>

    /** Jawaban soal latihan sesi level ini, termasuk ulangan (docs/08 M8). */
    suspend fun catatPercobaanSoal(levelId: String, percobaan: PercobaanSoal)
    suspend fun percobaanSoal(levelId: String): List<PercobaanSoal>

    /** Waktu mulai (dari [mulaiLevel]) dan selesai (dari [selesaikanLevel]) sesi level ini. */
    suspend fun waktuSesi(levelId: String): WaktuSesi

    /**
     * Tandai level selesai dan buka level berikutnya. Hasil (percobaan sesi ini) masuk antrean
     * lalu dikirim ke server. Status di peta langsung berubah walau belum terkirim.
     */
    suspend fun selesaikanLevel(levelId: String)

    /** `idKlien` kiriman hasil terakhir level ini (untuk XP resmi di Sesi Selesai), null bila belum ada. */
    suspend fun idKirimanTerakhir(levelId: String): String?

    /** Ambil status terbaru dari server. False bila gagal (mis. luring); cache tetap dipakai. */
    suspend fun segarkan(): Boolean
}

/** Katalog bab dan level untuk peta: dari `GET /peta` yang di-cache, atau katalog lokal bila belum ada. */
interface KatalogRepository {
    suspend fun bab(): List<Bab>
    suspend fun level(): List<InfoLevel>
}

/** Sesi tersimpan (DataStore): sudah masuk, email pengguna, cerita pembuka sudah dilihat. */
interface SesiRepository {
    val sudahMasuk: Flow<Boolean>
    /** Email pengguna yang masuk, null bila belum masuk. */
    val email: Flow<String?>
    val ceritaDilihat: Flow<Boolean>
    suspend fun tandaiCeritaDilihat()
}

/** Epoch milidetik; null bila sesi belum mulai atau belum selesai. */
data class WaktuSesi(val mulaiMs: Long? = null, val selesaiMs: Long? = null)
