package com.pyt.app.domain

import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.usecase.SusunPeta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SusunPetaTest {

    private val bab = listOf(Bab(1, "Bukit Sarang", "Variabel"), Bab(2, "Hutan Jamur", "Percabangan"))
    private val level = (1..6).map { n ->
        InfoLevel("L0$n", (n - 1) / 3 + 1, n, if (n <= 2) "Level $n" else null, tersedia = n <= 2)
    }
    private val susun = SusunPeta()

    @Test
    fun pemain_baru_hanya_level_pertama_terbuka() {
        val p = susun(bab, level, emptyMap())
        assertEquals(StatusLevel.TERBUKA, p.level[0].status)
        assertTrue(p.level.drop(1).all { it.status == StatusLevel.TERKUNCI })
        assertEquals("L01", p.levelAktif.info.id)
        assertEquals(bab[0], p.babAktif)
        assertEquals(0 to 3, p.telurDitemukan to p.telurTotal)
        assertEquals(0 to 6, p.levelSelesai to p.levelTotal)
    }

    @Test
    fun selesai_l01_membuat_l02_aktif() {
        val p = susun(bab, level, mapOf("L01" to StatusLevel.SELESAI, "L02" to StatusLevel.TERBUKA))
        assertEquals("L02", p.levelAktif.info.id)
        assertEquals(1, p.telurDitemukan)
        assertEquals(1, p.levelSelesai)
    }

    @Test
    fun level_terbuka_tanpa_data_tidak_bisa_dimainkan_dan_aktif_tetap_level_selesai_terakhir() {
        val p = susun(
            bab, level,
            mapOf("L01" to StatusLevel.SELESAI, "L02" to StatusLevel.SELESAI, "L05" to StatusLevel.TERBUKA),
        )
        assertFalse(p.level[2].bisaDimainkan)
        assertEquals("L02", p.levelAktif.info.id)
        assertEquals(2, p.telurDitemukan)
    }

    @Test
    fun saudara_datang_saat_bab_2_sampai_4_tuntas_bukan_setiap_level() {
        val semuaBab = (1..4).map { Bab(it, "Bab $it", "k") }
        val semuaLevel = (1..12).map { n -> InfoLevel("L%02d".format(n), (n - 1) / 3 + 1, n, null, tersedia = true) }
        fun keluarga(selesai: Int) = susun(semuaBab, semuaLevel, (1..selesai).associate { "L%02d".format(it) to StatusLevel.SELESAI }).keluarga
        assertEquals(1, keluarga(0))
        assertEquals(1, keluarga(3)) // bab 1 milik Pyt sendiri
        assertEquals(1, keluarga(5))
        assertEquals(2, keluarga(6)) // Mira
        assertEquals(2, keluarga(8))
        assertEquals(3, keluarga(9)) // Kai
        assertEquals(4, keluarga(12)) // Rin
    }
}
