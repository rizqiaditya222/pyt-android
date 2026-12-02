package com.pyt.app.domain.repository

import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level

/**
 * Sumber data level (docs/02): cache Room dari server, dengan assets sebagai cadangan.
 * [level] dan [jejak] tidak pernah memakai jaringan, agar peragaan langsung mulai (KNF-03).
 */
interface LevelRepository {
    suspend fun level(id: String): Level
    suspend fun jejak(id: String): JejakLevel

    /** Unduh spesifikasi dan jejak terbaru dari server ke cache. Melempar galat bila gagal. */
    suspend fun sinkronkan(id: String)
}
