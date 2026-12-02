package com.pyt.app.data.repository

import android.content.Context
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.repository.KatalogRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Katalog bab dan level dari docs/01 §Cerita, sampai `GET /peta` tersedia (M5).
 * Level dianggap tersedia bila spesifikasinya ada di assets/levels.
 */
@Singleton
class KatalogLokalRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : KatalogRepository {

    override suspend fun bab(): List<Bab> = BAB

    override suspend fun level(): List<InfoLevel> {
        val ada = withContext(Dispatchers.IO) { context.assets.list("levels").orEmpty().toSet() }
        return (1..JUMLAH_LEVEL).map { n ->
            val id = "L" + n.toString().padStart(2, '0')
            InfoLevel(
                id = id,
                bab = (n - 1) / LEVEL_PER_BAB + 1,
                nomor = n,
                judul = JUDUL[id],
                tersedia = "$id.json" in ada && "$id.jejak.json" in ada,
            )
        }
    }

    private companion object {
        const val JUMLAH_LEVEL = 12
        const val LEVEL_PER_BAB = 3

        val BAB = listOf(
            Bab(1, "Bukit Sarang", "Variabel"),
            Bab(2, "Hutan Jamur", "Percabangan"),
            Bab(3, "Sungai Batu", "Perulangan for"),
            Bab(4, "Tebing Angin", "Perulangan while"),
        )

        /** Judul dari docs/01 dan docs/Alur 12 Level.md. */
        val JUDUL = mapOf(
            "L01" to "Menetas", "L02" to "Suara Pertama", "L03" to "Salam",
            "L04" to "Jamur yang Menyala", "L05" to "Kiri atau Kanan", "L06" to "Tiga Jalan",
            "L07" to "Menyeberangi Batu", "L08" to "Batu Bernomor", "L09" to "Menghitung Pohon",
            "L10" to "Belajar Terbang", "L11" to "Tenaga Sayap", "L12" to "Rin di Tebing",
        )
    }
}
