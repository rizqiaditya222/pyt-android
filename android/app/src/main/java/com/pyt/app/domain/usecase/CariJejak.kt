package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.Jejak
import com.pyt.app.domain.model.JejakPuzzle
import com.pyt.app.domain.model.JenisPeristiwa
import com.pyt.app.domain.model.Peristiwa
import com.pyt.app.domain.model.Puzzle
import com.pyt.app.domain.model.Susunan
import javax.inject.Inject

sealed interface HasilCari {
    val kunci: String

    data class Ditemukan(override val kunci: String, val jejak: Jejak) : HasilCari

    /** Kunci tidak ada di tabel dan indentasinya sah: bug data. Pemanggil mencatat galat dan menampilkan pesan umum. */
    data class TidakDitemukan(override val kunci: String) : HasilCari
}

/** Mencari jejak hasil precompute berdasarkan kunci susunan. Aplikasi tidak menjalankan Python. */
class CariJejak @Inject constructor() {

    operator fun invoke(susunan: Susunan, jejakPuzzle: JejakPuzzle, puzzle: Puzzle? = null): HasilCari {
        val kunci = susunan.kunci()
        val jejak = jejakPuzzle.susunan[kunci]?.let { jejakPuzzle.jejak[it] }
        if (jejak != null) return HasilCari.Ditemukan(kunci, jejak)
        // Indentasi tidak sah tidak disimpan di tabel: dinilai lokal (docs/05 §Kunci susunan).
        ValidasiIndentasi.barisSalah(susunan)?.let { baris ->
            return galatLokal(kunci, puzzle, ID_INDENTASI, GALAT_INDENTASI, baris) ?: HasilCari.TidakDitemukan(kunci)
        }
        // Lalu blok `sintaksSalah` (K22), sama urutannya dengan precompute: baris blok pertama itu ditolak Python.
        val barisSintaks = susunan.baris.indexOfFirst { it.blok.sintaksSalah }.takeIf { it >= 0 }?.plus(1)
        if (barisSintaks != null) {
            return galatLokal(kunci, puzzle, ID_SINTAKS, GALAT_SINTAKS, barisSintaks) ?: HasilCari.TidakDitemukan(kunci)
        }
        return HasilCari.TidakDitemukan(kunci)
    }

    /** Jejak GALAT_AWAL buatan untuk [galat] di [baris], memakai aturan umpan balik pertama untuk galat itu. */
    private fun galatLokal(kunci: String, puzzle: Puzzle?, id: String, galat: String, baris: Int): HasilCari? {
        val aturan = puzzle?.umpanBalik?.indexOfFirst { it.cocokGalat == galat }?.takeIf { it >= 0 } ?: return null
        return HasilCari.Ditemukan(
            kunci,
            Jejak(
                id = id,
                hasil = Hasil.GALAT_AWAL,
                peristiwa = listOf(Peristiwa(JenisPeristiwa.GALAT_AWAL, baris, galat)),
                keluaran = emptyList(),
                galat = galat,
                barisGalat = baris,
                barisPenyebab = baris,
                umpanBalik = aturan,
            ),
        )
    }

    companion object {
        const val GALAT_INDENTASI = "IndentationError"
        const val ID_INDENTASI = "indentasi-lokal"
        const val GALAT_SINTAKS = "SyntaxError"
        const val ID_SINTAKS = "sintaks-lokal"
    }
}
