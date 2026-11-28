package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.Jejak
import com.pyt.app.domain.model.Puzzle
import javax.inject.Inject

/** Umpan balik siap tampil: `{baris}` sudah diganti. Kode bertanda backtick tetap utuh. */
data class UmpanBalikTampil(
    val hasil: Hasil,
    val ekspresi: String,
    val ucapan: String,
    val judul: String,
    val isi: String,
    val kesalahan: String?,
    val barisPenyebab: Int?,
)

/**
 * Mengambil aturan umpan balik yang sudah dipilih precompute untuk jejak ini
 * (aturan pertama yang cocok, disimpan sebagai indeks di jejak).
 */
class PilihUmpanBalik @Inject constructor() {
    operator fun invoke(puzzle: Puzzle, jejak: Jejak): UmpanBalikTampil {
        val aturan = puzzle.umpanBalik.getOrNull(jejak.umpanBalik)
            ?: error("${puzzle.id}: jejak ${jejak.id} merujuk umpan balik ${jejak.umpanBalik} yang tidak ada")
        val baris = jejak.barisPenyebab?.toString().orEmpty()
        return UmpanBalikTampil(
            hasil = jejak.hasil,
            ekspresi = aturan.ekspresi,
            ucapan = aturan.ucapan,
            judul = aturan.judul.replace(PENANDA_BARIS, baris),
            isi = aturan.isi.replace(PENANDA_BARIS, baris),
            kesalahan = aturan.kesalahan,
            barisPenyebab = jejak.barisPenyebab,
        )
    }

    private companion object {
        const val PENANDA_BARIS = "{baris}"
    }
}
