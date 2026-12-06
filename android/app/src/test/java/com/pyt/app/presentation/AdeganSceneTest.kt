package com.pyt.app.presentation

import com.pyt.app.domain.model.JenisPeristiwa
import com.pyt.app.fixture.DataUji
import com.pyt.app.presentation.peragaan.AdeganScene
import com.pyt.app.presentation.peragaan.AdeganScene.Durasi
import com.pyt.app.presentation.peragaan.AdeganScene.Jenis
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.peragaan.RiveKontrak.Scene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Gerak panggung `Scene` level 9–12 (docs/04 §Kontrak panggung level 9–12, docs/Alur 12 Level.md). */
class AdeganSceneTest {

    private fun AdeganScene.semua(vararg perintah: String) = perintah.map { gerak(it)!! }

    @Test
    fun `L15 benar - jalan ke tiga pohon lalu menyapa Kai`() {
        val a = AdeganScene(Jenis.POHON)
        val g = a.semua("jalan", "jalan", "jalan", "sapa")
        assertEquals(listOf(1, 2, 3, null), g.map { it.posisi })
        assertEquals(listOf(Durasi.JALAN_PERTAMA, Durasi.JALAN, Durasi.JALAN, Durasi.SAPA_KAI), g.map { it.durasiMs })
        assertEquals(Scene.SAPA, g.last().pemicu)
        assertEquals(RiveKontrak.Aktivitas.JALAN, g.first().aktivitas)
        assertEquals(RiveKontrak.Aktivitas.DIAM, g.first().setelah)
    }

    @Test
    fun `L15 jalan keempat mentok dan sapa sebelum pohon 3 kosong`() {
        val a = AdeganScene(Jenis.POHON)
        assertEquals(Durasi.SAPA_KOSONG, a.gerak("sapa")!!.durasiMs)
        val g = a.semua("jalan", "jalan", "jalan", "jalan")
        assertNull(g.last().posisi)
        assertEquals(Scene.MENTOK, g.last().pemicu)
        assertEquals(3, a.posisi)
    }

    @Test
    fun `L16 benar - kepak tiga kali lalu hinggap di langkan`() {
        val a = AdeganScene(Jenis.LANGKAH)
        val g = a.semua("kepak", "kepak", "kepak", "hinggap")
        assertEquals(listOf(1, 2, 3, null), g.map { it.posisi })
        assertEquals(Durasi.HINGGAP, g.last().durasiMs)
        assertTrue(a.mendarat)
        assertEquals(RiveKontrak.Aktivitas.DIAM, g.last().setelah)
        // Sudah di langkan: kepak = kepak di tempat, hinggap = hinggap di tempat.
        assertEquals(Scene.KEPAK_DI_TEMPAT, a.gerak("kepak")!!.pemicu)
        assertEquals(Durasi.HINGGAP_DI_TEMPAT, a.gerak("hinggap")!!.durasiMs)
        assertEquals(3, a.posisi)
    }

    @Test
    fun `L16 terpental di tinggi 1 dan 2, kelewatan di tinggi 4, hinggap di tanah`() {
        val a = AdeganScene(Jenis.LANGKAH)
        assertEquals(Durasi.HINGGAP_DI_TEMPAT, a.gerak("hinggap")!!.durasiMs)
        a.gerak("kepak")
        assertEquals(Durasi.TERPENTAL, a.gerak("hinggap")!!.durasiMs)
        a.gerak("kepak")
        assertEquals(Durasi.TERPENTAL, a.gerak("hinggap")!!.durasiMs)
        a.semua("kepak", "kepak")
        assertEquals(4, a.posisi)
        val diTempat = a.gerak("kepak")!!
        assertEquals(Scene.KEPAK_DI_TEMPAT, diTempat.pemicu)
        assertEquals(RiveKontrak.Aktivitas.TERBANG, diTempat.setelah)
        assertEquals(Durasi.KELEWATAN, a.gerak("hinggap")!!.durasiMs)
        assertEquals(false, a.mendarat)
    }

    @Test
    fun `L20 menyapa Rin di tinggi 2 atau di puncak, selain itu sapa kosong`() {
        val a = AdeganScene(Jenis.TEBING)
        assertEquals(Durasi.SAPA_KOSONG, a.gerak("sapa")!!.durasiMs)
        a.semua("kepak", "kepak")
        assertEquals(Durasi.SAPA_RIN, a.gerak("sapa")!!.durasiMs)
        a.semua("kepak", "hinggap")
        assertEquals(Durasi.SAPA_RIN, a.gerak("sapa")!!.durasiMs)
        assertNull(AdeganScene(Jenis.LANGKAH).gerak("sapa"))
    }

    @Test
    fun `semua perintah di jejak level Scene punya gerak dan posisi tetap di panggung`() {
        val levelScene = DataUji.levelTersedia.filter { Scene.adegan(it) != null }
        assertTrue("belum ada level Scene di data", levelScene.isNotEmpty())
        levelScene.forEach { levelId ->
            val jenis = Scene.adegan(levelId)!!
            val maks = if (jenis == Jenis.POHON) 3 else 4
            DataUji.jejak(levelId).puzzle.values.flatMap { it.jejak.values }.forEach { j ->
                val a = AdeganScene(jenis)
                j.peristiwa.filter { it.jenis == JenisPeristiwa.PERINTAH }.forEach { p ->
                    assertNotNull("$levelId ${j.id}: ${p.nilai}", a.gerak(p.nilai!!))
                    assertTrue("$levelId ${j.id}: posisi ${a.posisi}", a.posisi in 0..maks)
                }
            }
        }
    }
}
