package com.pyt.app.domain

import com.pyt.app.domain.model.Chip
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.KeadaanPeragaan
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.domain.peragaan.DurasiPeragaan
import com.pyt.app.domain.peragaan.PanggungPeragaan
import com.pyt.app.domain.peragaan.PemutarPeragaan
import com.pyt.app.domain.usecase.PilihUmpanBalik
import com.pyt.app.domain.usecase.SusunLangkahPeragaan
import com.pyt.app.fixture.DataUji
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PemutarPeragaanTest {

    /** Panggung palsu: mencatat panggilan dan langsung selesai (docs/02 §Prinsip). */
    private class PanggungPalsu : PanggungPeragaan {
        val catatan = mutableListOf<String>()
        override suspend fun setEkspresi(ekspresi: String) { catatan += "ekspresi:$ekspresi" }
        override suspend fun bicara(aktif: Boolean) { catatan += "bicara:$aktif" }
        override suspend fun aksi(perintah: String) { catatan += "aksi:$perintah" }
    }

    private val durasi = DurasiPeragaan(sorotMs = 500, balonMs = 1200, jedaHasilMs = 600)

    @Test
    fun keadaan_akhir_ke_18_susunan_sesuai_jejak_dan_umpan_balik() = runTest {
        DataUji.semuaSusunan().forEach { k ->
            val panggung = PanggungPalsu()
            val keadaan = mutableListOf<KeadaanPeragaan>()
            val langkah = SusunLangkahPeragaan()(k.jejak, k.puzzle)
            PemutarPeragaan(panggung, durasi).putar(langkah, k.puzzle.jumlahBaris) { keadaan += it }

            val akhir = keadaan.last()
            val ub = PilihUmpanBalik()(k.puzzle, k.jejak)
            assertTrue("$k selesai", akhir.selesai)
            assertEquals("$k balon", ub.ucapan, akhir.balon)
            assertEquals("$k ekspresi", "ekspresi:${ub.ekspresi}", panggung.catatan.last())
            assertEquals("$k jumlah baris", k.puzzle.jumlahBaris, akhir.statusBaris.size)

            val harapanStatus = List(k.puzzle.jumlahBaris) { i ->
                val baris = i + 1
                val penyebab = k.jejak.barisPenyebab
                when {
                    k.jejak.hasil == Hasil.SALAH && baris == penyebab -> StatusBaris.PENYEBAB
                    k.jejak.hasil == Hasil.GALAT && baris == penyebab -> StatusBaris.BERHENTI
                    k.jejak.hasil == Hasil.GALAT && baris > penyebab!! -> StatusBaris.REDUP
                    else -> StatusBaris.BIASA
                }
            }
            assertEquals("$k status", harapanStatus, akhir.statusBaris)

            // Chip: nilai variabel di baris penugasan, keluaran di baris print.
            val chipKeluaran = akhir.chip.values.filterIsInstance<Chip.Keluaran>().map { it.teks }
            assertEquals("$k keluaran", k.jejak.keluaran.toSet(), chipKeluaran.toSet())
            // Bicara aktif hanya selama balon keluaran tampil.
            assertEquals("$k bicara", k.jejak.keluaran.size * 2, panggung.catatan.count { it.startsWith("bicara") })
        }
    }

    @Test
    fun linimasa_l01_benar_sesuai_peragaan_png_dan_benar_png() = runTest {
        val k = DataUji.semuaSusunan().single { it.kunci == "b1:0|b2:0" }
        val panggung = PanggungPalsu()
        val keadaan = mutableListOf<Pair<Long, KeadaanPeragaan>>()
        PemutarPeragaan(panggung, durasi).putar(SusunLangkahPeragaan()(k.jejak, k.puzzle), 2) {
            keadaan += currentTime to it
        }

        // Peragaan.png: baris 2 berjalan, chip nama = Pyt di baris 1, balon "Pyt".
        val saatBicara = keadaan.first { it.second.balon == "Pyt" }.second
        assertEquals(listOf(StatusBaris.BIASA, StatusBaris.BERJALAN), saatBicara.statusBaris)
        assertEquals(Chip.Variabel("nama", "Pyt"), saatBicara.chip[1])

        // Benar.png: semua baris biasa, chip di kedua baris, balon ucapan akhir.
        val akhir = keadaan.last()
        assertEquals(listOf(StatusBaris.BIASA, StatusBaris.BIASA), akhir.second.statusBaris)
        assertEquals(mapOf(1 to Chip.Variabel("nama", "Pyt"), 2 to Chip.Keluaran("Pyt")), akhir.second.chip)
        assertEquals("Namaku Pyt!", akhir.second.balon)

        // 2 sorot + 1 balon + jeda hasil.
        assertEquals(500L + 500 + 1200 + 600, akhir.first)
        assertEquals(listOf("bicara:true", "bicara:false", "ekspresi:excited"), panggung.catatan)
    }

    @Test
    fun galat_menandai_baris_berhenti_dan_meredupkan_baris_sesudahnya() = runTest {
        val k = DataUji.semuaSusunan().first { it.kunci == "b2:0|b1:0|b3:0|b2:0" }
        val keadaan = mutableListOf<KeadaanPeragaan>()
        PemutarPeragaan(PanggungPalsu(), durasi).putar(SusunLangkahPeragaan()(k.jejak, k.puzzle), 4) { keadaan += it }
        val saatBerhenti = keadaan.first { StatusBaris.BERHENTI in it.statusBaris }
        assertEquals(
            listOf(StatusBaris.BERHENTI, StatusBaris.REDUP, StatusBaris.REDUP, StatusBaris.REDUP),
            saatBerhenti.statusBaris,
        )
        assertTrue(saatBerhenti.chip.isEmpty())
    }

    /** Meter tenaga L17 mengikuti nilai terakhir `tenaga`: 3, lalu berkurang setiap kepakan sampai 0. */
    @Test
    fun nilai_variabel_terakhir_mengikuti_tenaga_di_susunan_benar_l11() = runTest {
        val k = DataUji.semuaSusunan(listOf("L17")).first { it.jejak.hasil == Hasil.BENAR }
        val tenaga = mutableListOf<String>()
        val langkah = SusunLangkahPeragaan()(k.jejak, k.puzzle)
        PemutarPeragaan(PanggungPalsu(), durasi).putar(langkah, k.puzzle.jumlahBaris) { keadaan ->
            keadaan.variabel["tenaga"]?.takeIf { it != tenaga.lastOrNull() }?.let { tenaga += it }
        }
        assertEquals(listOf("3", "2", "1", "0"), tenaga)
    }
}
