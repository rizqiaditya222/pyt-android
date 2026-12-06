package com.pyt.app.presentation.beranda

import androidx.core.graphics.drawable.toDrawable
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.pyt.app.R
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.GalatPeti
import com.pyt.app.domain.model.HasilPeti
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.BilahPersen
import com.pyt.app.presentation.gamifikasi.LocalTampilan
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytWarna
import kotlinx.coroutines.delay

/**
 * Layar Peti harian dan layar Apel (permintaan pemilik proyek 2026-12-07): tata letaknya sama dengan layar streak
 * ([LayarPencapaian]), yaitu tombol tutup, ikon Rive besar dalam lingkaran, satu kalimat, kartu keterangan, dan tombol aksi.
 */
@Composable
fun DialogLayarPenuh(onTutup: () -> Unit, isi: @Composable () -> Unit) {
    Dialog(onTutup, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        BackHandler(onBack = onTutup)
        val view = LocalView.current
        LaunchedEffect(view) {
            (view.parent as? DialogWindowProvider)?.window?.let { w ->
                // Sama dengan LayarPencapaian: latar dan bilah sistem putih tanpa redup bawaan dialog.
                val putih = PytWarna.permukaan.toArgb()
                w.setBackgroundDrawable(putih.toDrawable())
                w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                w.setDimAmount(0f)
                @Suppress("DEPRECATION")
                w.statusBarColor = putih
                @Suppress("DEPRECATION")
                w.navigationBarColor = putih
                WindowCompat.getInsetsController(w, view).isAppearanceLightStatusBars = true
                WindowCompat.getInsetsController(w, view).isAppearanceLightNavigationBars = true
            }
        }
        isi()
    }
}

/** Kerangka bersama: tutup, ikon dalam lingkaran [latarIkon], isi, dan tombol aksi di bawah. */
@Composable
private fun KerangkaHadiah(
    latarIkon: Color,
    cdIkon: String,
    onTutup: () -> Unit,
    tombol: String,
    onTombol: () -> Unit,
    tombolAktif: Boolean = true,
    ikon: @Composable BoxScope.() -> Unit,
    isi: @Composable ColumnScope.() -> Unit,
) {
    val animasi = LocalTampilan.current.animasiPyt
    val skala = remember { Animatable(if (animasi) 0.6f else 1f) }
    LaunchedEffect(Unit) { skala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)) }
    Column(Modifier.fillMaxSize().background(PytWarna.permukaan).statusBarsPadding().navigationBarsPadding()) {
        TombolBulat(stringResource(R.string.beranda_tutup), onTutup, Modifier.padding(start = 10.dp, top = 6.dp)) {
            IkonGaris(PytIkon.tutup, stringResource(R.string.beranda_tutup), PytWarna.teks)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Box(
                Modifier.size(250.dp).graphicsLayer { scaleX = skala.value; scaleY = skala.value }
                    .clearAndSetSemantics { contentDescription = cdIkon },
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(Modifier.padding(top = 8.dp).size(200.dp).background(latarIkon, PytBentuk.bulat))
                ikon()
            }
            Spacer(Modifier.height(22.dp))
            isi()
            Spacer(Modifier.height(24.dp))
        }
        TombolTebal(tombol, onTombol, Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 16.dp), aktif = tombolAktif)
    }
}

@Composable
private fun Pil(teks: String, latar: Color, warna: Color) {
    Text(
        teks,
        Modifier.background(latar, PytBentuk.r12).padding(horizontal = 14.dp, vertical = 6.dp),
        style = teks(15.sp, FontWeight.Black), color = warna,
    )
}

@Composable
private fun Judul(teks: String, warna: Color = PytWarna.teks) {
    Spacer(Modifier.height(18.dp))
    Text(
        teks, Modifier.semantics { heading(); liveRegion = LiveRegionMode.Polite },
        style = teks(21.sp, FontWeight.Black), color = warna, textAlign = TextAlign.Center,
    )
}

/** Kartu keterangan dengan bilah progres [nilai]/[maks]. */
@Composable
private fun KartuProgres(label: String, nilai: Int, maks: Int, latar: Color, warnaLabel: Color, warnaBilah: Color) {
    Spacer(Modifier.height(22.dp))
    Column(
        Modifier.fillMaxWidth().background(latar, PytBentuk.r20).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, style = teks(13.sp, FontWeight.Black), color = warnaLabel)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilahPersen(nilai.coerceIn(0, maks).toFloat() / maks, warnaBilah, Modifier.weight(1f), tinggi = 12.dp)
            Text(stringResource(R.string.hadiah_progres, nilai.coerceIn(0, maks), maks), style = teks(14.sp, FontWeight.Black), color = PytWarna.teks)
        }
    }
}

/** Angka besar bergaris tepi putih tebal, seperti angka di layar streak. */
@Composable
private fun AngkaBesar(nilai: String, warna: Color, modifier: Modifier, ukuran: Int = 64) {
    val gaya = teks(ukuran.sp, FontWeight.Black)
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(nilai, style = gaya.copy(drawStyle = Stroke(width = 28f)), color = PytWarna.permukaan)
        Text(nilai, style = gaya, color = warna)
    }
}

// ---- Peti harian ----

/** Keadaan peti di layar: dari target harian hari ini dan hasil klaim (bila sudah diklaim di layar ini). */
enum class KeadaanPeti { BELUM_PENUH, SIAP, DIBUKA }

fun keadaanPeti(target: TargetHarian): KeadaanPeti = when {
    target.petiDibuka -> KeadaanPeti.DIBUKA
    target.tercapai -> KeadaanPeti.SIAP
    else -> KeadaanPeti.BELUM_PENUH
}

/** Jeda sebelum poin bonus mulai bertambah: animasi `buka` peti di Rive selesai dulu. */
private const val JEDA_HITUNG_MS = 900L
private const val DURASI_HITUNG_MS = 800

/**
 * Layar penuh peti target harian (2026-12-07). Peti Rive `anim_fx_peti` bergoyang selama tertutup. Saat target penuh,
 * "Buka peti" mengklaim bonus ke server, menembak trigger `Efek.mulai` (animasi `buka`), lalu poin bonus dihitung naik.
 */
@Composable
fun LayarPeti(
    target: TargetHarian,
    membuka: Boolean,
    hasil: HasilPeti?,
    galat: GalatPeti?,
    onBuka: () -> Unit,
    onMain: () -> Unit,
    onTutup: () -> Unit,
) = DialogLayarPenuh(onTutup) { IsiPeti(target, membuka, hasil, galat, onBuka, onMain, onTutup) }

@Composable
fun IsiPeti(
    target: TargetHarian,
    membuka: Boolean,
    hasil: HasilPeti?,
    galat: GalatPeti?,
    onBuka: () -> Unit,
    onMain: () -> Unit,
    onTutup: () -> Unit,
) {
    val keadaan = if (hasil != null) KeadaanPeti.DIBUKA else keadaanPeti(target)
    val bonus = AturanGamifikasi.BONUS_TARGET
    // Poin bonus yang tampil: dihitung naik dari 0 setelah peti terbuka di layar ini.
    var poinTampil by remember { mutableIntStateOf(0) }
    LaunchedEffect(hasil) {
        val h = hasil ?: return@LaunchedEffect
        delay(JEDA_HITUNG_MS)
        val hitung = Animatable(0f)
        hitung.animateTo(h.bonus.toFloat(), tween(DURASI_HITUNG_MS)) { poinTampil = value.toInt() }
        poinTampil = h.bonus
    }
    val (tombol, aksi) = when {
        keadaan == KeadaanPeti.SIAP -> stringResource(R.string.peti_buka) to onBuka
        keadaan == KeadaanPeti.BELUM_PENUH -> stringResource(R.string.beranda_target_main) to onMain
        else -> stringResource(R.string.peti_lanjut) to onTutup
    }
    KerangkaHadiah(
        latarIkon = PytWarna.fiturLencanaLatar,
        cdIkon = stringResource(if (keadaan == KeadaanPeti.DIBUKA) R.string.peti_cd_terbuka else R.string.peti_cd_tertutup),
        onTutup = onTutup,
        tombol = tombol,
        onTombol = aksi,
        tombolAktif = !membuka,
        ikon = {
            IkonPeti(
                terbukaDiam = keadaan == KeadaanPeti.DIBUKA && hasil == null,
                bukaSekarang = hasil != null,
                modifier = Modifier.padding(top = 14.dp).size(200.dp),
            )
            if (hasil != null && poinTampil > 0) {
                AngkaBesar(stringResource(R.string.peti_plus_poin, poinTampil), PytWarna.streakTeks, Modifier.align(Alignment.BottomCenter).offset(y = 6.dp), 52)
            }
        },
    ) {
        Pil(
            when (keadaan) {
                KeadaanPeti.BELUM_PENUH -> stringResource(R.string.peti_pil_mengisi)
                KeadaanPeti.SIAP -> stringResource(R.string.peti_pil_siap)
                KeadaanPeti.DIBUKA -> stringResource(R.string.peti_pil_dibuka)
            },
            PytWarna.chipPerintahBaruLatar, PytWarna.streakTeks,
        )
        when {
            hasil != null -> {
                Judul(stringResource(R.string.peti_judul_dapat, hasil.bonus))
                Spacer(Modifier.height(10.dp))
                Text(
                    if (hasil.apelDidapat > 0) stringResource(R.string.peti_apel_baru, hasil.apelDidapat)
                    else stringResource(R.string.peti_apel_menuju, hasil.poinApel, AturanGamifikasi.XP_PER_APEL),
                    style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksSekunder, textAlign = TextAlign.Center,
                )
            }
            keadaan == KeadaanPeti.DIBUKA -> {
                Judul(stringResource(R.string.peti_judul_sudah))
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.peti_isi_sudah), style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksSekunder, textAlign = TextAlign.Center)
            }
            keadaan == KeadaanPeti.SIAP -> {
                Judul(stringResource(R.string.peti_judul_siap))
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.peti_isi_siap, bonus), style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksSekunder, textAlign = TextAlign.Center)
            }
            else -> {
                Judul(stringResource(R.string.peti_judul_belum, (target.target - target.xpHariIni).coerceAtLeast(0)))
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.peti_isi_belum, bonus), style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksSekunder, textAlign = TextAlign.Center)
                KartuProgres(
                    stringResource(R.string.peti_label_progres), target.xpHariIni, target.target,
                    PytWarna.chipPerintahBaruLatar, PytWarna.jenisOranyeTeks, PytWarna.segmenAktif,
                )
            }
        }
        galat?.let {
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(
                    when (it) {
                        GalatPeti.BELUM_PENUH -> R.string.peti_galat_belum
                        GalatPeti.TANPA_KONEKSI -> R.string.peti_galat_koneksi
                        GalatPeti.LAINNYA -> R.string.peti_galat_lainnya
                    },
                ),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = teks(14.sp, FontWeight.Bold), color = PytWarna.galat, textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * Peti Rive `anim_fx_peti`: tertutup (bergoyang sesekali), lalu `buka` → loop `terbuka` saat [bukaSekarang].
 * Peti yang sudah dibuka sebelumnya ([terbukaDiam]) langsung masuk loop `terbuka` lewat `Efek.terbuka`,
 * tanpa memutar ulang `buka`.
 */
@Composable
fun IkonPeti(terbukaDiam: Boolean, bukaSekarang: Boolean, modifier: Modifier, ukuranGambar: Dp = 140.dp) {
    val gambar: @Composable (Boolean) -> Unit = { terbuka ->
        Box(modifier, contentAlignment = Alignment.Center) {
            Image(painterResource(if (terbuka) R.drawable.ic_peti_terbuka else R.drawable.ic_peti_tertutup), null, Modifier.size(ukuranGambar))
        }
    }
    if (!LocalTampilan.current.animasiPyt) {
        gambar(terbukaDiam || bukaSekarang)
        return
    }
    RiveArtboard(
        RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.FX_PETI, modifier,
        boolean = if (terbukaDiam) mapOf(RiveKontrak.ViewModel.PROPERTI_TERBUKA to true) else emptyMap(),
        pemicu = mapOf(RiveKontrak.ViewModel.TRIGGER_MULAI to if (bukaSekarang) 1 else 0),
        cadangan = { gambar(terbukaDiam || bukaSekarang) },
    )
}

// ---- Apel ----

/**
 * Layar apel dari chip apel di layar Beri Makan (2026-12-07): ikon Rive `ikon apel` dengan jumlah apel, cara
 * mendapat apel, dan tombol ke level untuk mengumpulkan poin.
 */
@Composable
fun LayarApel(apel: Int, poinApel: Int, onMain: () -> Unit, onTutup: () -> Unit) =
    DialogLayarPenuh(onTutup) { IsiApel(apel, poinApel, onMain, onTutup) }

@Composable
fun IsiApel(apel: Int, poinApel: Int, onMain: () -> Unit, onTutup: () -> Unit) {
    val per = AturanGamifikasi.XP_PER_APEL
    KerangkaHadiah(
        latarIkon = PytWarna.galatLatar,
        cdIkon = stringResource(R.string.apel_cd, apel),
        onTutup = onTutup,
        tombol = stringResource(R.string.apel_tombol),
        onTombol = onMain,
        ikon = {
            IkonApel(Modifier.padding(top = 14.dp).size(170.dp))
            AngkaBesar("$apel", PytWarna.galat, Modifier.align(Alignment.BottomCenter).offset(y = 6.dp))
        },
    ) {
        Pil(stringResource(R.string.apel_pil), PytWarna.galatLatar, PytWarna.galat)
        Judul(if (apel > 0) stringResource(R.string.apel_judul_ada, apel) else stringResource(R.string.apel_judul_habis))
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.apel_isi, per), style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksSekunder, textAlign = TextAlign.Center)
        KartuProgres(stringResource(R.string.apel_label_progres), poinApel, per, PytWarna.galatLatar, PytWarna.galat, PytWarna.galat)
    }
}

/** Ikon Rive `ikon apel` (berulang), atau gambar diam bila animasi dimatikan atau artboard belum ada di berkas. */
@Composable
private fun IkonApel(modifier: Modifier) {
    val diam: @Composable () -> Unit = {
        Box(modifier, contentAlignment = Alignment.Center) { Image(painterResource(R.drawable.ic_apel), null, Modifier.size(120.dp)) }
    }
    if (!LocalTampilan.current.animasiPyt) {
        diam()
        return
    }
    RiveArtboard(RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.IKON_APEL, modifier, cadangan = diam)
}
