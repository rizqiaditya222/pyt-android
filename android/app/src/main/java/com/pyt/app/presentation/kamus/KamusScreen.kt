package com.pyt.app.presentation.kamus

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.KotakKodeSoal
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.barisKetuk
import com.pyt.app.presentation.component.kodeBerwarna
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

@Composable
fun KamusScreen(kembali: () -> Unit, buka: (String) -> Unit, vm: KamusViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    KamusIsi(state, kembali, buka, vm::ubahCari)
}

@Composable
fun KamusIsi(state: KamusUiState, onKembali: () -> Unit, onBuka: (String) -> Unit, onCari: (String) -> Unit) {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PytWarna.ulangLangit[1], PytWarna.ulangLangit[2])))) {
        Column(
            Modifier.fillMaxWidth()
                .bayanganTebal(PytWarna.balonBayangan, PytBayangan.y6, PytBentuk.lembarBawahTerbalik)
                .background(PytWarna.permukaan, PytBentuk.lembarBawahTerbalik)
                .statusBarsPadding()
                .padding(start = 16.dp, end = 18.dp, top = 14.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TombolBulat(stringResource(R.string.cd_kembali), onKembali, latar = PytWarna.tabelKepala) {
                    IkonGaris(PytIkon.kembali, stringResource(R.string.cd_kembali), PytWarna.teks, ukuran = 22.dp)
                }
                Column {
                    Text(stringResource(R.string.kamus_judul), Modifier.semantics { heading() }, style = teks(22.sp, FontWeight.Black), color = PytWarna.teks)
                    Text(stringResource(R.string.kamus_terkumpul, state.terkumpul, state.total), style = teks(13.sp, FontWeight.Bold), color = PytWarna.teksAbu)
                }
            }
            KolomCari(state.cari, onCari)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.bagian.isEmpty() && state.cari.isNotBlank()) {
                Text(stringResource(R.string.kamus_tidak_ketemu), style = teks(15.sp, FontWeight.Bold), color = PytWarna.teksAbu)
            }
            state.bagian.forEach { b ->
                Text(
                    stringResource(R.string.kamus_bab, b.bab?.urutan ?: 0, (b.bab?.konsep ?: "").uppercase()),
                    Modifier.padding(top = 4.dp).semantics { heading() },
                    style = teks(13.sp, FontWeight.Black).copy(letterSpacing = 0.65.sp), color = PytWarna.jenisBiruTeks,
                )
                b.kartu.chunked(2).forEach { baris ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        baris.forEach { k -> KartuKecil(k, k.konsep in state.baru, Modifier.weight(1f)) { onBuka(k.konsep) } }
                        if (baris.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun KolomCari(nilai: String, onUbah: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).background(PytWarna.tabelKepala, PytBentuk.r18).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        IkonGaris(PytIkon.cari, null, PytWarna.teksAbu, ukuran = 20.dp)
        Box(Modifier.weight(1f)) {
            if (nilai.isEmpty()) Text(stringResource(R.string.kamus_cari), style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksAbu)
            BasicTextField(
                nilai, onUbah, Modifier.fillMaxWidth(),
                textStyle = teks(16.sp, FontWeight.Bold).copy(color = PytWarna.teks),
                singleLine = true, cursorBrush = SolidColor(PytWarna.primer),
            )
        }
    }
}

@Composable
private fun KartuKecil(k: KartuKamus, baru: Boolean, modifier: Modifier, onBuka: () -> Unit) {
    val nomorLevel = k.level.removePrefix("L").toIntOrNull() ?: 0
    if (!k.terbuka) {
        Column(
            modifier.background(PytWarna.kartuTerkunci, PytBentuk.r22).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IkonGaris(PytIkon.kunci, stringResource(R.string.cd_terkunci), PytWarna.teksAbu, ukuran = 18.dp)
                Text(k.judul, style = PytTeks.kode.copy(fontSize = 16.sp), color = PytWarna.teksAbu, maxLines = 1)
            }
            Text(stringResource(R.string.kamus_buka_di, nomorLevel), style = teks(13.sp, FontWeight.Bold), color = PytWarna.teksAbu)
        }
        return
    }
    val (latar, bayangan, warnaRingkas) = if (baru) {
        Triple(PytWarna.tombolKuning, PytWarna.tombolKuningBayangan, PytWarna.kartuKamusTeks)
    } else {
        Triple(PytWarna.permukaan, PytWarna.balonBayangan, PytWarna.teksAbu)
    }
    Column(
        modifier.heightIn(min = 80.dp).bayanganTebal(bayangan, PytBayangan.y5, PytBentuk.r22)
            .clip(PytBentuk.r22)
            .background(latar, PytBentuk.r22)
            .barisKetuk(onBuka)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            if (baru) androidx.compose.ui.text.AnnotatedString(k.judul) else kodeBerwarna(k.judul, PytWarna.primer),
            style = PytTeks.kode.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
            color = if (baru) PytWarna.kartuKamusJudul else androidx.compose.ui.graphics.Color.Unspecified,
            maxLines = 1,
        )
        Text(
            if (baru) stringResource(R.string.kamus_baru, k.ringkas) else k.ringkas,
            style = teks(13.sp, if (baru) FontWeight.Black else FontWeight.Bold), color = warnaRingkas,
        )
    }
}

@Composable
fun KartuKamusScreen(kembali: () -> Unit, latih: (String) -> Unit, vm: KartuKamusViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    KartuKamusIsi(state.kartu, kembali, latih)
}

@Composable
fun KartuKamusIsi(k: KartuKamus?, onKembali: () -> Unit, onLatih: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(PytWarna.ulangLangit[0], PytWarna.ulangLangit[2])))
            .statusBarsPadding().navigationBarsPadding(),
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            TombolBulat(stringResource(R.string.cd_kembali), onKembali, latar = PytWarna.permukaan) {
                IkonGaris(PytIkon.kembali, stringResource(R.string.cd_kembali), PytWarna.teks, ukuran = 22.dp)
            }
            if (k != null) {
                Text(stringResource(R.string.kamus_label_kartu, k.bab), style = teks(15.sp, FontWeight.Black).copy(letterSpacing = 1.sp), color = PytWarna.jenisBiruTeks)
            }
        }
        if (k == null) return@Column
        IsiKartuKamus(k, Modifier.weight(1f))
        TombolTebal(stringResource(R.string.kamus_latih), { onLatih(k.konsep) }, Modifier.fillMaxWidth().padding(18.dp))
    }
}

/** Isi kartu Kamus yang bisa digulir: judul dan penjelasan, contoh dan keluarannya, lalu catatan "Ingat". */
@Composable
fun IsiKartuKamus(k: KartuKamus, modifier: Modifier = Modifier) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            Modifier.fillMaxWidth()
                .bayanganTebal(PytWarna.tombolKuningBayangan, PytBayangan.y6, PytBentuk.r28)
                .background(PytWarna.tombolKuning, PytBentuk.r28)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(k.judul, Modifier.semantics { heading() }, style = PytTeks.kode.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold), color = PytWarna.kartuKamusJudul)
            Text(k.penjelasan, style = teks(16.sp, FontWeight.Black), color = PytWarna.kartuKamusTeks)
        }
        Column(Modifier.fillMaxWidth().kartuPutih(26.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.kamus_contoh), style = teks(17.sp, FontWeight.Black), color = PytWarna.teks)
            KotakKodeSoal(k.contoh, ukuran = 16)
            if (k.keluaran.isNotEmpty()) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.kamus_output), Modifier.padding(top = 6.dp), style = teks(13.sp, FontWeight.Black).copy(letterSpacing = 1.sp), color = PytWarna.teksAbu)
                    Text(
                        k.keluaran.joinToString("\n"),
                        Modifier.background(PytWarna.targetLatar, PytBentuk.r10).padding(horizontal = 12.dp, vertical = 6.dp),
                        style = PytTeks.kode.copy(fontSize = 16.sp), color = PytWarna.permukaan,
                    )
                }
            }
        }
        Text(
            stringResource(R.string.kamus_ingat, k.ingat),
            Modifier.fillMaxWidth().background(PytWarna.chipPerintahBaruLatar, PytBentuk.r22).padding(16.dp),
            style = teks(15.sp, FontWeight.Black), color = PytWarna.chipPerintahBaruTeks,
        )
    }
}

private val CONTOH = KartuKamus(
    "else", "L07", 2, "if / else", "Memilih satu dari dua jalan",
    "else dijalankan saat kondisi if bernilai False. Hanya SATU dari dua blok yang dijalankan.",
    "arah = \"kanan\"\nif arah == \"kiri\":\n    print(\"Belok kiri\")\nelse:\n    print(\"Belok kanan\")",
    listOf("Belok kanan"), "else tidak punya kondisi, langsung diikuti titik dua.", true,
)

@Preview(heightDp = 844)
@Composable
internal fun KamusPreview() {
    PytTheme {
        KamusIsi(
            KamusUiState(
                bagian = listOf(
                    BagianKamus(
                        Bab(2, "Hutan Jamur", "Percabangan"),
                        listOf(CONTOH, CONTOH.copy(konsep = "perbandingan", judul = "==  !=", ringkas = "Operator perbandingan"), CONTOH.copy(konsep = "elif", judul = "elif", level = "L10", terbuka = false)),
                    ),
                ),
                terkumpul = 8, total = 20, baru = setOf("else"),
            ),
            {}, {}, {},
        )
    }
}

@Preview(heightDp = 844)
@Composable
internal fun KartuKamusPreview() {
    PytTheme { KartuKamusIsi(CONTOH, {}, {}) }
}
