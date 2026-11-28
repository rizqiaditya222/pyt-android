package com.pyt.app.domain

import com.pyt.app.domain.usecase.GalatEmail
import com.pyt.app.domain.usecase.GalatSandi
import com.pyt.app.domain.usecase.ValidasiMasuk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidasiMasukTest {

    private val v = ValidasiMasuk()

    @Test
    fun email_dan_sandi_sah() {
        assertTrue(v("rizqi@contoh.id", "rahasia123").sah)
        assertTrue(v("  rizqi@contoh.id ", "12345678").sah)
    }

    @Test
    fun email_kosong_atau_tidak_valid() {
        assertEquals(GalatEmail.KOSONG, v("", "rahasia123").email)
        assertEquals(GalatEmail.TIDAK_VALID, v("rizqi", "rahasia123").email)
        assertEquals(GalatEmail.TIDAK_VALID, v("rizqi@contoh", "rahasia123").email)
        assertEquals(GalatEmail.TIDAK_VALID, v("ri zqi@contoh.id", "rahasia123").email)
    }

    @Test
    fun sandi_minimal_8_karakter() {
        assertEquals(GalatSandi.KOSONG, v("a@b.id", "").sandi)
        assertEquals(GalatSandi.TERLALU_PENDEK, v("a@b.id", "1234567").sandi)
        assertEquals(null, v("a@b.id", "12345678").sandi)
    }
}
