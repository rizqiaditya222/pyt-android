package com.pyt.app.tangkapan

import com.pyt.app.domain.model.GalatPeti
import com.pyt.app.domain.model.HasilPeti
import com.pyt.app.presentation.beranda.IsiApel
import com.pyt.app.presentation.beranda.IsiPeti
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pyt.app.domain.model.HasilXp
import com.pyt.app.domain.model.LencanaBaru
import com.pyt.app.domain.model.SoalDiulang
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.StatistikSesi
import com.pyt.app.domain.model.Streak
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.fixture.DataUji
import com.pyt.app.presentation.beranda.BerandaIsi
import com.pyt.app.presentation.beranda.IsiPencapaian
import com.pyt.app.presentation.beranda.Pencapaian
import com.pyt.app.presentation.beranda.BeriMakanIsi
import com.pyt.app.presentation.beranda.BeriMakanUiState
import com.pyt.app.presentation.beranda.berandaContoh
import com.pyt.app.presentation.lencana.LencanaIsi
import com.pyt.app.presentation.lencana.lencanaContoh
import com.pyt.app.presentation.navigation.BilahNav
import com.pyt.app.presentation.navigation.Tab
import com.pyt.app.presentation.onboarding.OnboardingIsi
import com.pyt.app.presentation.onboarding.OnboardingUiState
import com.pyt.app.presentation.pengaturan.AksiPengaturan
import com.pyt.app.presentation.pengaturan.PengaturanIsi
import com.pyt.app.presentation.pengaturan.PengaturanUiState
import com.pyt.app.presentation.profil.ProfilIsi
import com.pyt.app.presentation.profil.profilContoh
import com.pyt.app.presentation.ringkasan.RingkasanIsi
import com.pyt.app.presentation.ringkasan.ringkasanContoh
import com.pyt.app.presentation.kamus.KamusPreview
import com.pyt.app.presentation.kamus.KartuKamusPreview
import com.pyt.app.presentation.peringkat.PeringkatPreview
import com.pyt.app.presentation.review.ReviewPreview
import com.pyt.app.presentation.sesisoal.SesiSoalSelesaiPreview
import com.pyt.app.domain.model.HariTantangan
import com.pyt.app.domain.model.RefSoal
import com.pyt.app.domain.model.Tantangan
import com.pyt.app.presentation.tantangan.BarisTantangan
import com.pyt.app.presentation.tantangan.TantanganIsi
import com.pyt.app.presentation.tantangan.TantanganUiState
import com.pyt.app.ui.theme.PytTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** Layar M11 untuk dibandingkan dengan design/screens/v2 (390 x 844 dp, xhdpi). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xhdpi")
class TangkapanGamifikasiTest {

    @get:Rule val compose = createComposeRule()

    private fun tangkap(nama: String, isi: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { PytTheme(isi) }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onRoot().captureRoboImage("$nama.png")
    }

    /** Layar tab dengan bilah bawah, seperti di aplikasi. */
    @Composable
    private fun DenganNav(tab: Tab, isi: @Composable () -> Unit) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { isi() }
            BilahNav(tab) {}
        }
    }

    @Test fun beranda() = tangkap("Beranda") { DenganNav(Tab.BERANDA) { BerandaIsi(berandaContoh, {}, {}, {}) } }

    /** Tur tutorial Beranda (2026-12-06): satu tangkapan per langkah, lubang sorotan harus tepat di target. */
    private fun turBeranda(langkah: Int) = tangkap("TutorialBeranda${langkah + 1}") {
        DenganNav(Tab.BERANDA) { BerandaIsi(berandaContoh.copy(langkahTutorial = langkah), {}, {}, {}) }
    }

    @Test fun tutorialBeranda1() = turBeranda(0)
    @Test fun tutorialBeranda2() = turBeranda(1)
    @Test fun tutorialBeranda3() = turBeranda(2)
    @Test fun tutorialBeranda4() = turBeranda(3)
    @Test fun tutorialBeranda5() = turBeranda(4)
    @Test fun tutorialBeranda6() = turBeranda(5)

    // Layar pencapaian dari chip streak dan XP (2026-12-06). Rive tidak dirender Robolectric: ikon cadangan.
    @Test fun pencapaianStreak() = tangkap("PencapaianStreak") {
        IsiPencapaian(Pencapaian.Streak(4, 7), LocalDate.of(2026, 12, 6), "Main sekarang", {}, {})
    }

    @Test fun pencapaianXp() = tangkap("PencapaianXp") {
        IsiPencapaian(Pencapaian.Xp(130), LocalDate.of(2026, 12, 6), "Beri makan Pyt", {}, {})
    }

    /** Lencana terbuka diketuk: medali (gambar diam di Robolectric), pil TERBUKA, syarat. */
    @Test fun pencapaianLencana() = tangkap("PencapaianLencana") {
        IsiPencapaian(Pencapaian.Medali(lencanaContoh.lencana[0]), LocalDate.of(2026, 12, 6), "Mantap!", {}, {})
    }

    /** Lencana terkunci diketuk: medali abu-abu, pil BELUM TERBUKA, bilah progres. */
    @Test fun pencapaianLencanaTerkunci() = tangkap("PencapaianLencanaTerkunci") {
        IsiPencapaian(Pencapaian.Medali(lencanaContoh.lencana[7]), LocalDate.of(2026, 12, 6), "Siap!", {}, {})
    }

    // Peti harian dan layar apel (2026-12-07).
    @Test fun petiBelumPenuh() = tangkap("PetiBelumPenuh") { IsiPeti(TargetHarian(50, 30, false), false, null, null, {}, {}, {}) }
    @Test fun petiSiap() = tangkap("PetiSiap") { IsiPeti(TargetHarian(20, 30, true), false, null, null, {}, {}, {}) }
    @Test fun petiTerbuka() = tangkap("PetiTerbuka") {
        IsiPeti(TargetHarian(20, 30, true, petiDibuka = true), false, HasilPeti(true, 10, 1, 4, 2), null, {}, {}, {})
    }
    @Test fun petiSudahDibuka() = tangkap("PetiSudahDibuka") { IsiPeti(TargetHarian(20, 30, true, petiDibuka = true), false, null, null, {}, {}, {}) }
    @Test fun petiGagal() = tangkap("PetiGagal") { IsiPeti(TargetHarian(20, 30, true), false, null, GalatPeti.TANPA_KONEKSI, {}, {}, {}) }
    @Test fun layarApel() = tangkap("LayarApel") { IsiApel(3, 6, {}, {}) }

    @Test fun beriMakan() = tangkap("BeriMakan") {
        BeriMakanIsi(BeriMakanUiState(apel = 3, totalXp = 120, poinApel = 6, dimuat = true), {}, { true })
    }

    @Test fun beriMakanHabis() = tangkap("BeriMakanHabis") {
        BeriMakanIsi(BeriMakanUiState(apel = 0, totalXp = 120, poinApel = 2, dimuat = true), {}, { false })
    }

    @Test fun profil() = tangkap("Profil") { DenganNav(Tab.PROFIL) { ProfilIsi(profilContoh, {}) } }

    /** Nama akun panjang: Beranda hanya nama depan, chip tetap di layar; Profil paling banyak dua baris. */
    @Test fun berandaNamaPanjang() = tangkap("BerandaNamaPanjang") {
        DenganNav(Tab.BERANDA) { BerandaIsi(berandaContoh.copy(nama = NAMA_PANJANG), {}, {}, {}) }
    }

    @Test fun profilNamaPanjang() = tangkap("ProfilNamaPanjang") {
        DenganNav(Tab.PROFIL) { ProfilIsi(profilContoh.copy(nama = NAMA_PANJANG), {}) }
    }

    @Test fun lencana() = tangkap("Lencana") { LencanaIsi(lencanaContoh) {} }

    @Test fun pengaturan() = tangkap("Pengaturan") {
        PengaturanIsi(PengaturanUiState(email = "rizqi@contoh.id"), {}, AksiPengaturan())
    }

    @Test fun onboarding() = tangkap("Onboarding") { OnboardingIsi(OnboardingUiState(), {}, {}, {}) }

    // M12–M13: dibandingkan dengan Latihan/Tantangan/Kamus/Kartu Kamus/Peringkat di design/screens/v2.
    @Test fun review() = tangkap("Review") { DenganNav(Tab.LATIHAN) { ReviewPreview() } }
    @Test fun tantangan() = tangkap("Tantangan") {
        val hari = LocalDate.now()
        val soal = listOf("L01" to "Variabel", "L06" to "Percabangan", "L12" to "Perulangan for", "L07" to "Percabangan", "L11" to "Perulangan for")
            .map { (id, bab) -> BarisTantangan(DataUji.level(id).soal.filterIsInstance<SoalLatihan>()[1], bab) }
        TantanganIsi(
            TantanganUiState(
                memuat = false,
                tantangan = Tantangan(
                    terkunci = false, tanggal = hari,
                    soal = soal.zip(listOf("L01", "L06", "L12", "L07", "L11")).map { (b, id) -> RefSoal(id, b.soal.id) },
                    selesai = false,
                    pekan = (0..6).map { HariTantangan(hari.minusDays(3).plusDays(it.toLong()), it in listOf(0, 1, 3)) },
                    xpSelesai = 10, xpTanpaPetunjuk = 10,
                ),
                baris = soal,
            ),
            {}, {}, {},
        )
    }
    @Test fun kamus() = tangkap("Kamus") { KamusPreview() }
    @Test fun materi() = tangkap("Materi") { com.pyt.app.presentation.materi.MateriIsi(com.pyt.app.presentation.materi.materiContoh, {}, {}) }
    @Test fun kartuKamus() = tangkap("KartuKamus") { KartuKamusPreview() }
    @Test fun peringkat() = tangkap("Peringkat") { DenganNav(Tab.PERINGKAT) { PeringkatPreview() } }
    @Test fun sesiSoalSelesai() = tangkap("SesiSoalSelesai") { SesiSoalSelesaiPreview() }

    @Test fun sesiSelesaiAkhir() = tangkap("SesiSelesaiAkhir") {
        val r = ringkasanContoh.ringkasan!!
        RingkasanIsi(
            ringkasanContoh.copy(
                ringkasan = r.copy(
                    sesi = StatistikSesi(
                        akurasiPersen = 92, durasiMs = 161_000, xpPerkiraan = 15,
                        soalDiulang = listOf(SoalDiulang(1, DataUji.level("L01").soal.filterIsInstance<SoalLatihan>().first())),
                    ),
                ),
                hasilXp = HasilXp(
                    xpDidapat = 25, rincian = emptyList(), streak = Streak(8, 8),
                    targetHarian = TargetHarian(20, 25, true), targetTercapai = true,
                    lencanaBaru = listOf(LencanaBaru("tanpa_cela", "Tanpa Cela")),
                ),
                hariIni = LocalDate.of(2026, 12, 3),
            ),
        ) {}
    }

    private companion object {
        const val NAMA_PANJANG = "Muhammad Rizqi Aditya Pratama Wijayakusuma"
    }
}
