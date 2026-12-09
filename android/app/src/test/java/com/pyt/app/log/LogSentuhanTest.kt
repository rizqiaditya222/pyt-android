package com.pyt.app.log

import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.LogKonstanta
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.presentation.navigation.DeteksiSentuhan
import com.pyt.app.presentation.navigation.PelacakLayar
import com.pyt.app.presentation.navigation.namaLayarLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pencatat palsu yang menyimpan kejadian dan layar. */
private class PencatatPalsu : PencatatLog {
    val kejadian = mutableListOf<Pair<String, Map<String, Any?>>>()
    val layar = mutableListOf<Pair<String, Boolean>>()
    override var layarSaatIni: String = "beranda"

    override fun catat(jenis: String, data: Map<String, Any?>) {
        kejadian += jenis to data
    }

    override fun layarBerubah(layar: String, kembali: Boolean) {
        this.layar += layar to kembali
        layarSaatIni = layar
    }

    fun jenis() = kejadian.map { it.first }
}

class LogSentuhanTest {

    private val p = PencatatPalsu()
    private var waktu = 0L
    private val d = DeteksiSentuhan(p) { waktu }

    private fun ketuk(x: Float, y: Float, dikonsumsi: Boolean) = d.ketuk(x, y, 1000, 2000, 2f, dikonsumsi)

    @Test
    fun ketukanYangDikonsumsiTidakDicatatSebagaiSiaSia() {
        ketuk(100f, 200f, dikonsumsi = true)
        assertTrue(p.kejadian.isEmpty())
    }

    @Test
    fun ketukanTanpaPenangananDicatatDenganPosisiPersen() {
        ketuk(250f, 1000f, dikonsumsi = false)
        val (jenis, data) = p.kejadian.single()
        assertEquals(JenisLog.KETUK_SIA_SIA, jenis)
        assertEquals(mapOf("layar" to "beranda", "x_persen" to 25, "y_persen" to 50), data)
    }

    @Test
    fun rentetanDicatatSekaliDenganJumlahTotalSaatBerakhir() {
        repeat(5) {
            ketuk(300f + it, 300f, dikonsumsi = true)
            waktu += 150
        }
        // Belum dicatat selama rentetan masih bisa berlanjut.
        assertTrue(p.kejadian.none { it.first == JenisLog.KETUK_BERUNTUN })
        waktu += 2_000
        ketuk(300f, 300f, dikonsumsi = true)
        val beruntun = p.kejadian.filter { it.first == JenisLog.KETUK_BERUNTUN }
        assertEquals(1, beruntun.size)
        assertEquals(5, beruntun[0].second["jumlah"])
        assertEquals(30, beruntun[0].second["x_persen"])
    }

    @Test
    fun rentetanDitutupSaatLayarBerubahAtauKeLatar() {
        repeat(4) { ketuk(300f, 300f, true); waktu += 100 }
        p.layarSaatIni = "misi"
        d.mulaiUlang()
        repeat(3) { ketuk(300f, 300f, true); waktu += 100 }
        d.keLatar()
        val beruntun = p.kejadian.filter { it.first == JenisLog.KETUK_BERUNTUN }.map { it.second["layar"] to it.second["jumlah"] }
        assertEquals(listOf("beranda" to 4, "misi" to 3), beruntun)
    }

    @Test
    fun rentetanBerjalanTidakTerputusOlehJendelaGeser() {
        // 8 ketukan tiap 400 ms: jendela 1 detik terus bergeser, tetap satu rentetan.
        repeat(8) { ketuk(300f, 300f, true); waktu += 400 }
        d.keLatar()
        val beruntun = p.kejadian.filter { it.first == JenisLog.KETUK_BERUNTUN }
        assertEquals(1, beruntun.size)
        assertEquals(8, beruntun[0].second["jumlah"])
    }

    @Test
    fun ketukanTerlambatAtauBerjauhanBukanBeruntun() {
        // Selang 600 ms: tidak pernah ada 3 ketukan dalam 1 detik.
        repeat(5) {
            ketuk(300f, 300f, dikonsumsi = true)
            waktu += 600
        }
        // Dalam satu detik tetapi tersebar jauh (radius 48 dp = 96 px pada kepadatan 2).
        repeat(3) {
            ketuk(100f + it * 300f, 300f, dikonsumsi = true)
            waktu += 100
        }
        assertTrue(p.kejadian.none { it.first == JenisLog.KETUK_BERUNTUN })
    }

    @Test
    fun beruntunBaruDicatatLagiSetelahJedaCukup() {
        repeat(3) { ketuk(300f, 300f, true); waktu += 100 }
        waktu += 3_000
        repeat(3) { ketuk(300f, 300f, true); waktu += 100 }
        d.keLatar()
        assertEquals(2, p.kejadian.count { it.first == JenisLog.KETUK_BERUNTUN })
    }

    @Test
    fun diamLebihDariAmbangDicatatSaatSentuhanBerikutnya() {
        waktu += LogKonstanta.TIDAK_AKTIF_MS + 5_000
        d.sentuh()
        val (jenis, data) = p.kejadian.single()
        assertEquals(JenisLog.TIDAK_AKTIF, jenis)
        assertEquals(LogKonstanta.TIDAK_AKTIF_MS + 5_000, data["durasi_ms"])
        // Sentuhan sesudahnya sudah dihitung dari awal lagi.
        waktu += 1_000
        d.sentuh()
        assertEquals(1, p.kejadian.size)
    }

    @Test
    fun diamSingkatDanWaktuDiLatarTidakDicatat() {
        waktu += 10_000
        d.sentuh()
        d.keLatar()
        waktu += 10 * 60_000
        d.kembaliKeDepan()
        waktu += 1_000
        d.sentuh()
        assertTrue(p.kejadian.isEmpty())
    }

    // ---- Pelacak layar ----

    @Test
    fun namaLayarDariRuteTypeSafe() {
        assertEquals("beranda", namaLayarLog("com.pyt.app.presentation.navigation.Rute.Beranda"))
        assertEquals("sesi_soal", namaLayarLog("com.pyt.app.presentation.navigation.Rute.SesiSoal/{jenis}?bab={bab}&konsep={konsep}"))
        assertEquals("onboarding", namaLayarLog("com.pyt.app.presentation.navigation.Rute.Onboarding?keLevelPertama={keLevelPertama}"))
        assertEquals("latihan_tab", namaLayarLog("com.pyt.app.presentation.navigation.Rute.LatihanTab"))
        assertNull(namaLayarLog(null))
    }

    @Test
    fun pelacakMembedakanKembaliDariMajuDanPindahTab() {
        val l = PelacakLayar(p)
        val rute = "x.Rute."
        l.tujuanBerubah("e1", rute + "Beranda", setOf("e1"), tab = true)
        l.tujuanBerubah("e2", rute + "Pembuka/{levelId}", setOf("e1", "e2"), tab = false)
        l.tujuanBerubah("e1", rute + "Beranda", setOf("e1"), tab = true)
        // Pindah tab: tujuan sudah ada di tumpukan sebelumnya, tetapi layar lama adalah tab.
        l.tujuanBerubah("e3", rute + "Peta", setOf("e1", "e3"), tab = true)
        l.tujuanBerubah("e1", rute + "Beranda", setOf("e1"), tab = true)

        assertEquals(
            listOf("beranda" to false, "pembuka" to false, "beranda" to true, "peta" to false, "beranda" to false),
            l.let { p.layar },
        )
        // Fitur dicatat tiap tab dibuka, bukan untuk layar level.
        assertEquals(listOf("beranda", "beranda", "peta", "beranda"), p.kejadian.map { it.second["nama_fitur"] })
    }
}
