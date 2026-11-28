package com.pyt.app.domain

import com.pyt.app.domain.model.BarisSusunan
import com.pyt.app.domain.model.Susunan
import com.pyt.app.domain.usecase.CariJejak
import com.pyt.app.domain.usecase.HasilCari
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CariJejakTest {

    private val cariJejak = CariJejak()

    @Test
    fun setiap_susunan_fase_1_menemukan_jejaknya() {
        DataUji.semuaSusunan().forEach { k ->
            val hasil = cariJejak(DataUji.susunanDariKunci(k.puzzle, k.kunci), k.jejakPuzzle)
            assertTrue("$k", hasil is HasilCari.Ditemukan)
            hasil as HasilCari.Ditemukan
            assertEquals("$k", k.kunci, hasil.kunci)
            assertEquals("$k", k.jejakId, hasil.jejak.id)
        }
    }

    @Test
    fun tepat_satu_susunan_benar_per_puzzle() {
        DataUji.semuaSusunan().groupBy { it.puzzle.id }.forEach { (puzzleId, kasus) ->
            val benar = kasus.filter { it.jejak.hasil == com.pyt.app.domain.model.Hasil.BENAR }.map { it.kunci }
            val diharapkan = mapOf("L01-P1" to listOf("b1:0|b2:0"), "L02-P1" to listOf("b1:0|b2:0|b3:0|b2:0"))
            assertEquals(puzzleId, diharapkan[puzzleId], benar)
        }
    }

    @Test
    fun kunci_yang_tidak_ada_dilaporkan_tidak_ditemukan_tanpa_crash() {
        val puzzle = DataUji.level("L01").puzzle.single()
        val jejak = DataUji.jejak("L01").puzzle.getValue("L01-P1")
        val b1 = puzzle.blok.first()
        val susunan = Susunan(listOf(BarisSusunan(b1, indent = 1), BarisSusunan(puzzle.blok[1])))
        val hasil = cariJejak(susunan, jejak)
        assertEquals(HasilCari.TidakDitemukan("b1:1|b2:0"), hasil)
    }
}
