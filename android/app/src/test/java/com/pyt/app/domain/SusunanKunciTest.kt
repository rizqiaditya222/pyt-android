package com.pyt.app.domain

import com.pyt.app.domain.model.BarisSusunan
import com.pyt.app.domain.model.Blok
import com.pyt.app.domain.model.Puzzle
import com.pyt.app.domain.model.Rumpang
import com.pyt.app.domain.model.Susunan
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Test

/** Kunci susunan Kotlin harus sama persis dengan tools/precompute/precompute.py (docs/05 §Kunci susunan). */
class SusunanKunciTest {

    @Test
    fun berkas_jejak_fase_1_berisi_18_susunan() {
        val kasus = DataUji.semuaSusunan()
        assertEquals(18, kasus.size)
        assertEquals(6, kasus.count { it.level.id == "L01" })
        assertEquals(12, kasus.count { it.level.id == "L02" })
    }

    @Test
    fun setiap_kunci_di_berkas_terbentuk_ulang_dari_blok_sungguhan() {
        DataUji.semuaSusunan().forEach { k ->
            val susunan = DataUji.susunanDariKunci(k.puzzle, k.kunci)
            assertEquals("$k", k.kunci, susunan.kunci())
        }
    }

    @Test
    fun semua_permutasi_blok_menghasilkan_himpunan_kunci_yang_sama_dengan_precompute() {
        DataUji.levelFase1.forEach { levelId ->
            DataUji.level(levelId).puzzle.forEach { puzzle ->
                val dariKotlin = permutasi(puzzle).map { it.kunci() }.toSet()
                assertEquals(puzzle.id, DataUji.kunciMentah(levelId, puzzle.id).keys, dariKotlin)
            }
        }
    }

    @Test
    fun menukar_dua_blok_kembar_menghasilkan_kunci_yang_sama() {
        val puzzle = DataUji.level("L02").puzzle.single()
        val b = puzzle.blok.associateBy { it.id }
        val a = Susunan(listOf("b1", "b2", "b3", "b4").map { BarisSusunan(b.getValue(it)) })
        val ditukar = Susunan(listOf("b1", "b4", "b3", "b2").map { BarisSusunan(b.getValue(it)) })
        assertEquals("b1:0|b2:0|b3:0|b2:0", a.kunci())
        assertEquals(a.kunci(), ditukar.kunci())
    }

    @Test
    fun format_indent_dan_token_rumpang_sama_dengan_precompute() {
        // precompute: f"{kunci_blok(b)}:{i}" + (f":{t}" if t is not None else "")
        val ulang = Blok(id = "b1", kode = "for i in range(__):", rumpang = Rumpang(listOf("2", "3"), "3"))
        val badan = Blok(id = "b2", kode = "pyt.jalan()")
        val susunan = Susunan(listOf(BarisSusunan(ulang, 0, "3"), BarisSusunan(badan, 1)))
        assertEquals("b1:0:3|b2:1", susunan.kunci())
    }

    /** Meniru susunan_semua() di precompute.py untuk puzzle tanpa indentasi dan rumpang. */
    private fun permutasi(puzzle: Puzzle): List<Susunan> {
        fun pilih(sisa: List<Blok>, n: Int): List<List<Blok>> =
            if (n == 0) listOf(emptyList())
            else sisa.flatMap { b -> pilih(sisa - b, n - 1).map { listOf(b) + it } }
        return pilih(puzzle.semuaBlok, puzzle.jumlahBaris).map { urut -> Susunan(urut.map { BarisSusunan(it) }) }
    }
}
