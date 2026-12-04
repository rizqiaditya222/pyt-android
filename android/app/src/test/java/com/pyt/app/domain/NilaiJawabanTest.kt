package com.pyt.app.domain

import com.pyt.app.domain.model.BarisSusunan
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.Susunan
import com.pyt.app.domain.usecase.AcakPilihan
import com.pyt.app.domain.usecase.CariJejak
import com.pyt.app.domain.usecase.Jawaban
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Penilaian semua 48 soal latihan L01–L08 dengan data asli. */
class NilaiJawabanTest {

    private val nilai = NilaiJawaban()

    @Test
    fun hanya_kunci_yang_benar_untuk_setiap_soal_tanpa_susun() {
        var diperiksa = 0
        DataUji.levelTersedia.forEach { id ->
            DataUji.level(id).soal.filterIsInstance<SoalLatihan>().forEach { s ->
                when (s) {
                    is SoalPilihan -> s.pilihan.indices.forEach { i ->
                        val p = nilai(s, Jawaban.Pilihan(i))
                        assertEquals(s.id, i == s.jawaban, p.benar)
                        assertEquals(s.pilihan[i], p.teksJawaban)
                    }
                    is SoalBenarSalah -> listOf(true, false).forEach { v ->
                        val p = nilai(s, Jawaban.BenarSalah(v))
                        assertEquals(s.id, v == s.jawaban, p.benar)
                        assertEquals(v.toString(), p.teksJawaban)
                    }
                    is SoalCariBug -> (1..s.kode.lines().size).forEach { b ->
                        val p = nilai(s, Jawaban.Baris(b))
                        assertEquals(s.id, b == s.barisSalah, p.benar)
                        assertEquals(b.toString(), p.teksJawaban)
                    }
                    is SoalSusunBlok -> return@forEach
                }
                diperiksa++
            }
        }
        // 6 soal per level, dikurangi satu susun blok di L02, L08, dan L11 (Susunan Soal §Sebaran).
        assertEquals(6 * DataUji.levelTersedia.size - DataUji.levelTersedia.count { it in setOf("L02", "L08", "L11") }, diperiksa)
    }

    /** Setiap susunan di tabel jejak latihan dinilai sesuai hasil precompute. */
    @Test
    fun susun_blok_dinilai_dari_jejak_latihan() {
        listOf("L02", "L08").forEach { id ->
            val jejak = DataUji.jejak(id)
            DataUji.level(id).soal.filterIsInstance<SoalSusunBlok>().forEach { s ->
                val jl = jejak.latihan.getValue(s.id)
                jl.susunan.forEach { (kunci, jid) ->
                    val p = nilai(s, Jawaban.Susun(susunan(s, kunci)), jl)
                    val j = jl.jejak.getValue(jid)
                    assertEquals(kunci, j.hasil == Hasil.BENAR, p.benar)
                    assertEquals(kunci, p.teksJawaban)
                    assertEquals(kunci, j.galat, p.galat)
                }
            }
        }
    }

    @Test
    fun indentasi_tidak_sah_dinilai_salah_dengan_galat_indentasi() {
        val s = DataUji.level("L08").soal.filterIsInstance<SoalSusunBlok>().single()
        val jl = DataUji.jejak("L08").latihan.getValue(s.id)
        // Baris pertama digeser tanpa baris pembuka blok di atasnya.
        val salah = Susunan(s.blok.mapIndexed { i, b -> BarisSusunan(b, if (i == 0) 1 else b.indent) })
        val p = nilai(s, Jawaban.Susun(salah), jl)
        assertFalse(p.benar)
        assertEquals(CariJejak.GALAT_INDENTASI, p.galat)
    }

    @Test(expected = IllegalArgumentException::class)
    fun jawaban_yang_tidak_cocok_dengan_jenis_ditolak() {
        val s = DataUji.level("L01").soal.filterIsInstance<SoalBenarSalah>().first()
        nilai(s, Jawaban.Pilihan(0))
    }

    @Test
    fun papan_latihan_diacak_tetap_dan_tidak_sama_dengan_jawaban() {
        val s = DataUji.level("L08").soal.filterIsInstance<SoalSusunBlok>().single()
        val a = PapanSusun.kosong(s)
        assertEquals(a, PapanSusun.kosong(s))
        assertEquals(s.semuaBlok.toSet(), a.blok.toSet())
        assertNotEquals(s.semuaBlok.map { it.kunciBlok }, a.blok.map { it.kunciBlok })
        assertEquals(s.jumlahBaris, a.baris.size)
        assertEquals(s.indentMaksimal, a.indentMaksimal)
    }

    @Test
    fun acak_pilihan_berisi_semua_indeks_dan_kunci_pindah_posisi() {
        repeat(200) { benih ->
            listOf(2, 3, 4).forEach { n ->
                (0 until n).forEach { kunci ->
                    val u = AcakPilihan.urutan(n, kunci, Random(benih))
                    assertEquals((0 until n).toList(), u.sorted())
                    assertNotEquals(kunci, u.indexOf(kunci))
                }
            }
        }
        assertTrue(AcakPilihan.urutan(1, 0, Random(1)) == listOf(0))
    }

    private fun susunan(s: SoalSusunBlok, kunci: String): Susunan {
        val terpakai = mutableSetOf<String>()
        return Susunan(
            kunci.split("|").map { bagian ->
                val p = bagian.split(":")
                val b = s.semuaBlok.first { it.kunciBlok == p[0] && it.id !in terpakai }
                terpakai += b.id
                BarisSusunan(b, p[1].toInt(), p.getOrNull(2))
            },
        )
    }
}
