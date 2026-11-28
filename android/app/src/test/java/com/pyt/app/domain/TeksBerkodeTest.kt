package com.pyt.app.domain

import com.pyt.app.domain.model.PotonganTeks
import com.pyt.app.domain.model.pecahTeksBerkode
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Kode di teks data level ditandai backtick (keputusan M0, docs/05). */
class TeksBerkodeTest {

    @Test
    fun memecah_teks_dan_kode() {
        assertEquals(
            listOf(
                PotonganTeks("nama", kode = true),
                PotonganTeks(" dipakai sebelum diisi (", kode = false),
                PotonganTeks("NameError", kode = true),
                PotonganTeks(").", kode = false),
            ),
            pecahTeksBerkode("`nama` dipakai sebelum diisi (`NameError`)."),
        )
    }

    @Test
    fun teks_tanpa_backtick_atau_backtick_tidak_tertutup_tetap_utuh() {
        assertEquals(listOf(PotonganTeks("Berhasil!", false)), pecahTeksBerkode("Berhasil!"))
        assertEquals(listOf(PotonganTeks("a `b", false)), pecahTeksBerkode("a `b"))
        assertEquals(emptyList<PotonganTeks>(), pecahTeksBerkode(""))
    }

    @Test
    fun backtick_di_data_level_selalu_berpasangan() {
        DataUji.levelFase1.map { DataUji.level(it) }.forEach { level ->
            level.puzzle.forEach { p ->
                val teks = p.petunjuk + p.umpanBalik.flatMap { listOfNotNull(it.isi, it.judul, it.kesalahan) }
                teks.forEach { assertTrue("${p.id}: $it", it.count { c -> c == '`' } % 2 == 0) }
            }
        }
    }

    @Test
    fun galat_l01_menandai_nama_dan_nameerror_sebagai_kode() {
        val isi = DataUji.level("L01").puzzle.single().umpanBalik[2].isi
        val kode = pecahTeksBerkode(isi).filter { it.kode }.map { it.teks }
        assertEquals(listOf("nama", "NameError"), kode)
    }
}
