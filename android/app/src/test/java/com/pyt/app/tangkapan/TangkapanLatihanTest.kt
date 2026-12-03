package com.pyt.app.tangkapan

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.domain.model.SesiLatihan
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalDiulang
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.domain.model.StatistikSesi
import com.pyt.app.domain.usecase.AcakPilihan
import com.pyt.app.fixture.DataUji
import com.pyt.app.presentation.component.StatusSegmen
import com.pyt.app.presentation.latihan.HasilSoal
import com.pyt.app.presentation.latihan.LatihanIsi
import com.pyt.app.presentation.latihan.LatihanUiState
import com.pyt.app.presentation.latihan.SoalUlang
import com.pyt.app.presentation.latihan.aksiLatihanKosong
import com.pyt.app.presentation.pembuka.PembukaIsi
import com.pyt.app.presentation.pembuka.PembukaUiState
import com.pyt.app.presentation.pembuka.PembukaViewModel
import com.pyt.app.presentation.ringkasan.RingkasanIsi
import com.pyt.app.presentation.ringkasan.ringkasanContoh
import com.pyt.app.ui.theme.PytTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/**
 * Tangkapan layar M8 untuk dibandingkan dengan design/screens/v2: setiap jenis soal dalam keadaan
 * menjawab, benar, dan salah, lalu pembuka level, soal ulang, dan Sesi Selesai. Data dari data/spec.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xhdpi")
class TangkapanLatihanTest {

    @get:Rule val compose = createComposeRule()

    private fun tangkap(nama: String, isi: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent { PytTheme(isi) }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onRoot().captureRoboImage("$nama.png")
    }

    private inline fun <reified T : SoalLatihan> soal(levelId: String): T =
        DataUji.level(levelId).soal.filterIsInstance<T>().first()

    private enum class Tahap { MENJAWAB, BENAR, SALAH }

    /** Keadaan layar untuk [s]: pemain sudah memilih (salah bila [tahap] SALAH), lalu diperiksa bila bukan MENJAWAB. */
    private fun keadaan(levelId: String, s: SoalLatihan, tahap: Tahap): LatihanUiState {
        val sesi = SesiLatihan(DataUji.level(levelId).soal.filterIsInstance<SoalLatihan>())
        val nomor = sesi.nomor(s)
        val benar = tahap != Tahap.SALAH
        val aktif = when (tahap) {
            Tahap.MENJAWAB -> StatusSegmen.AKTIF
            Tahap.BENAR -> StatusSegmen.SELESAI
            Tahap.SALAH -> StatusSegmen.SALAH
        }
        val segmen = List(6) { i -> if (i + 1 < nomor) StatusSegmen.SELESAI else if (i + 1 == nomor) aktif else StatusSegmen.BELUM }
        var st = LatihanUiState(
            levelId = levelId, jumlahSoal = 7, segmen = segmen, soalSelesai = nomor - 1, soal = s, nomor = nomor,
            hasil = if (tahap == Tahap.MENJAWAB) null else HasilSoal(benar),
        )
        st = when (s) {
            is SoalPilihan -> st.copy(
                urutanPilihan = AcakPilihan.urutan(s.pilihan.size, s.jawaban, Random(3)),
                dipilih = if (benar) s.jawaban else (s.jawaban + 1) % s.pilihan.size,
            )
            is SoalBenarSalah -> st.copy(benarSalah = if (benar) s.jawaban else !s.jawaban)
            is SoalCariBug -> st.copy(dipilih = if (benar) s.barisSalah else s.barisSalah % s.kode.lines().size + 1)
            is SoalSusunBlok -> {
                var papan = PapanSusun.kosong(s)
                val urut = when (tahap) {
                    Tahap.MENJAWAB -> s.blok.take(2)
                    Tahap.BENAR -> s.blok
                    Tahap.SALAH -> s.blok.dropLast(1) + s.pengecoh.first()
                }
                urut.forEach { papan = papan.taruh(it.id) }
                urut.forEachIndexed { i, b -> repeat(b.indent) { papan = papan.geser(i, 1) } }
                val keluaran = if (benar) s.target.keluaran else listOf("1", "2", "3", "Selesai", "Selesai", "Selesai")
                st.copy(papan = papan, hasil = st.hasil?.copy(keluaran = keluaran))
            }
        }
        return st
    }

    private fun tiga(nama: String, levelId: String, s: SoalLatihan, tahap: Tahap) =
        tangkap("Latihan_${nama}_${tahap.name.lowercase()}") { LatihanIsi(keadaan(levelId, s, tahap), aksiLatihanKosong) {} }

    @Test fun tebakOutputMenjawab() = tiga("TebakOutput", "L08", soal<SoalTebakOutput>("L08"), Tahap.MENJAWAB)
    @Test fun tebakOutputBenar() = tiga("TebakOutput", "L08", soal<SoalTebakOutput>("L08"), Tahap.BENAR)
    @Test fun tebakOutputSalah() = tiga("TebakOutput", "L08", soal<SoalTebakOutput>("L08"), Tahap.SALAH)

    @Test fun benarSalahMenjawab() = tiga("BenarSalah", "L08", soal<SoalBenarSalah>("L08"), Tahap.MENJAWAB)
    @Test fun benarSalahBenar() = tiga("BenarSalah", "L08", soal<SoalBenarSalah>("L08"), Tahap.BENAR)
    @Test fun benarSalahSalah() = tiga("BenarSalah", "L08", soal<SoalBenarSalah>("L08"), Tahap.SALAH)

    @Test fun isiRumpangMenjawab() = tiga("IsiRumpang", "L07", soal<SoalIsiRumpang>("L07"), Tahap.MENJAWAB)
    @Test fun isiRumpangBenar() = tiga("IsiRumpang", "L07", soal<SoalIsiRumpang>("L07"), Tahap.BENAR)
    @Test fun isiRumpangSalah() = tiga("IsiRumpang", "L07", soal<SoalIsiRumpang>("L07"), Tahap.SALAH)

    /** Chip `!=`, `==`, `=` dan kode `==`: tanpa ligatur, dua tanda sama dengan tetap terpisah (M-04). */
    @Test fun isiRumpangTandaSamaDengan() = tiga("IsiRumpangL05", "L05", soal<SoalIsiRumpang>("L05"), Tahap.MENJAWAB)
    @Test fun benarSalahTandaSamaDengan() = tiga("BenarSalahL05", "L05", soal<SoalBenarSalah>("L05"), Tahap.MENJAWAB)

    @Test fun lacakVariabelMenjawab() = tiga("LacakVariabel", "L08", soal<SoalLacakVariabel>("L08"), Tahap.MENJAWAB)
    @Test fun lacakVariabelBenar() = tiga("LacakVariabel", "L08", soal<SoalLacakVariabel>("L08"), Tahap.BENAR)
    @Test fun lacakVariabelSalah() = tiga("LacakVariabel", "L08", soal<SoalLacakVariabel>("L08"), Tahap.SALAH)

    @Test fun cariBugMenjawab() = tiga("CariBug", "L04", soal<SoalCariBug>("L04"), Tahap.MENJAWAB)
    @Test fun cariBugBenar() = tiga("CariBug", "L04", soal<SoalCariBug>("L04"), Tahap.BENAR)
    @Test fun cariBugSalah() = tiga("CariBug", "L04", soal<SoalCariBug>("L04"), Tahap.SALAH)

    @Test fun susunBlokMenjawab() = tiga("SusunBlok", "L08", soal<SoalSusunBlok>("L08"), Tahap.MENJAWAB)
    @Test fun susunBlokBenar() = tiga("SusunBlok", "L08", soal<SoalSusunBlok>("L08"), Tahap.BENAR)
    @Test fun susunBlokSalah() = tiga("SusunBlok", "L08", soal<SoalSusunBlok>("L08"), Tahap.SALAH)

    @Test fun pembukaLevel() = tangkap("PembukaLevel") {
        PembukaIsi(PembukaViewModel.dariLevel(PembukaUiState(levelId = "L07"), DataUji.level("L07")), {}, {})
    }

    @Test fun soalUlang() = tangkap("SoalUlang") {
        val s = soal<SoalTebakOutput>("L08")
        LatihanIsi(
            keadaan("L08", s, Tahap.SALAH).copy(segmen = listOf(StatusSegmen.SALAH) + List(5) { StatusSegmen.SELESAI }, ulang = listOf(SoalUlang(1, s))),
            aksiLatihanKosong,
        ) {}
    }

    @Test fun sesiSelesai() = tangkap("SesiSelesai") {
        val r = ringkasanContoh.ringkasan!!
        RingkasanIsi(
            ringkasanContoh.copy(
                ringkasan = r.copy(
                    sesi = StatistikSesi(
                        akurasiPersen = 92, durasiMs = 161_000, xpPerkiraan = 15,
                        soalDiulang = listOf(SoalDiulang(1, DataUji.level("L01").soal.filterIsInstance<SoalLatihan>().first())),
                    ),
                ),
            ),
        ) {}
    }
}
