package com.pyt.app.log

import android.app.Application
import com.pyt.app.data.JaringanUji
import com.pyt.app.data.kirim.HasilPengiriman
import com.pyt.app.data.local.LogLokal
import com.pyt.app.data.log.CrashTersimpan
import com.pyt.app.data.log.LogAktivitasRepository
import com.pyt.app.data.log.PenjadwalKirimLog
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.LogKonstanta
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

/** Pencatat log aktivitas dan pengiriman antreannya, dengan Room di memori dan server palsu. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class LogAktivitasTest {

    private val u = JaringanUji()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var jadwal = 0
    private val jadwalSegera = mutableListOf<Boolean>()
    private var waktu = 1_000_000L

    @After
    fun tutup() {
        scope.cancel()
        u.close()
    }

    private fun buatPencatat(idleMs: Long = 60_000L) = LogAktivitasRepository(
        dao = u.db.logAktivitasDao(),
        sesi = u.sesi,
        penjadwal = PenjadwalKirimLog { segera -> jadwal++; synchronized(jadwalSegera) { jadwalSegera += segera } },
        scope = scope,
        versiApp = "0.1.0",
        konteks = { mapOf("model" to "Uji") },
        jam = { waktu },
        batasIdleMs = idleMs,
        intervalDetakMs = 60_000L,
    )

    private fun kejadian(): List<JsonObject> = runBlocking {
        // Menunggu konsumen tunggal selesai memproses saluran: jumlah tidak berubah dua putaran berturut-turut.
        var terakhir = -1
        var stabil = 0
        var putaran = 0
        while (stabil < 2 && putaran++ < 100) {
            delay(40)
            val n = u.db.logAktivitasDao().jumlahSemua()
            stabil = if (n == terakhir && n > 0) stabil + 1 else 0
            terakhir = n
        }
        u.db.logAktivitasDao().tertunda(JaringanUji.PENGGUNA, 1000).map { Json.parseToJsonElement(it.isi).jsonObject }
            .sortedBy { it.getValue("urutan").jsonPrimitive.int } // dibuatMs sama di test; server memakai urutan
    }

    private fun JsonObject.jenis() = getValue("jenis").jsonPrimitive.content
    private fun JsonObject.data(k: String) = getValue("data").jsonObject[k]?.jsonPrimitive?.content

    @Test
    fun kolomUmumLengkapDanUrutanNaikSatuSatu() {
        u.masukSebagai()
        val p = buatPencatat()
        p.aplikasiDepan(dingin = true, sumber = "ikon", pertamaKali = true)
        p.layarBerubah("beranda")
        p.catat(JenisLog.BUKA_FITUR, mapOf("nama_fitur" to "beranda"))

        val k = kejadian()
        assertEquals(
            listOf("sesi_mulai", "konteks_perangkat", "app_dibuka", "layar_dibuka", "buka_fitur"),
            k.map { it.jenis() },
        )
        assertEquals((1..k.size).toList(), k.map { it.getValue("urutan").jsonPrimitive.int })
        assertEquals(1, k.map { it.getValue("idSesi").jsonPrimitive.content }.toSet().size)
        assertEquals(k.size, k.map { it.getValue("idKlien").jsonPrimitive.content }.toSet().size)
        k.forEach {
            assertEquals("0.1.0", it.getValue("versiApp").jsonPrimitive.content)
            assertEquals(LogKonstanta.VERSI_SKEMA, it.getValue("versiSkema").jsonPrimitive.int)
            assertEquals(waktu, it.getValue("waktuKlien").jsonPrimitive.long)
        }
        assertEquals("ikon", k[2].data("sumber"))
        assertEquals("true", k[2].data("pertama_kali"))
        assertEquals("Uji", k[1].data("model"))
    }

    @Test
    fun tanpaPenggunaMasukTidakAdaYangDisimpan() {
        val p = buatPencatat()
        p.aplikasiDepan(dingin = true, sumber = "ikon")
        p.catat(JenisLog.BUKA_FITUR, mapOf("nama_fitur" to "peta"))
        runBlocking { delay(300) }
        assertEquals(0, runBlocking { u.db.logAktivitasDao().jumlahSemua() })
    }

    @Test
    fun layarDitutupMemuatDurasiDanKembaliCepatDicatat() {
        u.masukSebagai()
        val p = buatPencatat()
        p.aplikasiDepan(dingin = true, sumber = "ikon")
        p.layarBerubah("pembuka")
        waktu += 800
        p.layarBerubah("beranda", kembali = true)
        waktu += 5_000
        p.layarBerubah("peta", kembali = true)

        val k = kejadian()
        val ditutup = k.filter { it.jenis() == "layar_ditutup" }
        assertEquals(listOf("pembuka", "beranda"), ditutup.map { it.data("layar") })
        assertEquals(listOf("800", "5000"), ditutup.map { it.data("durasi_ms") })
        val cepat = k.filter { it.jenis() == "kembali_cepat" }
        assertEquals(1, cepat.size)
        assertEquals("pembuka", cepat[0].data("dari_layar"))
        assertEquals("beranda", k.last { it.jenis() == "layar_dibuka" }.data("dari_layar"))
    }

    @Test
    fun waktuDiLatarTidakDihitungDiDurasiLayar() {
        u.masukSebagai()
        val p = buatPencatat()
        p.aplikasiDepan(dingin = true, sumber = "ikon")
        p.layarBerubah("misi")
        waktu += 3_000
        p.aplikasiLatar()
        waktu += 20_000
        p.aplikasiDepan(dingin = false, sumber = "kembali")
        waktu += 2_000
        p.layarBerubah("puzzle")

        val k = kejadian()
        assertEquals("5000", k.first { it.jenis() == "layar_ditutup" }.data("durasi_ms"))
        assertTrue(k.any { it.jenis() == "app_ke_latar" })
        assertTrue(k.any { it.jenis() == "app_kembali" })
        assertEquals("kembali ke sesi yang sama", 1, k.map { it.getValue("idSesi").jsonPrimitive.content }.toSet().size)
    }

    @Test
    fun terlaluLamaDiLatarMengakhiriSesiDanKembaliMemulaiSesiBaru() {
        u.masukSebagai()
        val p = buatPencatat(idleMs = 150)
        p.aplikasiDepan(dingin = true, sumber = "ikon")
        p.layarBerubah("beranda")
        p.aplikasiLatar()
        runBlocking { delay(600) }
        p.aplikasiDepan(dingin = false, sumber = "kembali")

        val k = kejadian()
        assertEquals(1, k.count { it.jenis() == "sesi_selesai" })
        assertEquals("tidak_aktif", k.first { it.jenis() == "sesi_selesai" }.data("alasan"))
        assertEquals(2, k.count { it.jenis() == "sesi_mulai" })
        assertEquals(2, k.map { it.getValue("idSesi").jsonPrimitive.content }.toSet().size)
        // Urutan dimulai lagi dari 1 di sesi baru, dan layar yang sedang terbuka ikut tercatat di sesi baru.
        val sesiLama = k.first { it.jenis() == "sesi_selesai" }.getValue("idSesi")
        val sesiBaru = k.filter { it.getValue("idSesi") != sesiLama }
        assertEquals((1..sesiBaru.size).toList(), sesiBaru.map { it.getValue("urutan").jsonPrimitive.int })
        assertEquals("beranda", sesiBaru.first { it.jenis() == "layar_dibuka" }.data("layar"))
    }

    @Test
    fun crashSebelumnyaDicatatSaatDibukaLagi() {
        u.masukSebagai()
        val p = buatPencatat()
        p.aplikasiDepan(dingin = true, sumber = "ikon", crash = CrashTersimpan("puzzle", "IllegalStateException", "sesi-lama"))
        val c = kejadian().first { it.jenis() == "crash_terdeteksi" }
        assertEquals("puzzle", c.data("layar_terakhir"))
        assertEquals("IllegalStateException", c.data("pesan_singkat"))
        assertEquals("sesi-lama", c.data("id_sesi_sebelumnya"))
    }

    @Test
    fun keluarAkunMengakhiriSesiDenganAlasanNormal() {
        u.masukSebagai()
        val p = buatPencatat()
        p.aplikasiDepan(dingin = true, sumber = "ikon")
        p.akhiriSesi("normal")
        runBlocking { u.sesi.hapusSesi() }
        val k = kejadian()
        assertEquals("normal", k.first { it.jenis() == "sesi_selesai" }.data("alasan"))
    }

    // ---- Pengiriman ----

    private fun isiAntrean(jumlah: Int, pengguna: String = JaringanUji.PENGGUNA) = runBlocking {
        repeat(jumlah) { i ->
            val id = UUID.randomUUID().toString()
            val isi = """{"idKlien":"$id","idSesi":"$id","urutan":${i + 1},"jenis":"heartbeat","waktuKlien":$i,"versiApp":"0.1.0","versiSkema":1,"data":{}}"""
            u.db.logAktivitasDao().tambah(LogLokal(id, pengguna, isi, i.toLong()))
        }
    }

    @Test
    fun antreanDikirimPerBatchSeratusDanDihapusSetelahBerhasil() = runBlocking {
        u.masukSebagai()
        isiAntrean(230)
        repeat(3) { u.jawab(200, """{"diterima":1,"duplikat":0}""") }

        assertEquals(HasilPengiriman.SELESAI, u.pengirimLog.kirimSemua())

        val ukuran = (1..3).map {
            val req = u.server.takeRequest()
            assertEquals("/log", req.url.encodedPath)
            assertEquals("Bearer akses-1", req.headers["Authorization"])
            Json.parseToJsonElement(req.body!!.utf8()).jsonObject.getValue("kejadian").jsonArray.size
        }
        assertEquals(listOf(100, 100, 30), ukuran)
        assertEquals(0, u.db.logAktivitasDao().jumlahSemua())
    }

    @Test
    fun gagalJaringanAtauServerMembiarkanAntreanUtuh() = runBlocking {
        u.masukSebagai()
        isiAntrean(5)
        u.galat(503, "GALAT_SERVER")
        assertEquals(HasilPengiriman.ULANGI, u.pengirimLog.kirimSemua())
        u.galat(429, "TERLALU_SERING")
        assertEquals(HasilPengiriman.ULANGI, u.pengirimLog.kirimSemua())
        assertEquals(5, u.db.logAktivitasDao().jumlahSemua())
    }

    @Test
    fun batchYangDitolakPermanenDibuangAgarTidakMenyumbat() = runBlocking {
        u.masukSebagai()
        isiAntrean(3)
        u.galat(400, "LOG_TIDAK_VALID")
        assertEquals(HasilPengiriman.SELESAI, u.pengirimLog.kirimSemua())
        assertEquals(0, u.db.logAktivitasDao().jumlahSemua())
    }

    @Test
    fun hanyaKejadianPenggunaYangMasukYangDikirim() = runBlocking {
        u.masukSebagai()
        isiAntrean(2, pengguna = "pengguna-lain")
        assertEquals(HasilPengiriman.SELESAI, u.pengirimLog.kirimSemua())
        assertEquals(0, u.server.requestCount)
        assertEquals(2, u.db.logAktivitasDao().jumlahSemua())
    }

    @Test
    fun tanpaSesiPengirimanBerhenti() = runBlocking {
        isiAntrean(2)
        assertEquals(HasilPengiriman.BERHENTI, u.pengirimLog.kirimSemua())
    }

    @Test
    fun pengirimanDijadwalkanSetelahBanyakKejadianAtauKeLatar() {
        u.masukSebagai()
        val p = buatPencatat()
        p.aplikasiDepan(dingin = true, sumber = "ikon")
        repeat(LogKonstanta.PICU_KIRIM) { p.catat(JenisLog.HEARTBEAT, mapOf("layar" to "beranda")) }
        p.aplikasiLatar()
        kejadian()
        assertTrue("terjadwal: $jadwal", jadwal >= 2)
        assertNotEquals(0, jadwal)
        // Picu karena jumlah (di depan) = kiriman biasa; picu app_ke_latar = kiriman segera (expedited).
        assertEquals(listOf(false, true), synchronized(jadwalSegera) { jadwalSegera.toList() })
    }

    @Test
    fun sesiSelesaiKarenaDiamDiLatarDikirimSegera() {
        u.masukSebagai()
        val p = buatPencatat(idleMs = 100L)
        p.aplikasiDepan(dingin = true, sumber = "ikon")
        p.aplikasiLatar()
        runBlocking { delay(400) }
        kejadian()
        assertTrue(kejadian().any { it["jenis"].toString().contains(JenisLog.SESI_SELESAI) })
        assertTrue(synchronized(jadwalSegera) { jadwalSegera.isNotEmpty() && jadwalSegera.all { it } })
    }
}
