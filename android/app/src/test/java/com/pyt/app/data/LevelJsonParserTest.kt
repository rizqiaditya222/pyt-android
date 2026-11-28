package com.pyt.app.data

import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.JenisPeristiwa
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LevelJsonParserTest {

    @Test
    fun spec_l01_terbaca_lengkap() {
        val l = DataUji.level("L01")
        assertEquals("L01", l.id)
        assertEquals(1, l.bab)
        assertEquals(1, l.urutan)
        assertEquals("Menetas", l.judul)
        val p = l.puzzle.single()
        assertEquals(2, p.jumlahBaris)
        assertEquals(0, p.indentMaksimal)
        assertEquals(listOf("b1", "b2"), p.blok.map { it.id })
        assertEquals(listOf("d1"), p.pengecoh.map { it.id })
        assertEquals("M-01", p.pengecoh.single().miskonsepsi)
        assertEquals(listOf("Pyt"), p.target.keluaran)
        assertEquals(3, p.petunjuk.size)
        assertEquals(3, p.umpanBalik.size)
        assertNull(p.umpanBalik[0].kesalahan)
    }

    @Test
    fun blok_kembar_l02_memakai_kunci_b2() {
        val p = DataUji.level("L02").puzzle.single()
        assertEquals(listOf("b1", "b2", "b3", "b2"), p.blok.map { it.kunciBlok })
        assertEquals(emptyList<Any>(), p.pengecoh)
    }

    @Test
    fun statistik_jejak_sesuai_docs_05() {
        val harapan = mapOf("L01-P1" to listOf(6, 5, 1, 0), "L02-P1" to listOf(12, 7, 1, 0))
        DataUji.levelFase1.forEach { id ->
            DataUji.jejak(id).puzzle.values.forEach { jp ->
                val s = jp.statistik
                assertEquals(harapan[jp.puzzleId], listOf(s.susunan, s.jejakBerbeda, s.susunanBenar, s.indentasiTidakSah))
                assertEquals(s.susunan, jp.susunan.size)
                assertEquals(s.jejakBerbeda, jp.jejak.size)
            }
        }
    }

    @Test
    fun peristiwa_dan_hasil_terpetakan() {
        val j = DataUji.jejak("L01").puzzle.getValue("L01-P1").jejak.getValue("j3")
        assertEquals(Hasil.GALAT, j.hasil)
        assertEquals(listOf(JenisPeristiwa.BARIS, JenisPeristiwa.GALAT_JALAN), j.peristiwa.map { it.jenis })
        assertEquals("NameError", j.galat)
        assertEquals(1, j.barisGalat)
        assertEquals(2, j.umpanBalik)
    }
}
