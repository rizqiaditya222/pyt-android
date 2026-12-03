package com.pyt.app.presentation

import com.pyt.app.presentation.component.teksBerkode
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.TANPA_LIGATUR
import org.junit.Assert.assertEquals
import org.junit.Test

/** `==` harus tampil sebagai dua tanda sama dengan (miskonsepsi M-04), jadi ligatur kode selalu mati. */
class TeksKodeTest {

    @Test
    fun gaya_kode_mematikan_ligatur() {
        assertEquals(TANPA_LIGATUR, PytTeks.kode.fontFeatureSettings)
    }

    @Test
    fun kode_dalam_teks_berbacktick_mematikan_ligatur() {
        val teks = teksBerkode("Pakai `==` untuk membandingkan.")
        val span = teks.spanStyles.single()
        assertEquals("==", teks.text.substring(span.start, span.end))
        assertEquals(TANPA_LIGATUR, span.item.fontFeatureSettings)
    }
}
