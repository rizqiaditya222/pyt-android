package com.pyt.app.presentation

import com.pyt.app.domain.model.HasilPeti
import com.pyt.app.domain.model.GalatPeti
import com.pyt.app.presentation.beranda.JUMLAH_LANGKAH_BERANDA
import com.pyt.app.domain.model.BagianTutorial
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.model.PilihanTarget
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.model.Streak
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.domain.repository.HasilKeluar
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.usecase.SusunPeta
import com.pyt.app.fixture.AuthPalsu
import com.pyt.app.fixture.GamifikasiPalsu
import com.pyt.app.fixture.PengaturanPalsu
import com.pyt.app.fixture.PenjadwalPalsu
import com.pyt.app.fixture.ProgresMemoriRepository
import com.pyt.app.fixture.SesiPalsu
import com.pyt.app.presentation.beranda.BerandaViewModel
import com.pyt.app.presentation.onboarding.OnboardingViewModel
import com.pyt.app.presentation.pengaturan.PengaturanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

/** Beranda, Onboarding, dan Pengaturan (M11). */
@OptIn(ExperimentalCoroutinesApi::class)
class GamifikasiViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val zona = ZoneId.of("Asia/Jakarta")
    private val kamis = LocalDate.of(2026, 12, 3)
    private val jam = Clock.fixed(kamis.atTime(10, 0).atZone(zona).toInstant(), zona)

    private object KatalogPalsu : KatalogRepository {
        override suspend fun bab() = listOf(Bab(1, "Bukit Sarang", "Variabel"))
        override suspend fun level() = listOf(
            InfoLevel("L01", 1, 1, "Menetas", true),
            InfoLevel("L02", 1, 2, "Suara Pertama", true),
        )
    }

    private val gamifikasi = GamifikasiPalsu()
    private val atur = PengaturanPalsu()
    private val penjadwal = PenjadwalPalsu()
    private val auth = AuthPalsu()

    private fun profil(diperbarui: LocalDate, target: Int = 20, xp: Int = 30) = Profil(
        email = "rizqi@contoh.id", bergabung = null, totalXp = 340, streak = Streak(7, 12),
        targetHarian = TargetHarian(target, xp, xp >= target), levelSelesai = 1, akurasi = 80,
        xp7Hari = emptyList(), penguasaan = emptyList(), diperbarui = diperbarui,
    )

    @Before
    fun siapkan() = Dispatchers.setMain(dispatcher)

    @After
    fun bersihkan() = Dispatchers.resetMain()

    // ---- Beranda ----

    @Test
    fun berandaMemakaiProfilHariIniDanLevelAktif() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis)
        val vm = BerandaViewModel(gamifikasi, atur, KatalogPalsu, ProgresMemoriRepository(KatalogPalsu), SusunPeta(), SesiPalsu(email = "rizqi.a@contoh.id"), jam)
        advanceUntilIdle()
        val s = vm.state.value
        assertEquals("Rizqi", s.nama)
        assertEquals(7, s.streak)
        assertEquals(340, s.totalXp)
        assertEquals(TargetHarian(20, 30, true), s.target)
        assertEquals("L01", s.levelAktif?.info?.id)
        assertEquals(2, s.levelBab.size)
        assertTrue("pengguna lama tanpa target melihat onboarding", s.perluOnboarding)

        vm.segarkan()
        advanceUntilIdle()
        assertEquals(1, gamifikasi.jumlahSegarkan)
    }

    @Test
    fun berandaProfilKemarinTanpaXpHariIni() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis.minusDays(1), xp = 0)
        atur.tandaiOnboardingSelesai()
        val vm = BerandaViewModel(gamifikasi, atur, KatalogPalsu, ProgresMemoriRepository(KatalogPalsu), SusunPeta(), SesiPalsu(), jam)
        advanceUntilIdle()
        assertEquals(TargetHarian(20, 0, false), vm.state.value.target)
        assertEquals("streak putus: kemarin tanpa XP", 0, vm.state.value.streak)
        assertFalse(vm.state.value.perluOnboarding)
    }

    @Test
    fun turBerandaHanyaUntukAkunYangBelumMelihat() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis)
        atur.tandaiOnboardingSelesai()
        gamifikasi.tutorialDilihat.value = null
        val vm = BerandaViewModel(gamifikasi, atur, KatalogPalsu, ProgresMemoriRepository(KatalogPalsu), SusunPeta(), SesiPalsu(), jam)
        advanceUntilIdle()
        assertNull("profil belum termuat: tur ditunda", vm.state.value.langkahTutorial)

        gamifikasi.tutorialDilihat.value = setOf(BagianTutorial.PUZZLE)
        advanceUntilIdle()
        assertEquals(0, vm.state.value.langkahTutorial)
        repeat(JUMLAH_LANGKAH_BERANDA - 1) { vm.lanjutTutorial() }
        assertEquals(JUMLAH_LANGKAH_BERANDA - 1, vm.state.value.langkahTutorial)
        assertTrue(gamifikasi.tutorialDitandai.isEmpty())
        vm.lanjutTutorial()
        advanceUntilIdle()
        assertNull(vm.state.value.langkahTutorial)
        assertEquals(listOf(BagianTutorial.BERANDA), gamifikasi.tutorialDitandai)
    }

    @Test
    fun turBerandaMenungguOnboardingDanBisaDilewati() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis)
        gamifikasi.tutorialDilihat.value = emptySet()
        val vm = BerandaViewModel(gamifikasi, atur, KatalogPalsu, ProgresMemoriRepository(KatalogPalsu), SusunPeta(), SesiPalsu(), jam)
        advanceUntilIdle()
        assertTrue(vm.state.value.perluOnboarding)
        assertNull("tidak bersamaan dengan Onboarding", vm.state.value.langkahTutorial)
        atur.tandaiOnboardingSelesai()
        advanceUntilIdle()
        assertEquals(0, vm.state.value.langkahTutorial)
        vm.lewatiTutorial()
        advanceUntilIdle()
        assertNull(vm.state.value.langkahTutorial)
        assertEquals(listOf(BagianTutorial.BERANDA), gamifikasi.tutorialDitandai)
    }

    @Test
    fun turBerandaTidakTampilBilaSudahDilihat() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis)
        atur.tandaiOnboardingSelesai()
        val vm = BerandaViewModel(gamifikasi, atur, KatalogPalsu, ProgresMemoriRepository(KatalogPalsu), SusunPeta(), SesiPalsu(), jam)
        advanceUntilIdle()
        assertNull(vm.state.value.langkahTutorial)
    }

    @Test
    fun petiDibukaSekaliSetelahTargetTercapai() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis, target = 20, xp = 15)
        atur.tandaiOnboardingSelesai()
        val vm = BerandaViewModel(gamifikasi, atur, KatalogPalsu, ProgresMemoriRepository(KatalogPalsu), SusunPeta(), SesiPalsu(), jam)
        advanceUntilIdle()
        vm.bukaPeti()
        advanceUntilIdle()
        assertEquals(GalatPeti.BELUM_PENUH, vm.state.value.galatPeti)
        assertNull(vm.state.value.hasilPeti)

        gamifikasi.profil.value = profil(kamis, target = 20, xp = 30)
        vm.tutupPeti()
        vm.bukaPeti()
        advanceUntilIdle()
        assertEquals(HasilPeti(baru = true, bonus = 10, apelDidapat = 1, apel = 1, poinApel = 0), vm.state.value.hasilPeti)
        assertNull(vm.state.value.galatPeti)
        assertEquals(true, vm.state.value.target?.petiDibuka)
        // Ketukan kedua saat hasil masih tampil tidak mengirim ulang.
        vm.bukaPeti()
        advanceUntilIdle()
        assertEquals(2, gamifikasi.jumlahBukaPeti)
        vm.tutupPeti()
        assertNull(vm.state.value.hasilPeti)
    }

    @Test
    fun berandaMemakaiTargetTertunda() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis, target = 20, xp = 30)
        gamifikasi.targetTertunda.value = 50
        val vm = BerandaViewModel(gamifikasi, atur, KatalogPalsu, ProgresMemoriRepository(KatalogPalsu), SusunPeta(), SesiPalsu(), jam)
        advanceUntilIdle()
        assertEquals(TargetHarian(50, 30, false), vm.state.value.target)
    }

    @Test
    fun pengaturanMenampilkanTargetTertunda() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis, target = 20)
        gamifikasi.targetTertunda.value = 50
        val vm = pengaturanVm()
        advanceUntilIdle()
        assertEquals(PilihanTarget.INTENS, vm.state.value.target)
        assertTrue(vm.state.value.targetTertunda)
    }

    // ---- Onboarding ----

    @Test
    fun onboardingMenyimpanTargetPengingatDanSelesai() = runTest(dispatcher) {
        val vm = OnboardingViewModel(gamifikasi, atur, penjadwal)
        vm.pilih(PilihanTarget.INTENS)
        vm.simpan(bolehNotifikasi = true)
        advanceUntilIdle()
        assertEquals(50, gamifikasi.targetNanti)
        assertTrue(atur.pengaturan.value.onboardingSelesai)
        assertTrue(atur.pengaturan.value.pengingatAktif)
        assertEquals(listOf(true to 19 * 60), penjadwal.panggilan)
        assertTrue(vm.state.value.selesai)
    }

    @Test
    fun onboardingTanpaIzinNotifikasiMematikanPengingat() = runTest(dispatcher) {
        val vm = OnboardingViewModel(gamifikasi, atur, penjadwal)
        vm.simpan(bolehNotifikasi = false)
        advanceUntilIdle()
        assertEquals(PilihanTarget.BAWAAN.xp, gamifikasi.targetNanti)
        assertFalse(atur.pengaturan.value.pengingatAktif)
        assertEquals(listOf(false to 19 * 60), penjadwal.panggilan)
    }

    // ---- Pengaturan ----

    private fun pengaturanVm() = PengaturanViewModel(atur, gamifikasi, penjadwal, auth, SesiPalsu())

    @Test
    fun pengaturanMenampilkanTargetServerDanEmail() = runTest(dispatcher) {
        gamifikasi.profil.value = profil(kamis, target = 30)
        val vm = pengaturanVm()
        advanceUntilIdle()
        assertEquals(PilihanTarget.SERIUS, vm.state.value.target)
        assertEquals("pyt@contoh.id", vm.state.value.email)
    }

    @Test
    fun gantiTargetLuringDitandaiTertunda() = runTest(dispatcher) {
        gamifikasi.berhasil = false
        val vm = pengaturanVm()
        vm.bukaPilihTarget()
        vm.pilihTarget(PilihanTarget.SANTAI)
        advanceUntilIdle()
        assertEquals(listOf(10), gamifikasi.targetDikirim)
        assertEquals(PilihanTarget.SANTAI, vm.state.value.target)
        assertFalse(vm.state.value.pilihTarget)
        assertTrue(vm.state.value.targetTertunda)
    }

    @Test
    fun pengingatDanJamMenjadwalkanUlang() = runTest(dispatcher) {
        val vm = pengaturanVm()
        vm.aturJam(20 * 60 + 30)
        advanceUntilIdle()
        vm.aturPengingat(false)
        advanceUntilIdle()
        assertEquals(listOf(true to 1230, false to 1230), penjadwal.panggilan)
        vm.aturAnimasi(false)
        vm.aturGetaran(false)
        advanceUntilIdle()
        assertEquals(Pengaturan(pengingatAktif = false, jamPengingat = 1230, animasiPyt = false, getaran = false), atur.pengaturan.value)
    }

    @Test
    fun keluarBerhasil() = runTest(dispatcher) {
        val vm = pengaturanVm()
        vm.keluar()
        advanceUntilIdle()
        assertEquals(1, auth.jumlahKeluar)
        assertFalse(vm.state.value.belumTerkirim)
    }

    @Test
    fun keluarDitahanBilaHasilBelumTerkirim() = runTest(dispatcher) {
        auth.hasilKeluar = HasilKeluar.HASIL_BELUM_TERKIRIM
        val vm = pengaturanVm()
        vm.keluar()
        advanceUntilIdle()
        assertTrue(vm.state.value.belumTerkirim)
        assertFalse(vm.state.value.sedangKeluar)
        assertNull(gamifikasi.targetNanti)
    }
}
