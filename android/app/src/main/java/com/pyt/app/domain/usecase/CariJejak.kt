package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.Jejak
import com.pyt.app.domain.model.JejakPuzzle
import com.pyt.app.domain.model.Susunan
import javax.inject.Inject

sealed interface HasilCari {
    val kunci: String

    data class Ditemukan(override val kunci: String, val jejak: Jejak) : HasilCari

    /**
     * Kunci tidak ada di tabel. Untuk L01–L02 ini berarti bug data: pemanggil mencatat galat
     * dan menampilkan pesan umum. Validasi indentasi lokal (GALAT_AWAL) ditambahkan di level 4 (docs/05).
     */
    data class TidakDitemukan(override val kunci: String) : HasilCari
}

/** Mencari jejak hasil precompute berdasarkan kunci susunan. Aplikasi tidak menjalankan Python. */
class CariJejak @Inject constructor() {
    operator fun invoke(susunan: Susunan, jejakPuzzle: JejakPuzzle): HasilCari {
        val kunci = susunan.kunci()
        val jejak = jejakPuzzle.susunan[kunci]?.let { jejakPuzzle.jejak[it] }
        return if (jejak != null) HasilCari.Ditemukan(kunci, jejak) else HasilCari.TidakDitemukan(kunci)
    }
}
