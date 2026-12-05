package com.pyt.app.presentation.masuk

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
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
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.R
import com.pyt.app.domain.usecase.GalatEmail
import com.pyt.app.domain.usecase.GalatKode
import com.pyt.app.domain.usecase.GalatNama
import com.pyt.app.domain.usecase.GalatSandi
import com.pyt.app.domain.usecase.GalatUlangiSandi
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.VarianTombol
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max

/** Lama Pyt melompat gembira sebelum pindah layar setelah masuk berhasil. */
private const val JEDA_SUKSES_MS = 1100L

/** Lama wajah sedih setelah gagal, lalu kembali netral. */
private const val JEDA_GAGAL_MS = 1800L

/** Saat keyboard terbuka, kartu dimulai di bawah bagian layar ini agar wajah Pyt (mata di sekitar 23% tinggi) tetap terlihat. */
private const val BATAS_WAJAH = 0.30f

/** Jarak sentuhan (bagian dari lebar / tinggi layar) yang membuat mata Pyt melirik penuh ke tepi. */
private const val JANGKAUAN_LIRIK_X = 0.45f
private const val JANGKAUAN_LIRIK_Y = 0.30f

/** Panjang teks yang membuat lirikan sampai di ujung kanan isian saat mengetik. */
private const val HURUF_PENUH = 24f

private enum class IsianMasuk { NAMA, EMAIL, SANDI, ULANGI_SANDI, KODE }

/** Aksi layar masuk, dipisah agar [MasukIsi] bisa dipakai di Preview dan tangkapan layar. */
data class AksiMasuk(
    val pilihMode: (ModeMasuk) -> Unit = {},
    val ubahNama: (String) -> Unit = {},
    val ubahEmail: (String) -> Unit = {},
    val ubahSandi: (String) -> Unit = {},
    val ubahUlangiSandi: (String) -> Unit = {},
    val ubahKode: (String) -> Unit = {},
    val kirim: () -> Unit = {},
    val kirimUlangKode: () -> Unit = {},
    val google: () -> Unit = {},
)

@Composable
fun MasukScreen(keTujuan: (TujuanMasuk) -> Unit, vm: MasukViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.tujuan) {
        val tujuan = state.tujuan ?: return@LaunchedEffect
        delay(JEDA_SUKSES_MS)
        keTujuan(tujuan)
        vm.navigasiSelesai()
    }
    LaunchedEffect(state.nomorReaksi) {
        if (state.reaksi == ReaksiPyt.GAGAL) {
            delay(JEDA_GAGAL_MS)
            vm.reaksiSelesai(state.nomorReaksi)
        }
    }
    BackHandler(enabled = state.mode != ModeMasuk.MASUK) {
        vm.pilihMode(if (state.mode == ModeMasuk.LUPA_KODE) ModeMasuk.LUPA_EMAIL else ModeMasuk.MASUK)
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    MasukIsi(
        state,
        AksiMasuk(
            pilihMode = vm::pilihMode,
            ubahNama = vm::ubahNama,
            ubahEmail = vm::ubahEmail,
            ubahSandi = vm::ubahSandi,
            ubahUlangiSandi = vm::ubahUlangiSandi,
            ubahKode = vm::ubahKode,
            kirim = vm::kirim,
            kirimUlangKode = vm::mintaKode,
            google = {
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
        ),
    )
}

/**
 * Masuk, Daftar, dan Lupa sandi dalam satu layar: artboard `login screen` di belakang, kartu isian melayang di bawah.
 * Mata Pyt mengikuti jari di mana pun di layar, melirik ke isian yang sedang diketik, dan terpejam saat sandi
 * diketik tersembunyi. Setelah tombol utama: melompat gembira bila berhasil, sedih bila gagal.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MasukIsi(state: MasukUiState, aksi: AksiMasuk) {
    val fokusManager = LocalFocusManager.current
    var sentuh by remember { mutableStateOf<Offset?>(null) }
    var fokus by remember { mutableStateOf<IsianMasuk?>(null) }
    var tampilSandi by remember { mutableStateOf(false) }
    var asalLayar by remember { mutableStateOf(Offset.Zero) }
    val letakIsian = remember { mutableStateMapOf<IsianMasuk, Rect>() }

    LaunchedEffect(state.reaksi) { if (state.reaksi == ReaksiPyt.SUKSES) fokusManager.clearFocus() }

    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(PytWarna.langitAtas)
            .onGloballyPositioned { asalLayar = it.positionInWindow() }
            // Diamati di lintasan Initial tanpa dikonsumsi, jadi isian dan tombol tetap menerima sentuhan.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val p = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull()
                        sentuh = if (p != null && p.pressed) p.position else null
                    }
                }
            },
    ) {
        val density = LocalDensity.current
        val lebar = with(density) { maxWidth.toPx() }
        val tinggi = with(density) { maxHeight.toPx() }

        // Titik mata Pyt di layar: artboard digambar Fit COVER di tengah layar penuh; kartu menutup semak di bawah.
        val skala = max(lebar / RiveKontrak.Ukuran.MASUK_LEBAR, tinggi / RiveKontrak.Ukuran.MASUK_TINGGI)
        val mata = Offset(
            (lebar - RiveKontrak.Ukuran.MASUK_LEBAR * skala) / 2 + RiveKontrak.Ukuran.MASUK_MATA_X * skala,
            (tinggi - RiveKontrak.Ukuran.MASUK_TINGGI * skala) / 2 + RiveKontrak.Ukuran.MASUK_MATA_Y * skala,
        )
        val isiFokus = when (fokus) {
            IsianMasuk.NAMA -> state.nama
            IsianMasuk.EMAIL -> state.email
            IsianMasuk.SANDI -> state.sandi
            IsianMasuk.ULANGI_SANDI -> state.ulangiSandi
            IsianMasuk.KODE -> state.kode
            null -> ""
        }
        // Prioritas: jari di layar, lalu isian yang sedang diketik (mengikuti panjang teks), lalu lurus ke depan.
        val sasaran = sentuh ?: fokus?.let { f ->
            letakIsian[f]?.let { r ->
                Offset(r.left + r.width * (isiFokus.length / HURUF_PENUH).coerceIn(0.1f, 1f) - asalLayar.x, r.center.y - asalLayar.y)
            }
        }
        val bereaksi = state.reaksi != ReaksiPyt.NETRAL
        val lirikX = if (sasaran == null || bereaksi) 0f else ((sasaran.x - mata.x) / (lebar * JANGKAUAN_LIRIK_X)).coerceIn(-1f, 1f)
        val lirikY = if (sasaran == null || bereaksi) 0f else ((sasaran.y - mata.y) / (tinggi * JANGKAUAN_LIRIK_Y)).coerceIn(-1f, 1f)
        val pegas = spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        val lihatX by animateFloatAsState(lirikX, pegas, label = "lihatX")
        val lihatY by animateFloatAsState(lirikY, pegas, label = "lihatY")
        val pejam = !bereaksi && !tampilSandi && (fokus == IsianMasuk.SANDI || fokus == IsianMasuk.ULANGI_SANDI)

        RiveArtboard(
            RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.MASUK,
            Modifier.fillMaxSize(),
            fit = Fit.COVER,
            ekspresi = when (state.reaksi) {
                ReaksiPyt.SUKSES -> RiveKontrak.Ekspresi.GEMBIRA
                ReaksiPyt.GAGAL -> RiveKontrak.Ekspresi.SEDIH
                ReaksiPyt.NETRAL -> RiveKontrak.Ekspresi.NETRAL
            },
            properti = mapOf(
                RiveKontrak.ViewModel.PROPERTI_KARAKTER to RiveKontrak.Karakter.PYT,
                RiveKontrak.ViewModel.PROPERTI_AKTIVITAS to
                    if (state.reaksi == ReaksiPyt.SUKSES) RiveKontrak.Aktivitas.LOMPAT else RiveKontrak.Aktivitas.DIAM,
            ),
            angka = mapOf(RiveKontrak.ViewModel.LIHAT_X to lihatX, RiveKontrak.ViewModel.LIHAT_Y to lihatY),
            boolean = mapOf(RiveKontrak.ViewModel.PEJAM to pejam),
            deskripsi = stringResource(R.string.cd_pyt),
        ) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PytWarna.langitAtas, PytWarna.langitBawah))))
        }

        // Saat keyboard terbuka, kartu diringkas dan tidak naik melewati wajah Pyt, agar lirikan dan pejam tetap terlihat.
        val ringkas = WindowInsets.isImeVisible
        val tinggiLayar = maxHeight
        Column(
            Modifier.fillMaxSize().statusBarsPadding().imePadding().navigationBarsPadding(),
            verticalArrangement = Arrangement.Bottom,
        ) {
            if (ringkas) Spacer(Modifier.height(tinggiLayar * BATAS_WAJAH))
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                KartuMasuk(
                    state, aksi, tampilSandi, ringkas,
                    ubahTampilSandi = { tampilSandi = it },
                    fokusBerubah = { isian, ya -> if (ya) fokus = isian else if (fokus == isian) fokus = null },
                    letak = { isian, r -> letakIsian[isian] = r },
                )
            }
        }
    }
}

@Composable
private fun KartuMasuk(
    state: MasukUiState,
    aksi: AksiMasuk,
    tampilSandi: Boolean,
    ringkas: Boolean,
    ubahTampilSandi: (Boolean) -> Unit,
    fokusBerubah: (IsianMasuk, Boolean) -> Unit,
    letak: (IsianMasuk, Rect) -> Unit,
) {
    val bentuk = RoundedCornerShape(28.dp)
    AnimatedContent(
        targetState = state.mode,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "kartuMasuk",
        modifier = Modifier.fillMaxWidth().background(PytWarna.permukaan.copy(alpha = 0.97f), bentuk)
            .border(2.dp, PytWarna.garisLembut, bentuk).padding(horizontal = 18.dp, vertical = 14.dp),
    ) { mode ->
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val isian = @Composable { jenis: IsianMasuk, terakhir: Boolean ->
                IsianKartu(jenis, state, aksi, tampilSandi, ubahTampilSandi, terakhir, fokusBerubah, letak)
            }
            when (mode) {
                ModeMasuk.MASUK -> {
                    if (!ringkas) Judul(stringResource(R.string.masuk_judul), stringResource(R.string.masuk_sub))
                    isian(IsianMasuk.EMAIL, false)
                    isian(IsianMasuk.SANDI, true)
                    if (!ringkas) Tautan(stringResource(R.string.masuk_lupa_sandi), { aksi.pilihMode(ModeMasuk.LUPA_EMAIL) }, Modifier.align(Alignment.End))
                    TombolUtama(stringResource(R.string.masuk_tombol), state, aksi.kirim)
                    PesanMasuk(state)
                    if (!ringkas) {
                        Atau()
                        TombolGoogle(aksi.google, !state.sedangMasuk)
                        GantiMode(stringResource(R.string.masuk_belum_punya_akun), stringResource(R.string.masuk_ke_daftar)) {
                            aksi.pilihMode(ModeMasuk.DAFTAR)
                        }
                    }
                }
                ModeMasuk.DAFTAR -> {
                    if (!ringkas) Judul(stringResource(R.string.daftar_judul), stringResource(R.string.daftar_sub))
                    isian(IsianMasuk.NAMA, false)
                    isian(IsianMasuk.EMAIL, false)
                    isian(IsianMasuk.SANDI, false)
                    isian(IsianMasuk.ULANGI_SANDI, true)
                    TombolUtama(stringResource(R.string.daftar_tombol), state, aksi.kirim, Modifier.padding(top = 6.dp))
                    PesanMasuk(state)
                    if (!ringkas) {
                        Atau()
                        TombolGoogle(aksi.google, !state.sedangMasuk)
                        GantiMode(stringResource(R.string.masuk_sudah_punya_akun), stringResource(R.string.masuk_ke_masuk)) {
                            aksi.pilihMode(ModeMasuk.MASUK)
                        }
                    }
                }
                ModeMasuk.LUPA_EMAIL -> {
                    if (!ringkas) Judul(stringResource(R.string.lupa_judul), stringResource(R.string.lupa_sub))
                    isian(IsianMasuk.EMAIL, true)
                    TombolUtama(stringResource(R.string.lupa_tombol_kirim), state, aksi.kirim, Modifier.padding(top = 6.dp))
                    PesanMasuk(state)
                    if (!ringkas) Tautan(stringResource(R.string.masuk_kembali_masuk), { aksi.pilihMode(ModeMasuk.MASUK) }, Modifier.align(Alignment.CenterHorizontally))
                }
                ModeMasuk.LUPA_KODE -> {
                    if (!ringkas) Judul(stringResource(R.string.lupa_kode_judul), stringResource(R.string.lupa_kode_sub, state.email.trim()))
                    isian(IsianMasuk.KODE, false)
                    isian(IsianMasuk.SANDI, false)
                    isian(IsianMasuk.ULANGI_SANDI, true)
                    TombolUtama(stringResource(R.string.lupa_tombol_simpan), state, aksi.kirim, Modifier.padding(top = 6.dp))
                    PesanMasuk(state)
                    if (!ringkas) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Tautan(stringResource(R.string.masuk_kembali_masuk), { aksi.pilihMode(ModeMasuk.MASUK) })
                        Tautan(stringResource(R.string.lupa_kirim_ulang), aksi.kirimUlangKode, aktif = !state.sedangMasuk)
                    }
                }
            }
        }
    }
}

@Composable
private fun IsianKartu(
    jenis: IsianMasuk,
    state: MasukUiState,
    aksi: AksiMasuk,
    tampilSandi: Boolean,
    ubahTampilSandi: (Boolean) -> Unit,
    terakhir: Boolean,
    fokusBerubah: (IsianMasuk, Boolean) -> Unit,
    letak: (IsianMasuk, Rect) -> Unit,
) {
    val imeAksi = if (terakhir) ImeAction.Done else ImeAction.Next
    val keyboard = when (jenis) {
        IsianMasuk.NAMA -> KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = imeAksi)
        IsianMasuk.EMAIL -> KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = imeAksi)
        IsianMasuk.KODE -> KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = imeAksi)
        IsianMasuk.SANDI, IsianMasuk.ULANGI_SANDI -> KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAksi)
    }
    val sandiBaru = state.mode == ModeMasuk.LUPA_KODE
    val (label, placeholder, nilai, ubah) = when (jenis) {
        IsianMasuk.NAMA -> Isi(R.string.masuk_label_nama, R.string.masuk_placeholder_nama, state.nama, aksi.ubahNama)
        IsianMasuk.EMAIL -> Isi(R.string.masuk_label_email, R.string.masuk_placeholder_email, state.email, aksi.ubahEmail)
        IsianMasuk.SANDI -> Isi(
            if (sandiBaru) R.string.masuk_label_sandi_baru else R.string.masuk_label_sandi,
            R.string.masuk_placeholder_sandi, state.sandi, aksi.ubahSandi,
        )
        IsianMasuk.ULANGI_SANDI -> Isi(R.string.masuk_label_ulangi_sandi, R.string.masuk_placeholder_ulangi_sandi, state.ulangiSandi, aksi.ubahUlangiSandi)
        IsianMasuk.KODE -> Isi(R.string.masuk_label_kode, R.string.masuk_placeholder_kode, state.kode, aksi.ubahKode)
    }
    val galat = when (jenis) {
        IsianMasuk.NAMA -> when (state.galatNama) {
            GalatNama.KOSONG -> R.string.masuk_galat_nama_kosong
            GalatNama.TERLALU_PANJANG -> R.string.masuk_galat_nama_panjang
            null -> null
        }
        IsianMasuk.EMAIL -> when (state.galatEmail) {
            GalatEmail.KOSONG -> R.string.masuk_galat_email_kosong
            GalatEmail.TIDAK_VALID -> R.string.masuk_galat_email_tidak_valid
            null -> null
        }
        IsianMasuk.SANDI -> when (state.galatSandi) {
            GalatSandi.KOSONG -> R.string.masuk_galat_sandi_kosong
            GalatSandi.TERLALU_PENDEK -> R.string.masuk_galat_sandi_pendek
            GalatSandi.TERLALU_PANJANG -> R.string.masuk_galat_sandi_panjang
            null -> null
        }
        IsianMasuk.ULANGI_SANDI -> when (state.galatUlangiSandi) {
            GalatUlangiSandi.TIDAK_SAMA -> R.string.masuk_galat_ulangi_sandi
            null -> null
        }
        IsianMasuk.KODE -> when (state.galatKode) {
            GalatKode.TIDAK_VALID -> R.string.masuk_galat_kode_tidak_valid
            null -> null
        }
    }
    val sandi = jenis == IsianMasuk.SANDI || jenis == IsianMasuk.ULANGI_SANDI
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(label), style = PytTeks.label, color = PytWarna.teksNarasi)
        Isian(
            nilai, ubah, stringResource(placeholder),
            galat = galat?.let { stringResource(it) },
            keyboard = keyboard,
            aksi = KeyboardActions(onDone = { aksi.kirim() }),
            sandi = sandi && !tampilSandi,
            modifier = Modifier
                .onFocusChanged { fokusBerubah(jenis, it.isFocused) }
                .onGloballyPositioned { letak(jenis, it.boundsInWindow()) },
            ujung = if (!sandi) null else {
                {
                    val cd = stringResource(if (tampilSandi) R.string.masuk_cd_sembunyikan_sandi else R.string.masuk_cd_tampilkan_sandi)
                    TombolBulat(cd, { ubahTampilSandi(!tampilSandi) }, latar = Color.Transparent) {
                        IkonGaris(if (tampilSandi) PytIkon.mataTutup else PytIkon.mata, cd, PytWarna.teksSekunder)
                    }
                }
            },
        )
    }
}

private data class Isi(val label: Int, val placeholder: Int, val nilai: String, val ubah: (String) -> Unit)

@Composable
private fun Judul(judul: String, sub: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            judul, Modifier.semantics { heading() },
            style = PytTeks.judulLayar.copy(fontSize = 21.sp, lineHeight = 26.sp), color = PytWarna.teksNarasi,
        )
        Text(sub, style = PytTeks.label.copy(fontWeight = FontWeight.Normal), color = PytWarna.teksSekunder)
    }
}

@Composable
private fun TombolUtama(teks: String, state: MasukUiState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TombolTebal(
        teks, onClick, modifier.fillMaxWidth(),
        aktif = !state.sedangMasuk && state.tujuan == null, tinggi = 52.dp,
        gayaTeks = PytTeks.tombol.copy(fontSize = 17.sp),
    )
}

@Composable
private fun TombolGoogle(onClick: () -> Unit, aktif: Boolean) {
    TombolTebal(
        stringResource(R.string.masuk_google), onClick, Modifier.fillMaxWidth(),
        varian = VarianTombol.PUTIH_BIRU, aktif = aktif, tinggi = 50.dp,
        gayaTeks = PytTeks.tombol.copy(fontSize = 15.sp, fontWeight = FontWeight.ExtraBold),
        padding = PaddingValues(horizontal = 18.dp),
        awal = {
            Text("G", style = PytTeks.label.copy(fontWeight = FontWeight.Black, fontSize = 17.sp), color = PytWarna.primer)
            Spacer(Modifier.width(12.dp))
        },
    )
}

@Composable
private fun Atau() {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(PytWarna.garisLembut))
        Text(stringResource(R.string.masuk_atau), Modifier.padding(horizontal = 12.dp), style = PytTeks.labelKecil, color = PytWarna.teksRedup)
        Box(Modifier.weight(1f).height(1.dp).background(PytWarna.garisLembut))
    }
}

/** Teks yang bisa diketuk, dengan target sentuh minimal 48dp. */
@Composable
private fun Tautan(teks: String, onClick: () -> Unit, modifier: Modifier = Modifier, aktif: Boolean = true) {
    Box(
        modifier.heightIn(min = 48.dp).clickable(enabled = aktif, role = Role.Button, onClick = onClick).padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            teks, style = PytTeks.label.copy(fontWeight = FontWeight.ExtraBold),
            color = if (aktif) PytWarna.primer else PytWarna.teksRedup,
        )
    }
}

@Composable
private fun GantiMode(tanya: String, aksi: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text(tanya, style = PytTeks.label.copy(fontWeight = FontWeight.Normal), color = PytWarna.teksSekunder)
        Tautan(aksi, onClick)
    }
}

/** Status atau galat dari server, diumumkan pembaca layar. */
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
            .background(if (state.galatMasuk != null) PytWarna.galatLatar else PytWarna.permukaanLembut, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        style = PytTeks.label,
        color = warna,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Isian(
    nilai: String,
    ubah: (String) -> Unit,
    placeholder: String,
    galat: String?,
    keyboard: KeyboardOptions,
    aksi: KeyboardActions,
    sandi: Boolean,
    modifier: Modifier,
    ujung: (@Composable () -> Unit)?,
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
            modifier = modifier.fillMaxWidth().semantics {
                contentDescription = placeholder
                if (galat != null) error(galat)
            },
            decorationBox = { field ->
                Box(
                    Modifier.fillMaxWidth().height(50.dp)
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
private fun MasukPreview() {
    PytTheme { MasukIsi(MasukUiState(), AksiMasuk()) }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun DaftarPreview() {
    PytTheme { MasukIsi(MasukUiState(mode = ModeMasuk.DAFTAR), AksiMasuk()) }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LupaKodePreview() {
    PytTheme { MasukIsi(MasukUiState(mode = ModeMasuk.LUPA_KODE, email = "pyt@contoh.id", kodeTerkirim = true), AksiMasuk()) }
}
