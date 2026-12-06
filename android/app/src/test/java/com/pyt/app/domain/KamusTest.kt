package com.pyt.app.domain

import com.pyt.app.data.network.dto.HasilSesiDto
import com.pyt.app.data.network.dto.RincianXpDto
import com.pyt.app.data.network.dto.StreakDto
import com.pyt.app.data.network.dto.TargetHarianDto
import com.pyt.app.data.repository.keDomain
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.presentation.kamus.cocok
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pencarian Kamus dan pemetaan hasil sesi Review/Tantangan (docs/08 M12). */
class KamusTest {
    private val kartu = KartuKamus(
        "for-range", "L11", 3, "for range()", "Mengulang sebanyak n kali", "", "", emptyList(), "", true,
    )

    @Test
    fun cari_cocok_dengan_judul_ringkasan_atau_kode_tanpa_beda_huruf() {
        assertTrue(cocok(kartu, ""))
        assertTrue(cocok(kartu, "RANGE"))
        assertTrue(cocok(kartu, " mengulang "))
        assertTrue(cocok(kartu, "for-range"))
        assertFalse(cocok(kartu, "while"))
    }

    @Test
    fun hasil_sesi_dengan_dan_tanpa_bagian_gamifikasi() {
        val lengkap = HasilSesiDto(
            selesai = true, xpDidapat = 20, rincianXp = listOf(RincianXpDto("TANTANGAN", 10), RincianXpDto("TANTANGAN_TANPA_PETUNJUK", 10)),
            streak = StreakDto(2, 4), targetHarian = TargetHarianDto(20, 25, true), targetTercapai = true,
        ).keDomain()
        assertTrue(lengkap.tantanganSelesai)
        assertEquals(20, lengkap.xp!!.xpDidapat)
        assertEquals(2, lengkap.xp!!.rincian.size)
        assertNull(HasilSesiDto(xpDidapat = 5).keDomain().xp)
    }
}
