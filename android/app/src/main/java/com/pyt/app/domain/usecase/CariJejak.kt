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
        val baris = ValidasiIndentasi.barisSalah(susunan)
        val aturan = puzzle?.umpanBalik?.indexOfFirst { it.cocokGalat == GALAT_INDENTASI } ?: -1
        if (baris != null && aturan >= 0) {
            return HasilCari.Ditemukan(
                kunci,
                Jejak(
                    id = ID_INDENTASI,
                    hasil = Hasil.GALAT_AWAL,
                    peristiwa = listOf(Peristiwa(JenisPeristiwa.GALAT_AWAL, baris, GALAT_INDENTASI)),
                    keluaran = emptyList(),
                    galat = GALAT_INDENTASI,
                    barisGalat = baris,
                    barisPenyebab = baris,
                    umpanBalik = aturan,
                ),
            )
        }
        return HasilCari.TidakDitemukan(kunci)
    }

    companion object {
        const val GALAT_INDENTASI = "IndentationError"
        const val ID_INDENTASI = "indentasi-lokal"
    }
}
