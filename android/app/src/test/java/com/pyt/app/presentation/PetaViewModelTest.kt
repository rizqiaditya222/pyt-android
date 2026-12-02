package com.pyt.app.presentation

import com.pyt.app.fixture.ProgresMemoriRepository
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.usecase.SusunPeta
import com.pyt.app.fixture.AuthPalsu
import com.pyt.app.fixture.DataUji
import com.pyt.app.fixture.SesiPalsu
import com.pyt.app.domain.repository.HasilKeluar
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import com.pyt.app.presentation.peta.PetaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Kartu level di peta: level aktif, atau node yang diketuk sampai progres berubah. */
@OptIn(ExperimentalCoroutinesApi::class)
class PetaViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private object LevelPalsu : LevelRepository {
        override suspend fun level(id: String): Level = DataUji.level(id)
        override suspend fun jejak(id: String): JejakLevel = DataUji.jejak(id)
        override suspend fun sinkronkan(id: String) = Unit
    }

    private object KatalogPalsu : KatalogRepository {
        override suspend fun bab() = listOf(Bab(1, "Bukit Sarang", "Variabel"))
        override suspend fun level() = listOf(
            InfoLevel("L01", 1, 1, "Menetas", true),
            InfoLevel("L02", 1, 2, "Suara Pertama", true),
            InfoLevel("L03", 1, 3, "Salam", true),
        )
    }

    private lateinit var progres: ProgresMemoriRepository
    private val auth = AuthPalsu()

    @Before
    fun siapkan() {
        Dispatchers.setMain(dispatcher)
        progres = ProgresMemoriRepository(KatalogPalsu)
    }

    @After
    fun bersihkan() = Dispatchers.resetMain()

    private fun PetaViewModel.kartu() = state.value.dipilih?.info?.id

    @Test
    fun kartuMajuKeLevelAktifSetelahLevelSelesai() = runTest(dispatcher) {
        val vm = PetaViewModel(KatalogPalsu, LevelPalsu, progres, SusunPeta(), SesiPalsu(), auth)
        advanceUntilIdle()
        assertEquals("L01", vm.kartu())

        progres.mulaiLevel("L01"); progres.selesaikanLevel("L01"); advanceUntilIdle()
        assertEquals("L02", vm.kartu())

        // Sebelumnya kartu tertahan di L02 karena pilihan otomatis disimpan seperti pilihan pemain.
        progres.mulaiLevel("L02"); progres.selesaikanLevel("L02"); advanceUntilIdle()
        assertEquals("L03", vm.kartu())
    }

    @Test
    fun nodeYangDiketukBertahanSampaiProgresBerubah() = runTest(dispatcher) {
        progres.selesaikanLevel("L01")
        val vm = PetaViewModel(KatalogPalsu, LevelPalsu, progres, SusunPeta(), SesiPalsu(), auth)
        advanceUntilIdle()
        assertEquals("L02", vm.kartu())

        vm.pilih(vm.state.value.peta!!.level.first { it.info.id == "L01" })
        progres.mulaiLevel("L01"); advanceUntilIdle()
        assertEquals("L01", vm.kartu())

        // Mengulang L01 tidak mengubah status, jadi pilihan pemain tetap.
        progres.selesaikanLevel("L01"); advanceUntilIdle()
        assertEquals("L01", vm.kartu())

        progres.selesaikanLevel("L02"); advanceUntilIdle()
        assertEquals("L03", vm.kartu())
    }

    @Test
    fun dialogAkunMenampilkanEmailDanTertutupSetelahKeluar() = runTest(dispatcher) {
        val vm = PetaViewModel(KatalogPalsu, LevelPalsu, progres, SusunPeta(), SesiPalsu(), auth)
        advanceUntilIdle()
        vm.bukaAkun()
        advanceUntilIdle()
        assertEquals("pyt@contoh.id", vm.state.value.akun?.email)
        vm.keluar()
        advanceUntilIdle()
        assertNull(vm.state.value.akun)
        assertEquals(1, auth.jumlahKeluar)
    }

    @Test
    fun keluarDitahanBilaHasilBelumTerkirim() = runTest(dispatcher) {
        auth.hasilKeluar = HasilKeluar.HASIL_BELUM_TERKIRIM
        val vm = PetaViewModel(KatalogPalsu, LevelPalsu, progres, SusunPeta(), SesiPalsu(), auth)
        advanceUntilIdle()
        vm.bukaAkun()
        vm.keluar()
        advanceUntilIdle()
        val akun = vm.state.value.akun
        assertTrue(akun!!.belumTerkirim)
        assertEquals(false, akun.sedangKeluar)
    }
}
