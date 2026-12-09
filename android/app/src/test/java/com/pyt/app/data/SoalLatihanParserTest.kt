package com.pyt.app.data

import com.pyt.app.domain.model.BarisSusunan
import com.pyt.app.domain.model.Blok
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.RUMPANG_SOAL
import com.pyt.app.domain.model.Soal
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalMisi
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.domain.model.Susunan
import com.pyt.app.domain.usecase.ValidasiIndentasi
import com.pyt.app.fixture.DataUji
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Soal latihan L01–L12 dari data/spec dan jejak susun blok latihan dari data/generated (docs/05 §Soal latihan). */
class SoalLatihanParserTest {

    private val level by lazy { DataUji.levelTersedia.associateWith(DataUji::level) }
    private val semuaSoal by lazy { level.values.flatMap { it.soal } }

    @Test
    fun setiap_level_punya_tujuh_soal_dan_s7_adalah_misinya() {
        level.forEach { (id, l) ->
            assertEquals(id, (1..7).map { "$id-S$it" }, l.soal.map { it.id })
            val misi = l.soal.last()
            assertTrue(id, misi is SoalMisi)
            assertEquals(id, l.puzzle.single().id, (misi as SoalMisi).puzzleId)
            assertTrue(id, l.soal.dropLast(1).all { it is SoalLatihan })
        }
        assertEquals(6 * level.size, semuaSoal.count { it is SoalLatihan })
    }

    /** Sebaran tipe per level sama dengan tabel di docs/Susunan_Soal_12_Level.md. */
    @Test
    fun sebaran_jenis_sesuai_susunan_soal() {
        // tebak output, benar/salah, isi rumpang, lacak variabel, cari bug, susun blok
        val harapan = mapOf(
            "L01" to listOf(3, 1, 1, 0, 1, 0),
            "L02" to listOf(3, 1, 0, 1, 0, 1),
            "L03" to listOf(2, 1, 1, 1, 1, 0),
            "L04" to listOf(2, 1, 1, 1, 1, 0),
            "L05" to listOf(3, 0, 1, 1, 1, 0),
            "L06" to listOf(2, 1, 1, 0, 2, 0),
            "L07" to listOf(3, 1, 1, 0, 1, 0),
            "L08" to listOf(3, 1, 1, 0, 1, 0),
            "L09" to listOf(3, 1, 1, 0, 1, 0),
            "L10" to listOf(4, 1, 0, 1, 0, 0),
            "L11" to listOf(3, 1, 1, 0, 1, 0),
            "L12" to listOf(2, 1, 1, 1, 0, 1),
            "L13" to listOf(2, 1, 1, 1, 1, 0),
            "L14" to listOf(2, 1, 1, 1, 1, 0),
            "L15" to listOf(3, 0, 0, 2, 1, 0),
            "L16" to listOf(2, 1, 1, 1, 1, 0),
            "L17" to listOf(3, 0, 0, 1, 1, 1),
            "L18" to listOf(2, 1, 1, 1, 1, 0),
            "L19" to listOf(2, 1, 1, 1, 1, 0),
            "L20" to listOf(2, 1, 1, 1, 1, 0),
        )
        level.forEach { (id, l) ->
            val s = l.soal
            val hitung = listOf(
                s.count { it is SoalTebakOutput },
                s.count { it is SoalBenarSalah },
                s.count { it is SoalIsiRumpang },
                s.count { it is SoalLacakVariabel },
                s.count { it is SoalCariBug },
                s.count { it is SoalSusunBlok },
            )
            assertEquals(id, harapan[id], hitung)
        }
    }

    @Test
    fun jumlah_soal_dan_jenis_sama_dengan_json_mentah() {
        DataUji.levelTersedia.forEach { id ->
            val mentah = Json.parseToJsonElement(DataUji.teksSpec(id)).jsonObject["soal"]!!.jsonArray
                .map { it.jsonObject["jenis"]!!.jsonPrimitive.content }
            val dariParser = level.getValue(id).soal.map(::jenisDari)
            assertEquals(id, mentah, dariParser)
        }
    }

    @Test
    fun setiap_soal_latihan_berisi_lengkap() {
        semuaSoal.filterIsInstance<SoalLatihan>().forEach { s ->
            assertTrue(s.id, s.konsep.isNotBlank())
            assertTrue(s.id, s.umpanBalik.isNotBlank())
            assertTrue(s.id, !s.bingkai.isNullOrBlank())
            if (s is SoalPilihan) {
                assertTrue(s.id, s.pilihan.size >= 2)
                assertTrue(s.id, s.jawaban in s.pilihan.indices)
                assertTrue(s.id, s.benar(s.jawaban))
                assertFalse(s.id, s.benar((s.jawaban + 1) % s.pilihan.size))
            }
            when (s) {
                is SoalIsiRumpang -> assertEquals(s.id, 1, s.kode.split(RUMPANG_SOAL).size - 1)
                is SoalCariBug -> assertTrue(s.id, s.barisSalah.isNotEmpty() && s.barisSalah.all { it in 1..s.kode.lines().size })
                is SoalLacakVariabel -> s.tabel?.let { t ->
                    assertEquals(s.id, 1, t.baris.sumOf { row -> row.count { it == null } })
                    assertTrue(s.id, t.baris.all { it.size == t.kolom.size })
                }
                else -> Unit
            }
        }
    }

    @Test
    fun contoh_per_jenis_terbaca() {
        val l01 = level.getValue("L01").soal
        val s1 = l01[0] as SoalTebakOutput
        assertEquals("print(\"Halo\")", s1.kode)
        assertEquals("Halo", s1.pilihan[s1.jawaban])
        assertEquals("print", s1.konsep)
        assertNull(s1.pertanyaan)

        assertTrue((l01[1] as SoalBenarSalah).jawaban)
        assertFalse((level.getValue("L02").soal[5] as SoalBenarSalah).jawaban)

        val rumpang = l01[4] as SoalIsiRumpang
        assertEquals("nama = \"Pyt\"\nprint(__)", rumpang.kode)
        assertEquals("nama", rumpang.pilihan[rumpang.jawaban])

        val bug = l01[5] as SoalCariBug
        assertEquals(setOf(1), bug.barisSalah)
        assertTrue(bug.benar(1))
        assertEquals("nama = \"Pyt\"\nprint(nama)", bug.perbaikan)

        val lacak = level.getValue("L02").soal[1] as SoalLacakVariabel
        val tabel = lacak.tabel!!
        assertEquals(listOf("Setelah baris", "suara"), tabel.kolom)
        assertEquals(1 to 1, tabel.selKosong)
        assertEquals("raung", lacak.pilihan[lacak.jawaban])

        val tanpaTabel = level.getValue("L05").soal[3] as SoalLacakVariabel
        assertNull(tanpaTabel.tabel)
        assertEquals("Isi `salam` di akhir:", tanpaTabel.pertanyaan)

        val susun = level.getValue("L12").soal[5] as SoalSusunBlok
        assertEquals(3, susun.jumlahBaris)
        assertEquals(1, susun.indentMaksimal)
        assertEquals(listOf("b1", "b2", "b3", "d1"), susun.semuaBlok.map { it.id })
        assertEquals("M-08", susun.pengecoh.single().miskonsepsi)
        assertEquals(listOf("1", "2", "3", "Selesai"), susun.target.keluaran)
        assertEquals(1, susun.petunjuk.size)
        assertEquals("Batunya kuberi nomor mulai dari 1. Ini benar, nggak?", (level.getValue("L12").soal[2] as SoalLatihan).bingkai)
    }

    @Test
    fun jejak_latihan_hanya_untuk_soal_susun_blok() {
        level.forEach { (id, l) ->
            val susun = l.soal.filterIsInstance<SoalSusunBlok>().map { it.id }.toSet()
            assertEquals(id, susun, DataUji.jejak(id).latihan.keys)
        }
    }

    /** Kunci susunan Kotlin dan aturan indentasi harus sama dengan precompute untuk soal susun blok latihan. */
    @Test
    fun susunan_latihan_dari_kotlin_sama_dengan_precompute() {
        level.forEach { (id, l) ->
            l.soal.filterIsInstance<SoalSusunBlok>().forEach { s ->
                val jl = DataUji.jejak(id).latihan.getValue(s.id)
                val sah = mutableSetOf<String>()
                var tidakSah = 0
                semuaSusunan(s) { susunan ->
                    if (ValidasiIndentasi.barisSalah(susunan) == null) sah += susunan.kunci() else tidakSah++
                }
                assertEquals(s.id, jl.susunan.keys, sah)
                assertEquals(s.id, jl.statistik.indentasiTidakSah, tidakSah)
                assertEquals(s.id, jl.statistik.susunan, jl.susunan.size)
                assertEquals(s.id, jl.statistik.jejakBerbeda, jl.jejak.size)
                assertTrue(s.id, jl.susunan.values.all { it in jl.jejak })

                // Jawaban dari data (blok berurutan dengan indentasinya) bernilai BENAR.
                val jawaban = Susunan(s.blok.map { BarisSusunan(it, it.indent) })
                val jejak = jl.jejak.getValue(jl.susunan.getValue(jawaban.kunci()))
                assertEquals(s.id, Hasil.BENAR, jejak.hasil)
                assertEquals(s.id, s.target.keluaran, jejak.keluaran)
                assertEquals(s.id, jl.statistik.susunanBenar, jl.susunan.values.count { jl.jejak.getValue(it).hasil == Hasil.BENAR })
            }
        }
    }

    @Test
    fun statistik_latihan_sesuai_precompute() {
        val l02 = DataUji.jejak("L02").latihan.getValue("L02-S5").statistik
        assertEquals(listOf(12, 7, 1, 0), listOf(l02.susunan, l02.jejakBerbeda, l02.susunanBenar, l02.indentasiTidakSah))
        val l08 = DataUji.jejak("L12").latihan.getValue("L12-S6").statistik
        assertEquals(listOf(12, 11, 1, 180), listOf(l08.susunan, l08.jejakBerbeda, l08.susunanBenar, l08.indentasiTidakSah))
    }

    /** Papan jalan L10 (panggung `level 6`) ikut terbaca, termasuk di varian yang angkanya berganti. */
    @Test
    fun papan_l10_terbaca_dari_soal_dan_varian() {
        val l10 = level.getValue("L10")
        val papan = l10.soal.filterIsInstance<SoalLatihan>().associate { it.id to it.papan }
        assertEquals(emptyList<String>(), papan["L10-S1"])
        assertEquals(listOf("< 5", "> 5", "lainnya"), papan["L10-S3"])
        assertEquals(listOf("< 5", "> 5", "lainnya"), papan["L10-S4"])
        assertEquals(listOf("< 5", "> 5", "lainnya"), papan["L10-S5"])
        assertEquals(listOf("> 5", "> 8", "–"), papan["L10-S6"])
        assertEquals(
            listOf(listOf("< 7", "> 7", "lainnya"), listOf("< 3", "> 3", "lainnya"), listOf("< 9", "> 9", "lainnya")),
            l10.varianSoal.getValue("L10-S4").map { it.papan },
        )
        // Hanya L10 yang memakai papan.
        level.filterKeys { it != "L10" }.values.flatMap { it.soal }.filterIsInstance<SoalLatihan>()
            .forEach { assertTrue(it.id, it.papan.isEmpty()) }
    }

    private fun jenisDari(s: Soal) = when (s) {
        is SoalMisi -> "misi"
        is SoalTebakOutput -> "tebak_output"
        is SoalBenarSalah -> "benar_salah"
        is SoalIsiRumpang -> "isi_rumpang"
        is SoalLacakVariabel -> "lacak_variabel"
        is SoalCariBug -> "cari_bug"
        is SoalSusunBlok -> "susun_blok"
    }

    /** Meniru susunan_semua() di precompute.py: permutasi blok, lalu semua kombinasi indentasi. */
    private fun semuaSusunan(s: SoalSusunBlok, terima: (Susunan) -> Unit) {
        val lihat = HashSet<String>()
        fun indent(urut: List<BarisSusunan>, i: Int) {
            if (i == s.jumlahBaris) {
                val susunan = Susunan(urut)
                if (lihat.add(susunan.kunci())) terima(susunan)
                return
            }
            for (ind in 0..s.indentMaksimal) indent(urut.toMutableList().also { it[i] = it[i].copy(indent = ind) }, i + 1)
        }
        fun pilih(urut: List<BarisSusunan>, dipakai: Set<String>) {
            if (urut.size == s.jumlahBaris) { indent(urut, 0); return }
            s.semuaBlok.filter { it.id !in dipakai }.forEach { b: Blok -> pilih(urut + BarisSusunan(b), dipakai + b.id) }
        }
        pilih(emptyList(), emptySet())
    }
}
