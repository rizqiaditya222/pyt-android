package com.pyt.app.domain

import com.pyt.app.domain.model.AturanXp
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.PerintahBaru
import com.pyt.app.domain.usecase.HitungRingkasan
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
        assertEquals(7, r.jumlahSoal) // S1–S6 latihan + S7 misi
        assertEquals(4, r.jumlahPercobaan)
        // Label unik, urut kemunculan.
        assertEquals(
            listOf("Menulis `\"nama\"` dengan tanda kutip", "Menyebut variabel sebelum diisi"),
            r.kesalahanDiatasi,
        )
        assertEquals(
            listOf(PerintahBaru("nama = nilai", "simpan sesuatu ke dalam variabel"), PerintahBaru("print()", "Pyt mengucapkan isinya")),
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
        assertEquals(listOf("Mengira urutan baris tidak berpengaruh"), r.kesalahanDiatasi)

        val belumBenar = hitung(DataUji.level("L02"), percobaan("L02", "b3:0|b2:0|b1:0|b2:0"))
        assertEquals(emptyList<String>(), belumBenar.kesalahanDiatasi)
    }

    @Test
    fun statistik_sesi_tanpa_salah_mendapat_xp_maksimal() {
        val level = DataUji.level("L01")
        val soal = level.soal.take(6).mapIndexed { i, s -> PercobaanSoal(s.id, "x", true, waktuMs = 10_000L + i * 1_000, durasiMs = 1_000) }
        val misi = listOf(Percobaan("L01-P1", "b1:0", Hasil.BENAR, 0, 0, waktuMs = 20_000))
        val sesi = hitung(level, misi, soal, mulaiMs = 5_000, selesaiMs = 65_000).sesi!!
        assertEquals(100, sesi.akurasiPersen)
        assertEquals(60_000L, sesi.durasiMs)
        assertEquals(AturanXp.maksimal(6), sesi.xpPerkiraan)
        assertEquals(21, AturanXp.maksimal(6))
        assertTrue(sesi.soalDiulang.isEmpty())
    }

    @Test
    fun statistik_sesi_dengan_soal_diulang_dan_misi_salah_sekali() {
        val level = DataUji.level("L01")
        val id = level.soal.map { it.id }
        val soal = listOf(
            PercobaanSoal(id[0], "a", false, 2_000, 1_000),
            PercobaanSoal(id[1], "a", true, 3_000, 1_000),
            PercobaanSoal(id[2], "a", true, 4_000, 1_000),
            PercobaanSoal(id[3], "a", false, 5_000, 1_000),
            PercobaanSoal(id[4], "a", true, 6_000, 1_000),
            PercobaanSoal(id[5], "a", true, 7_000, 1_000),
            PercobaanSoal(id[0], "b", true, 8_000, 1_000),
            PercobaanSoal(id[3], "b", true, 9_000, 1_000),
        )
        val misi = listOf(
            Percobaan("L01-P1", "x", Hasil.SALAH, 0, 0, 10_000),
            Percobaan("L01-P1", "y", Hasil.BENAR, 0, 0, 11_000),
        )
        val sesi = hitung(level, misi, soal).sesi!!
        // 6 latihan + 1 misi benar dari 10 jawaban.
        assertEquals(70, sesi.akurasiPersen)
        // Tanpa batas waktu: dari mulai soal pertama tampil (2_000 - 1_000) sampai jawaban terakhir.
        assertEquals(10_000L, sesi.durasiMs)
        assertEquals(4 * AturanXp.LATIHAN_BENAR + AturanXp.MISI, sesi.xpPerkiraan)
        assertEquals(listOf(1, 4), sesi.soalDiulang.map { it.nomor })
    }

    @Test
    fun level_tanpa_soal_latihan_tidak_punya_statistik_sesi() {
        val level = DataUji.level("L01").copy(soal = emptyList())
        assertNull(hitung(level, emptyList()).sesi)
    }
}
