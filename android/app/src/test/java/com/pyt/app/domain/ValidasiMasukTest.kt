package com.pyt.app.domain

import com.pyt.app.domain.usecase.GalatEmail
import com.pyt.app.domain.usecase.GalatKode
import com.pyt.app.domain.usecase.GalatNama
import com.pyt.app.domain.usecase.GalatUlangiSandi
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

    @Test
    fun sandi_lebih_dari_72_byte_ditolak() {
        assertEquals(GalatSandi.TERLALU_PANJANG, v("a@b.id", "a".repeat(73)).sandi)
        // 24 huruf berukuran 3 byte = 72 byte, masih boleh; 25 huruf = 75 byte.
        assertEquals(null, v("a@b.id", "語".repeat(24)).sandi)
        assertEquals(GalatSandi.TERLALU_PANJANG, v("a@b.id", "語".repeat(25)).sandi)
    }

    @Test
    fun daftar_memeriksa_nama_dan_ulangi_sandi() {
        assertTrue(v.daftar("Rizqi", "rizqi@contoh.id", "rahasia123", "rahasia123").sah)
        assertEquals(GalatNama.KOSONG, v.daftar("   ", "rizqi@contoh.id", "rahasia123", "rahasia123").nama)
        assertEquals(GalatNama.TERLALU_PANJANG, v.daftar("x".repeat(41), "rizqi@contoh.id", "rahasia123", "rahasia123").nama)
        assertEquals(GalatUlangiSandi.TIDAK_SAMA, v.daftar("Rizqi", "rizqi@contoh.id", "rahasia123", "rahasia124").ulangiSandi)
    }

    @Test
    fun ulangi_sandi_tidak_dinilai_bila_sandi_sendiri_belum_sah() {
        val h = v.daftar("Rizqi", "rizqi@contoh.id", "pendek", "lain")
        assertEquals(GalatSandi.TERLALU_PENDEK, h.sandi)
        assertEquals(null, h.ulangiSandi)
    }

    @Test
    fun kode_harus_6_angka() {
        assertTrue(v.aturUlang("012345", "sandibaru1", "sandibaru1").sah)
        assertTrue(v.aturUlang(" 012345 ", "sandibaru1", "sandibaru1").sah)
        assertEquals(GalatKode.TIDAK_VALID, v.aturUlang("12345", "sandibaru1", "sandibaru1").kode)
        assertEquals(GalatKode.TIDAK_VALID, v.aturUlang("12a456", "sandibaru1", "sandibaru1").kode)
    }
}
