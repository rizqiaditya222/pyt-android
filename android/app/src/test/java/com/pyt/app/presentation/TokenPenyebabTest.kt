package com.pyt.app.presentation

import com.pyt.app.domain.model.Hasil
import com.pyt.app.fixture.DataUji
import com.pyt.app.presentation.puzzle.tokenPenyebab
import org.junit.Assert.assertEquals
import org.junit.Test

/** Token merah di baris penyebab untuk ke-18 susunan (heuristik K13). */
class TokenPenyebabTest {

    @Test
    fun token_sesuai_salah_png_dan_galat_png() {
        val harapan = mapOf(
            "b1:0|d1:0" to "\"nama\"", // Salah.png
            "d1:0|b1:0" to "\"nama\"",
            "b2:0|b1:0" to "nama", // Galat.png
            "b2:0|d1:0" to "nama",
            "d1:0|b2:0" to "nama",
        )
        DataUji.semuaSusunan().forEach { k ->
            val baris = k.jejak.barisPenyebab ?: return@forEach
            val blok = DataUji.susunanDariKunci(k.puzzle, k.kunci).baris[baris - 1].blok
            val token = tokenPenyebab(blok, k.jejak.hasil, k.jejak.galat)
            val diharapkan = harapan[k.kunci] ?: if (k.jejak.hasil == Hasil.GALAT) "suara" else null
            assertEquals("$k", diharapkan, token)
        }
    }
}
