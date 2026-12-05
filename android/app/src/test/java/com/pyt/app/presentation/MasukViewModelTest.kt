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
import com.pyt.app.presentation.masuk.ModeMasuk
import com.pyt.app.presentation.masuk.ReaksiPyt
import com.pyt.app.presentation.masuk.TujuanMasuk
import com.pyt.app.domain.usecase.GalatUlangiSandi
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
        vm.kirim()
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
        vm.kirim()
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
        vm.kirim()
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

    @Test
    fun masukBerhasilMembuatPytGembira() = runTest(dispatcher) {
        val vm = vm()
        vm.ubahEmail("pyt@contoh.id")
        vm.ubahSandi("rahasia123")
        vm.kirim()
        advanceUntilIdle()
        assertEquals(ReaksiPyt.SUKSES, vm.state.value.reaksi)
    }

    @Test
    fun gagalMembuatPytSedihLaluKembaliNetral() = runTest(dispatcher) {
        auth.hasilMasuk = HasilMasuk.Gagal(GalatMasuk.AKUN_TIDAK_ADA)
        val vm = vm()
        vm.ubahEmail("baru@contoh.id")
        vm.ubahSandi("rahasia123")
        vm.kirim()
        advanceUntilIdle()
        val s = vm.state.value
        assertEquals(GalatMasuk.AKUN_TIDAK_ADA, s.galatMasuk)
        assertEquals(ReaksiPyt.GAGAL, s.reaksi)
        vm.reaksiSelesai(s.nomorReaksi - 1)
        assertEquals("nomor lama tidak menghapus reaksi baru", ReaksiPyt.GAGAL, vm.state.value.reaksi)
        vm.reaksiSelesai(s.nomorReaksi)
        assertEquals(ReaksiPyt.NETRAL, vm.state.value.reaksi)
    }

    @Test
    fun daftarMemeriksaUlangiSandiSebelumKeServer() = runTest(dispatcher) {
        val vm = vm()
        vm.pilihMode(ModeMasuk.DAFTAR)
        vm.ubahNama("Rizqi")
        vm.ubahEmail("rizqi@contoh.id")
        vm.ubahSandi("rahasia123")
        vm.ubahUlangiSandi("rahasia12")
        vm.kirim()
        advanceUntilIdle()
        assertEquals(GalatUlangiSandi.TIDAK_SAMA, vm.state.value.galatUlangiSandi)
        assertEquals(ReaksiPyt.GAGAL, vm.state.value.reaksi)
        assertEquals(emptyList<String>(), auth.panggilan)

        vm.ubahUlangiSandi("rahasia123")
        vm.kirim()
        advanceUntilIdle()
        assertEquals(listOf("daftar:Rizqi:rizqi@contoh.id"), auth.panggilan)
        assertEquals(TujuanMasuk.CERITA, vm.state.value.tujuan)
    }

    @Test
    fun lupaSandiDuaLangkah() = runTest(dispatcher) {
        val vm = vm()
        vm.ubahEmail("pyt@contoh.id")
        vm.pilihMode(ModeMasuk.LUPA_EMAIL)
        assertEquals("email tetap terisi saat pindah kartu", "pyt@contoh.id", vm.state.value.email)
        vm.kirim()
        advanceUntilIdle()
        assertEquals(ModeMasuk.LUPA_KODE, vm.state.value.mode)
        assertEquals(listOf("lupa:pyt@contoh.id"), auth.panggilan)

        vm.ubahKode("12a34-56789")
        assertEquals("hanya angka, paling banyak 6", "123456", vm.state.value.kode)
        vm.ubahSandi("sandibaru1")
        vm.ubahUlangiSandi("sandibaru1")
        vm.kirim()
        advanceUntilIdle()
        assertEquals("atur:pyt@contoh.id:123456", auth.panggilan.last())
        assertEquals(TujuanMasuk.CERITA, vm.state.value.tujuan)
    }

    @Test
    fun lupaSandiGagalTetapDiLangkahEmail() = runTest(dispatcher) {
        auth.galatLupaSandi = GalatMasuk.LUPA_SANDI_BELUM_SIAP
        val vm = vm()
        vm.pilihMode(ModeMasuk.LUPA_EMAIL)
        vm.ubahEmail("pyt@contoh.id")
        vm.kirim()
        advanceUntilIdle()
        assertEquals(ModeMasuk.LUPA_EMAIL, vm.state.value.mode)
        assertEquals(GalatMasuk.LUPA_SANDI_BELUM_SIAP, vm.state.value.galatMasuk)
    }
}
