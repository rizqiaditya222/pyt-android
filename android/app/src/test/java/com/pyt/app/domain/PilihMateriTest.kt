package com.pyt.app.domain

import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.domain.usecase.PilihMateri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.fixture.DataUji
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

/** Materi pengantar level dari kartu Kamus (2026-12-06), memakai data/kamus dan data/spec asli. */
class PilihMateriTest {
    private val pilih = PilihMateri()

    private fun kartu(konsep: String, level: String) =
        KartuKamus(konsep, level, 1, konsep, "", "", "", emptyList(), "", false)

    @Test
    fun kartu_yang_diperkenalkan_di_level_itu_urut_kamus() {
        val kamus = listOf(kartu("print", "L01"), kartu("teks", "L01"), kartu("ganti-nilai", "L02"))
        assertEquals(listOf("print", "teks"), pilih(kamus, "L01", listOf("teks", "print")).map { it.konsep })
    }

    @Test
    fun level_tanpa_konsep_baru_memakai_konsep_soalnya() {
        val kamus = listOf(kartu("for-range", "L11"), kartu("while", "L16"), kartu("akumulator", "L15"))
        assertEquals(listOf("while", "akumulator"), pilih(kamus, "L17", listOf("while", "akumulator", "while", "bukan-kartu")).map { it.konsep })
    }

    /** Setiap level di data/spec punya minimal satu kartu materi. */
    @Test
    fun setiap_level_data_asli_punya_materi() {
        val kamus = File(DataUji.folderData, "kamus").listFiles { f -> f.extension == "json" }!!.map { f ->
            val o = Json.parseToJsonElement(f.readText()).jsonObject
            kartu(o["konsep"]!!.jsonPrimitive.content, o["level"]!!.jsonPrimitive.content)
        }
        DataUji.levelTersedia.forEach { id ->
            val konsepSoal = DataUji.level(id).soal.filterIsInstance<SoalLatihan>().map { it.konsep }
            assertTrue("$id tanpa materi", pilih(kamus, id, konsepSoal).isNotEmpty())
        }
    }
}
