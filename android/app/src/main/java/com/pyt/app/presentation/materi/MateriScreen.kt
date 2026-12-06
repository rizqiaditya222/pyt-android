package com.pyt.app.presentation.materi

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.presentation.kamus.IsiKartuKamus
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import kotlinx.coroutines.launch

@Composable
fun MateriScreen(keSoal: (levelId: String, keMisi: Boolean) -> Unit, tutup: () -> Unit, vm: MateriViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.selesai) {
        if (state.selesai) {
            keSoal(state.levelId, state.keMisi)
            vm.navigasiSelesai()
        }
    }
    MateriIsi(state, vm::lanjutKeSoal, tutup)
}

/** Kartu materi digeser satu per satu; tombol bawah "Lanjut", lalu "Mulai latihan" di kartu terakhir. */
@Composable
fun MateriIsi(state: MateriUiState, onMulai: () -> Unit, onTutup: () -> Unit) {
    val halaman = rememberPagerState { state.kartu.size }
    val lingkup = rememberCoroutineScope()
    BackHandler {
        if (halaman.currentPage > 0) lingkup.launch { halaman.animateScrollToPage(halaman.currentPage - 1) } else onTutup()
    }
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(PytWarna.ulangLangit[0], PytWarna.ulangLangit[2])))
            .statusBarsPadding().navigationBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TombolBulat(stringResource(R.string.tutup), onTutup, latar = PytWarna.permukaan, bayangan = PytWarna.balonBayangan) {
                IkonGaris(PytIkon.tutup, stringResource(R.string.tutup), PytWarna.teks)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.materi_label, state.urutan),
                    style = teks(13.sp, FontWeight.Black).copy(letterSpacing = 1.sp), color = PytWarna.jenisBiruTeks,
                )
                Text(
                    stringResource(R.string.materi_judul, state.judul), Modifier.semantics { heading() },
                    style = teks(18.sp, FontWeight.Black), color = PytWarna.teks, maxLines = 1,
                )
            }
            if (state.bisaLewati) {
                TextButton(onMulai) { Text(stringResource(R.string.materi_lewati), style = teks(15.sp, FontWeight.Black), color = PytWarna.primer) }
            }
        }
        if (!state.dimuat || state.kartu.isEmpty()) return@Column
        Text(
            stringResource(R.string.materi_ajakan),
            Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp),
            style = teks(14.sp, FontWeight.Bold), color = PytWarna.teksAbu,
        )
        HorizontalPager(halaman, Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.Top) { i ->
            IsiKartuKamus(state.kartu[i], Modifier.fillMaxSize())
        }
        TitikHalaman(halaman, Modifier.align(Alignment.CenterHorizontally))
        val terakhir = halaman.currentPage == state.kartu.lastIndex
        TombolTebal(
            stringResource(
                when {
                    !terakhir -> R.string.lanjut
                    state.keMisi -> R.string.materi_mulai_misi
                    else -> R.string.materi_mulai_latihan
                },
            ),
            { if (terakhir) onMulai() else lingkup.launch { halaman.animateScrollToPage(halaman.currentPage + 1) } },
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 18.dp),
            bentuk = PytBentuk.r18, gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp),
        )
    }
}

@Composable
private fun TitikHalaman(halaman: PagerState, modifier: Modifier) {
    if (halaman.pageCount < 2) return
    val cd = stringResource(R.string.materi_cd_halaman, halaman.currentPage + 1, halaman.pageCount)
    Row(modifier.clearAndSetSemantics { contentDescription = cd }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(halaman.pageCount) { i ->
            val aktif = i == halaman.currentPage
            Box(
                Modifier.height(8.dp).width(if (aktif) 22.dp else 8.dp)
                    .background(if (aktif) PytWarna.primer else PytWarna.garisLembut, PytBentuk.pill),
            )
        }
    }
}

private val kartuContoh = listOf(
    KartuKamus(
        "print", "L01", 1, "print()", "Menampilkan teks ke layar",
        "print() menampilkan isi di dalam kurung ke layar. Setiap print() membuat satu baris keluaran baru.",
        "print(\"Halo\")\nprint(\"Aku Pyt\")", listOf("Halo", "Aku Pyt"), "Tanda kurung harus berpasangan: buka ( lalu tutup ).", false,
    ),
    KartuKamus("teks", "L01", 1, "\"teks\"", "Teks diapit tanda kutip", "", "", emptyList(), "", false),
)

val materiContoh = MateriUiState(levelId = "L01", urutan = 1, judul = "Menetas", kartu = kartuContoh, dimuat = true)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MateriPreview() {
    PytTheme { MateriIsi(materiContoh, {}, {}) }
}
