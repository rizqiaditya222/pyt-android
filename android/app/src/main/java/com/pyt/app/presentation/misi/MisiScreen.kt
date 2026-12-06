package com.pyt.app.presentation.misi

import androidx.compose.ui.graphics.Brush
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.peragaan.RiveArtboard
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.Misi
import com.pyt.app.domain.model.PerintahBaru
import com.pyt.app.presentation.component.IkonStatusBarTerang
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.apakahPenugasan
import com.pyt.app.presentation.component.kodeBerwarna
import com.pyt.app.presentation.component.teksBerkode
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

@Composable
fun MisiScreen(keSusun: (String, Int) -> Unit, tutup: () -> Unit, vm: MisiViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.mulai) {
        if (state.mulai) {
            keSusun(state.levelId, state.soal)
            vm.navigasiSelesai()
        }
    }
    LaunchedEffect(state.gagal) { if (state.gagal) tutup() }
    MisiIsi(state, onMulai = vm::mulai, onTutup = tutup)
}

/** Misi.dc.html */
@Composable
fun MisiIsi(state: MisiUiState, onMulai: () -> Unit, onTutup: () -> Unit) {
    IkonStatusBarTerang(state.artboard in RiveKontrak.Artboard.PANGGUNG_GELAP)
    BoxWithConstraints(Modifier.fillMaxSize().background(PytWarna.latarLangit)) {
        // Ilustrasi atas: panggung Rive level ini (neutral), diperbesar sampai memenuhi area atas
        // (keputusan pemilik proyek 2026-12-02). Sisi adegan yang terpotong diatur RiveKontrak.Artboard.rataMisi.
        Box(
            Modifier.fillMaxWidth().height(maxHeight * (430f / 844f) + 28.dp).background(PytWarna.langitLevel1),
            contentAlignment = Alignment.BottomCenter,
        ) {
            RiveArtboard(
                RiveKontrak.Berkas.PYT, state.artboard,
                Modifier.fillMaxSize(),
                fit = Fit.COVER, alignment = RiveKontrak.Artboard.rataMisi(state.levelId),
                ekspresi = RiveKontrak.Ekspresi.NETRAL,
                properti = RiveKontrak.PYT_DIAM,
                deskripsi = stringResource(R.string.cd_pyt),
            ) {
                Image(
                    painterResource(R.drawable.misi_pyt_penasaran), null, Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop, alignment = BiasAlignment(-0.4f, -0.4f),
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 10.dp, top = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val label = if (state.jumlahSoal > 1) {
                stringResource(R.string.misi_level_soal, state.levelUrutan, state.soal + 1, state.jumlahSoal)
            } else {
                stringResource(R.string.misi_level, state.levelUrutan)
            }
            Text(
                label,
                Modifier.background(PytWarna.permukaan.copy(alpha = 0.92f), PytBentuk.r14).padding(horizontal = 12.dp, vertical = 6.dp),
                style = PytTeks.label.copy(fontSize = 14.sp), color = PytWarna.teksSekunder,
            )
            TombolBulat(stringResource(R.string.tutup), onTutup, latar = PytWarna.permukaan.copy(alpha = 0.92f)) {
                IkonGaris(PytIkon.tutup, stringResource(R.string.tutup), PytWarna.teks)
            }
        }
        val misi = state.misi ?: return@BoxWithConstraints
        val tinggiLayar = maxHeight
        Column(Modifier.fillMaxSize()) {
            Spacer(Modifier.height(tinggiLayar * (430f / 844f)))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    Modifier.fillMaxSize()
                        .background(PytWarna.permukaan, PytBentuk.lembarBawah)
                        .navigationBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 30.dp, bottom = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(misi.judul, style = PytTeks.judulLayar, color = PytWarna.teks)
                        Text(teksBerkode(misi.teks), style = PytTeks.isiLembar.copy(fontSize = 18.sp, lineHeight = 1.45.em), color = PytWarna.teks)
                        if (misi.perintahBaru.isNotEmpty()) PerintahBaruKartu(misi.perintahBaru)
                    }
                    TombolTebal(stringResource(R.string.misi_mulai), onMulai, Modifier.fillMaxWidth())
                }
                LencanaMisi(Modifier.offset(x = 20.dp, y = (-18).dp))
            }
        }
    }
}

@Composable
private fun LencanaMisi(modifier: Modifier) {
    Row(
        modifier.bayanganTebal(PytWarna.kuningBayangan, PytBayangan.y4, PytBentuk.r14)
            .background(PytWarna.kuning, PytBentuk.r14)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        IkonGaris(PytIkon.target, null, PytWarna.teks, ukuran = 16.dp)
        Text(stringResource(R.string.misi_label), style = PytTeks.label.copy(fontWeight = FontWeight.Black), color = PytWarna.teks)
    }
}

@Composable
private fun PerintahBaruKartu(perintah: List<PerintahBaru>) {
    Column(
        Modifier.fillMaxWidth().background(PytWarna.permukaanLembut, PytBentuk.r16).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.misi_perintah_baru), style = PytTeks.labelKecil, color = PytWarna.teksSekunder)
        perintah.forEach { p ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val penugasan = apakahPenugasan(p.kode)
                Text(
                    kodeBerwarna(p.kode),
                    Modifier.bayanganTebal(if (penugasan) PytWarna.kuningLembutBayangan else PytWarna.misiPrintBayangan, PytBayangan.y3, PytBentuk.r10)
                        .background(if (penugasan) PytWarna.kuningLembut else PytWarna.misiPrintLatar, PytBentuk.r10)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    style = PytTeks.kode.copy(fontSize = 14.sp),
                )
                Text(teksBerkode(p.arti), style = PytTeks.label.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = PytWarna.teksSekunder)
            }
        }
    }
}

/** Data contoh untuk Preview dan tangkapan layar (L01). */
val misiContoh = MisiUiState(
    levelId = "L01", levelUrutan = 1, soal = 0, jumlahSoal = 1,
    misi = Misi(
        "Namaku",
        "Beri naga kecil ini nama Pyt, lalu minta ia menyebutkan namanya.",
        listOf(PerintahBaru("nama = nilai", "simpan nilai ke variabel"), PerintahBaru("print()", "Pyt menyebutkan")),
    ),
)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MisiPreview() {
    PytTheme { MisiIsi(misiContoh, {}, {}) }
}
