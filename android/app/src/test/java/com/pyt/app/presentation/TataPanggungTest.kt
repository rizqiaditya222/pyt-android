package com.pyt.app.presentation

import com.pyt.app.presentation.peragaan.KendaliScene
import com.pyt.app.presentation.peragaan.PapanNilai
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.peragaan.TataPanggung
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TataPanggungTest {

    private fun scene(posisi: Int, hinggap: Int = 0) = KendaliScene(
        angka = mapOf(RiveKontrak.Scene.POSISI to posisi.toFloat()),
        pemicu = if (hinggap > 0) mapOf(RiveKontrak.Scene.HINGGAP to hinggap) else emptyMap(),
    )

    @Test
    fun semuaPanggungLevelPunyaKepala() {
        RiveKontrak.Artboard.PANGGUNG.values.toSet().forEach { a ->
            val k = TataPanggung.kepala(a, emptyMap(), KendaliScene())
            assertTrue(a, k.x in 0f..RiveKontrak.Ukuran.LEVEL1_LEBAR && k.y in 0f..RiveKontrak.Ukuran.LEVEL1_TINGGI)
        }
    }

    @Test
    fun kepalaMengikutiTerbangDanHinggap() {
        val diam = TataPanggung.kepala("level 12", emptyMap(), scene(0))
        val tinggi2 = TataPanggung.kepala("level 12", emptyMap(), scene(2))
        assertTrue(tinggi2.y < diam.y)
        val diUdara3 = TataPanggung.kepala("level 12", emptyMap(), scene(3))
        val dipuncak = TataPanggung.kepala("level 12", emptyMap(), scene(3, hinggap = 1))
        assertEquals(diUdara3.y, dipuncak.y, 0.01f)
        assertTrue("hinggap bergeser ke puncak kanan", dipuncak.x > diUdara3.x + 100f)
    }

    @Test
    fun kepalaMengikutiPohonDanBatu() {
        val awal = TataPanggung.kepala("level 9", emptyMap(), scene(0))
        val kai = TataPanggung.kepala("level 9", emptyMap(), scene(3))
        assertTrue(kai.x > awal.x + 150f)
        val batu2 = TataPanggung.kepala("level 8", mapOf("step1" to true, "step2" to true), KendaliScene())
        assertTrue(batu2.x > TataPanggung.kepala("level 8", emptyMap(), KendaliScene()).x)
    }

    @Test
    fun titikArtboardKeLayarMenempelDiBawah() {
        // Panggung 300 dp lebih pendek dari artboard (skala 1): langit atas terpotong 80 dp.
        val (x, y) = TataPanggung.keLayar(100f, 380f, 1f, 300f)
        assertEquals(100f, x, 0.01f)
        assertEquals(300f, y, 0.01f)
        assertEquals(220f, TataPanggung.keLayar(0f, 300f, 2f, 380f).second, 0.01f)
    }

    @Test
    fun papanMembacaKodeAwalLaluPeragaan() {
        assertEquals("angka" to "7", PapanNilai.isi(PapanNilai.variabel("L10"), listOf("angka = 7")))
        assertEquals("angka" to "3", PapanNilai.isi("angka", listOf("angka = 7"), mapOf("angka" to "3")))
        assertNull(PapanNilai.isi(PapanNilai.variabel("L01"), listOf("angka = 7")))
        assertTrue(TataPanggung.papan(RiveKontrak.Artboard.panggung("L10")) != null)
    }
}
