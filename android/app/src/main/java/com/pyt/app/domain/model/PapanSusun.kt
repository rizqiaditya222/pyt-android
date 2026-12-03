package com.pyt.app.domain.model

import kotlin.random.Random

/**
 * Keadaan area susun: baris bernomor, geseran (indentasi) tiap baris, isian rumpang, dan blok tersedia
 * (docs/03 §Interaksi susun blok). Blok dirujuk lewat id, jadi blok kembar tetap dua blok terpisah.
 */
data class PapanSusun(
    /** Semua blok puzzle dalam urutan tampil di area "Blok tersedia". */
    val blok: List<Blok>,
    /** Id blok per baris, `null` = baris kosong. */
    val baris: List<String?>,
    /** Geseran tiap baris, 0..[indentMaksimal]. */
    val indent: List<Int> = List(baris.size) { 0 },
    /** Isian rumpang yang dipilih, per id blok. */
    val token: Map<String, String> = emptyMap(),
    val indentMaksimal: Int = 0,
) {
    private val perId = blok.associateBy { it.id }

    val tersedia: List<Blok> get() = blok.filter { it.id !in baris }

    /** Semua baris terisi dan semua rumpang di baris sudah dipilih. */
    val lengkap: Boolean
        get() = baris.none { it == null } && baris.all { id -> perId.getValue(id!!).rumpang == null || token[id] != null }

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

    /** Ketuk blok di baris: kembali ke area tersedia, geseran baris itu kembali 0. */
    fun keluarkan(indeks: Int): PapanSusun =
        if (indeks !in baris.indices) this else copy(baris = baris.ganti(indeks, null), indent = indent.ganti(indeks, 0))

    /** Seret blok antarbaris: tukar isi kedua baris beserta geserannya. */
    fun tukar(dari: Int, ke: Int): PapanSusun {
        if (dari !in baris.indices || ke !in baris.indices || dari == ke) return this
        return copy(baris = baris.tukar(dari, ke), indent = indent.tukar(dari, ke))
    }

    /** Geser baris ke kanan (+1) atau ke kiri (-1), dibatasi 0..[indentMaksimal]. Hanya baris yang terisi. */
    fun geser(indeks: Int, arah: Int): PapanSusun {
        if (indeks !in baris.indices || baris[indeks] == null) return this
        val baru = (indent[indeks] + arah).coerceIn(0, indentMaksimal)
        return if (baru == indent[indeks]) this else copy(indent = indent.ganti(indeks, baru))
    }

    /** Pilih isian rumpang untuk blok, mis. `==` atau `4`. */
    fun pilihToken(blokId: String, nilai: String): PapanSusun {
        val r = perId[blokId]?.rumpang ?: return this
        return if (nilai !in r.pilihan) this else copy(token = token + (blokId to nilai))
    }

    /** Susunan untuk dicari jejaknya. `null` bila belum [lengkap]. */
    fun susunan(): Susunan? {
        if (!lengkap) return null
        return Susunan(
            baris.mapIndexed { i, id ->
                val b = perId.getValue(id!!)
                BarisSusunan(b, indent[i], if (b.rumpang != null) token[id] else null)
            },
        )
    }

    /** Kode baris untuk ditampilkan: geseran dan isian rumpang diterapkan (`__` tetap bila belum dipilih). */
    fun kodeTampil(indeks: Int): String {
        val b = blokDi(indeks) ?: return ""
        val isi = token[b.id]?.let { b.kode.replace(RUMPANG, it) } ?: b.kode
        return INDENT.repeat(indent[indeks]) + isi
    }

    private fun <T> List<T>.ganti(i: Int, nilai: T) = toMutableList().also { it[i] = nilai }
    private fun <T> List<T>.tukar(a: Int, b: Int) = toMutableList().also { it[a] = this[b]; it[b] = this[a] }

    companion object {
        const val RUMPANG = "__"
        const val INDENT = "    "

        /**
         * Papan kosong untuk [puzzle]. Blok diacak dengan benih dari id puzzle agar urutan tampil
         * tetap sama setiap kali, dan tidak pernah sama dengan urutan jawaban (keputusan K14).
         */
        fun kosong(puzzle: Puzzle): PapanSusun =
            kosong(puzzle.id, puzzle.semuaBlok, puzzle.jumlahBaris, puzzle.indentMaksimal)

        /** Papan kosong untuk soal latihan susun blok, dengan aturan acak yang sama. */
        fun kosong(soal: SoalSusunBlok): PapanSusun =
            kosong(soal.id, soal.semuaBlok, soal.jumlahBaris, soal.indentMaksimal)

        private fun kosong(id: String, asli: List<Blok>, jumlahBaris: Int, indentMaksimal: Int): PapanSusun {
            var acak = asli.shuffled(Random(id.hashCode()))
            if (asli.size > 1 && acak.map { it.kunciBlok } == asli.map { it.kunciBlok }) {
                acak = acak.drop(1) + acak.first()
            }
            return PapanSusun(blok = acak, baris = List(jumlahBaris) { null }, indentMaksimal = indentMaksimal)
        }
    }
}
