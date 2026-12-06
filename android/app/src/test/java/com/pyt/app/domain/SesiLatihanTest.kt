package com.pyt.app.domain

import com.pyt.app.domain.model.SesiLatihan
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.StatusSoal
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Antrean soal latihan: soal salah diulang di akhir sampai benar (docs/08 K20). */
class SesiLatihanTest {

    private val latihan = DataUji.level("L06").soal.filterIsInstance<SoalLatihan>()

    @Test
    fun semua_benar_berurutan_lalu_selesai() {
        var s = SesiLatihan(latihan)
        val urut = mutableListOf<String>()
        while (!s.selesai) {
            urut += s.sekarang!!.id
            assertFalse(s.mengulang)
            s = s.jawab(benar = true)
        }
        assertEquals((1..6).map { "L06-S$it" }, urut)
        assertTrue(s.status.values.all { it == StatusSoal.BENAR })
        assertNull(s.sekarang)
    }

    @Test
    fun soal_salah_diulang_di_akhir_sampai_benar() {
        var s = SesiLatihan(latihan)
        s = s.jawab(false) // S1 salah
        s = s.jawab(true) // S2
        s = s.jawab(false) // S3 salah
        repeat(3) { s = s.jawab(true) } // S4–S6
        assertEquals(listOf("L06-S1", "L06-S3"), s.antrean)
        assertEquals(listOf("L06-S1", "L06-S3"), s.menungguUlang.map { it.id })
        assertTrue(s.mengulang)

        s = s.jawab(false) // S1 salah lagi: kembali ke akhir
        assertEquals(listOf("L06-S3", "L06-S1"), s.antrean)
        s = s.jawab(true)
        s = s.jawab(true)
        assertTrue(s.selesai)
        assertEquals(StatusSoal.DIPERBAIKI, s.status["L06-S1"])
        assertEquals(StatusSoal.DIPERBAIKI, s.status["L06-S3"])
        assertEquals(StatusSoal.BENAR, s.status["L06-S2"])
    }

    @Test
    fun nomor_soal_tetap_mengikuti_data() {
        val s = SesiLatihan(latihan)
        assertEquals(1, s.nomor(latihan[0]))
        assertEquals(6, s.nomor(latihan[5]))
    }

    @Test
    fun jawab_saat_selesai_tidak_mengubah_apa_pun() {
        var s = SesiLatihan(latihan)
        repeat(6) { s = s.jawab(true) }
        assertEquals(s, s.jawab(false))
    }
}
