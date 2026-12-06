package com.pyt.app.presentation.beranda

import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.R
import com.pyt.app.domain.model.GalatMakan
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun BeriMakanScreen(kembali: () -> Unit, keLevel: () -> Unit = {}, vm: BeriMakanViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    BeriMakanIsi(state, kembali, vm::makan, keLevel)
}

/** Apel dianggap sampai di mulut bila jaraknya ke mulut kurang dari ini (satuan artboard). */
private const val JANGKAUAN_MULUT = 70f
/** Pyt mulai terkejut (mulut terbuka) saat apel sedekat ini (satuan artboard). */
private const val JANGKAUAN_KAGET = 190f
/** Jarak apel ke mata yang membuat lirikan penuh (satuan artboard). */
private const val JANGKAUAN_LIRIK = 220f
/** Ukuran sentuh apel (satuan artboard); apel di artboard sekitar 70 satuan. */
private const val UKURAN_APEL = 110f

/**
 * Pyt (artboard Rive `feed pyt`, layar penuh, Fit.COVER) menunggu apel. Apel di langit diseret ke mulut Pyt:
 * mata Pyt mengikuti apel, Pyt terkejut saat apel dekat, lalu gembira dan melompat setelah makan.
 * [onMakan] mengembalikan false bila apel tidak bisa diberikan, dan apel kembali ke tempatnya.
 */
@Composable
fun BeriMakanIsi(state: BeriMakanUiState, onKembali: () -> Unit, onMakan: () -> Boolean, onKeLevel: () -> Unit = {}) {
    // Chip apel membuka layar Apel seperti layar streak (2026-12-07).
    var layarApel by remember { mutableStateOf(false) }
    if (layarApel) {
        LayarApel(state.apel, state.poinApel, onMain = { layarApel = false; onKeLevel() }, onTutup = { layarApel = false })
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val kepadatan = LocalDensity.current
        val lebar = with(kepadatan) { maxWidth.toPx() }
        val tinggi = with(kepadatan) { maxHeight.toPx() }
        val u = RiveKontrak.Ukuran
        // Fit.COVER, rata tengah: satu satuan artboard = [skala] piksel.
        val skala = max(lebar / u.MAKAN_LEBAR, tinggi / u.MAKAN_TINGGI)
        val asal = Offset((lebar - u.MAKAN_LEBAR * skala) / 2f, (tinggi - u.MAKAN_TINGGI * skala) / 2f)
        fun keLayar(x: Float, y: Float) = Offset(asal.x + x * skala, asal.y + y * skala)

        // Geseran apel dari tempatnya, dalam satuan artboard.
        var geser by remember { mutableStateOf(Offset.Zero) }
        var diseret by remember { mutableStateOf(false) }
        val makan = remember { Animatable(0f) }
        val cakupan = rememberCoroutineScope()
        val adaApel = state.apel > 0 || makan.value > 0f

        val apel = Offset(u.MAKAN_APEL_X + geser.x, u.MAKAN_APEL_Y + geser.y)
        val keMulut = hypot(apel.x - u.MAKAN_MULUT_X, apel.y - u.MAKAN_MULUT_Y)
        var gembira by remember { mutableStateOf(false) }
        val putar = com.pyt.app.presentation.gamifikasi.LocalSuara.current
        LaunchedEffect(state.nomorMakan) {
            if (state.nomorMakan == 0) return@LaunchedEffect
            putar(com.pyt.app.presentation.gamifikasi.Efek.LOMPAT)
            gembira = true
            delay(1600)
            gembira = false
        }
        val ekspresi = when {
            gembira -> RiveKontrak.Ekspresi.GEMBIRA
            diseret && keMulut < JANGKAUAN_KAGET -> RiveKontrak.Ekspresi.KAGET
            state.galat != null -> RiveKontrak.Ekspresi.SEDIH
            else -> RiveKontrak.Ekspresi.NETRAL
        }
        // Mata mengikuti apel selama apel terlihat.
        val pegas = spring<Float>(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
        val ikuti = adaApel && !gembira
        val lihatX by animateFloatAsState(
            if (ikuti) ((apel.x - u.MAKAN_MATA_X) / JANGKAUAN_LIRIK).coerceIn(-1f, 1f) else 0f, pegas, label = "lihatX",
        )
        val lihatY by animateFloatAsState(
            if (ikuti) ((apel.y - u.MAKAN_MATA_Y) / JANGKAUAN_LIRIK).coerceIn(-1f, 1f) else 0f, pegas, label = "lihatY",
        )

        val v = RiveKontrak.ViewModel
        RiveArtboard(
            RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.BERI_MAKAN,
            Modifier.fillMaxSize(),
            fit = Fit.COVER,
            ekspresi = ekspresi,
            properti = RiveKontrak.PYT_DIAM,
            angka = mapOf(
                v.LIHAT_X to lihatX, v.LIHAT_Y to lihatY,
                v.APEL_X to geser.x, v.APEL_Y to geser.y,
                // Tanpa apel, apel di langit disembunyikan.
                v.APEL_MAKAN to if (adaApel) makan.value else 1f,
            ),
            pemicu = mapOf(v.LOMPAT to state.nomorMakan),
            deskripsi = stringResource(R.string.cd_beri_makan_pyt),
        ) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PytWarna.langitAtas, PytWarna.langitBawah))))
        }

        // Daerah sentuh apel, mengikuti apel di artboard.
        if (state.apel > 0 && makan.value == 0f) {
            val ukuranPx = UKURAN_APEL * skala
            val pusat = keLayar(apel.x, apel.y)
            fun suapkan() {
                cakupan.launch {
                    if (!onMakan()) {
                        geser = Offset.Zero
                        return@launch
                    }
                    makan.animateTo(1f, tween(260))
                    geser = Offset.Zero
                    delay(700)
                    makan.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                }
            }
            val cdApel = stringResource(R.string.makan_cd_apel)
            Box(
                Modifier
                    .offset { IntOffset((pusat.x - ukuranPx / 2).roundToInt(), (pusat.y - ukuranPx / 2).roundToInt()) }
                    .size(with(kepadatan) { ukuranPx.toDp() })
                    .clearAndSetSemantics {
                        contentDescription = cdApel
                        role = Role.Button
                        onClick { suapkan(); true }
                    }
                    .pointerInput(skala) {
                        detectDragGestures(
                            onDragStart = { diseret = true },
                            onDragEnd = {
                                diseret = false
                                val g = geser
                                val jarak = hypot(u.MAKAN_APEL_X + g.x - u.MAKAN_MULUT_X, u.MAKAN_APEL_Y + g.y - u.MAKAN_MULUT_Y)
                                if (jarak < JANGKAUAN_MULUT) suapkan() else kembalikan(cakupan, g) { geser = it }
                            },
                            onDragCancel = {
                                diseret = false
                                kembalikan(cakupan, geser) { geser = it }
                            },
                        ) { ubah, d ->
                            ubah.consume()
                            geser += Offset(d.x / skala, d.y / skala)
                        }
                    },
            )
        }

        Kepala(state, onKembali, onApel = { layarApel = true })
        PesanSingkat(state, Modifier.align(Alignment.BottomCenter))
        PlusXp(state, Modifier.align(Alignment.Center))
    }
}

/** Apel yang dilepas jauh dari mulut melayang kembali ke tempatnya. */
private fun kembalikan(cakupan: kotlinx.coroutines.CoroutineScope, dari: Offset, atur: (Offset) -> Unit) {
    cakupan.launch {
        val t = Animatable(1f)
        t.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)) {
            atur(dari * value)
        }
    }
}

@Composable
private fun Kepala(state: BeriMakanUiState, onKembali: () -> Unit, onApel: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TombolBulat(stringResource(R.string.cd_kembali), onKembali, bayangan = PytWarna.balonBayangan) {
            Image(painterResource(R.drawable.ic_kembali), null, Modifier.size(24.dp))
        }
        Spacer(Modifier.weight(1f))
        Chip(R.drawable.ic_apel, "${state.apel}", PytWarna.jenisOranyeTeks, stringResource(R.string.makan_cd_jumlah_apel, state.apel), onApel)
        Chip(R.drawable.ic_xp, "${state.totalXp}", PytWarna.jenisBiruTeks, stringResource(R.string.makan_cd_xp, state.totalXp))
    }
}

@Composable
private fun Chip(@DrawableRes ikon: Int, nilai: String, warna: Color, cd: String, onKetuk: (() -> Unit)? = null) {
    Row(
        Modifier.bayanganTebal(PytWarna.balonBayangan, PytBayangan.y4, PytBentuk.pill)
            .background(PytWarna.permukaan, PytBentuk.pill)
            .clip(PytBentuk.pill)
            .then(if (onKetuk != null) Modifier.ketukBersuara(onClick = onKetuk) else Modifier)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clearAndSetSemantics {
                contentDescription = cd
                if (onKetuk != null) { role = Role.Button; onClick { onKetuk(); true } }
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Image(painterResource(ikon), null, Modifier.size(22.dp))
        Text(nilai, style = teks(16.sp, FontWeight.Black), color = warna)
    }
}

/**
 * Pesan singkat di bawah layar, hilang sendiri setelah [DURASI_PESAN_MS] (2026-12-07: panel petunjuk dan progres apel
 * dihapus atas permintaan pemilik proyek karena terlalu banyak dan sulit dimengerti; galat dan apel habis tetap diberi tahu).
 */
@Composable
private fun PesanSingkat(state: BeriMakanUiState, modifier: Modifier) {
    val pesan = when (state.galat) {
        GalatMakan.APEL_KURANG -> stringResource(R.string.makan_galat_kurang)
        GalatMakan.TANPA_KONEKSI -> stringResource(R.string.makan_galat_koneksi)
        GalatMakan.LAINNYA -> stringResource(R.string.makan_galat_lainnya)
        null -> if (state.dimuat && state.apel == 0 && !state.sedangMakan) stringResource(R.string.makan_habis) else null
    }
    var tampil by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(pesan) {
        tampil = pesan
        if (pesan != null) {
            delay(DURASI_PESAN_MS)
            tampil = null
        }
    }
    AnimatedVisibility(
        tampil != null, modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp),
        enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it },
    ) {
        Text(
            tampil.orEmpty(),
            Modifier.fillMaxWidth()
                .bayanganTebal(PytWarna.balonBayangan, PytBayangan.y4, PytBentuk.r16)
                .background(PytWarna.permukaan, PytBentuk.r16)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            style = teks(15.sp, FontWeight.Bold),
            color = if (state.galat != null) PytWarna.galat else PytWarna.teks,
            textAlign = TextAlign.Center,
        )
    }
}

private const val DURASI_PESAN_MS = 3_000L

@Composable
private fun PlusXp(state: BeriMakanUiState, modifier: Modifier) {
    var tampil by remember { mutableStateOf(false) }
    LaunchedEffect(state.nomorMakan) {
        if (state.nomorMakan == 0) return@LaunchedEffect
        tampil = true
        delay(1300)
        tampil = false
    }
    AnimatedVisibility(
        tampil, modifier.padding(bottom = 160.dp),
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { -it },
    ) {
        Text(
            stringResource(R.string.makan_xp_naik, state.xpTerakhir),
            style = teks(34.sp, FontWeight.Black), color = PytWarna.jenisBiruTeks,
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun BeriMakanPreview() {
    PytTheme { BeriMakanIsi(BeriMakanUiState(apel = 3, totalXp = 120, poinApel = 6, dimuat = true), {}, { true }) }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun BeriMakanHabisPreview() {
    PytTheme { BeriMakanIsi(BeriMakanUiState(apel = 0, totalXp = 120, poinApel = 2, dimuat = true), {}, { false }) }
}
