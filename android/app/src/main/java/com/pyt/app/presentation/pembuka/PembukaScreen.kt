package com.pyt.app.presentation.pembuka

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.presentation.component.IkonStatusBarTerang
import com.pyt.app.presentation.component.BalonUcapan
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.peragaan.PanggungLevel
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.ui.theme.JetBrainsMono
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

@Composable
fun PembukaScreen(keTujuan: (String, TujuanPembuka) -> Unit, tutup: () -> Unit, vm: PembukaViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.tujuan) {
        state.tujuan?.let {
            keTujuan(state.levelId, it)
            vm.navigasiSelesai()
        }
    }
    LaunchedEffect(state.gagal) { if (state.gagal) tutup() }
    PembukaIsi(state, vm::mulai, tutup)
}

/** PembukaLevel.dc.html: panggung level dengan balon Pyt, lalu kartu isi level. */
@Composable
fun PembukaIsi(state: PembukaUiState, onMulai: () -> Unit, onTutup: () -> Unit) {
    IkonStatusBarTerang(state.artboard in RiveKontrak.Artboard.PANGGUNG_GELAP)
    Box(Modifier.fillMaxSize().background(PytWarna.permukaan)) {
        PanggungLevel(ekspresi = RiveKontrak.Ekspresi.NETRAL, balon = null, tinggi = 380.dp, artboard = state.artboard, penuh = true)
        state.balon?.let {
            BalonUcapan(
                it, Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 70.dp, end = 16.dp),
                lebarMaksimal = 200.dp,
            )
        }
        Column(Modifier.fillMaxSize().padding(top = 352.dp)) {
            Column(
                Modifier.weight(1f).fillMaxWidth()
                    .background(PytWarna.permukaan, PytBentuk.lembarBawah)
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (state.dimuat) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        IsiPembuka(state)
                    }
                    TombolTebal(
                        stringResource(R.string.pembuka_mulai), onMulai, Modifier.fillMaxWidth(),
                        bentuk = PytBentuk.r18, gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp),
                    )
                }
            }
        }
        TombolBulat(
            stringResource(R.string.tutup), onTutup,
            Modifier.statusBarsPadding().padding(start = 10.dp, top = 10.dp),
            latar = PytWarna.permukaan, bayangan = PytWarna.balonBayangan,
        ) { IkonGaris(PytIkon.tutup, stringResource(R.string.tutup), PytWarna.teks) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IsiPembuka(state: PembukaUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            stringResource(R.string.pembuka_level_bab, state.urutan, state.bab),
            style = PytTeks.labelKecil.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp), color = PytWarna.primer,
        )
        Text(state.judul, style = PytTeks.judulLayar, color = PytWarna.teks)
    }
    if (state.perintahBaru.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.perintahBaru.forEach { kode ->
                // Perintah aksi Pyt (`pyt.*`) disorot kuning sebagai perintah baru (PembukaLevel.dc.html).
                if (kode.startsWith("pyt.")) {
                    Text(
                        stringResource(R.string.pembuka_perintah_baru, kode),
                        Modifier.background(PytWarna.chipPerintahBaruLatar, PytBentuk.r10).padding(horizontal = 10.dp, vertical = 5.dp),
                        style = PytTeks.labelKecil, color = PytWarna.chipPerintahBaruTeks,
                    )
                } else {
                    Text(
                        kode,
                        Modifier.background(PytWarna.jenisBiruLatar, PytBentuk.r10).padding(horizontal = 10.dp, vertical = 5.dp),
                        style = PytTeks.kode.copy(fontFamily = JetBrainsMono, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                        color = PytWarna.jenisBiruTeks,
                    )
                }
            }
        }
    }
    val cd = stringResource(R.string.pembuka_cd_isi, state.jumlahLatihan)
    Column(
        Modifier.fillMaxWidth().background(PytWarna.kotakIsiLevel, PytBentuk.r22).padding(14.dp)
            .semantics(mergeDescendants = true) { contentDescription = cd },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(R.string.pembuka_isi_level), style = PytTeks.label.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = PytWarna.teks)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(state.jumlahLatihan) {
                Box(Modifier.weight(1f).height(12.dp).background(PytWarna.segmenPembuka, PytBentuk.pill))
            }
            Box(
                Modifier.size(30.dp).bayanganTebal(PytWarna.tombolKuningBayangan, PytBayangan.y3, PytBentuk.bulat)
                    .background(PytWarna.tombolKuning, PytBentuk.bulat),
                contentAlignment = Alignment.Center,
            ) { IkonGaris(PytIkon.bintang, null, PytWarna.chipPerintahBaruTeks, ukuran = 15.dp) }
        }
        Row(Modifier.fillMaxWidth()) {
            Text(
                pluralStringResource(R.plurals.pembuka_latihan, state.jumlahLatihan, state.jumlahLatihan),
                Modifier.weight(1f), style = PytTeks.labelKecil, color = PytWarna.teksSekunder,
            )
            Text(stringResource(R.string.pembuka_misi), style = PytTeks.labelKecil, color = PytWarna.statXpNilai)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        KotakInfo(PytIkon.jam, stringResource(R.string.pembuka_menit, state.menit), Modifier.weight(1f))
        KotakInfo(PytIkon.petir, stringResource(R.string.pembuka_xp, state.xpMaksimal), Modifier.weight(1f))
    }
}

@Composable
private fun KotakInfo(ikon: androidx.compose.ui.graphics.vector.ImageVector, teks: String, modifier: Modifier) {
    Row(
        modifier.border(2.dp, PytWarna.pilihanGaris, PytBentuk.r16).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IkonGaris(ikon, null, PytWarna.primer, ukuran = 18.dp)
        Text(teks, style = PytTeks.label.copy(fontSize = 14.sp), color = PytWarna.teks)
    }
}

/** Contoh L07 untuk Preview dan tangkapan layar. */
val pembukaContoh = PembukaUiState(
    levelId = "L07", urutan = 7, bab = 3, judul = "Menyeberangi Batu",
    balon = "Sungainya deras! Ada tiga batu dan tepi seberang. Bantu aku berlatih dulu, ya!",
    perintahBaru = listOf("for i in range():", "pyt.lompat()"),
    jumlahLatihan = 6, xpMaksimal = 21, dimuat = true,
)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun PembukaPreview() {
    PytTheme { PembukaIsi(pembukaContoh, {}, {}) }
}
