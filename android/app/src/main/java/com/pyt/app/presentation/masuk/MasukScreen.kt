package com.pyt.app.presentation.masuk

import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.peragaan.RiveArtboard
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.usecase.GalatEmail
import com.pyt.app.domain.usecase.GalatSandi
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

/** Latar bersama PilihMasuk dan MasukEmail: awan dan Pyt menatap ke atas di bawah. */
@Composable
private fun LatarMasuk(awanAtas: Boolean, awanBawahY: Int, isi: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(PytWarna.latarMasuk)) {
        if (awanAtas) {
            Box(Modifier.offset((-40).dp, 40.dp).size(220.dp, 90.dp).background(PytWarna.awanMasuk, RoundedCornerShape(60.dp)))
        }
        Box(
            Modifier.align(Alignment.TopEnd).offset(50.dp, awanBawahY.dp).size(240.dp, 100.dp)
                .background(PytWarna.awanMasuk, RoundedCornerShape(60.dp)),
        )
        // Rive `pyt/full` di depan awan `pyt/cloud` di bawah layar (keputusan pemilik proyek 2026-12-02;
        // sebelumnya `pyt/head` terpotong seperti desain).
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().height(360.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            RiveArtboard(
                RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.AWAN,
                Modifier.align(Alignment.Center).fillMaxWidth()
                    .aspectRatio(RiveKontrak.Ukuran.AWAN_LEBAR / RiveKontrak.Ukuran.AWAN_TINGGI),
                fit = Fit.FIT_WIDTH,
            )
            RiveArtboard(
                RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.UTUH, Modifier.size(width = 250.dp, height = 360.dp),
                ekspresi = RiveKontrak.Ekspresi.NETRAL,
                properti = RiveKontrak.PYT_DIAM,
                deskripsi = stringResource(R.string.cd_pyt),
            ) {
                Image(
                    painterResource(R.drawable.masuk_pyt_menatap), null, Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop, alignment = Alignment.TopStart,
                )
            }
        }
        isi()
    }
}

@Composable
fun PilihMasukScreen(keEmail: () -> Unit, keTujuan: (TujuanMasuk) -> Unit, vm: MasukViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.tujuan) { state.tujuan?.let { keTujuan(it); vm.navigasiSelesai() } }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    PilihMasukIsi(
        state,
        onEmail = keEmail,
        onGoogle = {
            if (!state.sedangMasuk) {
                scope.launch {
                    when (val t = ambilTokenGoogle(context)) {
                        is TokenGoogle.Ada -> vm.masukGoogle(t.idToken)
                        is TokenGoogle.Gagal -> vm.googleGagal(t.galat)
                        TokenGoogle.Dibatalkan -> Unit
                    }
                }
            }
        },
    )
}

/** PilihMasuk.dc.html */
@Composable
fun PilihMasukIsi(state: MasukUiState, onEmail: () -> Unit, onGoogle: () -> Unit) {
    LatarMasuk(awanAtas = true, awanBawahY = 300) {
        Column(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 36.dp, end = 36.dp, top = 86.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.masuk_judul),
                Modifier.fillMaxWidth().padding(bottom = 12.dp),
                style = PytTeks.judulLayar.copy(fontSize = 24.sp, lineHeight = 31.sp),
                color = PytWarna.teksNarasi,
                textAlign = TextAlign.Center,
            )
            TombolMasuk(stringResource(R.string.masuk_email), onEmail) {
                IkonGaris(PytIkon.email, null, PytWarna.primer, ukuran = 16.dp)
            }
            TombolMasuk(stringResource(R.string.masuk_google), onGoogle) {
                Text("G", style = PytTeks.label.copy(fontWeight = FontWeight.Black), color = PytWarna.primer)
            }
            PesanMasuk(state)
        }
    }
}

@Composable
private fun TombolMasuk(teks: String, onClick: () -> Unit, ikon: @Composable () -> Unit) {
    TombolTebal(
        teks, onClick, Modifier.fillMaxWidth(),
        tinggi = 54.dp,
        gayaTeks = PytTeks.tombol.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
        padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp),
        susunan = Arrangement.Start,
        awal = {
            Box(Modifier.size(28.dp).background(PytWarna.permukaan, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { ikon() }
            Spacer(Modifier.width(14.dp))
        },
    )
}

@Composable
fun MasukEmailScreen(kembali: () -> Unit, keTujuan: (TujuanMasuk) -> Unit, vm: MasukViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.tujuan) { state.tujuan?.let { keTujuan(it); vm.navigasiSelesai() } }
    MasukEmailIsi(state, kembali, vm::ubahEmail, vm::ubahSandi, vm::masukEmail)
}

/** MasukEmail.dc.html */
@Composable
fun MasukEmailIsi(
    state: MasukUiState,
    kembali: () -> Unit,
    ubahEmail: (String) -> Unit,
    ubahSandi: (String) -> Unit,
    masuk: () -> Unit,
) {
    LatarMasuk(awanAtas = false, awanBawahY = 330) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState()),
        ) {
            TombolBulat(stringResource(R.string.kembali), kembali, Modifier.padding(start = 10.dp, top = 14.dp), latar = androidx.compose.ui.graphics.Color.Transparent) {
                IkonGaris(PytIkon.kembali, stringResource(R.string.kembali), PytWarna.teksNarasi, ukuran = 22.dp)
            }
            Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LabelIsian(stringResource(R.string.masuk_label_email))
                Isian(
                    state.email, ubahEmail, stringResource(R.string.masuk_placeholder_email),
                    galat = when (state.galatEmail) {
                        GalatEmail.KOSONG -> stringResource(R.string.masuk_galat_email_kosong)
                        GalatEmail.TIDAK_VALID -> stringResource(R.string.masuk_galat_email_tidak_valid)
                        null -> null
                    },
                    keyboard = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                )
                LabelIsian(stringResource(R.string.masuk_label_sandi), Modifier.padding(top = 8.dp))
                var tampilSandi by remember { mutableStateOf(false) }
                Isian(
                    state.sandi, ubahSandi, stringResource(R.string.masuk_placeholder_sandi),
                    galat = when (state.galatSandi) {
                        GalatSandi.KOSONG -> stringResource(R.string.masuk_galat_sandi_kosong)
                        GalatSandi.TERLALU_PENDEK -> stringResource(R.string.masuk_galat_sandi_pendek)
                        null -> null
                    },
                    keyboard = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    aksi = KeyboardActions(onDone = { masuk() }),
                    sandi = !tampilSandi,
                    ujung = {
                        val cd = stringResource(if (tampilSandi) R.string.masuk_cd_sembunyikan_sandi else R.string.masuk_cd_tampilkan_sandi)
                        TombolBulat(cd, { tampilSandi = !tampilSandi }, latar = androidx.compose.ui.graphics.Color.Transparent) {
                            IkonGaris(if (tampilSandi) PytIkon.mataTutup else PytIkon.mata, cd, PytWarna.teksSekunder)
                        }
                    },
                )
                TombolTebal(
                    stringResource(R.string.masuk_tombol), masuk, Modifier.fillMaxWidth().padding(top = 16.dp),
                    aktif = !state.sedangMasuk, tinggi = 54.dp, gayaTeks = PytTeks.tombol.copy(fontSize = 17.sp),
                )
                PesanMasuk(state)
            }
        }
    }
}

/** Status masuk atau galat dari server, diumumkan pembaca layar. */
@Composable
private fun PesanMasuk(state: MasukUiState) {
    val (teks, warna) = when {
        state.sedangMasuk -> stringResource(R.string.masuk_sedang) to PytWarna.teksNarasi
        state.galatMasuk != null -> stringResource(state.galatMasuk.pesan()) to PytWarna.galatTeks
        else -> return
    }
    Text(
        teks,
        Modifier.fillMaxWidth()
            .background(PytWarna.permukaan.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        style = PytTeks.label,
        color = warna,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun LabelIsian(teks: String, modifier: Modifier = Modifier) {
    Text(teks, modifier, style = PytTeks.label, color = PytWarna.teksNarasi)
}

@Composable
private fun Isian(
    nilai: String,
    ubah: (String) -> Unit,
    placeholder: String,
    galat: String?,
    keyboard: KeyboardOptions,
    aksi: KeyboardActions = KeyboardActions.Default,
    sandi: Boolean = false,
    ujung: (@Composable () -> Unit)? = null,
) {
    val bentuk = RoundedCornerShape(14.dp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicTextField(
            value = nilai,
            onValueChange = ubah,
            singleLine = true,
            textStyle = PytTeks.isiLembar.copy(fontWeight = FontWeight.SemiBold, color = PytWarna.teksNarasi),
            keyboardOptions = keyboard,
            keyboardActions = aksi,
            visualTransformation = if (sandi) PasswordVisualTransformation() else VisualTransformation.None,
            cursorBrush = SolidColor(PytWarna.primer),
            modifier = Modifier.fillMaxWidth().semantics {
                contentDescription = placeholder
                if (galat != null) error(galat)
            },
            decorationBox = { field ->
                Box(
                    Modifier.fillMaxWidth().height(54.dp)
                        .background(PytWarna.isianLatar, bentuk)
                        .border(2.dp, if (galat != null) PytWarna.galat else PytWarna.isianGaris, bentuk)
                        .padding(start = 16.dp, end = if (ujung != null) 4.dp else 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(Modifier.fillMaxWidth().padding(end = if (ujung != null) 48.dp else 0.dp)) {
                        if (nilai.isEmpty()) Text(placeholder, style = PytTeks.isiLembar.copy(fontWeight = FontWeight.Normal), color = PytWarna.teksRedup)
                        field()
                    }
                    if (ujung != null) Box(Modifier.align(Alignment.CenterEnd)) { ujung() }
                }
            },
        )
        if (galat != null) Text(galat, style = PytTeks.labelKecil, color = PytWarna.galatTeks)
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun PilihMasukPreview() {
    PytTheme { PilihMasukIsi(MasukUiState(), {}, {}) }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun MasukEmailPreview() {
    PytTheme { MasukEmailIsi(MasukUiState(), {}, {}, {}, {}) }
}
