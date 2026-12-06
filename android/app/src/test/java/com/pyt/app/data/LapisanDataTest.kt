package com.pyt.app.data

import com.pyt.app.data.local.JejakCache
import com.pyt.app.data.local.JejakTerkemas
import android.app.Application
import com.pyt.app.data.JaringanUji.Companion.PENGGUNA
import com.pyt.app.data.JaringanUji.Companion.peta
import com.pyt.app.data.kirim.HasilPengiriman
import com.pyt.app.data.network.dto.KirimHasilDto
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.GalatMasuk
import com.pyt.app.domain.repository.HasilKeluar
import com.pyt.app.domain.repository.HasilMasuk
import com.pyt.app.fixture.DataUji
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lapisan data M5 terhadap server palsu: masuk, token, peta, antrean hasil, cache level. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class LapisanDataTest {

    private val u = JaringanUji()

    @After
    fun tutup() = u.close()

    private fun masukJson(baru: Boolean, id: String = PENGGUNA) =
        """{"tokenAkses":"akses-1","tokenRefresh":"refresh-1","pengguna":{"id":"$id","email":"pyt@contoh.id","baru":$baru}}"""

    // ---- Masuk dan keluar ----

    @Test
    fun masukEmailMenyimpanSesiDanAkunBaruMelihatCerita() = runBlocking {
        u.jawab(200, masukJson(baru = true))
        assertEquals(HasilMasuk.Berhasil(baru = true), u.auth.masukEmail(" pyt@contoh.id ", "rahasia123"))

        val req = u.server.takeRequest()
        assertEquals("/auth/masuk", req.url.encodedPath)
        assertNull("masuk tidak memakai token", req.headers["Authorization"])
        // Zona waktu perangkat ikut dikirim (K16).
        val zona = java.util.TimeZone.getDefault().id
        assertEquals("""{"email":"pyt@contoh.id","kataSandi":"rahasia123","zonaWaktu":"$zona"}""", req.body!!.utf8())
        assertEquals(PENGGUNA, u.sesi.sesiSekarang()?.penggunaId)
        assertFalse("akun baru melihat cerita", u.sesi.ceritaDilihat.first())
    }

    @Test
    fun akunLamaTidakMelihatCeritaLagi() = runBlocking {
        u.jawab(200, masukJson(baru = false))
        u.auth.masukEmail("pyt@contoh.id", "rahasia123")
        assertTrue(u.sesi.ceritaDilihat.first())
    }

    @Test
    fun galatServerDipetakanKeGalatMasuk() = runBlocking {
        u.galat(401, "SANDI_SALAH")
        assertEquals(HasilMasuk.Gagal(GalatMasuk.SANDI_SALAH), u.auth.masukEmail("a@b.id", "salah1234"))
        u.galat(401, "MASUK_DENGAN_GOOGLE")
        assertEquals(HasilMasuk.Gagal(GalatMasuk.MASUK_DENGAN_GOOGLE), u.auth.masukEmail("a@b.id", "rahasia123"))
        u.galat(429, "TERLALU_SERING")
        assertEquals(HasilMasuk.Gagal(GalatMasuk.TERLALU_SERING), u.auth.masukEmail("a@b.id", "rahasia123"))
        u.galat(503, "GOOGLE_BELUM_SIAP")
        assertEquals(HasilMasuk.Gagal(GalatMasuk.GOOGLE_BELUM_SIAP), u.auth.masukGoogle("token"))
        u.jawab(500, "<html>")
        assertEquals(HasilMasuk.Gagal(GalatMasuk.LAINNYA), u.auth.masukEmail("a@b.id", "rahasia123"))
        assertNull(u.sesi.sesiSekarang())
    }

    @Test
    fun tanpaKoneksi() = runBlocking {
        u.server.close()
        assertEquals(HasilMasuk.Gagal(GalatMasuk.TANPA_KONEKSI), u.auth.masukEmail("a@b.id", "rahasia123"))
    }

    @Test
    fun keluarMencabutTokenDanMenghapusSesiSertaCache() = runBlocking {
        u.masukSebagai()
        u.jawab(200, peta())
        assertTrue(u.progres.segarkan())
        u.jawab(204)
        assertEquals(HasilKeluar.BERHASIL, u.auth.keluar())

        u.server.takeRequest()
        val req = u.server.takeRequest()
        assertEquals("/auth/keluar", req.url.encodedPath)
        assertEquals("Bearer akses-1", req.headers["Authorization"])
        assertEquals("""{"tokenRefresh":"refresh-1"}""", req.body!!.utf8())
        assertNull(u.sesi.sesiSekarang())
        assertNull(u.db.petaDao().ambil())
    }

    @Test
    fun keluarDitahanBilaAntreanTidakTerkirim() = runBlocking {
        u.masukSebagai()
        selesaikanL01()
        u.server.close()
        assertEquals(HasilKeluar.HASIL_BELUM_TERKIRIM, u.auth.keluar())
        assertTrue("sesi tetap ada", u.sesi.sesiSekarang() != null)
        assertEquals(1, u.db.antreanHasilDao().milik(PENGGUNA).size)
    }

    // ---- Token ----

    @Test
    fun tokenKedaluwarsaDiperbaruiLaluPermintaanDiulang() = runBlocking {
        u.masukSebagai()
        u.galat(401, "TOKEN_KEDALUWARSA")
        u.jawab(200, """{"tokenAkses":"akses-2","tokenRefresh":"refresh-2"}""")
        u.jawab(200, peta())

        assertTrue(u.progres.segarkan())

        assertEquals("Bearer akses-1", u.server.takeRequest().headers["Authorization"])
        val refresh = u.server.takeRequest()
        assertEquals("/auth/refresh", refresh.url.encodedPath)
        assertNull(refresh.headers["Authorization"])
        assertEquals("""{"tokenRefresh":"refresh-1"}""", refresh.body!!.utf8())
        assertEquals("Bearer akses-2", u.server.takeRequest().headers["Authorization"])
        val s = u.sesi.sesiSekarang()!!
        assertEquals("akses-2", s.tokenAkses)
        assertEquals("refresh-2", s.tokenRefresh)
    }

    @Test
    fun refreshDitolakMengakhiriSesi() = runBlocking {
        u.masukSebagai()
        u.galat(401, "TOKEN_KEDALUWARSA")
        u.galat(401, "TOKEN_TIDAK_VALID")
        assertFalse(u.progres.segarkan())
        assertNull(u.sesi.sesiSekarang())
    }

    @Test
    fun refreshGagalKarenaLuringTidakMengakhiriSesi() = runBlocking {
        u.masukSebagai()
        u.galat(401, "TOKEN_KEDALUWARSA")
        u.jawab(503, "")
        assertFalse(u.progres.segarkan())
        assertEquals("akses-1", u.sesi.sesiSekarang()?.tokenAkses)
    }

    // ---- Peta dan antrean hasil ----

    @Test
    fun petaDariServerMenjadiKatalogDanStatus() = runBlocking {
        u.masukSebagai()
        u.jawab(200, peta(l01 = "SELESAI", l02 = "TERBUKA"))
        assertTrue(u.progres.segarkan())

        assertEquals(listOf("L01", "L02", "L05"), u.katalog.level().map { it.id })
        assertFalse("tersedia mengikuti server", u.katalog.level().first { it.id == "L05" }.tersedia)
        assertEquals(
            mapOf("L01" to StatusLevel.SELESAI, "L02" to StatusLevel.TERBUKA, "L05" to StatusLevel.TERKUNCI),
            u.progres.status.first(),
        )
    }

    @Test
    fun petaPenggunaLainTidakDipakai() = runBlocking {
        u.masukSebagai()
        u.jawab(200, peta(l01 = "SELESAI", l02 = "TERBUKA"))
        u.progres.segarkan()
        u.masukSebagai(id = "pengguna-2")
        assertEquals(20, u.katalog.level().size)
        assertEquals(emptyMap<String, StatusLevel>(), u.progres.status.first())
    }

    @Test
    fun levelSelesaiLangsungTerbukaWalauBelumTerkirim() = runBlocking {
        u.masukSebagai()
        u.jawab(200, peta())
        u.progres.segarkan()
        selesaikanL01()

        assertEquals(1, u.jumlahJadwal)
        val status = u.progres.status.first()
        assertEquals(StatusLevel.SELESAI, status["L01"])
        assertEquals(StatusLevel.TERBUKA, status["L02"])
        assertEquals("L01", u.progres.levelBaruSelesai.value)
    }

    @Test
    fun antreanTerkirimDenganIdKlienTetapDanPetaIkutBerubah() = runBlocking {
        u.masukSebagai()
        u.jawab(200, peta())
        u.progres.segarkan()
        u.server.takeRequest()
        selesaikanL01()
        val item = u.db.antreanHasilDao().milik(PENGGUNA).single()

        // Gagal sementara: item tetap di antrean.
        u.jawab(503, "")
        assertEquals(HasilPengiriman.ULANGI, u.pengirim.kirimSemua())
        val kirimPertama = u.server.takeRequest().body!!.utf8()

        u.jawab(200, """{"levelId":"L01","status":"SELESAI","levelBerikutnya":{"id":"L02","status":"TERBUKA"},"duplikat":false}""")
        assertEquals(HasilPengiriman.SELESAI, u.pengirim.kirimSemua())
        val req = u.server.takeRequest()
        assertEquals("/level/L01/hasil", req.url.encodedPath)
        assertEquals("Bearer akses-1", req.headers["Authorization"])
        val body = req.body!!.utf8()
        assertEquals("body sama persis saat dikirim ulang (idempoten)", kirimPertama, body)

        val kiriman = u.json.decodeFromString<KirimHasilDto>(body)
        assertEquals(item.idKlien, kiriman.idKlien)
        assertTrue(kiriman.selesai)
        assertEquals(listOf("SALAH", "BENAR"), kiriman.percobaan.map { it.hasil })
        assertEquals("1970-01-01T00:00:01.000Z", kiriman.percobaan[0].waktu)
        assertEquals(1, kiriman.percobaan[1].petunjukDipakai)

        assertTrue(u.db.antreanHasilDao().milik(PENGGUNA).isEmpty())
        val status = u.progres.status.first()
        assertEquals("peta tersimpan memakai status dari respons", StatusLevel.SELESAI, status["L01"])
        assertEquals(StatusLevel.TERBUKA, status["L02"])
    }

    @Test
    fun hasilYangDitolakPermanenDibuangAgarAntreanTidakMacet() = runBlocking {
        u.masukSebagai()
        selesaikanL01()
        u.galat(422, "HASIL_TIDAK_SAH")
        assertEquals(HasilPengiriman.SELESAI, u.pengirim.kirimSemua())
        assertTrue(u.db.antreanHasilDao().milik(PENGGUNA).isEmpty())
    }

    @Test
    fun tanpaSesiPengirimanBerhenti() = runBlocking {
        assertEquals(HasilPengiriman.BERHENTI, u.pengirim.kirimSemua())
    }

    // ---- Level dan jejak ----

    @Test
    fun levelDisinkronkanKeRoomDenganETag() = runBlocking {
        u.masukSebagai()
        u.jawab(200, DataUji.teksSpecServer("L02"))
        u.jawab(200, DataUji.teksJejak("L02"), "ETag" to "\"abc123\"")
        u.level.sinkronkan("L02")
        u.server.takeRequest()
        assertNull(u.server.takeRequest().headers["If-None-Match"])
        assertEquals("\"abc123\"", u.db.levelDao().versiJejak("L02"))
        assertEquals(DataUji.teksJejak("L02"), JejakTerkemas.buka(u.db.levelDao().jejak("L02")!!.isi))

        // Kedua kali: jejak tidak berubah (304), cache tetap.
        u.jawab(200, DataUji.teksSpecServer("L02"))
        u.jawab(304)
        u.level.sinkronkan("L02")
        u.server.takeRequest()
        assertEquals("\"abc123\"", u.server.takeRequest().headers["If-None-Match"])
        assertEquals(DataUji.level("L02"), u.level.level("L02"))
        assertEquals(DataUji.jejak("L02"), u.level.jejak("L02"))
    }

    /** Jejak terbesar (L15, 3,7 MB) harus muat di CursorWindow SQLite Android (2 MB) setelah dikemas. */
    @Test
    fun jejakTerbesarDikemasDiBawahBatasCursorWindow() = runBlocking {
        val teks = DataUji.teksJejak("L15")
        val kemasan = JejakTerkemas.kemas(teks)
        assertTrue("kemasan ${kemasan.length} karakter", kemasan.length < 1_000_000)
        assertEquals(teks, JejakTerkemas.buka(kemasan))

        u.db.levelDao().simpanJejak(JejakCache("L15", kemasan, "\"v1\""))
        assertEquals(DataUji.jejak("L15"), u.level.jejak("L15"))
    }

    /** Cache lama tanpa kemasan tetap terbaca. */
    @Test
    fun jejakCacheLamaTanpaKemasanTetapTerbaca() = runBlocking {
        u.db.levelDao().simpanJejak(JejakCache("L02", DataUji.teksJejak("L02"), "\"lama\""))
        assertEquals(DataUji.jejak("L02"), u.level.jejak("L02"))
    }

    @Test
    fun jejakGagalDiunduhSpesifikasiTidakDisimpan() = runBlocking {
        u.masukSebagai()
        u.jawab(200, DataUji.teksSpecServer("L01"))
        u.jawab(500, "")
        assertTrue(runCatching { u.level.sinkronkan("L01") }.isFailure)
        assertNull(u.db.levelDao().level("L01"))
    }

    @Test
    fun tanpaCacheLevelDibacaDariAssets() = runBlocking {
        assertEquals(DataUji.level("L01"), u.level.level("L01"))
        assertEquals(DataUji.jejak("L01"), u.level.jejak("L01"))
        assertEquals(0, u.server.requestCount)
    }

    /** L01: satu percobaan salah lalu benar (petunjuk 1 dibuka). */
    private suspend fun selesaikanL01() {
        u.progres.mulaiLevel("L01")
        u.progres.catatPercobaan("L01", Percobaan("L01-P1", "b2:0|b1:0", Hasil.SALAH, 0, 0, 1_000))
        u.progres.catatPercobaan("L01", Percobaan("L01-P1", "b1:0|b2:0", Hasil.BENAR, 1, 1, 2_000))
        u.progres.selesaikanLevel("L01")
    }
}
