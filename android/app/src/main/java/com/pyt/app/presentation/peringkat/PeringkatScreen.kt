package com.pyt.app.presentation.peringkat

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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.ui.theme.bayanganTebal
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.Peringkat
import com.pyt.app.domain.model.PesertaPeringkat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.presentation.review.KepalaTab
import com.pyt.app.presentation.gamifikasi.gambarFotoProfil
import com.pyt.app.domain.model.FotoProfil
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.pyt.app.presentation.ringkasan.LatarAwan
import androidx.compose.foundation.layout.statusBarsPadding
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import java.time.LocalDate

@Composable
fun PeringkatScreen(vm: PeringkatViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.muat() }
    PeringkatIsi(state, vm::muat)
}

@Composable
fun PeringkatIsi(state: PeringkatUiState, onMuatUlang: () -> Unit) {
    val p = state.peringkat
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PytWarna.ulangLangit[1], PytWarna.ulangLangit[2]))),
    ) {
        val tinggiLayar = maxHeight
        // Awan Rive `cloud` di belakang podium (permintaan pemilik proyek 2026-12-06).
        LatarAwan(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 40.dp))
        var tinggiAtas by remember { mutableStateOf(0.dp) }
        val kepadatan = LocalDensity.current
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(Modifier.onSizeChanged { tinggiAtas = with(kepadatan) { it.height.toDp() } }) {
                KepalaTab(
                    stringResource(R.string.peringkat_judul),
                    subjudul = p?.let {
                        if (it.sisaHari <= 0) stringResource(R.string.peringkat_berakhir_hari_ini)
                        else stringResource(R.string.peringkat_berakhir, it.sisaHari)
                    },
                    tengah = true,
                )
                when {
                    p == null && state.memuat -> Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PytWarna.primer)
                    }
                    p == null -> Column(Modifier.padding(18.dp).kartuPutih(24.dp).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(stringResource(R.string.peringkat_gagal), style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksAbu)
                        TombolTebal(stringResource(R.string.umum_coba_lagi), onMuatUlang, Modifier.fillMaxWidth())
                    }
                    else -> Podium(p.peserta.take(3))
                }
            }
            if (p != null) {
                // Panel daftar putih mengisi sampai bilah bawah, seperti mockup.
                Column(
                    Modifier.fillMaxWidth().heightIn(min = (tinggiLayar - tinggiAtas).coerceAtLeast(0.dp)).padding(horizontal = 12.dp)
                        .background(PytWarna.permukaan, PytBentuk.lembarBawah)
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val sisa = p.peserta.drop(3)
                    if (sisa.isEmpty()) {
                        Text(stringResource(R.string.peringkat_sedikit), Modifier.padding(8.dp), style = teks(14.sp, FontWeight.Bold), color = PytWarna.teksAbu)
                    }
                    sisa.forEach { BarisPeserta(it) }
                }
            }
        }
    }
}

@Composable
private fun Avatar(peserta: PesertaPeringkat, ukuran: Dp) {
    val (latar, huruf) = when {
        peserta.kamu -> PytWarna.primer to PytWarna.permukaan
        peserta.peringkat == 1 -> PytWarna.tombolKuning to PytWarna.chipPerintahBaruTeks
        else -> PytWarna.avatarPeringkat[(peserta.peringkat - 2) % PytWarna.avatarPeringkat.size]
    }
    val juara = peserta.peringkat == 1 && !peserta.kamu
    Box(
        Modifier.size(ukuran)
            .then(if (juara) Modifier.bayanganTebal(PytWarna.tombolKuningBayangan, 4.dp, PytBentuk.bulat) else Modifier)
            .background(latar, PytBentuk.bulat),
        contentAlignment = Alignment.Center,
    ) {
        val foto = peserta.fotoProfil
        if (foto != null) {
            // Foto pilihan peserta (2026-12-06); cincin warna peringkat tetap terlihat di tepinya.
            Image(
                painterResource(gambarFotoProfil(foto)), null,
                Modifier.fillMaxSize().padding(3.dp).clip(PytBentuk.bulat).background(PytWarna.permukaan, PytBentuk.bulat),
                contentScale = ContentScale.Crop,
            )
        } else {
            Text(peserta.nama.take(1).uppercase(), style = teks((ukuran.value * 0.42f).sp, FontWeight.Black), color = huruf)
        }
    }
}

/** Tiga teratas (urutan tampil 2–1–3), bila ada. */
@Composable
private fun Podium(tiga: List<PesertaPeringkat>) {
    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(1, 0, 2).mapNotNull { tiga.getOrNull(it) }.forEach { p ->
            val juara = p.peringkat == 1
            val nama = if (p.kamu) stringResource(R.string.peringkat_kamu, p.nama) else p.nama
            val cd = stringResource(R.string.peringkat_cd_baris, p.peringkat, nama, p.xp)
            Column(
                Modifier.width(if (juara) 104.dp else 96.dp).clearAndSetSemantics { contentDescription = cd },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (juara) IkonGaris(PytIkon.mahkota, null, PytWarna.tombolKuning, ukuran = 28.dp)
                Avatar(p, if (juara) 60.dp else 52.dp)
                Text(nama, style = teks(15.sp, FontWeight.Black), color = PytWarna.teks, maxLines = 1)
                Column(
                    Modifier.fillMaxWidth().height(if (juara) 96.dp else if (p.peringkat == 2) 70.dp else 54.dp)
                        .background(if (juara) PytWarna.tombolKuning else PytWarna.permukaan, PytBentuk.lembarBawah),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("${p.peringkat}", style = teks(22.sp, FontWeight.Black), color = if (juara) PytWarna.chipPerintahBaruTeks else PytWarna.teksAbu)
                    Text(stringResource(R.string.peringkat_xp, p.xp), style = teks(12.sp, FontWeight.Black), color = PytWarna.teksAbu)
                }
            }
        }
    }
}

@Composable
private fun BarisPeserta(p: PesertaPeringkat) {
    val nama = if (p.kamu) stringResource(R.string.peringkat_kamu, p.nama) else p.nama
    val cd = stringResource(R.string.peringkat_cd_baris, p.peringkat, nama, p.xp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp)
            .then(
                if (p.kamu) Modifier.background(PytWarna.peringkatKamuLatar, PytBentuk.r18).border(2.dp, PytWarna.primer, PytBentuk.r18)
                else Modifier,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clearAndSetSemantics { contentDescription = cd },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("${p.peringkat}", Modifier.width(24.dp), style = teks(16.sp, FontWeight.Black), color = if (p.kamu) PytWarna.primer else PytWarna.teksAbu)
        Avatar(p, 40.dp)
        Text(nama, Modifier.weight(1f), style = teks(16.sp, FontWeight.Black), color = PytWarna.teks, maxLines = 1)
        Text(stringResource(R.string.peringkat_xp, p.xp), style = teks(16.sp, FontWeight.Black), color = if (p.kamu) PytWarna.primer else PytWarna.teksAbu)
    }
}

@Preview(heightDp = 844)
@Composable
internal fun PeringkatPreview() {
    val nama = listOf("Ayu", "Dimas", "Nadia", "Fajar", "Rizqi", "Sinta")
    PytTheme {
        PeringkatIsi(
            PeringkatUiState(
                memuat = false,
                peringkat = Peringkat(
                    LocalDate.of(2026, 11, 30), LocalDate.of(2026, 12, 6), 3,
                    nama.mapIndexed { i, n ->
                        PesertaPeringkat(i + 1, n, 560 - i * 50, kamu = i == 4, fotoProfil = FotoProfil.entries.getOrNull(i))
                    },
                ),
            ),
            {},
        )
    }
}
