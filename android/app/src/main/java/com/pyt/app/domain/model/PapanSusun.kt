package com.pyt.app.domain.model

import kotlin.random.Random

/**
 * Keadaan area susun: baris bernomor dan blok tersedia (docs/03 §Interaksi susun blok).
 * Blok dirujuk lewat id, jadi blok kembar tetap dua blok terpisah.
 */
data class PapanSusun(
    /** Semua blok puzzle dalam urutan tampil di area "Blok tersedia". */
    val blok: List<Blok>,
    /** Id blok per baris, `null` = baris kosong. */
    val baris: List<String?>,
) {
    private val perId = blok.associateBy { it.id }

    val tersedia: List<Blok> get() = blok.filter { it.id !in baris }
    val lengkap: Boolean get() = baris.none { it == null }

    fun blokDi(indeks: Int): Blok? = baris.getOrNull(indeks)?.let(perId::get)

    /** Ketuk blok tersedia: masuk ke baris kosong pertama. */
    fun taruh(blokId: String): PapanSusun {
        if (blokId in baris || blokId !in perId) return this
        val kosong = baris.indexOfFirst { it == null }
        return if (kosong < 0) this else copy(baris = baris.ganti(kosong, blokId))
    }

    /** Seret blok tersedia ke baris tertentu. Blok yang sudah ada di baris itu kembali ke area tersedia. */
    fun taruhDi(blokId: String, indeks: Int): PapanSusun {
        if (blokId in baris || blokId !in perId || indeks !in baris.indices) return this
        return copy(baris = baris.ganti(indeks, blokId))
    }

    /** Ketuk blok di baris: kembali ke area tersedia. */
    fun keluarkan(indeks: Int): PapanSusun =
        if (indeks !in baris.indices) this else copy(baris = baris.ganti(indeks, null))

    /** Seret blok antarbaris: tukar isi kedua baris (baris kosong ikut berpindah). */
    fun tukar(dari: Int, ke: Int): PapanSusun {
        if (dari !in baris.indices || ke !in baris.indices || dari == ke) return this
        val b = baris.toMutableList()
        b[dari] = baris[ke]
        b[ke] = baris[dari]
        return copy(baris = b)
    }

    /** Susunan untuk dicari jejaknya. `null` bila masih ada baris kosong. Indentasi pakai nilai blok. */
    fun susunan(): Susunan? =
        if (!lengkap) null else Susunan(baris.map { id -> perId.getValue(id!!).let { BarisSusunan(it, it.indent) } })

    private fun List<String?>.ganti(i: Int, nilai: String?) = toMutableList().also { it[i] = nilai }

    companion object {
        /**
         * Papan kosong untuk [puzzle]. Blok diacak dengan benih dari id puzzle agar urutan tampil
         * tetap sama setiap kali, dan tidak pernah sama dengan urutan jawaban.
         * [tentukan] docs belum mengatur urutan blok tersedia (lihat CATATAN M2).
         */
        fun kosong(puzzle: Puzzle): PapanSusun {
            val asli = puzzle.semuaBlok
            var acak = asli.shuffled(Random(puzzle.id.hashCode()))
            if (asli.size > 1 && acak.map { it.kunciBlok } == asli.map { it.kunciBlok }) {
                acak = acak.drop(1) + acak.first()
            }
            return PapanSusun(blok = acak, baris = List(puzzle.jumlahBaris) { null })
        }
    }
}
