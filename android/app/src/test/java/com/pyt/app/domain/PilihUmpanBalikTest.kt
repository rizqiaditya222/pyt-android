package com.pyt.app.domain

import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.usecase.PilihUmpanBalik
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PilihUmpanBalikTest {

    private val pilih = PilihUmpanBalik()

    /** judul (setelah {baris} diganti) dan label kesalahan per jejak, dari data/spec. */
    private val harapan = mapOf(
        "L01-P1/j1" to ("Berhasil!" to null),
        "L01-P1/j2" to ("Pyt menyebut kata \"nama\"" to "Menulis `\"nama\"` dengan tanda kutip"),
        "L01-P1/j3" to ("Pyt berhenti di baris 1" to "Menyebut variabel sebelum diisi"),
        "L01-P1/j4" to ("Pyt menyebut kata \"nama\"" to "Menulis `\"nama\"` dengan tanda kutip"),
        "L01-P1/j5" to ("Pyt berhenti di baris 2" to "Menyebut variabel sebelum diisi"),
        "L02-P1/j1" to ("Berhasil!" to null),
        "L02-P1/j2" to ("Pyt bercicit dua kali" to "Mengganti nilai setelah nilainya dipakai"),
        "L02-P1/j3" to ("Cicitnya tidak terdengar" to "Menganggap variabel menyimpan isi lama dan baru sekaligus"),
        "L02-P1/j4" to ("Pyt berhenti di baris 1" to "Menyebut variabel sebelum diisi"),
        "L02-P1/j5" to ("Pyt bercicit dua kali" to "Mengganti nilai setelah nilainya dipakai"),
        "L02-P1/j6" to ("Urutannya terbalik" to "Menganggap urutan baris tidak berpengaruh"),
        "L02-P1/j7" to ("Cicitnya tidak terdengar" to "Menganggap variabel menyimpan isi lama dan baru sekaligus"),
    )

    @Test
    fun umpan_balik_ke_18_susunan_sesuai_data() {
        DataUji.semuaSusunan().forEach { k ->
            val ub = pilih(k.puzzle, k.jejak)
            val (judul, kesalahan) = harapan.getValue("${k.puzzle.id}/${k.jejakId}")
            assertEquals("$k", judul, ub.judul)
            assertEquals("$k", kesalahan, ub.kesalahan)
            assertEquals("$k", k.jejak.hasil, ub.hasil)
            assertEquals("$k", k.jejak.barisPenyebab, ub.barisPenyebab)
            val aturan = k.puzzle.umpanBalik[k.jejak.umpanBalik]
            assertEquals("$k", aturan.ekspresi, ub.ekspresi)
            assertEquals("$k", aturan.ucapan, ub.ucapan)
            assertFalse("$k", ub.judul.contains("{baris}") || ub.isi.contains("{baris}"))
        }
    }

    @Test
    fun ekspresi_benar_mengikuti_data_level() {
        val benar = DataUji.semuaSusunan().filter { it.jejak.hasil == Hasil.BENAR }
            .associate { it.level.id to pilih(it.puzzle, it.jejak).ekspresi }
        assertEquals(mapOf("L01" to "excited", "L02" to "roar"), benar)
    }

    @Test
    fun ekspresi_salah_dan_galat_sesuai_docs_04() {
        DataUji.semuaSusunan().forEach { k ->
            val e = pilih(k.puzzle, k.jejak).ekspresi
            when (k.jejak.hasil) {
                Hasil.SALAH -> assertEquals("$k", "surprised", e)
                Hasil.GALAT, Hasil.GALAT_AWAL, Hasil.BATAS_LANGKAH -> assertEquals("$k", "confused", e)
                Hasil.BENAR -> Unit
            }
        }
    }
}
