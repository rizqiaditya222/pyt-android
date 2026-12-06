package com.pyt.app.tangkapan

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pyt.app.domain.model.Chip
import com.pyt.app.domain.model.KeadaanPeragaan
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
import com.pyt.app.domain.model.StatusBaris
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
            is SoalCariBug -> st.copy(dipilih = if (benar) s.barisSalah.first() else (1..s.kode.lines().size).first { it !in s.barisSalah })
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

    @Test fun tebakOutputMenjawab() = tiga("TebakOutput", "L12", soal<SoalTebakOutput>("L12"), Tahap.MENJAWAB)
    @Test fun tebakOutputBenar() = tiga("TebakOutput", "L12", soal<SoalTebakOutput>("L12"), Tahap.BENAR)
    @Test fun tebakOutputSalah() = tiga("TebakOutput", "L12", soal<SoalTebakOutput>("L12"), Tahap.SALAH)

    @Test fun benarSalahMenjawab() = tiga("BenarSalah", "L12", soal<SoalBenarSalah>("L12"), Tahap.MENJAWAB)
    @Test fun benarSalahBenar() = tiga("BenarSalah", "L12", soal<SoalBenarSalah>("L12"), Tahap.BENAR)
    @Test fun benarSalahSalah() = tiga("BenarSalah", "L12", soal<SoalBenarSalah>("L12"), Tahap.SALAH)

    @Test fun isiRumpangMenjawab() = tiga("IsiRumpang", "L11", soal<SoalIsiRumpang>("L11"), Tahap.MENJAWAB)
    @Test fun isiRumpangBenar() = tiga("IsiRumpang", "L11", soal<SoalIsiRumpang>("L11"), Tahap.BENAR)
    @Test fun isiRumpangSalah() = tiga("IsiRumpang", "L11", soal<SoalIsiRumpang>("L11"), Tahap.SALAH)

    /** Chip `!=`, `==`, `=` dan kode `==`: tanpa ligatur, dua tanda sama dengan tetap terpisah (M-04). */
    @Test fun isiRumpangTandaSamaDengan() = tiga("IsiRumpangL05", "L07", soal<SoalIsiRumpang>("L07"), Tahap.MENJAWAB)
    @Test fun benarSalahTandaSamaDengan() = tiga("BenarSalahL05", "L07", soal<SoalBenarSalah>("L07"), Tahap.MENJAWAB)

    @Test fun lacakVariabelMenjawab() = tiga("LacakVariabel", "L12", soal<SoalLacakVariabel>("L12"), Tahap.MENJAWAB)
    @Test fun lacakVariabelBenar() = tiga("LacakVariabel", "L12", soal<SoalLacakVariabel>("L12"), Tahap.BENAR)
    @Test fun lacakVariabelSalah() = tiga("LacakVariabel", "L12", soal<SoalLacakVariabel>("L12"), Tahap.SALAH)

    @Test fun cariBugMenjawab() = tiga("CariBug", "L06", soal<SoalCariBug>("L06"), Tahap.MENJAWAB)
    @Test fun cariBugBenar() = tiga("CariBug", "L06", soal<SoalCariBug>("L06"), Tahap.BENAR)
    @Test fun cariBugSalah() = tiga("CariBug", "L06", soal<SoalCariBug>("L06"), Tahap.SALAH)

    @Test fun susunBlokMenjawab() = tiga("SusunBlok", "L12", soal<SoalSusunBlok>("L12"), Tahap.MENJAWAB)
    @Test fun susunBlokBenar() = tiga("SusunBlok", "L12", soal<SoalSusunBlok>("L12"), Tahap.BENAR)
    @Test fun susunBlokSalah() = tiga("SusunBlok", "L12", soal<SoalSusunBlok>("L12"), Tahap.SALAH)

    // ---- Peragaan soal latihan ("Lihat Pyt menjalankannya") ----

    @Test fun tebakOutputSalahTombolPeragaan() = tangkap("Latihan_TebakOutput_salah_tombolPeragaan") {
        LatihanIsi(keadaan("L12", soal<SoalTebakOutput>("L12"), Tahap.SALAH).copy(bisaDiperagakan = true), aksiLatihanKosong) {}
    }

    @Test fun cariBugBenarTombolPeragaan() = tangkap("Latihan_CariBug_benar_tombolPeragaan") {
        LatihanIsi(
            keadaan("L06", soal<SoalCariBug>("L06"), Tahap.BENAR).copy(bisaDiperagakan = true, adaPerbaikan = true),
            aksiLatihanKosong,
        ) {}
    }

    /** Tengah peragaan L12-S1 (`for i in range(3): print(i)`): baris 2 berjalan, chip `i = 1`, balon "1". */
    @Test fun tebakOutputMemeragakan() = tangkap("Latihan_TebakOutput_memeragakan") {
        val s = soal<SoalTebakOutput>("L12")
        val kode = s.kode.trimEnd('\n').lines()
        LatihanIsi(
            keadaan("L12", s, Tahap.SALAH).copy(
                memeragakan = true,
                kodePeragaan = kode,
                peragaan = KeadaanPeragaan.awal(kode.size).copy(
                    statusBaris = listOf(StatusBaris.BIASA, StatusBaris.BERJALAN),
                    chip = mapOf(1 to Chip.Variabel("i", "1"), 2 to Chip.Keluaran("1")),
                    balon = "1",
                ),
            ),
            aksiLatihanKosong,
        ) {}
    }

    @Test fun pembukaLevel() = tangkap("PembukaLevel") {
        PembukaIsi(PembukaViewModel.dariLevel(PembukaUiState(levelId = "L11"), DataUji.level("L11")), {}, {})
    }

    @Test fun soalUlang() = tangkap("SoalUlang") {
        val s = soal<SoalTebakOutput>("L12")
        LatihanIsi(
            keadaan("L12", s, Tahap.SALAH).copy(segmen = listOf(StatusSegmen.SALAH) + List(5) { StatusSegmen.SELESAI }, ulang = listOf(SoalUlang(1, s))),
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
