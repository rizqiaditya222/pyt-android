package com.pyt.app.presentation

import com.pyt.app.domain.model.GalatMakan
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.model.Streak
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.fixture.GamifikasiPalsu
import com.pyt.app.presentation.beranda.BeriMakanViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/** Layar Beri Makan (2026-12-05): apel menjadi XP. */
@OptIn(ExperimentalCoroutinesApi::class)
class BeriMakanViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private fun profil(apel: Int, xp: Int = 0) = Profil(
        email = "a@contoh.id", bergabung = null, totalXp = xp, streak = Streak(1, 1),
        targetHarian = TargetHarian(20, 0, false), levelSelesai = 1, akurasi = null,
        xp7Hari = emptyList(), penguasaan = emptyList(), diperbarui = LocalDate.of(2026, 12, 5),
        apel = apel, poinApel = 4,
    )

    @Before fun siapkan() = Dispatchers.setMain(dispatcher)
    @After fun bersihkan() = Dispatchers.resetMain()

    @Test
    fun `apel dimakan menambah 10 XP dan memicu lompat`() = runTest(dispatcher) {
        val g = GamifikasiPalsu(profil(apel = 2, xp = 30))
        val vm = BeriMakanViewModel(g)
        advanceUntilIdle()
        assertEquals(2, vm.state.value.apel)
        assertEquals(4, vm.state.value.poinApel)

        assertTrue(vm.makan())
        assertEquals(1, vm.state.value.apel) // langsung berkurang di layar
        advanceUntilIdle()
        val s = vm.state.value
        assertEquals(1, s.apel)
        assertEquals(40, s.totalXp)
        assertEquals(1, s.nomorMakan)
        assertEquals(10, s.xpTerakhir)
        assertEquals(1, g.makanDikirim.size)
    }

    @Test
    fun `tanpa apel tidak ada yang dikirim`() = runTest(dispatcher) {
        val g = GamifikasiPalsu(profil(apel = 0))
        val vm = BeriMakanViewModel(g)
        advanceUntilIdle()
        assertFalse(vm.makan())
        assertTrue(g.makanDikirim.isEmpty())
    }

    @Test
    fun `gagal koneksi mengembalikan apel dan mencoba ulang dengan idKlien yang sama`() = runTest(dispatcher) {
        val g = GamifikasiPalsu(profil(apel = 1))
        g.galatMakan = GalatMakan.TANPA_KONEKSI
        val vm = BeriMakanViewModel(g)
        advanceUntilIdle()
        vm.makan()
        advanceUntilIdle()
        assertEquals(1, vm.state.value.apel)
        assertEquals(GalatMakan.TANPA_KONEKSI, vm.state.value.galat)

        g.galatMakan = null
        vm.makan()
        advanceUntilIdle()
        assertEquals(2, g.makanDikirim.size)
        assertEquals(g.makanDikirim[0], g.makanDikirim[1])
        assertEquals(0, vm.state.value.apel)
        assertEquals(10, vm.state.value.totalXp)
    }

    @Test
    fun `apel kurang dari server mengosongkan apel`() = runTest(dispatcher) {
        val g = GamifikasiPalsu(profil(apel = 1))
        g.galatMakan = GalatMakan.APEL_KURANG
        val vm = BeriMakanViewModel(g)
        advanceUntilIdle()
        vm.makan()
        advanceUntilIdle()
        assertEquals(0, vm.state.value.apel)
        assertEquals(GalatMakan.APEL_KURANG, vm.state.value.galat)
    }
}
