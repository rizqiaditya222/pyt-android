package com.pyt.app.presentation

import androidx.lifecycle.SavedStateHandle
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.fixture.DataUji
import com.pyt.app.fixture.ProgresMemoriRepository
import com.pyt.app.presentation.component.StatusSegmen
import com.pyt.app.presentation.latihan.LatihanViewModel
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.pembuka.PembukaUiState
import com.pyt.app.presentation.pembuka.PembukaViewModel
import com.pyt.app.presentation.pembuka.TujuanPembuka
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

/** Alur 6 soal latihan dengan data asli: antrean K20, layar soal ulang, dan pencatatan jawaban (docs/08 M8). */
@OptIn(ExperimentalCoroutinesApi::class)
class LatihanViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private object LevelPalsu : LevelRepository {
        override suspend fun level(id: String): Level = DataUji.level(id)
        override suspend fun jejak(id: String): JejakLevel = DataUji.jejak(id)
        override suspend fun sinkronkan(id: String) = Unit
    }

    private object KatalogPalsu : KatalogRepository {
        override suspend fun bab() = listOf(Bab(1, "Bukit Sarang", "Variabel"))
        override suspend fun level() = DataUji.levelTersedia.mapIndexed { i, id -> InfoLevel(id, 1, i + 1, id, true) }
    }

    private lateinit var progres: ProgresMemoriRepository
    private var waktu = 10_000L

    @Before
    fun siapkan() {
        Dispatchers.setMain(dispatcher)
        progres = ProgresMemoriRepository(KatalogPalsu)
    }

    @After
    fun bersihkan() = Dispatchers.resetMain()

    private fun TestScope.buat(levelId: String): LatihanViewModel {
        val vm = LatihanViewModel(SavedStateHandle(mapOf(Rute.ARG_LEVEL to levelId)), LevelPalsu, progres, NilaiJawaban())
        vm.acak = Random(7)
        vm.jam = { waktu }
        runCurrent()
        return vm
    }

    /** Jawab soal yang sedang tampil dengan benar atau salah, lalu Periksa. */
    private fun TestScope.jawab(vm: LatihanViewModel, benar: Boolean) {
        val s = vm.state.value
        when (val soal = s.soal!!) {
            is SoalPilihan -> vm.pilih(if (benar) soal.jawaban else (soal.jawaban + 1) % soal.pilihan.size)
            is SoalBenarSalah -> vm.pilihBenarSalah(if (benar) soal.jawaban else !soal.jawaban)
            is SoalCariBug -> vm.ketukBarisKode(if (benar) soal.barisSalah.first() else (1..soal.kode.lines().size).first { it !in soal.barisSalah })
            is SoalSusunBlok -> {
                // Benar: blok jawaban berurutan dengan indentasinya. Salah: blok pertama di baris terakhir.
                val urut = if (benar) soal.blok else soal.blok.drop(1) + soal.blok.first()
                urut.forEach { vm.ketukTersedia(it.id) }
                urut.forEachIndexed { i, b -> repeat(if (benar) b.indent else 0) { vm.geser(i, 1) } }
            }
        }
        assertTrue(vm.state.value.bisaPeriksa)
        waktu += 3_000
        vm.periksa()
        runCurrent()
        assertEquals(benar, vm.state.value.hasil?.benar)
    }

    @Test
    fun semua_benar_langsung_ke_misi_dan_jawaban_tercatat() = runTest(dispatcher) {
        val vm = buat("L06")
        val urutan = mutableListOf<String>()
        repeat(6) {
            urutan += vm.state.value.soal!!.id
            jawab(vm, benar = true)
            vm.lanjut()
            runCurrent()
        }
        assertEquals((1..6).map { "L06-S$it" }, urutan)
        assertTrue(vm.state.value.keMisi)
        val catatan = progres.percobaanSoal("L06")
        assertEquals(6, catatan.size)
        assertTrue(catatan.all { it.benar && it.durasiMs == 3_000L })
    }

    @Test
    fun soal_salah_diulang_setelah_layar_soal_ulang_sampai_benar() = runTest(dispatcher) {
        val vm = buat("L06")
        jawab(vm, benar = false) // S1 salah
        assertEquals(StatusSegmen.SALAH, vm.state.value.segmen[0])
        vm.lanjut(); runCurrent()
        repeat(5) { jawab(vm, benar = true); vm.lanjut(); runCurrent() }

        // Antrean pertama habis: layar "Satu lagi sebelum misi!" dengan S1.
        val ulang = vm.state.value.ulang
        assertNotNull(ulang)
        assertEquals(listOf(1), ulang!!.map { it.nomor })
        assertFalse(vm.state.value.keMisi)

        vm.cobaLagi(); runCurrent()
        assertEquals("L06-S1", vm.state.value.soal!!.id)
        assertTrue(vm.state.value.mengulang)
        assertEquals(StatusSegmen.AKTIF, vm.state.value.segmen[0])

        // Salah lagi: diulang lagi tanpa layar soal ulang kedua.
        jawab(vm, benar = false); vm.lanjut(); runCurrent()
        assertNull(vm.state.value.ulang)
        assertEquals("L06-S1", vm.state.value.soal!!.id)

        jawab(vm, benar = true); vm.lanjut(); runCurrent()
        assertTrue(vm.state.value.keMisi)
        assertEquals(listOf(false, true, true, true, true, true, false, true), progres.percobaanSoal("L06").map { it.benar })
    }

    @Test
    fun pilihan_diacak_ulang_setiap_soal_tampil_dan_kunci_tidak_di_posisi_data() = runTest(dispatcher) {
        val vm = buat("L01") // L01-S1: tebak output
        val soal = vm.state.value.soal as SoalPilihan
        val pertama = vm.state.value.urutanPilihan
        assertEquals(soal.pilihan.indices.toList(), pertama.sorted())
        assertTrue(pertama.indexOf(soal.jawaban) != soal.jawaban)
        jawab(vm, benar = false); vm.lanjut(); runCurrent()
        repeat(5) { jawab(vm, benar = true); vm.lanjut(); runCurrent() }
        vm.cobaLagi(); runCurrent()
        assertEquals(soal.pilihan.indices.toList(), vm.state.value.urutanPilihan.sorted())
        assertTrue(vm.state.value.urutanPilihan.indexOf(soal.jawaban) != soal.jawaban)
    }

    @Test
    fun susun_blok_dan_lacak_variabel_l08_dinilai_dari_jejak_dan_kunci() = runTest(dispatcher) {
        val vm = buat("L12")
        repeat(6) {
            val soal = vm.state.value.soal!!
            if (soal is SoalSusunBlok) {
                jawab(vm, benar = false)
                assertNotNull(vm.state.value.hasil)
                vm.lanjut(); runCurrent()
            } else {
                jawab(vm, benar = true); vm.lanjut(); runCurrent()
            }
        }
        vm.cobaLagi(); runCurrent()
        val susun = vm.state.value.soal as SoalSusunBlok
        // Papan direset saat soal diulang.
        assertTrue(vm.state.value.papan!!.baris.all { it == null })
        jawab(vm, benar = true)
        assertEquals(susun.target.keluaran, vm.state.value.hasil!!.keluaran)
        val kunci = progres.percobaanSoal("L12").last { it.soalId == susun.id }.jawaban
        val jl = DataUji.jejak("L12").latihan.getValue(susun.id)
        assertTrue(kunci in jl.susunan)
    }

    @Test
    fun petunjuk_hanya_untuk_susun_blok_dan_tampil_di_balon() = runTest(dispatcher) {
        val vm = buat("L12")
        assertEquals(vm.state.value.soal!!.bingkai, vm.state.value.balon)
        repeat(5) { jawab(vm, benar = true); vm.lanjut(); runCurrent() }
        val susun = vm.state.value.soal as SoalSusunBlok
        vm.bukaPetunjuk()
        assertEquals(susun.petunjuk.first(), vm.state.value.balon)
        vm.bukaPetunjuk()
        assertEquals(susun.bingkai, vm.state.value.balon)
    }

    @Test
    fun jawaban_tidak_bisa_diubah_setelah_diperiksa() = runTest(dispatcher) {
        val vm = buat("L01")
        jawab(vm, benar = true)
        val sebelum = vm.state.value
        vm.pilih(0)
        assertEquals(sebelum, vm.state.value)
    }

    /** Jawab benar dan lanjut sampai soal [id] tampil. */
    private fun TestScope.majuKe(vm: LatihanViewModel, id: String) {
        while (vm.state.value.soal!!.id != id) {
            jawab(vm, benar = true)
            vm.lanjut()
            runCurrent()
        }
    }

    @Test
    fun soal_berkode_bisa_diperagakan_dan_peragaan_selesai() = runTest(dispatcher) {
        val vm = buat("L01") // L01-S1: tebak output
        val soal = vm.state.value.soal as SoalTebakOutput
        jawab(vm, benar = false)
        assertTrue(vm.state.value.bisaDiperagakan)
        assertFalse(vm.state.value.adaPerbaikan)

        vm.lihatPeragaan()
        runCurrent()
        with(vm.state.value) {
            assertTrue(memeragakan)
            assertEquals(soal.kode.trimEnd('\n').lines(), kodePeragaan)
            assertNotNull(peragaan)
        }
        advanceUntilIdle()
        with(vm.state.value) {
            assertFalse(memeragakan)
            assertTrue(peragaan!!.selesai)
            // Jawaban salah: Pyt kaget melihat hasil sebenarnya. Hasil soal tetap ada untuk Lanjut.
            assertEquals(RiveKontrak.Ekspresi.KAGET, ekspresi)
            assertNotNull(hasil)
        }
    }

    @Test
    fun benar_salah_tidak_bisa_diperagakan() = runTest(dispatcher) {
        val vm = buat("L01")
        majuKe(vm, "L01-S2")
        jawab(vm, benar = true)
        assertFalse(vm.state.value.bisaDiperagakan)
        vm.lihatPeragaan()
        runCurrent()
        assertNull(vm.state.value.peragaan)
    }

    @Test
    fun lanjut_menghentikan_peragaan_dan_membersihkan_panggung() = runTest(dispatcher) {
        val vm = buat("L01")
        jawab(vm, benar = true)
        vm.lihatPeragaan()
        runCurrent()
        assertTrue(vm.state.value.memeragakan)
        vm.lanjut()
        advanceUntilIdle()
        with(vm.state.value) {
            assertEquals("L01-S2", soal!!.id)
            assertFalse(memeragakan)
            assertNull(peragaan)
            assertNull(ekspresiPeragaan)
            assertEquals(RiveKontrak.Ekspresi.NETRAL, ekspresi)
        }
    }

    @Test
    fun cari_bug_memperagakan_kode_awal_dan_perbaikan() = runTest(dispatcher) {
        val vm = buat("L07")
        majuKe(vm, "L07-S6")
        val soal = vm.state.value.soal as SoalCariBug
        jawab(vm, benar = true)
        assertTrue(vm.state.value.bisaDiperagakan)
        assertTrue(vm.state.value.adaPerbaikan)

        vm.lihatPeragaan()
        advanceUntilIdle()
        // Kode awal ditolak Python sebelum berjalan: baris galat ditandai, Pyt bingung.
        with(vm.state.value) {
            assertEquals(soal.kode.trimEnd('\n').lines(), kodePeragaan)
            assertEquals(StatusBaris.BERHENTI, peragaan!!.statusBaris[soal.barisSalah.min() - 1])
            assertEquals(RiveKontrak.Ekspresi.BINGUNG, ekspresi)
        }

        vm.lihatPerbaikan()
        advanceUntilIdle()
        with(vm.state.value) {
            assertEquals(soal.perbaikan.trimEnd('\n').lines(), kodePeragaan)
            assertTrue(peragaan!!.statusBaris.none { it == StatusBaris.BERHENTI })
            assertEquals(RiveKontrak.Ekspresi.GEMBIRA, ekspresi)
        }
    }

    @Test
    fun isi_rumpang_memperagakan_pilihan_pemain() = runTest(dispatcher) {
        val vm = buat("L07")
        majuKe(vm, "L07-S5")
        val soal = vm.state.value.soal as SoalIsiRumpang
        val salah = (soal.jawaban + 1) % soal.pilihan.size
        vm.pilih(salah)
        vm.periksa()
        vm.lihatPeragaan()
        advanceUntilIdle()
        assertEquals(soal.kode.replace("__", soal.pilihan[salah]).trimEnd('\n').lines(), vm.state.value.kodePeragaan)
    }

    @Test
    fun susun_blok_memperagakan_susunan_pemain() = runTest(dispatcher) {
        val vm = buat("L12")
        majuKe(vm, "L12-S6")
        // Susunan yang ditolak aturan indentasi tidak punya jejak, jadi tidak diperagakan; susunan sah diperagakan.
        jawab(vm, benar = true)
        assertTrue(vm.state.value.bisaDiperagakan)
        vm.lihatPeragaan()
        advanceUntilIdle()
        with(vm.state.value) {
            assertEquals(papan!!.baris.indices.map(papan::kodeTampil), kodePeragaan)
            assertTrue(peragaan!!.selesai)
        }
    }

    @Test
    fun main_pertama_memakai_soal_asli_dan_level_yang_diulang_memakai_varian() = runTest(dispatcher) {
        val level = DataUji.level("L12")
        val asli = level.soal.first() as SoalTebakOutput
        val pertama = buat("L12")
        assertEquals(asli, pertama.state.value.soal)
        jawab(pertama, benar = true)
        assertEquals(0, progres.percobaanSoal("L12").last().varian)

        progres.selesaikanLevel("L12")
        progres.mulaiLevel("L12")
        val ulang = buat("L12")
        val soal = ulang.state.value.soal as SoalTebakOutput
        val varian = level.varianSoal.getValue("L12-S1").indexOf(soal) + 1
        assertTrue("S1 harus salah satu varian", varian >= 1)
        assertEquals(asli.id, soal.id)
        jawab(ulang, benar = true)
        assertEquals(varian, progres.percobaanSoal("L12").last().varian)
        // Peragaan memakai jejak varian yang sama.
        ulang.lihatPeragaan()
        advanceUntilIdle()
        assertEquals(soal.kode.trimEnd('\n').lines(), ulang.state.value.kodePeragaan)
        val keluaran = DataUji.jejak("L12").peragaanSoal.getValue("L12-S1")[varian].utama.keluaran
        assertEquals(soal.pilihan[soal.jawaban], keluaran.joinToString(BARIS_BARU))
    }

    @Test
    fun pembuka_memulai_level_dan_menuju_latihan() = runTest(dispatcher) {
        val vm = PembukaViewModel(SavedStateHandle(mapOf(Rute.ARG_LEVEL to "L11")), LevelPalsu, progres)
        runCurrent()
        val s = vm.state.value
        assertEquals(11, s.urutan)
        assertEquals(6, s.jumlahLatihan)
        assertEquals(21, s.xpMaksimal)
        assertTrue(s.balon!!.startsWith("Sungainya deras!"))
        progres.catatPercobaanSoal("L11", com.pyt.app.domain.model.PercobaanSoal("L11-S1", "x", true, 1, 1))
        vm.mulai(); runCurrent()
        assertEquals(TujuanPembuka.LATIHAN, vm.state.value.tujuan)
        // Mulai level menghapus jawaban sesi sebelumnya.
        assertTrue(progres.percobaanSoal("L11").isEmpty())
    }

    @Test
    fun setiap_level_punya_kalimat_pyt_di_pembuka() {
        DataUji.levelTersedia.forEach { id ->
            val s = PembukaViewModel.dariLevel(PembukaUiState(), DataUji.level(id))
            assertTrue(id, !s.balon.isNullOrBlank())
            assertTrue(id, s.perintahBaru.isNotEmpty())
        }
    }
}

private const val BARIS_BARU = "\n"
