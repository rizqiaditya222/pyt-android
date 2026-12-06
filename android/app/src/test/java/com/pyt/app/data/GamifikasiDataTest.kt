package com.pyt.app.data

import com.pyt.app.domain.model.GalatPeti
import com.pyt.app.domain.model.HasilPeti
import com.pyt.app.domain.model.HasilBukaPeti
import android.app.Application
import com.pyt.app.data.JaringanUji.Companion.PENGGUNA
import com.pyt.app.data.kirim.HasilPengiriman
import com.pyt.app.domain.model.BagianTutorial
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.LencanaBaru
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.Streak
import com.pyt.app.domain.model.TargetHarian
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
import java.time.LocalDate

/** Profil, lencana, target, dan XP resmi (M11) terhadap server palsu, dengan cache Room. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class GamifikasiDataTest {

    private val u = JaringanUji()

    @After
    fun tutup() = u.close()

    private val profilJson = """
        {"email":"pyt@contoh.id","bergabung":"2026-11-02T03:00:00.000Z","totalXp":340,
         "streak":{"sekarang":7,"terbaik":12},"targetHarian":{"target":50,"xpHariIni":30,"tercapai":false},
         "zonaWaktu":"Asia/Jakarta","levelSelesai":4,"akurasi":78,
         "xp7Hari":[{"tanggal":"2026-12-03","xp":30}],
         "penguasaan":[{"bab":1,"konsep":"x=","persen":88},{"bab":2,"konsep":"if","persen":null}],
         "fieldBaru":true}
    """.trimIndent()

    private val lencanaJson = """
        {"lencana":[{"kode":"baru_menetas","nama":"Baru Menetas","syarat":"Selesaikan Level 1","terbuka":true,"progres":{"nilai":1,"target":1}},
                    {"kode":"streak7","nama":"Api Kecil","syarat":"Streak 7 hari","terbuka":false,"progres":{"nilai":5,"target":7}}]}
    """.trimIndent()

    @Test
    fun segarkanMenyimpanProfilDanLencanaKeCache() = runBlocking {
        u.masukSebagai()
        u.jawab(200, profilJson)
        u.jawab(200, lencanaJson)
        assertTrue(u.gamifikasi.segarkan())
        assertEquals("/profil", u.server.takeRequest().url.encodedPath)
        assertEquals("/lencana", u.server.takeRequest().url.encodedPath)

        val p = u.gamifikasi.profil.first()!!
        assertEquals(340, p.totalXp)
        assertEquals(Streak(7, 12), p.streak)
        assertEquals(TargetHarian(50, 30, false), p.targetHarian)
        assertEquals(LocalDate.of(2026, 11, 2), p.bergabung)
        assertEquals(LocalDate.of(2026, 12, 3), p.xp7Hari.single().tanggal)
        assertNull(p.penguasaan[1].persen)
        val l = u.gamifikasi.lencana.first()
        assertEquals(listOf("baru_menetas", "streak7"), l.map { it.kode })
        assertEquals(5, l[1].progres.nilai)

        // Luring: cache tetap terbaca.
        u.jawab(503, "")
        assertFalse(u.gamifikasi.segarkan())
        assertEquals(340, u.gamifikasi.profil.first()!!.totalXp)
    }

    @Test
    fun cachePenggunaLainTidakTampil() = runBlocking {
        u.masukSebagai()
        u.jawab(200, profilJson)
        u.jawab(200, lencanaJson)
        u.gamifikasi.segarkan()
        u.masukSebagai(id = "pengguna-2")
        assertNull(u.gamifikasi.profil.first())
        assertTrue(u.gamifikasi.lencana.first().isEmpty())
    }

    @Test
    fun keluarMenghapusCache() = runBlocking {
        u.masukSebagai()
        u.jawab(200, profilJson)
        u.jawab(200, lencanaJson)
        u.gamifikasi.segarkan()
        u.server.takeRequest(); u.server.takeRequest()
        u.jawab(204)
        u.auth.keluar()
        u.masukSebagai()
        assertNull(u.gamifikasi.profil.first())
    }

    @Test
    fun targetYangGagalTerkirimDicobaLagiSaatSegarkan() = runBlocking {
        u.masukSebagai()
        u.jawab(503, "")
        assertFalse(u.gamifikasi.aturTarget(30))
        assertEquals("/profil/target", u.server.takeRequest().url.encodedPath)

        u.jawab(200, """{"targetHarian":30}""")
        u.jawab(200, profilJson)
        u.jawab(200, lencanaJson)
        assertTrue(u.gamifikasi.segarkan())
        val req = u.server.takeRequest()
        assertEquals("PUT", req.method)
        assertEquals("""{"targetHarian":30}""", req.body!!.utf8())
        assertNull(u.pengaturan.targetTertunda())

        // Sudah terkirim: segarkan berikutnya tidak mengirim target lagi.
        u.server.takeRequest(); u.server.takeRequest()
        u.jawab(200, profilJson)
        u.jawab(200, lencanaJson)
        u.gamifikasi.segarkan()
        assertEquals("/profil", u.server.takeRequest().url.encodedPath)
    }

    @Test
    fun fotoProfilTerkirimKeServerDanTerbacaDariProfil() = runBlocking {
        u.masukSebagai()
        // Gagal: foto disimpan sebagai tertunda dan sudah berlaku di layar.
        u.jawab(503, "")
        assertFalse(u.gamifikasi.aturFoto(FotoProfil.MIRA))
        assertEquals("/profil/foto", u.server.takeRequest().url.encodedPath)
        assertEquals(FotoProfil.MIRA, u.gamifikasi.fotoTertunda.first())

        u.jawab(200, """{"fotoProfil":"mira"}""")
        u.jawab(200, profilJson.replace("\"fieldBaru\":true", "\"fotoProfil\":\"mira\""))
        u.jawab(200, lencanaJson)
        assertTrue(u.gamifikasi.segarkan())
        val req = u.server.takeRequest()
        assertEquals("PUT", req.method)
        assertEquals("""{"fotoProfil":"mira"}""", req.body!!.utf8())
        assertNull(u.gamifikasi.fotoTertunda.first())
        assertEquals(FotoProfil.MIRA, u.gamifikasi.profil.first()!!.fotoProfil)
    }

    @Test
    fun tutorialDitandaiPerAkunDanDikirimUlangSaatLuring() = runBlocking {
        u.masukSebagai()
        assertNull("profil belum termuat", u.gamifikasi.tutorialDilihat.first())
        // Server lama tanpa tutorialDilihat: dianggap semua sudah dilihat.
        u.jawab(200, profilJson)
        u.jawab(200, lencanaJson)
        u.gamifikasi.segarkan()
        u.server.takeRequest(); u.server.takeRequest()
        assertEquals(BagianTutorial.entries.toSet(), u.gamifikasi.tutorialDilihat.first())

        u.jawab(200, profilJson.replace("\"fieldBaru\":true", "\"tutorialDilihat\":[]"))
        u.jawab(200, lencanaJson)
        u.gamifikasi.segarkan()
        u.server.takeRequest(); u.server.takeRequest()
        assertEquals(emptySet<BagianTutorial>(), u.gamifikasi.tutorialDilihat.first())

        // Gagal terkirim: tetap berlaku di perangkat ini.
        u.jawab(503, "")
        assertFalse(u.gamifikasi.tandaiTutorial(BagianTutorial.BERANDA))
        assertEquals("/profil/tutorial", u.server.takeRequest().url.encodedPath)
        assertEquals(setOf(BagianTutorial.BERANDA), u.gamifikasi.tutorialDilihat.first())

        u.jawab(200, """{"tutorialDilihat":["beranda"]}""")
        u.jawab(200, profilJson.replace("\"fieldBaru\":true", "\"tutorialDilihat\":[\"beranda\"]"))
        u.jawab(200, lencanaJson)
        assertTrue(u.gamifikasi.segarkan())
        val req = u.server.takeRequest()
        assertEquals("PUT", req.method)
        assertEquals("""{"bagian":"beranda"}""", req.body!!.utf8())
        assertEquals(setOf(BagianTutorial.BERANDA), u.gamifikasi.tutorialDilihat.first())
        u.server.takeRequest(); u.server.takeRequest()

        // Sudah terkirim: segarkan berikutnya langsung ke /profil.
        u.jawab(200, profilJson.replace("\"fieldBaru\":true", "\"tutorialDilihat\":[\"beranda\"]"))
        u.jawab(200, lencanaJson)
        u.gamifikasi.segarkan()
        assertEquals("/profil", u.server.takeRequest().url.encodedPath)

        // Lihat tutorial lagi (Pengaturan): tampil lagi di perangkat ini.
        u.gamifikasi.ulangiTutorial()
        assertEquals(emptySet<BagianTutorial>(), u.gamifikasi.tutorialDilihat.first())
    }

    @Test
    fun bukaPetiMengklaimBonusLaluMenyegarkanProfil() = runBlocking {
        u.masukSebagai()
        u.jawab(409, """{"galat":{"kode":"PETI_BELUM_PENUH","pesan":"x"}}""")
        assertEquals(HasilBukaPeti.Gagal(GalatPeti.BELUM_PENUH), u.gamifikasi.bukaPeti())
        val gagal = u.server.takeRequest()
        assertEquals("POST", gagal.method)
        assertEquals("/profil/peti", gagal.url.encodedPath)

        u.jawab(200, """{"baru":true,"bonus":10,"apelDidapat":1,"poin":35,"apel":3,"poinApel":5,
            "targetHarian":{"target":20,"xpHariIni":25,"tercapai":true,"petiDibuka":true}}""")
        u.jawab(200, profilJson.replace("\"tercapai\":false}", "\"tercapai\":true,\"petiDibuka\":true}"))
        u.jawab(200, lencanaJson)
        assertEquals(HasilBukaPeti.Berhasil(HasilPeti(true, 10, 1, 3, 5)), u.gamifikasi.bukaPeti())
        assertTrue(u.gamifikasi.profil.first()!!.targetHarian.petiDibuka)

        u.jawab(503, "")
        assertEquals(HasilBukaPeti.Gagal(GalatPeti.LAINNYA), u.gamifikasi.bukaPeti())
    }

    @Test
    fun xpResmiDariResponsHasilTersimpanPerKiriman() = runBlocking {
        u.masukSebagai()
        u.progres.mulaiLevel("L01")
        u.progres.catatPercobaan("L01", Percobaan("L01-P1", "b1:0|b2:0", Hasil.BENAR, 0, 0, 1_000))
        u.progres.selesaikanLevel("L01")
        val idKlien = u.progres.idKirimanTerakhir("L01")!!
        assertEquals(u.db.antreanHasilDao().milik(PENGGUNA).single().idKlien, idKlien)
        assertNull(u.gamifikasi.hasilXp(idKlien).first())

        u.jawab(
            200,
            """{"levelId":"L01","status":"SELESAI","duplikat":false,"xpDidapat":25,
               "rincianXp":[{"sumber":"MISI","jumlah":10},{"sumber":"TARGET_HARIAN","jumlah":10}],
               "streak":{"sekarang":1,"terbaik":1},"targetHarian":{"target":20,"xpHariIni":25,"tercapai":true},
               "targetTercapai":true,"lencanaBaru":[{"kode":"baru_menetas","nama":"Baru Menetas"}]}""",
        )
        assertEquals(HasilPengiriman.SELESAI, u.pengirim.kirimSemua())

        val xp = u.gamifikasi.hasilXp(idKlien).first()!!
        assertEquals(25, xp.xpDidapat)
        assertTrue(xp.targetTercapai)
        assertEquals(listOf(LencanaBaru("baru_menetas", "Baru Menetas")), xp.lencanaBaru)
        assertEquals(2, xp.rincian.size)
    }

    @Test
    fun serverLamaTanpaXpTetapNull() = runBlocking {
        u.masukSebagai()
        u.progres.mulaiLevel("L01")
        u.progres.selesaikanLevel("L01")
        val idKlien = u.progres.idKirimanTerakhir("L01")!!
        u.jawab(200, """{"levelId":"L01","status":"SELESAI","duplikat":false}""")
        u.pengirim.kirimSemua()
        assertNull(u.gamifikasi.hasilXp(idKlien).first())
    }
}
