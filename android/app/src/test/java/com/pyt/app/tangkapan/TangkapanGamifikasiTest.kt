package com.pyt.app.tangkapan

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

    @Test fun profil() = tangkap("Profil") { DenganNav(Tab.PROFIL) { ProfilIsi(profilContoh) {} } }

    @Test fun lencana() = tangkap("Lencana") { LencanaIsi(lencanaContoh) {} }

    @Test fun pengaturan() = tangkap("Pengaturan") {
        PengaturanIsi(PengaturanUiState(email = "rizqi@contoh.id"), {}, AksiPengaturan())
    }

    @Test fun onboarding() = tangkap("Onboarding") { OnboardingIsi(OnboardingUiState(), {}, {}, {}) }

    // M12–M13: dibandingkan dengan Latihan/Tantangan/Kamus/Kartu Kamus/Peringkat di design/screens/v2.
    @Test fun review() = tangkap("Review") { DenganNav(Tab.LATIHAN) { ReviewPreview() } }
    @Test fun tantangan() = tangkap("Tantangan") {
        val hari = LocalDate.now()
        val soal = listOf("L01" to "Variabel", "L04" to "Percabangan", "L08" to "Perulangan for", "L05" to "Percabangan", "L07" to "Perulangan for")
            .map { (id, bab) -> BarisTantangan(DataUji.level(id).soal.filterIsInstance<SoalLatihan>()[1], bab) }
        TantanganIsi(
            TantanganUiState(
                memuat = false,
                tantangan = Tantangan(
                    terkunci = false, tanggal = hari,
                    soal = soal.zip(listOf("L01", "L04", "L08", "L05", "L07")).map { (b, id) -> RefSoal(id, b.soal.id) },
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
}
