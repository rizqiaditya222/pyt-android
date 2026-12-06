package com.pyt.app.data.repository

import android.content.Context
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Katalog bawaan aplikasi (docs/01 §Cerita), dipakai sebelum `GET /peta` pernah berhasil.
 * Level dianggap tersedia bila spesifikasinya ada di assets/levels.
 */
@Singleton
class KatalogLokal @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun bab(): List<Bab> = BAB

    suspend fun levelDiAssets(): Set<String> = withContext(Dispatchers.IO) {
        val ada = context.assets.list("levels").orEmpty().toSet()
        ada.filter { it.endsWith(".jejak.json") }.map { it.removeSuffix(".jejak.json") }
            .filter { "$it.json" in ada }.toSet()
    }

    suspend fun level(): List<InfoLevel> {
        val ada = levelDiAssets()
        return (1..JUMLAH_LEVEL).map { n ->
            val id = "L" + n.toString().padStart(2, '0')
            InfoLevel(
                id = id,
                bab = (n - 1) / LEVEL_PER_BAB + 1,
                nomor = n,
                judul = JUDUL[id],
                tersedia = id in ada,
            )
        }
    }

    private companion object {
        // Perluasan 2026-12-06: 4 bab x 5 level. Sama dengan backend/src/db/katalog.js.
        const val JUMLAH_LEVEL = 20
        const val LEVEL_PER_BAB = 5

        val BAB = listOf(
            Bab(1, "Bukit Sarang", "Variabel"),
            Bab(2, "Hutan Jamur", "Percabangan"),
            Bab(3, "Sungai Batu", "Perulangan for"),
            Bab(4, "Tebing Angin", "Perulangan while"),
        )

        /** Judul dari docs/01 dan data/spec (sama dengan backend/src/db/katalog.js). */
        val JUDUL = mapOf(
            "L01" to "Menetas", "L02" to "Suara Pertama", "L03" to "Hari Kedua", "L04" to "Nama Lengkap", "L05" to "Salam",
            "L06" to "Jamur yang Menyala", "L07" to "Kiri atau Kanan", "L08" to "Siap Melangkah", "L09" to "Semak Berduri",
            "L10" to "Tiga Jalan",
            "L11" to "Menyeberangi Batu", "L12" to "Batu Bernomor", "L13" to "Hitung Mundur", "L14" to "Kumpulkan Kerikil",
            "L15" to "Menghitung Pohon",
            "L16" to "Belajar Terbang", "L17" to "Tenaga Sayap", "L18" to "Hitung Kepakan", "L19" to "Seru di Langkan",
            "L20" to "Rin di Tebing",
        )
    }
}
