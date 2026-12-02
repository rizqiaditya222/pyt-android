package com.pyt.app.presentation

import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.repository.GalatMasuk
import com.pyt.app.domain.repository.HasilMasuk
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.usecase.GalatSandi
import com.pyt.app.domain.usecase.SinkronkanData
import com.pyt.app.domain.usecase.ValidasiMasuk
import com.pyt.app.fixture.AuthPalsu
import com.pyt.app.fixture.DataUji
import com.pyt.app.fixture.ProgresMemoriRepository
import com.pyt.app.fixture.SesiPalsu
import com.pyt.app.presentation.masuk.MasukViewModel
import com.pyt.app.presentation.masuk.TujuanMasuk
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MasukViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val auth = AuthPalsu()
    private val sesi = SesiPalsu(masuk = false)
    private val disinkron = mutableListOf<String>()

    private val katalog = object : KatalogRepository {
        override suspend fun bab() = listOf(Bab(1, "Bukit Sarang", "Variabel"))
        override suspend fun level() = listOf(InfoLevel("L01", 1, 1, "Menetas", true), InfoLevel("L03", 1, 3, "Salam", false))
    }
    private val level = object : LevelRepository {
        override suspend fun level(id: String): Level = DataUji.level(id)
        override suspend fun jejak(id: String): JejakLevel = DataUji.jejak(id)
        override suspend fun sinkronkan(id: String) {
            disinkron += id
        }
    }

    private fun vm() = MasukViewModel(auth, sesi, ValidasiMasuk(), SinkronkanData(ProgresMemoriRepository(katalog), katalog, level))

    @Before
    fun siapkan() = Dispatchers.setMain(dispatcher)

    @After
    fun bersihkan() = Dispatchers.resetMain()

    @Test
    fun akunBaruKeCeritaSetelahLevelTersediaDisinkronkan() = runTest(dispatcher) {
        val vm = vm()
        vm.ubahEmail("pyt@contoh.id")
        vm.ubahSandi("rahasia123")
        vm.masukEmail()
        advanceUntilIdle()
        assertEquals(TujuanMasuk.CERITA, vm.state.value.tujuan)
        assertEquals(listOf("L01"), disinkron)
        assertFalse(vm.state.value.sedangMasuk)
        assertEquals("sandi tidak disimpan setelah masuk", "", vm.state.value.sandi)
    }

    @Test
    fun ceritaSudahDilihatKePeta() = runTest(dispatcher) {
        sesi.ceritaDilihat.value = true
        val vm = vm()
        vm.masukGoogle("id-token")
        advanceUntilIdle()
        assertEquals(TujuanMasuk.PETA, vm.state.value.tujuan)
    }

    @Test
    fun galatServerTampilDanTidakBerpindahLayar() = runTest(dispatcher) {
        auth.hasilMasuk = HasilMasuk.Gagal(GalatMasuk.SANDI_SALAH)
        val vm = vm()
        vm.ubahEmail("pyt@contoh.id")
        vm.ubahSandi("rahasia123")
        vm.masukEmail()
        advanceUntilIdle()
        assertEquals(GalatMasuk.SANDI_SALAH, vm.state.value.galatMasuk)
        assertNull(vm.state.value.tujuan)
        vm.ubahSandi("rahasia1234")
        assertNull("galat hilang saat isian diubah", vm.state.value.galatMasuk)
    }

    @Test
    fun validasiLokalTidakMemanggilServer() = runTest(dispatcher) {
        auth.hasilMasuk = HasilMasuk.Gagal(GalatMasuk.LAINNYA)
        val vm = vm()
        vm.ubahEmail("pyt@contoh.id")
        vm.ubahSandi("pendek")
        vm.masukEmail()
        advanceUntilIdle()
        assertEquals(GalatSandi.TERLALU_PENDEK, vm.state.value.galatSandi)
        assertNull(vm.state.value.galatMasuk)
    }

    @Test
    fun googleBelumSiapDitampilkan() = runTest(dispatcher) {
        val vm = vm()
        vm.googleGagal(GalatMasuk.GOOGLE_BELUM_SIAP)
        assertEquals(GalatMasuk.GOOGLE_BELUM_SIAP, vm.state.value.galatMasuk)
    }
}
