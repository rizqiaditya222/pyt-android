package com.pyt.app.tangkapan

import androidx.compose.ui.unit.dp
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.peragaan.KendaliScene
import com.pyt.app.presentation.peragaan.PanggungLevel
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pyt.app.domain.model.Chip
import com.pyt.app.domain.model.KeadaanPeragaan
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.domain.usecase.PilihUmpanBalik
import com.pyt.app.fixture.DataUji
import com.pyt.app.presentation.cerita.CeritaIsi
import com.pyt.app.presentation.loading.LoadingIsi
import com.pyt.app.presentation.loading.LoadingUiState
import com.pyt.app.presentation.masuk.AksiMasuk
import com.pyt.app.presentation.masuk.MasukIsi
import com.pyt.app.presentation.masuk.ModeMasuk
import com.pyt.app.presentation.masuk.MasukUiState
import com.pyt.app.presentation.misi.MisiIsi
import com.pyt.app.presentation.misi.misiContoh
import com.pyt.app.presentation.peta.PetaIsi
import com.pyt.app.presentation.peta.petaContoh
import com.pyt.app.presentation.puzzle.AksiPuzzle
import com.pyt.app.presentation.puzzle.ModePuzzle
import com.pyt.app.presentation.puzzle.PuzzleIsi
import com.pyt.app.presentation.puzzle.PuzzleUiState
import com.pyt.app.presentation.ringkasan.RingkasanIsi
import com.pyt.app.presentation.ringkasan.ringkasanContoh
import com.pyt.app.ui.theme.PytTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tangkapan layar setiap layar M2 untuk dibandingkan dengan design/screens.
 * 390 x 844 dp pada xhdpi (2x) = 780 x 1688 px, sama dengan screenshot desain.
 * Hasil: app/build/outputs/roborazzi/<Layar>.png
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xhdpi")
class TangkapanLayarTest {

    @get:Rule val compose = createComposeRule()

    private fun tangkap(nama: String, isi: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { PytTheme(isi) }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onRoot().captureRoboImage("$nama.png")
    }

    private val l01 = DataUji.level("L01").puzzle.single()
    private val jejakL01 = DataUji.jejak("L01").puzzle.getValue("L01-P1")

    private fun puzzle(vararg blok: String, ubah: PuzzleUiState.() -> PuzzleUiState = { this }): PuzzleUiState {
        var papan = PapanSusun.kosong(l01)
        blok.forEach { papan = papan.taruh(it) }
        return PuzzleUiState(
            mode = ModePuzzle.MENYUSUN, levelUrutan = 1, nomorSoal = 1, jumlahSoal = 1,
            instruksi = l01.instruksi, teksMisi = l01.misi.teks, papan = papan, petunjuk = l01.petunjuk,
        ).ubah()
    }

    private fun hasil(kunci: String, vararg blok: String, status: List<StatusBaris>, chip: Map<Int, Chip> = emptyMap(), token: Map<Int, String> = emptyMap()) =
        puzzle(*blok) {
            val jejak = jejakL01.jejak.getValue(jejakL01.susunan.getValue(kunci))
            val ub = PilihUmpanBalik()(l01, jejak)
            copy(
                mode = ModePuzzle.HASIL, umpanBalik = ub, ekspresi = ub.ekspresi, tokenSorot = token,
                keadaan = KeadaanPeragaan(status, chip, balon = ub.ucapan, selesai = true),
            )
        }

    @Test fun loading() = tangkap("Loading") { LoadingIsi(LoadingUiState(progres = 0.6f)) }

    @Test fun masuk() = tangkap("Masuk") { MasukIsi(MasukUiState(), AksiMasuk()) }

    @Test fun daftar() = tangkap("Daftar") { MasukIsi(MasukUiState(mode = ModeMasuk.DAFTAR), AksiMasuk()) }
    @Test fun lupaSandi() = tangkap("LupaSandi") {
        MasukIsi(MasukUiState(mode = ModeMasuk.LUPA_KODE, email = "pyt@contoh.id", kodeTerkirim = true), AksiMasuk())
    }

    @Test fun cerita1() = tangkap("Cerita1") { CeritaIsi(0, {}, {}) }

    @Test fun cerita3() = tangkap("Cerita3") { CeritaIsi(2, {}, {}) }

    @Test fun cerita6() = tangkap("Cerita6") { CeritaIsi(5, {}, {}) }

    @Test fun peta() = tangkap("Peta") { PetaIsi(petaContoh(), {}, {}) }

    @Test fun misi() = tangkap("Misi") { MisiIsi(misiContoh, {}, {}) }

    /** Main.png: baris 1 terisi `nama = "Pyt"`, baris 2 kosong. */
    @Test fun main() = tangkap("Main") { PuzzleIsi(puzzle("b1"), AksiPuzzle.KOSONG) }

    /** Misi sebagai S7 setelah 6 soal latihan: bilah 6 segmen biru + bintang misi aktif (K27). */
    @Test fun mainS7() = tangkap("MainS7") { PuzzleIsi(puzzle("b1") { copy(jumlahLatihan = 6) }, AksiPuzzle.KOSONG) }

    /** Tur tutorial misi (2026-12-06), di papan kosong seperti saat pertama dibuka. */
    private fun turMisi(langkah: Int) = tangkap("TutorialMisi${langkah + 1}") {
        PuzzleIsi(puzzle { copy(jumlahLatihan = 6, langkahTutorial = langkah) }, AksiPuzzle.KOSONG)
    }

    @Test fun tutorialMisi1() = turMisi(0)
    @Test fun tutorialMisi2() = turMisi(1)
    @Test fun tutorialMisi3() = turMisi(2)
    @Test fun tutorialMisi4() = turMisi(3)

    /** Peragaan.png: baris 2 berjalan, chip nama = Pyt, balon "Pyt". */
    @Test fun peragaan() = tangkap("Peragaan") {
        PuzzleIsi(
            puzzle("b1", "b2") {
                copy(
                    mode = ModePuzzle.MEMERAGAKAN,
                    keadaan = KeadaanPeragaan(listOf(StatusBaris.BIASA, StatusBaris.BERJALAN), mapOf(1 to Chip.Variabel("nama", "Pyt")), balon = "Pyt"),
                )
            },
            AksiPuzzle.KOSONG,
        )
    }

    @Test fun benar() = tangkap("Benar") {
        PuzzleIsi(
            hasil(
                "b1:0|b2:0", "b1", "b2",
                status = listOf(StatusBaris.BIASA, StatusBaris.BIASA),
                chip = mapOf(1 to Chip.Variabel("nama", "Pyt"), 2 to Chip.Keluaran("Pyt")),
            ),
            AksiPuzzle.KOSONG,
        )
    }

    @Test fun salah() = tangkap("Salah") {
        PuzzleIsi(
            hasil(
                "b1:0|d1:0", "b1", "d1",
                status = listOf(StatusBaris.BIASA, StatusBaris.PENYEBAB),
                chip = mapOf(1 to Chip.Variabel("nama", "Pyt"), 2 to Chip.Keluaran("nama")),
                token = mapOf(2 to "\"nama\""),
            ),
            AksiPuzzle.KOSONG,
        )
    }

    @Test fun galat() = tangkap("Galat") {
        PuzzleIsi(
            hasil("b2:0|b1:0", "b2", "b1", status = listOf(StatusBaris.BERHENTI, StatusBaris.REDUP), token = mapOf(1 to "nama")),
            AksiPuzzle.KOSONG,
        )
    }

    @Test fun petunjuk() = tangkap("Petunjuk") {
        PuzzleIsi(puzzle("b1") { copy(petunjukTampil = true, petunjukTerbuka = 2) }, AksiPuzzle.KOSONG)
    }

    @Test fun ringkasan() = tangkap("Ringkasan") { RingkasanIsi(ringkasanContoh) {} }

    // Balon mengikuti kepala Pyt dan papan angka L10 (2026-12-07). Rive tidak jalan di JVM: yang tampil
    // panggung cadangan, jadi tangkapan ini memeriksa letak balon dan papan terhadap tepi layar.
    @Test fun balonPanggungTebingHinggap() = tangkap("BalonTebingHinggap") {
        PanggungLevel(
            RiveKontrak.Ekspresi.GEMBIRA, "Halo, Rin! Akhirnya aku sampai di puncak!", 383.dp, artboard = "level 12",
            scene = KendaliScene(
                angka = mapOf(RiveKontrak.Scene.POSISI to 3f), pemicu = mapOf(RiveKontrak.Scene.HINGGAP to 1),
            ),
        )
    }

    @Test fun balonPanggungTerbangTinggi() = tangkap("BalonTerbangTinggi") {
        PanggungLevel(
            RiveKontrak.Ekspresi.BINGUNG, "Wah, aku kelewatan!", 383.dp, artboard = "level 10 & 11",
            scene = KendaliScene(angka = mapOf(RiveKontrak.Scene.POSISI to 4f)),
        )
    }

    @Test fun balonPanggungPapanL10() = tangkap("BalonPapanL10") {
        PanggungLevel(
            RiveKontrak.Ekspresi.NETRAL, "Angkanya 7. Jalan mana yang menuju Mira, ya?", 420.dp, artboard = "level 6",
            penuh = true, papan = "angka" to "7", tertutupBawah = 28.dp,
        )
    }

}
