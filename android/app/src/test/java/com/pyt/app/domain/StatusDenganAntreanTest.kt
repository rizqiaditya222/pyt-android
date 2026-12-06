package com.pyt.app.domain

import com.pyt.app.data.mapper.waktuIso
import com.pyt.app.domain.model.StatusLevel.SELESAI
import com.pyt.app.domain.model.StatusLevel.TERBUKA
import com.pyt.app.domain.model.StatusLevel.TERKUNCI
import com.pyt.app.domain.usecase.StatusDenganAntrean
import org.junit.Assert.assertEquals
import org.junit.Test

/** Status optimis dari antrean hasil, dengan aturan yang sama seperti server (docs/06). */
class StatusDenganAntreanTest {

    private val gabung = StatusDenganAntrean()
    private val urutan = (1..12).map { "L" + it.toString().padStart(2, '0') }

    @Test
    fun tanpaAntreanStatusServerTetap() {
        val server = mapOf("L01" to TERBUKA, "L02" to TERKUNCI)
        assertEquals(server, gabung(server, urutan, emptyList()))
    }

    @Test
    fun levelDiAntreanSelesaiDanBerikutnyaTerbuka() {
        val hasil = gabung(mapOf("L01" to TERBUKA, "L02" to TERKUNCI), urutan, listOf("L01"))
        assertEquals(SELESAI, hasil["L01"])
        assertEquals(TERBUKA, hasil["L02"])
        assertEquals(null, hasil["L05"])
    }

    @Test
    fun beberapaLevelLuringBerurutanLintasBab() {
        val hasil = gabung(mapOf("L01" to TERBUKA), urutan, listOf("L01", "L02", "L05"))
        assertEquals(listOf(SELESAI, SELESAI, SELESAI, TERBUKA), listOf("L01", "L02", "L05", "L06").map { hasil[it] })
    }

    @Test
    fun ulangLevelTidakMenurunkanLevelBerikutnyaYangSudahSelesai() {
        val server = mapOf("L01" to SELESAI, "L02" to SELESAI, "L05" to TERBUKA)
        assertEquals(server, gabung(server, urutan, listOf("L01")))
    }

    @Test
    fun levelTerakhirTidakMembukaApaPun() {
        val hasil = gabung(emptyMap(), urutan, listOf("L20"))
        assertEquals(mapOf("L20" to SELESAI), hasil)
    }

    @Test
    fun levelTakDikenalHanyaDitandaiSelesai() {
        assertEquals(mapOf("X" to SELESAI), gabung(emptyMap(), urutan, listOf("X")))
    }

    @Test
    fun waktuIsoUtcMilidetik() {
        assertEquals("1970-01-01T00:00:00.000Z", waktuIso(0))
        assertEquals("2026-11-28T06:00:00.123Z", waktuIso(1_795_845_600_123))
    }
}
