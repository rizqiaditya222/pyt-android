package com.pyt.app.presentation.tantangan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.HariTantangan
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.domain.model.Tantangan
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.KepalaPutih
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TantanganScreen(kembali: () -> Unit, mulai: () -> Unit, vm: TantanganViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.muat() }
    TantanganIsi(state, kembali, mulai, vm::muat)
}

private val FORMAT_TANGGAL = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("id"))

@Composable
fun TantanganIsi(state: TantanganUiState, onKembali: () -> Unit, onMulai: () -> Unit, onMuatUlang: () -> Unit) {
    val t = state.tantangan
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(PytWarna.ulangLangit[1], PytWarna.ulangLangit[2])))
            .navigationBarsPadding(),
    ) {
        KepalaPutih(
            stringResource(R.string.tantangan_judul), onKembali,
            subjudul = (t?.tanggal ?: LocalDate.now()).format(FORMAT_TANGGAL),
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when {
                t == null && state.memuat -> Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PytWarna.tantangan)
                }
                t == null -> Pesan(stringResource(R.string.tantangan_gagal))
                t.terkunci -> Pesan(stringResource(R.string.tantangan_terkunci))
                else -> {
                    KartuWaktu(t)
                    DaftarSoal(t, state.baris)
                    BarisPekan(t.pekan, t.tanggal)
                }
            }
        }
        when {
            t == null && !state.memuat -> TombolTebal(
                stringResource(R.string.umum_coba_lagi), onMuatUlang, Modifier.fillMaxWidth().padding(18.dp),
            )
            t != null && !t.terkunci -> TombolTebal(
                stringResource(if (t.selesai) R.string.tantangan_sudah_selesai else R.string.tantangan_mulai),
                onMulai, Modifier.fillMaxWidth().padding(18.dp), aktif = !t.selesai,
            )
        }
    }
}

@Composable
private fun Pesan(teks: String) {
    Text(teks, Modifier.fillMaxWidth().kartuPutih(24.dp).padding(20.dp), style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksAbu)
}

/** Sisa waktu sampai tengah malam (hari pengguna, K16), diperbarui setiap detik. */
@Composable
private fun KartuWaktu(t: Tantangan) {
    var sekarang by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            sekarang = System.currentTimeMillis()
        }
    }
    val sisa = remember(sekarang, t.tanggal) {
        Duration.between(LocalDateTime.now(), t.tanggal.plusDays(1).atStartOfDay()).coerceAtLeast(Duration.ZERO)
    }
    val jam = "%02d : %02d : %02d".format(sisa.toHours(), sisa.toMinutesPart(), sisa.toSecondsPart())
    val selesai = if (t.selesai) t.soal.size else 0
    Column(
        Modifier.fillMaxWidth()
            .bayanganTebal(PytWarna.tantanganBayangan, PytBayangan.y6, PytBentuk.r28)
            .background(PytWarna.tantangan, PytBentuk.r28)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.tantangan_berakhir), Modifier.weight(1f),
                style = teks(14.sp, FontWeight.Black).copy(letterSpacing = 1.sp), color = PytWarna.tantanganTeksLembut,
            )
            Text(
                stringResource(R.string.tantangan_xp, t.xpSelesai + t.xpTanpaPetunjuk),
                Modifier.background(PytWarna.tombolKuning, PytBentuk.pill).padding(horizontal = 12.dp, vertical = 5.dp),
                style = teks(14.sp, FontWeight.Black), color = PytWarna.chipPerintahBaruTeks,
            )
        }
        Text(jam, style = teks(36.sp, FontWeight.Black), color = PytWarna.permukaan)
        Text(stringResource(R.string.tantangan_keterangan, t.soal.size), style = teks(15.sp, FontWeight.Bold), color = PytWarna.tantanganTeksLembut)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(12.dp).background(PytWarna.tantanganTrek, PytBentuk.pill)) {
                if (selesai > 0) {
                    Box(Modifier.fillMaxWidth(selesai.toFloat() / t.soal.size.coerceAtLeast(1)).height(12.dp).background(PytWarna.permukaan, PytBentuk.pill))
                }
            }
            Text("$selesai/${t.soal.size}", Modifier.padding(start = 12.dp), style = teks(15.sp, FontWeight.Black), color = PytWarna.permukaan)
        }
    }
}

private fun namaJenis(s: SoalLatihan) = when (s) {
    is SoalTebakOutput -> R.string.latihan_nama_tebak_output
    is SoalBenarSalah -> R.string.latihan_nama_benar_salah
    is SoalIsiRumpang -> R.string.latihan_nama_isi_rumpang
    is SoalLacakVariabel -> R.string.latihan_nama_lacak_variabel
    is SoalCariBug -> R.string.latihan_nama_cari_bug
    is SoalSusunBlok -> R.string.latihan_nama_susun_blok
}

@Composable
private fun DaftarSoal(t: Tantangan, baris: List<BarisTantangan>) {
    Column(Modifier.fillMaxWidth().kartuPutih(24.dp).clip(PytBentuk.r24)) {
        baris.forEachIndexed { i, b ->
            if (i > 0) HorizontalDivider(color = PytWarna.tabelGaris, thickness = 2.dp)
            val berikut = !t.selesai && i == 0
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    .background(if (berikut) PytWarna.tantanganBarisAktif else PytWarna.permukaan)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier.size(32.dp).background(
                        when {
                            t.selesai -> PytWarna.kekuatanKuat
                            berikut -> PytWarna.tantangan
                            else -> PytWarna.trekKekuatan
                        },
                        PytBentuk.bulat,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (t.selesai) IkonGaris(PytIkon.centang, null, PytWarna.permukaan, ukuran = 18.dp)
                    else Text("${i + 1}", style = teks(15.sp, FontWeight.Black), color = if (berikut) PytWarna.permukaan else PytWarna.teksAbu)
                }
                Text(
                    stringResource(namaJenis(b.soal)) + if (b.konsepBab.isNotEmpty()) " · ${b.konsepBab}" else "",
                    Modifier.weight(1f), style = teks(16.sp, FontWeight.Black),
                    color = if (t.selesai || berikut) PytWarna.teks else PytWarna.teksAbu,
                )
                if (berikut) Text(stringResource(R.string.tantangan_berikutnya), style = teks(12.sp, FontWeight.Black), color = PytWarna.tantangan)
            }
        }
    }
}

/** Senin–Minggu: ungu bila tantangan hari itu selesai, hari ini bergaris (mockup 09). */
@Composable
private fun BarisPekan(pekan: List<HariTantangan>, hariIni: LocalDate) {
    val selesai = pekan.count { it.selesai }
    val cd = stringResource(R.string.tantangan_cd_pekan, selesai)
    Row(
        Modifier.fillMaxWidth().kartuPutih(22.dp).padding(horizontal = 14.dp, vertical = 12.dp).clearAndSetSemantics { contentDescription = cd },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(stringResource(R.string.tantangan_pekan), Modifier.weight(1f), style = teks(14.sp, FontWeight.Black), color = PytWarna.teks)
        pekan.forEach { h ->
            Box(
                Modifier.size(24.dp)
                    .background(if (h.selesai) PytWarna.tantangan else PytWarna.trekKekuatan, PytBentuk.r8)
                    .then(if (h.tanggal == hariIni && !h.selesai) Modifier.border(2.dp, PytWarna.tantangan, PytBentuk.r8) else Modifier),
            )
        }
    }
}

@Preview(heightDp = 844)
@Composable
internal fun TantanganPreview() {
    val hari = LocalDate.of(2026, 12, 3)
    PytTheme {
        TantanganIsi(
            TantanganUiState(
                memuat = false,
                tantangan = Tantangan(
                    terkunci = false, tanggal = hari, soal = emptyList(), selesai = false,
                    pekan = (0..6).map { HariTantangan(hari.minusDays(3).plusDays(it.toLong()), it in listOf(0, 1, 3)) },
                    xpSelesai = 10, xpTanpaPetunjuk = 10,
                ),
            ),
            {}, {}, {},
        )
    }
}
