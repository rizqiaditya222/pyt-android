package com.pyt.app.presentation.pengaturan

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.PilihanTarget
import com.pyt.app.presentation.gamifikasi.KepalaPutih
import com.pyt.app.presentation.gamifikasi.Sakelar
import com.pyt.app.presentation.gamifikasi.barisKetuk
import com.pyt.app.presentation.gamifikasi.formatJam
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.latarLangitM11
import com.pyt.app.presentation.gamifikasi.namaTarget
import com.pyt.app.presentation.gamifikasi.rememberMintaIzinNotifikasi
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

@Composable
fun PengaturanScreen(kembali: () -> Unit, vm: PengaturanViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mintaIzin = rememberMintaIzinNotifikasi { boleh -> vm.aturPengingat(boleh) }
    PengaturanIsi(
        state,
        onKembali = kembali,
        aksi = AksiPengaturan(
            bukaTarget = vm::bukaPilihTarget,
            tutupTarget = vm::tutupPilihTarget,
            pilihTarget = vm::pilihTarget,
            pengingat = { aktif -> if (aktif) mintaIzin() else vm.aturPengingat(false) },
            ubahJam = {
                val m = state.pengaturan.jamPengingat
                TimePickerDialog(context, { _, j, mn -> vm.aturJam(j * 60 + mn) }, m / 60, m % 60, true).show()
            },
            animasi = vm::aturAnimasi,
            getaran = vm::aturGetaran,
            efekSuara = vm::aturEfekSuara,
            tutorial = vm::ulangiTutorial,
            bukaMasukan = vm::bukaMasukan,
            tutupMasukan = vm::tutupMasukan,
            kirimMasukan = vm::kirimMasukan,
            keluar = vm::keluar,
        ),
    )
}

class AksiPengaturan(
    val bukaTarget: () -> Unit = {},
    val tutupTarget: () -> Unit = {},
    val pilihTarget: (PilihanTarget) -> Unit = {},
    val pengingat: (Boolean) -> Unit = {},
    val ubahJam: () -> Unit = {},
    val animasi: (Boolean) -> Unit = {},
    val getaran: (Boolean) -> Unit = {},
    val efekSuara: (Boolean) -> Unit = {},
    val tutorial: () -> Unit = {},
    val bukaMasukan: () -> Unit = {},
    val tutupMasukan: () -> Unit = {},
    val kirimMasukan: (String) -> Unit = {},
    val keluar: () -> Unit = {},
)

@Composable
fun PengaturanIsi(state: PengaturanUiState, onKembali: () -> Unit, aksi: AksiPengaturan) {
    val a = state.pengaturan
    Column(Modifier.fillMaxSize().background(latarLangitM11)) {
        KepalaPutih(stringResource(R.string.atur_judul), onKembali)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            JudulBagian(stringResource(R.string.atur_belajar), atas = false)
            Kelompok {
                BarisNilai(
                    stringResource(R.string.atur_target),
                    stringResource(R.string.atur_target_nilai, namaTarget(state.target), state.target.xp),
                    onClick = aksi.bukaTarget,
                    catatan = if (state.targetTertunda) stringResource(R.string.atur_target_gagal) else null,
                )
                Garis()
                BarisSakelar(
                    stringResource(R.string.atur_pengingat), a.pengingatAktif, aksi.pengingat,
                    subjudul = formatJam(a.jamPengingat), onSubjudul = aksi.ubahJam,
                )
                Garis()
                BarisNilai(
                    stringResource(R.string.atur_tutorial), "", onClick = aksi.tutorial,
                    catatan = if (state.tutorialDiulang) stringResource(R.string.atur_tutorial_diulang) else null,
                )
            }
            JudulBagian(stringResource(R.string.atur_tampilan))
            Kelompok {
                BarisSakelar(stringResource(R.string.atur_animasi), a.animasiPyt, aksi.animasi)
                Garis()
                BarisSakelar(stringResource(R.string.atur_efek_suara), a.efekSuara, aksi.efekSuara)
                Garis()
                BarisSakelar(stringResource(R.string.atur_getaran), a.getaran, aksi.getaran)
            }
            JudulBagian(stringResource(R.string.atur_akun))
            Kelompok {
                BarisNilai(stringResource(R.string.atur_email), state.email, onClick = null)
            }
            JudulBagian(stringResource(R.string.atur_penelitian))
            Kelompok {
                Text(
                    stringResource(R.string.atur_penelitian_catatan),
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    style = teks(13.sp, FontWeight.Bold), color = PytWarna.teksAbu,
                )
                Garis()
                BarisNilai(
                    stringResource(R.string.atur_masukan), "", onClick = aksi.bukaMasukan,
                    catatan = if (state.masukanTerkirim) stringResource(R.string.atur_masukan_terkirim) else null,
                )
            }
            if (state.belumTerkirim) {
                Text(stringResource(R.string.akun_belum_terkirim), style = teks(13.sp, FontWeight.Bold), color = PytWarna.pilihanSalahTeks)
            }
        }
        Text(
            stringResource(if (state.sedangKeluar) R.string.atur_keluar_proses else R.string.atur_keluar),
            Modifier.navigationBarsPadding().padding(start = 18.dp, end = 18.dp, bottom = 16.dp).fillMaxWidth()
                .background(PytWarna.permukaan, PytBentuk.r18)
                .border(2.dp, PytWarna.keluarGaris, PytBentuk.r18)
                .clip(PytBentuk.r18)
                .barisKetuk(aksi.keluar)
                .padding(14.dp),
            style = teks(16.sp, FontWeight.Black), color = PytWarna.pilihanSalahTeks, textAlign = TextAlign.Center,
        )
    }
    if (state.pilihTarget) DialogTarget(state.target, aksi.pilihTarget, aksi.tutupTarget)
    if (state.masukanTampil) DialogMasukan(aksi.kirimMasukan, aksi.tutupMasukan)
}

@Composable
private fun DialogMasukan(onKirim: (String) -> Unit, onTutup: () -> Unit) {
    var isi by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = PytWarna.permukaan,
        title = { Text(stringResource(R.string.atur_masukan_judul), style = teks(20.sp, FontWeight.Black), color = PytWarna.teks) },
        text = {
            OutlinedTextField(
                value = isi,
                onValueChange = { isi = it.take(200) },
                placeholder = { Text(stringResource(R.string.atur_masukan_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton({ onKirim(isi) }, enabled = isi.isNotBlank()) {
                Text(stringResource(R.string.atur_masukan_kirim), style = teks(15.sp, FontWeight.Black), color = PytWarna.primer)
            }
        },
        dismissButton = {
            TextButton(onTutup) { Text(stringResource(R.string.atur_batal), style = teks(15.sp, FontWeight.Black), color = PytWarna.primer) }
        },
    )
}

@Composable
private fun JudulBagian(teks: String, atas: Boolean = true) {
    Text(
        teks,
        Modifier.padding(start = 6.dp, top = if (atas) 8.dp else 0.dp).semantics { heading() },
        style = teks(13.sp, FontWeight.Black).copy(letterSpacing = 0.05.em), color = PytWarna.jenisBiruTeks,
    )
}

@Composable
private fun Kelompok(isi: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().kartuPutih(20.dp).clip(PytBentuk.r20), content = isi)
}

@Composable
private fun Garis() {
    Box(Modifier.fillMaxWidth().height(2.dp).background(PytWarna.tabelGaris))
}

@Composable
private fun BarisNilai(judul: String, nilai: String, onClick: (() -> Unit)?, catatan: String? = null) {
    Column(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.barisKetuk(onClick) else Modifier)
            .heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(judul, style = teks(15.sp), color = PytWarna.teks)
            Text(nilai, Modifier.padding(start = 12.dp), style = teks(14.sp, if (onClick != null) FontWeight.ExtraBold else FontWeight.Bold), color = PytWarna.teksAbu, maxLines = 1)
        }
        if (catatan != null) Text(catatan, style = teks(12.sp, FontWeight.Bold), color = PytWarna.streakTeks)
    }
}

@Composable
private fun BarisSakelar(
    judul: String,
    aktif: Boolean,
    onUbah: (Boolean) -> Unit,
    subjudul: String? = null,
    onSubjudul: (() -> Unit)? = null,
) {
    val status = stringResource(if (aktif) R.string.cd_aktif else R.string.cd_nonaktif)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier.weight(1f).then(if (onSubjudul != null) Modifier.barisKetuk(onSubjudul) else Modifier).padding(vertical = 14.dp),
        ) {
            Text(judul, style = teks(15.sp), color = PytWarna.teks)
            if (subjudul != null) Text(subjudul, style = teks(12.sp, FontWeight.Bold), color = PytWarna.teksAbu)
        }
        Box(
            Modifier.barisKetuk({ onUbah(!aktif) }, Role.Switch)
                .semantics { stateDescription = status }
                .padding(horizontal = 16.dp, vertical = 11.dp),
        ) { Sakelar(aktif) }
    }
}

@Composable
private fun DialogTarget(sekarang: PilihanTarget, onPilih: (PilihanTarget) -> Unit, onTutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = PytWarna.permukaan,
        title = { Text(stringResource(R.string.atur_pilih_target), style = teks(20.sp, FontWeight.Black), color = PytWarna.teks) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PilihanTarget.entries.forEach { p -> com.pyt.app.presentation.onboarding.TombolPilihanTarget(p, p == sekarang) { onPilih(p) } }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onTutup) { Text(stringResource(R.string.atur_batal), style = teks(15.sp, FontWeight.Black), color = PytWarna.primer) }
        },
    )
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun PengaturanPreview() {
    PytTheme { PengaturanIsi(PengaturanUiState(email = "rizqi@contoh.id"), {}, AksiPengaturan()) }
}
