package com.pyt.app.presentation.peta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pyt.app.R
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.VarianTombol
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

/**
 * Dialog akun dari tombol akun di Peta (keputusan M5): email pengguna dan tombol Keluar.
 * Layar akun lengkap belum masuk fase 1 (docs/01), dan desainnya belum ada.
 */
@Composable
fun DialogAkun(state: AkunUiState, onKeluar: () -> Unit, onTutup: () -> Unit) {
    Dialog(onDismissRequest = onTutup) { IsiDialogAkun(state, onKeluar, onTutup) }
}

@Composable
fun IsiDialogAkun(state: AkunUiState, onKeluar: () -> Unit, onTutup: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(PytWarna.permukaan, PytBentuk.r16).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(R.string.akun_judul), Modifier.semantics { heading() },
            style = PytTeks.judulLembar.copy(fontSize = 20.sp), color = PytWarna.teks,
        )
        Text(stringResource(R.string.akun_masuk_sebagai), style = PytTeks.labelKecil, color = PytWarna.teksSekunder)
        Text(state.email.orEmpty(), style = PytTeks.isiLembar, color = PytWarna.teks)
        if (state.belumTerkirim) {
            Text(
                stringResource(R.string.akun_belum_terkirim),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = PytTeks.label, color = PytWarna.galatTeks,
            )
        }
        TombolTebal(
            stringResource(R.string.akun_keluar), onKeluar, Modifier.fillMaxWidth().padding(top = 8.dp),
            aktif = !state.sedangKeluar, tinggi = 52.dp,
        )
        TombolTebal(
            stringResource(R.string.akun_batal), onTutup, Modifier.fillMaxWidth(),
            varian = VarianTombol.LEMBUT, aktif = !state.sedangKeluar, tinggi = 52.dp,
        )
    }
}

@Preview(widthDp = 340)
@Composable
private fun DialogAkunPreview() {
    PytTheme { IsiDialogAkun(AkunUiState(email = "pyt@contoh.id", belumTerkirim = true), {}, {}) }
}
