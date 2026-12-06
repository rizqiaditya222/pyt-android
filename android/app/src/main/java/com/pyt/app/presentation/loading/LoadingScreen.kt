package com.pyt.app.presentation.loading

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.peragaan.RiveArtboard
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.presentation.ringkasan.LatarAwan
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.graphics.Brush
import com.pyt.app.presentation.component.BilahProgres
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

@Composable
fun LoadingScreen(keTujuan: (TujuanLoading) -> Unit, vm: LoadingViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.tujuan) { state.tujuan?.let(keTujuan) }
    LoadingIsi(state)
}

/** Loading.dc.html: Pyt (Rive `pyt/head`), bilah progres, teks. */
@Composable
fun LoadingIsi(state: LoadingUiState, modifier: Modifier = Modifier) {
    val progres by animateFloatAsState(state.progres.coerceAtLeast(0.1f), label = "progresLoading")
    Column(
        // Langit bergradasi dan awan (permintaan pemilik proyek 2026-12-06), sama dengan layar soal ulang.
        modifier.fillMaxSize()
            .background(Brush.verticalGradient(0f to PytWarna.ulangLangit[0], 0.55f to PytWarna.ulangLangit[1], 1f to PytWarna.ulangLangit[2]))
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Rive `pyt/head` (keputusan pemilik proyek 2026-12-02; sebelumnya `full` di depan `cloud`).
        Box(Modifier.fillMaxWidth().height(360.dp), contentAlignment = Alignment.Center) {
            LatarAwan(Modifier.requiredWidth(LEBAR_AWAN_LOADING))
            RiveArtboard(
                RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.KEPALA,
                Modifier.width(300.dp).aspectRatio(RiveKontrak.Ukuran.KEPALA_LEBAR / RiveKontrak.Ukuran.KEPALA_TINGGI),
                ekspresi = RiveKontrak.Ekspresi.GEMBIRA,
                properti = RiveKontrak.PYT_DIAM,
                deskripsi = stringResource(R.string.cd_pyt),
            ) {
                Image(painterResource(R.drawable.loading_pyt), null, Modifier.size(width = 200.dp, height = 215.dp))
            }
        }
        val cdProgres = stringResource(R.string.loading_cd_progres)
        BilahProgres(
            progres,
            Modifier.width(200.dp).semantics { contentDescription = cdProgres },
            warnaIsi = PytWarna.loadingProgres,
            warnaTrek = PytWarna.permukaan,
            tinggi = 16.dp,
            tebalIsi = 10.dp,
        )
        Text(
            stringResource(if (state.gagal) R.string.loading_gagal else R.string.loading_teks),
            style = PytTeks.label.copy(fontWeight = FontWeight.Bold),
            color = PytWarna.loadingTeks,
            textAlign = TextAlign.Center,
        )
    }
}

/** Awan selebar layar ponsel umum; kolom loading punya padding samping, jadi lebarnya ditetapkan. */
private val LEBAR_AWAN_LOADING = 420.dp

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LoadingPreview() {
    PytTheme { LoadingIsi(LoadingUiState(progres = 0.6f)) }
}
