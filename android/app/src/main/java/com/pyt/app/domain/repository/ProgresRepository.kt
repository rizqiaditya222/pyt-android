package com.pyt.app.domain.repository

import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.StatusLevel
import kotlinx.coroutines.flow.Flow

/**
 * Progres pemain. M2: di memori (hilang saat aplikasi ditutup).
 * M5: server + Room, dengan antrean hasil.
 */
interface ProgresRepository {
    val status: Flow<Map<String, StatusLevel>>

    /** Level yang baru saja selesai dan belum dilanjutkan (Pyt di peta tampil gembira). */
    val levelBaruSelesai: Flow<String?>

    /** Mulai (ulang) satu level: kosongkan percobaan sesi level itu. */
    suspend fun mulaiLevel(levelId: String)
    suspend fun catatPercobaan(levelId: String, percobaan: Percobaan)
    suspend fun percobaan(levelId: String): List<Percobaan>

    /** Tandai level selesai dan buka level berikutnya. */
    suspend fun selesaikanLevel(levelId: String)
}

/** Katalog bab dan level untuk peta. M2: lokal. M5: dari `GET /peta`. */
interface KatalogRepository {
    suspend fun bab(): List<Bab>
    suspend fun level(): List<InfoLevel>
}

/** Sesi lokal: sudah masuk, cerita pembuka sudah dilihat. M5: DataStore + token. */
interface SesiRepository {
    val sudahMasuk: Flow<Boolean>
    val ceritaDilihat: Flow<Boolean>
    suspend fun masuk(email: String)
    suspend fun tandaiCeritaDilihat()
}
