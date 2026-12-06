package com.pyt.app.presentation

import com.pyt.app.presentation.puzzle.JUMLAH_LANGKAH_PUZZLE
import com.pyt.app.fixture.GamifikasiPalsu
import com.pyt.app.domain.model.BagianTutorial
import androidx.lifecycle.SavedStateHandle
import com.pyt.app.fixture.ProgresMemoriRepository
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.usecase.CariJejak
import com.pyt.app.domain.usecase.HitungRingkasan
import com.pyt.app.domain.usecase.PilihUmpanBalik
import com.pyt.app.domain.usecase.SusunLangkahPeragaan
import com.pyt.app.fixture.DataUji
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.puzzle.ModePuzzle
import com.pyt.app.presentation.puzzle.NavigasiPuzzle
import com.pyt.app.presentation.puzzle.PuzzleViewModel
import com.pyt.app.presentation.component.SumberSeret
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Alur bermain lokal L01 dan L02 lewat ViewModel, dengan data asli (docs/07 M2). */
@OptIn(ExperimentalCoroutinesApi::class)
class PuzzleViewModelTest {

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
            InfoLevel("L05", 1, 3, "Salam", false),
        )
    }

    private lateinit var progres: ProgresMemoriRepository
    private val gamifikasi = GamifikasiPalsu()

    @Before
    fun siapkan() {
        Dispatchers.setMain(dispatcher)
        progres = ProgresMemoriRepository(KatalogPalsu)
    }

    @After
    fun bersihkan() = Dispatchers.resetMain()

    private fun TestScope.buat(levelId: String): PuzzleViewModel {
        val vm = PuzzleViewModel(
            SavedStateHandle(mapOf(Rute.ARG_LEVEL to levelId, Rute.ARG_SOAL to 0)),
            LevelPalsu, progres, CariJejak(), SusunLangkahPeragaan(), PilihUmpanBalik(), gamifikasi,
        )
        runCurrent()
        return vm
    }

    @Test
    fun turMisiTampilSekaliSebelumMenyusun() = runTest(dispatcher) {
        progres.mulaiLevel("L01")
        gamifikasi.tutorialDilihat.value = setOf(BagianTutorial.BERANDA)
        val vm = buat("L01")
        advanceUntilIdle()
        assertEquals(0, vm.state.value.langkahTutorial)
        repeat(JUMLAH_LANGKAH_PUZZLE) { vm.lanjutTutorial() }
        advanceUntilIdle()
        assertNull(vm.state.value.langkahTutorial)
        assertEquals(listOf(BagianTutorial.PUZZLE), gamifikasi.tutorialDitandai)
        // Sudah ditandai: puzzle berikutnya tanpa tur.
        assertNull(buat("L01").state.value.langkahTutorial)
    }

    @Test
    fun turMisiTidakTampilBilaSudahDilihat() = runTest(dispatcher) {
        progres.mulaiLevel("L01")
        val vm = buat("L01")
        advanceUntilIdle()
        assertNull(vm.state.value.langkahTutorial)
    }

    @Test
    fun l01_salah_coba_lagi_lalu_benar_sampai_ringkasan() = runTest(dispatcher) {
        progres.mulaiLevel("L01")
        val vm = buat("L01")
        assertEquals(ModePuzzle.MENYUSUN, vm.state.value.mode)
        // L01 punya 6 soal latihan sebelum misi: bilah atas memakai 6 segmen + bintang.
        assertEquals(6, vm.state.value.jumlahLatihan)
        assertFalse(vm.state.value.papan!!.lengkap)

        // Salah.png: nama = "Pyt" / print("nama")
        vm.ketukTersedia("b1")
        vm.ketukTersedia("d1")
        vm.jalankan()
        runCurrent()
        assertEquals(ModePuzzle.MEMERAGAKAN, vm.state.value.mode)
        advanceUntilIdle()
        var s = vm.state.value
        assertEquals(ModePuzzle.HASIL, s.mode)
        assertEquals(Hasil.SALAH, s.umpanBalik!!.hasil)
        assertEquals("Pyt menyebut kata \"nama\"", s.umpanBalik!!.judul)
        assertEquals(RiveKontrak.Ekspresi.KAGET, s.ekspresi)
        assertEquals(listOf(StatusBaris.BIASA, StatusBaris.PENYEBAB), s.keadaan!!.statusBaris)
        assertEquals(mapOf(2 to "\"nama\""), s.tokenSorot)
        assertEquals("\"nama\"? Itu bukan namaku!", s.keadaan!!.balon)

        // Coba lagi: susunan tetap, ekspresi kembali netral.
        vm.cobaLagi()
        s = vm.state.value
        assertEquals(ModePuzzle.MENYUSUN, s.mode)
        assertEquals(listOf("b1", "d1"), s.papan!!.baris)
        assertEquals(RiveKontrak.Ekspresi.NETRAL, s.ekspresi)
        assertNull(s.keadaan)

        // Seret b2 ke baris 2 menggantikan d1.
        vm.lepasDiBaris(SumberSeret.Tersedia("b2"), 1)
        assertEquals(listOf("b1", "b2"), vm.state.value.papan!!.baris)
        vm.jalankan()
        advanceUntilIdle()
        s = vm.state.value
        assertTrue(s.benar)
        assertEquals(RiveKontrak.Ekspresi.GEMBIRA, s.ekspresi)
        assertEquals("Namaku Pyt!", s.keadaan!!.balon)
        assertEquals(1f, s.progres)

        vm.lanjut()
        advanceUntilIdle()
        assertEquals(NavigasiPuzzle.KeRingkasan("L01"), vm.state.value.navigasi)
        assertEquals(mapOf("L01" to StatusLevel.SELESAI, "L02" to StatusLevel.TERBUKA), progres.status.value)

        val percobaan = progres.percobaan("L01")
        assertEquals(listOf("b1:0|d1:0", "b1:0|b2:0"), percobaan.map { it.kunciSusunan })
        val r = HitungRingkasan()(DataUji.level("L01"), percobaan)
        assertEquals(2, r.jumlahPercobaan)
        assertEquals(listOf("Menulis `\"nama\"` dengan tanda kutip"), r.kesalahanDiatasi)
    }

    @Test
    fun l02_galat_lalu_benar_dengan_blok_kembar() = runTest(dispatcher) {
        progres.selesaikanLevel("L01")
        progres.mulaiLevel("L02")
        val vm = buat("L02")

        // Galat: print(suara) di baris 1.
        listOf("b2", "b1", "b3", "b4").forEach(vm::ketukTersedia)
        vm.jalankan()
        advanceUntilIdle()
        var s = vm.state.value
        assertEquals(Hasil.GALAT, s.umpanBalik!!.hasil)
        assertEquals("Pyt berhenti di baris 1", s.umpanBalik!!.judul)
        assertEquals(StatusBaris.BERHENTI, s.keadaan!!.statusBaris[0])
        assertTrue(s.keadaan!!.statusBaris.drop(1).all { it == StatusBaris.REDUP })
        assertEquals(mapOf(1 to "suara"), s.tokenSorot)

        // Benar: tukar baris 1 dan 2.
        vm.cobaLagi()
        vm.lepasDiBaris(SumberSeret.Baris(0), 1)
        assertEquals(listOf("b1", "b2", "b3", "b4"), vm.state.value.papan!!.baris)
        vm.jalankan()
        advanceUntilIdle()
        s = vm.state.value
        assertTrue(s.benar)
        assertEquals(RiveKontrak.Ekspresi.MERAUNG, s.ekspresi)

        vm.lanjut()
        advanceUntilIdle()
        assertEquals(NavigasiPuzzle.KeRingkasan("L02"), vm.state.value.navigasi)
        assertEquals(StatusLevel.SELESAI, progres.status.value["L02"])
        // L05 terbuka tapi datanya belum ada: tampil "Segera" di peta.
        assertEquals(StatusLevel.TERBUKA, progres.status.value["L05"])
    }

    @Test
    fun petunjuk_dibuka_bertahap_dan_tercatat_di_percobaan() = runTest(dispatcher) {
        progres.mulaiLevel("L01")
        val vm = buat("L01")
        vm.bukaPetunjuk()
        assertEquals(1, vm.state.value.petunjukTerbuka)
        assertTrue(vm.state.value.petunjukTampil)
        vm.bukaTingkatBerikut()
        vm.bukaTingkatBerikut()
        vm.bukaTingkatBerikut()
        assertEquals(3, vm.state.value.petunjukTerbuka)
        vm.tutupPetunjuk()
        vm.bukaPetunjuk()
        assertEquals(3, vm.state.value.petunjukTerbuka) // tetap terbuka selama puzzle itu

        vm.ketukTersedia("b1")
        vm.ketukTersedia("b2")
        vm.tutupPetunjuk()
        vm.jalankan()
        advanceUntilIdle()
        assertEquals(3, progres.percobaan("L01").single().petunjukDipakai)
    }

    @Test
    fun aksi_menyusun_diabaikan_saat_peragaan() = runTest(dispatcher) {
        val vm = buat("L01")
        vm.ketukTersedia("b1")
        vm.ketukTersedia("b2")
        vm.jalankan()
        runCurrent()
        vm.ketukBaris(0)
        assertEquals(listOf("b1", "b2"), vm.state.value.papan!!.baris)
        vm.jalankan() // ganda, diabaikan
        advanceUntilIdle()
        assertEquals(1, progres.percobaan("L01").size)
    }
}
