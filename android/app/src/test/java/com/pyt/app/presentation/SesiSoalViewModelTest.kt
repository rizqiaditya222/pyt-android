package com.pyt.app.presentation

import androidx.lifecycle.SavedStateHandle
import com.pyt.app.domain.model.HariTantangan
import com.pyt.app.domain.model.HasilSesi
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.Peringkat
import com.pyt.app.domain.model.RefSoal
import com.pyt.app.domain.model.Review
import com.pyt.app.domain.model.SaringReview
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.Tantangan
import com.pyt.app.domain.repository.LatihanRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.fixture.DataUji
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.sesisoal.JenisSesi
import com.pyt.app.presentation.sesisoal.SesiSoalViewModel
import com.pyt.app.presentation.sesisoal.TahapSesi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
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
import java.time.LocalDate
import kotlin.random.Random

/**
 * Sesi Review dan Tantangan Harian (docs/08 M12) dengan soal asli dari beberapa level, termasuk susun blok
 * yang dinilai lewat jejak precompute.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SesiSoalViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private object LevelPalsu : LevelRepository {
        override suspend fun level(id: String): Level = DataUji.level(id)
        override suspend fun jejak(id: String): JejakLevel = DataUji.jejak(id)
        override suspend fun sinkronkan(id: String) = Unit
    }

    /** Server palsu: mengembalikan [soal], mencatat kiriman, dan bisa dibuat gagal. */
    private class LatihanPalsu(var soal: List<RefSoal>) : LatihanRepository {
        var gagalMuat = false
        var gagalKirim = false
        val kiriman = mutableListOf<Triple<String, List<PercobaanSoal>, Int>>()
        var saring: SaringReview? = null
        val tanggal: LocalDate = LocalDate.of(2026, 12, 5)

        override suspend fun review(saring: SaringReview): Review {
            if (gagalMuat) error("luring")
            this.saring = saring
            return Review(soal, 0, soal.size, emptyList(), null, 5)
        }

        override suspend fun kirimReview(idKlien: String, jawaban: List<PercobaanSoal>): HasilSesi {
            if (gagalKirim) error("luring")
            kiriman += Triple(idKlien, jawaban, -1)
            return HasilSesi(null)
        }

        override suspend fun tantangan(): Tantangan {
            if (gagalMuat) error("luring")
            return Tantangan(false, tanggal, soal, false, listOf(HariTantangan(tanggal, false)), 10, 10)
        }

        override suspend fun kirimTantangan(idKlien: String, tanggal: LocalDate, jawaban: List<PercobaanSoal>, petunjukDipakai: Int): HasilSesi {
            if (gagalKirim) error("luring")
            assertEquals(this.tanggal, tanggal)
            kiriman += Triple(idKlien, jawaban, petunjukDipakai)
            return HasilSesi(null, tantanganSelesai = true)
        }

        override val kamus: Flow<List<KartuKamus>> = flowOf(emptyList())
        override suspend fun peringkat(): Peringkat = error("tidak dipakai")
    }

    private val campuran = listOf(RefSoal("L01", "L01-S2"), RefSoal("L02", "L02-S5"), RefSoal("L06", "L06-S1"), RefSoal("L12", "L12-S3"))

    @Before
    fun siapkan() = Dispatchers.setMain(dispatcher)

    @After
    fun bersihkan() = Dispatchers.resetMain()

    private fun TestScope.buat(repo: LatihanPalsu, jenis: JenisSesi, bab: Int = 0, konsep: String = ""): SesiSoalViewModel {
        val vm = SesiSoalViewModel(
            SavedStateHandle(mapOf(Rute.ARG_JENIS to jenis.name, Rute.ARG_BAB to bab, Rute.ARG_KONSEP to konsep)),
            repo, LevelPalsu, NilaiJawaban(),
        )
        vm.acak = Random(3)
        runCurrent()
        return vm
    }

    private fun TestScope.jawab(vm: SesiSoalViewModel, benar: Boolean) {
        val s = vm.ui.value.latihan
        when (val soal = s.soal!!) {
            is SoalPilihan -> vm.pilih(if (benar) soal.jawaban else (soal.jawaban + 1) % soal.pilihan.size)
            is SoalBenarSalah -> vm.pilihBenarSalah(if (benar) soal.jawaban else !soal.jawaban)
            is SoalCariBug -> vm.ketukBarisKode(if (benar) soal.barisSalah.first() else (1..soal.kode.lines().size).first { it !in soal.barisSalah })
            is SoalSusunBlok -> {
                val urut = if (benar) soal.blok else soal.blok.drop(1) + soal.blok.first()
                urut.forEach { vm.ketukTersedia(it.id) }
                urut.forEachIndexed { i, b -> repeat(if (benar) b.indent else 0) { vm.geser(i, 1) } }
            }
        }
        vm.periksa()
        runCurrent()
        assertEquals(benar, vm.ui.value.latihan.hasil?.benar)
        vm.lanjut()
        runCurrent()
    }

    @Test
    fun review_memutar_soal_dari_beberapa_level_dengan_panggung_level_asal() = runTest(dispatcher) {
        val repo = LatihanPalsu(campuran)
        val vm = buat(repo, JenisSesi.REVIEW)
        val ui = vm.ui.value
        assertEquals(TahapSesi.MAIN, ui.tahap)
        assertEquals(4, ui.latihan.jumlahSoal)
        assertFalse(ui.latihan.adaMisi)
        val urutan = mutableListOf<Pair<String, String>>()
        repeat(4) {
            val l = vm.ui.value.latihan
            urutan += l.soal!!.id to l.artboard
            jawab(vm, benar = true)
        }
        assertEquals(campuran.map { it.soalId }, urutan.map { it.first })
        assertEquals(RiveKontrak.Artboard.PANGGUNG["L12"], urutan.last().second)
        assertEquals(TahapSesi.SELESAI, vm.ui.value.tahap)
        val (_, jawaban, _) = repo.kiriman.single()
        assertEquals(4, jawaban.size)
        assertTrue(jawaban.all { it.benar })
        // Susun blok terkirim sebagai kunci susunan.
        assertTrue(jawaban[1].jawaban.contains(":"))
    }

    @Test
    fun varian_dari_server_dipakai_dan_ikut_terkirim_varian_tak_dikenal_jadi_soal_asli() = runTest(dispatcher) {
        val repo = LatihanPalsu(listOf(RefSoal("L12", "L12-S1", 2), RefSoal("L01", "L01-S2", 3)))
        val vm = buat(repo, JenisSesi.REVIEW)
        assertEquals(DataUji.level("L12").varianSoal.getValue("L12-S1")[1], vm.ui.value.latihan.soal)
        jawab(vm, benar = true)
        assertEquals(DataUji.level("L01").soal[1], vm.ui.value.latihan.soal) // benar/salah tidak bervarian
        jawab(vm, benar = true)
        assertEquals(listOf(2, 0), repo.kiriman.single().second.map { it.varian })
    }

    @Test
    fun soal_salah_diulang_tanpa_layar_soal_ulang_dan_semua_jawaban_terkirim() = runTest(dispatcher) {
        val repo = LatihanPalsu(campuran.take(2))
        val vm = buat(repo, JenisSesi.REVIEW)
        jawab(vm, benar = false)
        assertNull(vm.ui.value.latihan.ulang)
        jawab(vm, benar = true) // L02-S5
        assertEquals("L01-S2", vm.ui.value.latihan.soal!!.id)
        assertTrue(vm.ui.value.latihan.mengulang)
        jawab(vm, benar = true)
        assertEquals(TahapSesi.SELESAI, vm.ui.value.tahap)
        assertEquals(listOf(false, true, true), repo.kiriman.single().second.map { it.benar })
    }

    @Test
    fun saringan_bab_dan_konsep_diteruskan_ke_server_dan_review_kosong() = runTest(dispatcher) {
        val repo = LatihanPalsu(emptyList())
        val vm = buat(repo, JenisSesi.REVIEW, konsep = "if")
        assertEquals(SaringReview(konsep = "if"), repo.saring)
        assertEquals(TahapSesi.KOSONG, vm.ui.value.tahap)
        buat(repo, JenisSesi.REVIEW, bab = 2)
        assertEquals(SaringReview(bab = 2), repo.saring)
    }

    @Test
    fun tantangan_mengirim_tanggal_dan_jumlah_petunjuk() = runTest(dispatcher) {
        val repo = LatihanPalsu(listOf(RefSoal("L02", "L02-S5"), RefSoal("L01", "L01-S1")))
        val vm = buat(repo, JenisSesi.TANTANGAN)
        vm.bukaPetunjuk() // buka
        vm.bukaPetunjuk() // tutup: tidak dihitung lagi
        vm.bukaPetunjuk() // buka lagi
        jawab(vm, benar = true)
        jawab(vm, benar = true)
        assertEquals(TahapSesi.SELESAI, vm.ui.value.tahap)
        assertEquals(2, repo.kiriman.single().third)
        assertTrue(vm.ui.value.hasil!!.tantanganSelesai)
    }

    @Test
    fun gagal_kirim_bisa_dicoba_lagi_dengan_id_klien_yang_sama() = runTest(dispatcher) {
        val repo = LatihanPalsu(campuran.take(1))
        val vm = buat(repo, JenisSesi.REVIEW)
        repo.gagalKirim = true
        jawab(vm, benar = true)
        assertEquals(TahapSesi.GAGAL_KIRIM, vm.ui.value.tahap)
        repo.gagalKirim = false
        vm.kirim(); runCurrent()
        vm.kirim(); runCurrent()
        assertEquals(TahapSesi.SELESAI, vm.ui.value.tahap)
        assertEquals(1, repo.kiriman.map { it.first }.distinct().size)
    }

    @Test
    fun gagal_muat_bisa_dimuat_ulang() = runTest(dispatcher) {
        val repo = LatihanPalsu(campuran).apply { gagalMuat = true }
        val vm = buat(repo, JenisSesi.TANTANGAN)
        assertEquals(TahapSesi.GAGAL_MUAT, vm.ui.value.tahap)
        repo.gagalMuat = false
        vm.muatUlang(); runCurrent()
        assertEquals(TahapSesi.MAIN, vm.ui.value.tahap)
    }
}
