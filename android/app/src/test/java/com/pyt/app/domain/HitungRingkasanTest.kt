package com.pyt.app.domain

import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.PerintahBaru
import com.pyt.app.domain.usecase.HitungRingkasan
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Test

class HitungRingkasanTest {

    private val hitung = HitungRingkasan()

    private fun percobaan(levelId: String, vararg kunci: String): List<Percobaan> {
        val kasus = DataUji.semuaSusunan().filter { it.level.id == levelId }.associateBy { it.kunci }
        return kunci.mapIndexed { i, k ->
            val c = kasus.getValue(k)
            Percobaan(c.puzzle.id, k, c.jejak.hasil, c.jejak.umpanBalik, petunjukDipakai = 0, waktuMs = i.toLong())
        }
    }

    @Test
    fun l01_dengan_dua_kesalahan_sebelum_benar() {
        val r = hitung(
            DataUji.level("L01"),
            percobaan("L01", "b1:0|d1:0", "b2:0|b1:0", "d1:0|b1:0", "b1:0|b2:0"),
        )
        assertEquals(1, r.levelUrutan)
        assertEquals("Namaku Pyt!", r.subjudul)
        assertEquals(1, r.jumlahSoal)
        assertEquals(4, r.jumlahPercobaan)
        // Label unik, urut kemunculan.
        assertEquals(
            listOf("Menulis `\"nama\"` dengan tanda kutip", "Menyebut variabel sebelum diisi"),
            r.kesalahanDiatasi,
        )
        assertEquals(
            listOf(PerintahBaru("nama = nilai", "simpan nilai ke variabel"), PerintahBaru("print()", "Pyt menyebutkan")),
            r.perintahDipelajari,
        )
        assertEquals("Variabel dan print", r.konsep)
    }

    @Test
    fun langsung_benar_tidak_ada_kesalahan_diatasi() {
        val r = hitung(DataUji.level("L02"), percobaan("L02", "b1:0|b2:0|b3:0|b2:0"))
        assertEquals(1, r.jumlahPercobaan)
        assertEquals(emptyList<String>(), r.kesalahanDiatasi)
        assertEquals("Aku bisa meraung!", r.subjudul)
        assertEquals("Mengganti nilai variabel", r.konsep)
    }

    @Test
    fun kesalahan_setelah_benar_dan_puzzle_yang_belum_benar_tidak_dihitung() {
        val r = hitung(
            DataUji.level("L02"),
            percobaan("L02", "b3:0|b2:0|b1:0|b2:0", "b1:0|b2:0|b3:0|b2:0", "b2:0|b1:0|b3:0|b2:0"),
        )
        assertEquals(3, r.jumlahPercobaan)
        assertEquals(listOf("Menganggap urutan baris tidak berpengaruh"), r.kesalahanDiatasi)

        val belumBenar = hitung(DataUji.level("L02"), percobaan("L02", "b3:0|b2:0|b1:0|b2:0"))
        assertEquals(emptyList<String>(), belumBenar.kesalahanDiatasi)
    }
}
