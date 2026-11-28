package com.pyt.app.domain

import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** Interaksi susun blok (docs/03 §Interaksi susun blok). */
class PapanSusunTest {

    private val l01 = DataUji.level("L01").puzzle.single()
    private val l02 = DataUji.level("L02").puzzle.single()

    @Test
    fun papan_kosong_berisi_semua_blok_dan_baris_kosong() {
        val p = PapanSusun.kosong(l01)
        assertEquals(listOf(null, null), p.baris)
        assertEquals(setOf("b1", "b2", "d1"), p.tersedia.map { it.id }.toSet())
        assertFalse(p.lengkap)
        assertNull(p.susunan())
    }

    @Test
    fun urutan_blok_tersedia_tetap_dan_tidak_sama_dengan_jawaban() {
        listOf(l01, l02).forEach { puzzle ->
            val a = PapanSusun.kosong(puzzle).blok.map { it.id }
            val b = PapanSusun.kosong(puzzle).blok.map { it.id }
            assertEquals(a, b)
            assertNotEquals(puzzle.semuaBlok.map { it.kunciBlok }, PapanSusun.kosong(puzzle).blok.map { it.kunciBlok })
        }
    }

    @Test
    fun ketuk_tersedia_mengisi_baris_kosong_pertama_dan_ketuk_baris_mengembalikan() {
        var p = PapanSusun.kosong(l01).taruh("b2")
        assertEquals(listOf("b2", null), p.baris)
        p = p.taruh("b1")
        assertEquals(listOf("b2", "b1"), p.baris)
        assertSame(p, p.taruh("d1")) // penuh
        p = p.keluarkan(0)
        assertEquals(listOf(null, "b1"), p.baris)
        assertTrue(p.tersedia.any { it.id == "b2" })
        p = p.taruh("d1")
        assertEquals(listOf("d1", "b1"), p.baris)
    }

    @Test
    fun seret_ke_baris_terisi_mengembalikan_blok_lama_dan_seret_antarbaris_menukar() {
        var p = PapanSusun.kosong(l01).taruh("b1").taruh("d1")
        p = p.taruhDi("b2", 1)
        assertEquals(listOf("b1", "b2"), p.baris)
        assertTrue(p.tersedia.any { it.id == "d1" })
        p = p.tukar(0, 1)
        assertEquals(listOf("b2", "b1"), p.baris)
        assertEquals("b2:0|b1:0", p.susunan()!!.kunci())
    }

    @Test
    fun blok_kembar_tampil_dua_kali_dan_berperilaku_terpisah() {
        var p = PapanSusun.kosong(l02)
        assertEquals(2, p.tersedia.count { it.kode == "print(suara)" })
        p = p.taruh("b1").taruh("b4").taruh("b3").taruh("b2")
        assertTrue(p.tersedia.isEmpty())
        assertEquals("b1:0|b2:0|b3:0|b2:0", p.susunan()!!.kunci())
        p = p.keluarkan(1)
        assertEquals(1, p.tersedia.count { it.kode == "print(suara)" })
    }

    @Test
    fun aksi_tidak_sah_diabaikan() {
        val p = PapanSusun.kosong(l01).taruh("b1")
        assertSame(p, p.taruh("b1"))
        assertSame(p, p.taruh("tidak-ada"))
        assertSame(p, p.taruhDi("b1", 1))
        assertSame(p, p.taruhDi("b2", 9))
        assertSame(p, p.tukar(0, 0))
        assertSame(p, p.keluarkan(5))
    }
}
