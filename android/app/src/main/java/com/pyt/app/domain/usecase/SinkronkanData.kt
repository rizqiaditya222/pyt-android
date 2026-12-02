package com.pyt.app.domain.usecase

import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import javax.inject.Inject

/**
 * Menyegarkan peta dari server, lalu mengunduh level yang tersedia ke cache.
 * Bila peta gagal diambil (luring), level tidak dicoba satu per satu, jadi cache dan assets
 * langsung dipakai tanpa menunggu batas waktu berulang.
 */
class SinkronkanData @Inject constructor(
    private val progres: ProgresRepository,
    private val katalog: KatalogRepository,
    private val level: LevelRepository,
) {
    /** @return true bila server terjangkau. [kemajuan] dipanggil dengan nilai 0..1. */
    suspend operator fun invoke(kemajuan: (Float) -> Unit = {}): Boolean {
        if (!progres.segarkan()) return false
        val tersedia = katalog.level().filter { it.tersedia }
        tersedia.forEachIndexed { i, info ->
            runCatching { level.sinkronkan(info.id) }
            kemajuan((i + 1f) / tersedia.size)
        }
        return true
    }
}
