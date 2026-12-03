package com.pyt.app.presentation.lencana

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.pyt.app.R
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.Lencana
import com.pyt.app.domain.model.ProgresLencana
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.presentation.component.garisPutus
import com.pyt.app.presentation.gamifikasi.BilahPersen
import com.pyt.app.presentation.gamifikasi.KepalaPutih
import com.pyt.app.presentation.gamifikasi.gambarLencana
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.latarLangitM11
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LencanaUiState(val lencana: List<Lencana> = emptyList()) {
    val terbuka: Int get() = lencana.count { it.terbuka }
    val hampir: Lencana? get() = AturanGamifikasi.hampirTerbuka(lencana)
}

@HiltViewModel
class LencanaViewModel @Inject constructor(private val gamifikasi: GamifikasiRepository) : ViewModel() {
    val state: StateFlow<LencanaUiState> = gamifikasi.lencana.map(::LencanaUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LencanaUiState())

    init {
        viewModelScope.launch { gamifikasi.segarkan() }
    }
}

@Composable
fun LencanaScreen(kembali: () -> Unit, vm: LencanaViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LencanaIsi(state, kembali)
}

@Composable
fun LencanaIsi(state: LencanaUiState, onKembali: () -> Unit) {
    Column(Modifier.fillMaxSize().background(latarLangitM11)) {
        KepalaPutih(
            stringResource(R.string.lencana_judul), onKembali,
            stringResource(R.string.lencana_jumlah, state.terbuka, state.lencana.size),
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            state.hampir?.let { KartuHampir(it) }
            Text(stringResource(R.string.lencana_koleksi), Modifier.semantics { heading() }, style = teks(16.sp, FontWeight.Black), color = PytWarna.teks)
            // Grid 3 kolom (gap 12 x 10). Terbuka dulu, urutan server dipertahankan.
            val urut = state.lencana.sortedByDescending { it.terbuka }
            urut.chunked(3).forEach { baris ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    baris.forEach { SelLencana(it, Modifier.weight(1f)) }
                    repeat(3 - baris.size) { Box(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun KartuHampir(l: Lencana) {
    Row(
        Modifier.fillMaxWidth().kartuPutih(22.dp).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(64.dp).background(PytWarna.chipPerintahBaruLatar, androidx.compose.foundation.shape.CircleShape)
                .garisPutus(PytWarna.lencanaHampir, 32.dp, 3.dp),
            contentAlignment = Alignment.Center,
        ) { Image(painterResource(gambarLencana(l.kode, false)), null, Modifier.size(44.dp)) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.lencana_hampir),
                style = teks(12.sp, FontWeight.Black).copy(letterSpacing = 0.05.em), color = PytWarna.statXpNilai,
            )
            Text(stringResource(R.string.lencana_hampir_judul, l.nama, l.syarat), style = teks(16.sp, FontWeight.Black).copy(lineHeight = 1.2.em), color = PytWarna.teks)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BilahPersen(l.progres.nilai.toFloat() / l.progres.target, PytWarna.lencanaHampir, Modifier.weight(1f), tinggi = 10.dp)
                Text(stringResource(R.string.lencana_progres, l.progres.nilai, l.progres.target), style = teks(12.sp, FontWeight.Black), color = PytWarna.teks)
            }
        }
    }
}

@Composable
private fun SelLencana(l: Lencana, modifier: Modifier) {
    val cd = if (l.terbuka) "${l.nama}. ${l.syarat}" else stringResource(R.string.lencana_cd_terkunci, l.nama) + ". " + l.syarat
    Column(
        modifier.clearAndSetSemantics { contentDescription = cd },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Image(painterResource(gambarLencana(l.kode, l.terbuka)), null, Modifier.size(76.dp))
        Text(
            l.nama, style = teks(12.sp, FontWeight.Black).copy(lineHeight = 1.2.em),
            color = if (l.terbuka) PytWarna.teks else PytWarna.teksAbu, textAlign = TextAlign.Center,
        )
        Text(l.syarat, style = teks(11.sp, FontWeight.Bold).copy(lineHeight = 1.2.em), color = PytWarna.teksAbu, textAlign = TextAlign.Center)
    }
}

/** Sembilan lencana P1 untuk Preview dan tangkapan layar (nama dari backend `aturan/lencana.js`). */
val lencanaContoh = LencanaUiState(
    listOf(
        Lencana("baru_menetas", "Baru Menetas", "Selesaikan Level 1", true, ProgresLencana(1, 1)),
        Lencana("bab1", "Penjaga Sarang", "Selesaikan Bab 1", true, ProgresLencana(3, 3)),
        Lencana("bab2", "Penjelajah Hutan", "Selesaikan Bab 2 (sapa Mira)", false, ProgresLencana(1, 3)),
        Lencana("bab3", "Penyeberang Sungai", "Selesaikan Bab 3 (sapa Kai)", false, ProgresLencana(0, 3)),
        Lencana("bab4", "Penakluk Tebing", "Selesaikan Bab 4 (sapa Rin)", false, ProgresLencana(0, 3)),
        Lencana("reuni", "Reuni Keluarga", "Sapa Mira, Kai, dan Rin", false, ProgresLencana(0, 3)),
        Lencana("streak3", "Percikan", "Streak 3 hari", true, ProgresLencana(3, 3)),
        Lencana("streak7", "Api Kecil", "Streak 7 hari", false, ProgresLencana(5, 7)),
        Lencana("tanpa_cela", "Tanpa Cela", "Satu level tanpa salah", false, ProgresLencana(0, 1)),
    ),
)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LencanaPreview() {
    PytTheme { LencanaIsi(lencanaContoh) {} }
}
