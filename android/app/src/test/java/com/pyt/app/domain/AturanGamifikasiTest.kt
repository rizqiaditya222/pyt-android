package com.pyt.app.domain

import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.Lencana
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.model.PilihanTarget
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.model.ProgresLencana
import com.pyt.app.domain.model.Streak
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.domain.model.XpHari
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

class AturanGamifikasiTest {

    private val kamis = LocalDate.of(2026, 12, 3)

    private fun profil(diperbarui: LocalDate, xpHariIni: Int, streak: Int = 4, target: Int = 20) = Profil(
        email = "a@b.c", bergabung = null, totalXp = 100, streak = Streak(streak, 6),
        targetHarian = TargetHarian(target, xpHariIni, xpHariIni >= target), levelSelesai = 2, akurasi = 80,
        xp7Hari = emptyList(), penguasaan = emptyList(), diperbarui = diperbarui,
    )

    @Test
    fun namaTampilanDariHurufDepanEmail() {
        assertEquals("Rizqi", AturanGamifikasi.namaTampilan("rizqi.a22@contoh.id"))
        assertEquals("Pyt", AturanGamifikasi.namaTampilan("Pyt@contoh.id"))
        assertEquals("22ab", AturanGamifikasi.namaTampilan("22ab@contoh.id"))
    }

    @Test
    fun targetDariHariLainDianggapBelumAdaXp() {
        assertEquals(TargetHarian(20, 25, true), AturanGamifikasi.targetHariIni(profil(kamis, 25), kamis))
        assertEquals(TargetHarian(20, 0, false), AturanGamifikasi.targetHariIni(profil(kamis.minusDays(1), 25), kamis))
    }

    @Test
    fun streakProfilLamaTetapBenar() {
        // Profil hari ini: apa adanya.
        assertEquals(4, AturanGamifikasi.streakHariIni(profil(kamis, 0), kamis))
        // Profil kemarin dengan XP kemarin: streak masih bisa dilanjutkan hari ini.
        assertEquals(4, AturanGamifikasi.streakHariIni(profil(kamis.minusDays(1), 5), kamis))
        // Profil kemarin tanpa XP kemarin: streak dihitung sampai lusa, sudah putus.
        assertEquals(0, AturanGamifikasi.streakHariIni(profil(kamis.minusDays(1), 0), kamis))
        assertEquals(0, AturanGamifikasi.streakHariIni(profil(kamis.minusDays(3), 30), kamis))
    }

    @Test
    fun grafikSeninSampaiMingguDenganHariDepanKosong() {
        val minggu = AturanGamifikasi.xpMingguIni(
            listOf(XpHari(kamis.minusDays(6), 99), XpHari(kamis.minusDays(3), 20), XpHari(kamis, 15)), kamis,
        )
        assertEquals(LocalDate.of(2026, 11, 30), minggu.first().first) // Senin
        assertEquals(listOf(20, 0, 0, 15, null, null, null), minggu.map { it.second })
    }

    @Test
    fun barisStreakTujuhHariBerakhirHariIni() {
        val baris = AturanGamifikasi.hariStreak(3, kamis)
        assertEquals(7, baris.size)
        assertEquals(kamis, baris.last().first)
        assertEquals(listOf(false, false, false, false, true, true, true), baris.map { it.second })
        assertTrue(AturanGamifikasi.hariStreak(10, kamis).all { it.second })
    }

    @Test
    fun pengingatHanyaBilaAktifDanTargetBelumTercapai() {
        val aktif = Pengaturan(pengingatAktif = true)
        assertFalse(AturanGamifikasi.perluPengingat(Pengaturan(pengingatAktif = false), null, kamis))
        assertTrue(AturanGamifikasi.perluPengingat(aktif, null, kamis))
        assertTrue(AturanGamifikasi.perluPengingat(aktif, profil(kamis, 10), kamis))
        assertFalse(AturanGamifikasi.perluPengingat(aktif, profil(kamis, 20), kamis))
        // Target tercapai kemarin tidak berlaku hari ini.
        assertTrue(AturanGamifikasi.perluPengingat(aktif, profil(kamis.minusDays(1), 20), kamis))
    }

    @Test
    fun segmenMisiHarian() {
        assertEquals(3, AturanGamifikasi.segmenTarget(TargetHarian(50, 30, false)))
        assertEquals(0, AturanGamifikasi.segmenTarget(TargetHarian(20, 3, false)))
        assertEquals(5, AturanGamifikasi.segmenTarget(TargetHarian(20, 80, true)))
    }

    @Test
    fun hampirTerbukaMemilihProgresRelatifTerbesar() {
        fun l(kode: String, terbuka: Boolean, n: Int, t: Int) = Lencana(kode, kode, "-", terbuka, ProgresLencana(n, t))
        val daftar = listOf(l("a", true, 1, 1), l("b", false, 5, 7), l("c", false, 2, 3), l("d", false, 0, 1))
        assertEquals("b", AturanGamifikasi.hampirTerbuka(daftar)?.kode)
        assertNull(AturanGamifikasi.hampirTerbuka(listOf(l("d", false, 0, 1))))
    }

    @Test
    fun jedaPengingatKeJamBerikutnya() {
        val pagi = LocalDateTime.of(2026, 12, 3, 8, 30)
        assertEquals(Duration.ofMinutes(10 * 60 + 30), AturanGamifikasi.jedaPengingat(pagi, 19 * 60))
        val malam = LocalDateTime.of(2026, 12, 3, 19, 0)
        assertEquals(Duration.ofDays(1), AturanGamifikasi.jedaPengingat(malam, 19 * 60))
    }

    @Test
    fun pilihanTargetDariXp() {
        assertEquals(PilihanTarget.INTENS, PilihanTarget.dariXp(50))
        assertEquals(PilihanTarget.BAWAAN, PilihanTarget.dariXp(25))
    }

    @Test
    fun namaDepanDariKataPertama() {
        assertEquals("Rizqi", AturanGamifikasi.namaDepan("Rizqi Aditya Pratama"))
        assertEquals("Rizqi", AturanGamifikasi.namaDepan("  Rizqi   Aditya "))
        assertEquals("Pyt", AturanGamifikasi.namaDepan("Pyt"))
        assertEquals("", AturanGamifikasi.namaDepan("   "))
    }
}
