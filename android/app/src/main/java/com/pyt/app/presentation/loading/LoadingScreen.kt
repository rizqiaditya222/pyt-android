package com.pyt.app.presentation.loading

import app.rive.runtime.kotlin.core.Fit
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

/** Loading.dc.html: Pyt (PNG sementara, Rive `pyt/full` di M3), bilah progres, teks. */
@Composable
fun LoadingIsi(state: LoadingUiState, modifier: Modifier = Modifier) {
    val progres by animateFloatAsState(state.progres.coerceAtLeast(0.1f), label = "progresLoading")
    Column(
        modifier.fillMaxSize().background(PytWarna.loadingLatar).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Rive `pyt/full` di depan awan `pyt/cloud` (keputusan pemilik proyek, M3).
        Box(Modifier.fillMaxWidth().height(360.dp), contentAlignment = Alignment.Center) {
            RiveArtboard(
                RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.AWAN,
                Modifier.fillMaxWidth().aspectRatio(RiveKontrak.Ukuran.AWAN_LEBAR / RiveKontrak.Ukuran.AWAN_TINGGI),
                fit = Fit.FIT_WIDTH,
            )
            RiveArtboard(
                RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.UTUH, Modifier.size(width = 250.dp, height = 360.dp),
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

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LoadingPreview() {
    PytTheme { LoadingIsi(LoadingUiState(progres = 0.6f)) }
}
