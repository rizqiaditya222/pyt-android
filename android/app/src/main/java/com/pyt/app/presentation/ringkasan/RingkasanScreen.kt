package com.pyt.app.presentation.ringkasan

import com.pyt.app.domain.model.AturanGamifikasi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.R
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.PerintahBaru
import com.pyt.app.domain.model.Ringkasan
import com.pyt.app.domain.model.StatistikSesi
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.presentation.component.BilahProgres
import com.pyt.app.presentation.component.GambarSelebar
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.apakahPenugasan
import com.pyt.app.presentation.component.teksBerkode
import com.pyt.app.presentation.gamifikasi.Efek
import com.pyt.app.presentation.gamifikasi.SuaraSaat
import com.pyt.app.presentation.gamifikasi.XpMelayang
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.peta.IkonTelur
import com.pyt.app.ui.theme.JetBrainsMono
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

@Composable
fun RingkasanScreen(kePeta: () -> Unit, vm: RingkasanViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SuaraSaat(state.ringkasan != null, Efek.SELESAI)
    RingkasanIsi(state, kePeta)
}

/** Ringkasan.dc.html. Ilustrasi atas PNG sementara, Rive `pyt/finish` di M3. */
@Composable
fun RingkasanIsi(state: RingkasanUiState, onKembali: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(0f to PytWarna.langitAtas, 0.6f to PytWarna.loadingLatar)),
    ) {
        val r = state.ringkasan ?: return@Box
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (r.sesi != null) {
                    // Sesi Selesai versi akhir (M11): Pyt merayakan + confetti, XP resmi melayang (M13).
                    Box(contentAlignment = Alignment.Center) {
                        KepalaSesiSelesai()
                        state.hasilXp?.let { h -> h.xpDidapat.takeIf { it > 0 }?.let { XpMelayang(it, Modifier.align(Alignment.BottomCenter), h.apelDidapat) } }
                    }
                } else {
                    // Ilustrasi atas: Rive `pyt/finish` selebar layar (rasio artboard 390 x 387), berjalan berulang.
                    RiveArtboard(
                        RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.SELESAI,
                        Modifier.fillMaxWidth().aspectRatio(RiveKontrak.Ukuran.SELESAI_LEBAR / RiveKontrak.Ukuran.SELESAI_TINGGI),
                        fit = Fit.FIT_WIDTH,
                        properti = RiveKontrak.PYT_DIAM,
                        deskripsi = stringResource(R.string.cd_pyt),
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            Canvas(Modifier.fillMaxSize()) {
                                val k = size.width / 390f
                                drawCircle(Color.White.copy(alpha = 0.55f), 110f * k, Offset(195f * k, 200f * k))
                            }
                            GambarSelebar(R.drawable.pyt_senang, 140.dp, null, Modifier.align(Alignment.Center))
                        }
                    }
                }
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (r.sesi != null) {
                        Text(stringResource(R.string.sesi_judul), style = PytTeks.judulBesar, color = PytWarna.primer)
                        Text(stringResource(R.string.sesi_level, r.levelUrutan), style = PytTeks.label.copy(fontWeight = FontWeight.Bold), color = PytWarna.teksSekunder)
                    } else {
                        Text(stringResource(R.string.ringkasan_judul, r.levelUrutan), style = PytTeks.judulBesar, color = PytWarna.teks)
                    }
                    r.subjudul?.let {
                        Text(teksBerkode(it), style = PytTeks.label.copy(fontWeight = FontWeight.Bold), color = PytWarna.teksSekunder, textAlign = TextAlign.Center)
                    }
                }
                Box(Modifier.padding(horizontal = 14.dp)) { KartuRingkasan(state, r) }
            }
            TombolTebal(
                stringResource(if (r.sesi != null) R.string.sesi_lanjut else R.string.ringkasan_kembali), onKembali,
                Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 32.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KartuRingkasan(state: RingkasanUiState, r: Ringkasan) {
    Column(
        Modifier.fillMaxWidth()
            .bayanganTebal(PytWarna.ringkasanBayangan, PytBayangan.y6, PytBentuk.r26)
            .background(PytWarna.permukaan, PytBentuk.r26)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val sesi = r.sesi
        if (sesi != null) {
            StatistikSesiBaris(sesi, state.hasilXp?.xpDidapat, state.hasilXp?.apelDidapat, state.hasilXp?.poinApel)
            state.hasilXp?.let { h ->
                KartuStreak(h, state.hariIni)
                if (h.targetTercapai) KartuPeti()
                h.lencanaBaru.forEach { KartuLencanaBaru(it) }
            }
        }
        state.bab?.let { KotakBab(it, state) }
        if (sesi == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Statistik("${r.jumlahSoal}", stringResource(R.string.ringkasan_soal), Modifier.weight(1f))
                Statistik("${r.jumlahPercobaan}", stringResource(R.string.ringkasan_percobaan), Modifier.weight(1f))
                Statistik("${r.kesalahanDiatasi.size}", stringResource(R.string.ringkasan_salah_diatasi), Modifier.weight(1f), hijau = true)
            }
        }
        if (sesi != null && sesi.soalDiulang.isNotEmpty()) {
            Judul2(stringResource(R.string.sesi_soal_diulang))
            sesi.soalDiulang.forEach { d ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IkonGaris(PytIkon.centang, null, PytWarna.sukses, ukuran = 18.dp)
                    Text(
                        stringResource(R.string.sesi_soal_nomor, d.nomor) + " · " + d.soal.umpanBalik.let(::teksBerkode).text,
                        style = PytTeks.label.copy(fontWeight = FontWeight.Bold), color = PytWarna.teks,
                    )
                }
            }
        }
        Judul2(stringResource(R.string.ringkasan_dipelajari))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            r.perintahDipelajari.forEach { p ->
                val penugasan = apakahPenugasan(p.kode)
                Chip(
                    p.kode,
                    latar = if (penugasan) PytWarna.kuningLembut else PytWarna.biruBlok,
                    warna = if (penugasan) PytWarna.kuningTeks else PytWarna.primerBayangan,
                    kode = true,
                )
            }
            Chip(r.konsep, PytWarna.konsepLatar, PytWarna.konsepTeks, kode = false)
        }
        if (r.kesalahanDiatasi.isNotEmpty()) {
            Judul2(stringResource(R.string.ringkasan_kesalahan))
            r.kesalahanDiatasi.forEach { k ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IkonGaris(PytIkon.centang, null, PytWarna.sukses, ukuran = 18.dp)
                    Text(teksBerkode(k), style = PytTeks.label.copy(fontWeight = FontWeight.Bold), color = PytWarna.teks)
                }
            }
        }
    }
}

@Composable
private fun KotakBab(bab: Bab, state: RingkasanUiState) {
    val total = state.levelBab.size.coerceAtLeast(1)
    val selesai = state.levelBabSelesai
    val sisa = state.nomorBelumSelesai
    Row(
        Modifier.fillMaxWidth().background(PytWarna.kuningPucat, PytBentuk.r18).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        IkonTelur(44.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.ringkasan_bab, bab.urutan, bab.judul), style = PytTeks.label.copy(fontWeight = FontWeight.Black), color = PytWarna.teks)
            val cd = stringResource(R.string.ringkasan_cd_bab, bab.urutan, selesai, total)
            BilahProgres(
                selesai.toFloat() / total, Modifier.fillMaxWidth().semantics { contentDescription = cd },
                warnaIsi = PytWarna.kuningSorot, warnaTrek = PytWarna.kuningTrek, tinggi = 10.dp, tebalIsi = 10.dp,
            )
            val teks = if (sisa.isEmpty()) {
                stringResource(R.string.ringkasan_telur_ketemu)
            } else {
                stringResource(R.string.ringkasan_telur_sisa, gabungNomor(sisa))
            }
            Text(teks, style = PytTeks.labelKecil.copy(fontWeight = FontWeight.Bold), color = PytWarna.kuningTeks)
        }
    }
}

/** "2", "2 dan 3", "2, 3 dan 4". */
@Composable
private fun gabungNomor(nomor: List<Int>): String =
    if (nomor.size == 1) "${nomor[0]}"
    else stringResource(R.string.ringkasan_dan, nomor.dropLast(1).joinToString(", "), "${nomor.last()}")

@Composable
private fun Statistik(angka: String, label: String, modifier: Modifier, hijau: Boolean = false) {
    Column(
        modifier.background(if (hijau) PytWarna.chipNilai else PytWarna.permukaanBiruMuda, PytBentuk.r16).padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(angka, style = PytTeks.judulLayar.copy(fontSize = 24.sp), color = if (hijau) PytWarna.suksesTua else PytWarna.primerBayangan)
        Text(label, style = PytTeks.labelKecil.copy(fontWeight = FontWeight.Bold), color = if (hijau) PytWarna.suksesTua else PytWarna.teksSekunder, textAlign = TextAlign.Center)
    }
}

/** Tiga kotak Sesi Selesai: XP (perkiraan), akurasi, waktu (SesiSelesai.dc.html). */
@Composable
private fun StatistikSesiBaris(s: StatistikSesi, xpResmi: Int?, apel: Int? = null, poinApel: Int? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val detik = s.durasiMs / 1000
            if (apel != null) {
                KotakSesi(stringResource(R.string.sesi_apel), stringResource(R.string.sesi_apel_nilai, apel), PytWarna.statXp, PytWarna.statXpJudul, PytWarna.statXpNilai, Modifier.weight(1f))
            } else {
                KotakSesi(stringResource(R.string.sesi_xp), stringResource(R.string.sesi_xp_nilai, xpResmi ?: s.xpPerkiraan), PytWarna.statXp, PytWarna.statXpJudul, PytWarna.statXpNilai, Modifier.weight(1f))
            }
            KotakSesi(stringResource(R.string.sesi_akurasi), stringResource(R.string.sesi_akurasi_nilai, s.akurasiPersen), PytWarna.statAkurasi, PytWarna.statAkurasiJudul, PytWarna.statAkurasiNilai, Modifier.weight(1f))
            KotakSesi(stringResource(R.string.sesi_waktu), stringResource(R.string.sesi_waktu_nilai, (detik / 60).toInt(), (detik % 60).toInt()), PytWarna.statWaktu, PytWarna.statWaktuJudul, PytWarna.statWaktuNilai, Modifier.weight(1f))
        }
        // Poin belajar menjadi apel tiap XP_PER_APEL poin (2026-12-05); jelaskan agar "+0 apel" tidak membingungkan.
        if (apel != null && xpResmi != null && poinApel != null) {
            Text(
                stringResource(R.string.hasil_poin_menuju_apel, xpResmi, AturanGamifikasi.XP_PER_APEL, poinApel),
                style = PytTeks.labelKecil.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = PytWarna.teksRedup,
            )
        }
        if (xpResmi == null) Text(stringResource(R.string.sesi_xp_perkiraan), style = PytTeks.labelKecil.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = PytWarna.teksRedup)
    }
}

@Composable
private fun KotakSesi(judul: String, nilai: String, warna: Color, warnaJudul: Color, warnaNilai: Color, modifier: Modifier) {
    Column(modifier.border(2.dp, warna, PytBentuk.r18).clip(PytBentuk.r18), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            judul, Modifier.fillMaxWidth().background(warna).padding(4.dp),
            style = PytTeks.labelKecil.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = warnaJudul, textAlign = TextAlign.Center,
        )
        Text(nilai, Modifier.padding(vertical = 10.dp), style = PytTeks.judulLayar.copy(fontSize = 22.sp), color = warnaNilai)
    }
}

@Composable
private fun Judul2(teks: String) {
    Text(teks, style = PytTeks.label.copy(fontWeight = FontWeight.Black), color = PytWarna.teksSekunder)
}

@Composable
private fun Chip(teks: String, latar: Color, warna: Color, kode: Boolean) {
    Text(
        teks,
        Modifier.background(latar, PytBentuk.r10).padding(horizontal = 10.dp, vertical = 6.dp),
        style = if (kode) PytTeks.kode.copy(fontFamily = JetBrainsMono, fontSize = 14.sp) else PytTeks.label.copy(fontSize = 14.sp),
        color = warna,
    )
}

/** Data contoh L01 untuk Preview dan tangkapan layar: 4 percobaan, 2 kesalahan diatasi. */
val ringkasanContoh = RingkasanUiState(
    ringkasan = Ringkasan(
        levelUrutan = 1, subjudul = "Namaku Pyt!", jumlahSoal = 1, jumlahPercobaan = 4,
        kesalahanDiatasi = listOf("Menulis `\"nama\"` dengan tanda kutip", "Menyebut variabel sebelum diisi"),
        perintahDipelajari = listOf(PerintahBaru("nama = nilai", "simpan nilai ke variabel"), PerintahBaru("print()", "Pyt menyebutkan")),
        konsep = "Variabel dan print",
    ),
    bab = Bab(1, "Bukit Sarang", "Variabel"),
    levelBab = listOf(
        LevelPeta(InfoLevel("L01", 1, 1, "Menetas", true), StatusLevel.SELESAI, 1),
        LevelPeta(InfoLevel("L02", 1, 2, "Suara Pertama", true), StatusLevel.TERBUKA, 1),
        LevelPeta(InfoLevel("L05", 1, 3, "Salam", false), StatusLevel.TERKUNCI, null),
    ),
)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun RingkasanPreview() {
    PytTheme { RingkasanIsi(ringkasanContoh) {} }
}
