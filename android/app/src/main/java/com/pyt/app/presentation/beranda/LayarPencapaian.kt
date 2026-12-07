package com.pyt.app.presentation.beranda

import androidx.core.graphics.drawable.toDrawable
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.ui.graphics.toArgb
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.pyt.app.R
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.Lencana
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.BilahPersen
import com.pyt.app.presentation.gamifikasi.LocalTampilan
import com.pyt.app.presentation.gamifikasi.MedaliLencana
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.ringkasan.BarisHariStreak
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytWarna
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Isi layar pencapaian dari chip Beranda. */
sealed interface Pencapaian {
    data class Streak(val sekarang: Int, val terbaik: Int) : Pencapaian
    data class Xp(val total: Int) : Pencapaian
    /** Lencana diketuk di layar Lencana (permintaan pemilik proyek 2026-12-06). */
    data class Medali(val lencana: Lencana) : Pencapaian
}

/**
 * Layar penuh saat chip streak atau XP di Beranda atau sebuah lencana diketuk (permintaan pemilik proyek 2026-12-06, tata letak
 * mengikuti referensi layar pencapaian): tombol tutup, ikon Rive beranimasi (api atau petir) dengan angka besar,
 * pil tanggal hari ini, satu kalimat, dan tombol aksi. Streak juga menampilkan tujuh hari terakhir seperti
 * kartu streak di Sesi Selesai.
 */
@Composable
fun LayarPencapaian(
    pencapaian: Pencapaian,
    hariIni: LocalDate,
    tombol: String,
    onTombol: () -> Unit,
    onTutup: () -> Unit,
) {
    Dialog(onTutup, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // Uji perangkat 2026-12-06: tombol kembali tidak menutup dialog layar penuh, dan ikon status bar putih
        // hilang di atas latar putih.
        BackHandler(onBack = onTutup)
        val view = LocalView.current
        LaunchedEffect(view) {
            (view.parent as? DialogWindowProvider)?.window?.let { w ->
                // Latar window dan bilah sistem diisi putih aplikasi ([PytWarna.permukaan]) tanpa redup bawaan dialog,
                // agar tepi layar dan area status/navigasi tidak tampak keabu-abuan (permintaan pemilik proyek 2026-12-06).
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
        IsiPencapaian(pencapaian, hariIni, tombol, onTombol, onTutup)
    }
}

@Composable
fun IsiPencapaian(
    pencapaian: Pencapaian,
    hariIni: LocalDate,
    tombol: String,
    onTombol: () -> Unit,
    onTutup: () -> Unit,
) {
    val streak = pencapaian as? Pencapaian.Streak
    val lencana = (pencapaian as? Pencapaian.Medali)?.lencana
    val angka = when (pencapaian) {
        is Pencapaian.Streak -> pencapaian.sekarang
        is Pencapaian.Xp -> pencapaian.total
        is Pencapaian.Medali -> 0
    }
    val warnaAngka = if (streak != null) PytWarna.streakHariIni else PytWarna.jenisBiruTeks
    val latarIkon = when {
        streak != null -> PytWarna.jenisOranyeLatar
        lencana == null -> PytWarna.jenisBiruLatar
        lencana.terbuka -> PytWarna.fiturLencanaLatar
        else -> PytWarna.permukaanLembut
    }
    val tanggal = remember(hariIni) {
        hariIni.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID"))).uppercase()
    }
    // Pil di bawah ikon: tanggal hari ini untuk streak dan XP, status untuk lencana.
    val pil = when {
        lencana == null -> tanggal
        lencana.terbuka -> stringResource(R.string.lencana_status_terbuka)
        else -> stringResource(R.string.lencana_status_terkunci)
    }
    val kalimat = when {
        lencana != null -> lencana.nama
        streak == null -> stringResource(R.string.pencapaian_xp_isi, angka, AturanGamifikasi.XP_PER_APEL)
        streak.sekarang <= 0 -> stringResource(R.string.pencapaian_streak_kosong)
        else -> stringResource(R.string.pencapaian_streak_isi, streak.sekarang, maxOf(streak.terbaik, streak.sekarang))
    }
    val cdPil = if (lencana == null) stringResource(R.string.pencapaian_cd_tanggal, tanggal) else pil
    val cdIkon = when {
        lencana != null -> if (lencana.terbuka) lencana.nama else stringResource(R.string.lencana_cd_terkunci, lencana.nama)
        streak != null -> stringResource(R.string.pencapaian_cd_streak, angka)
        else -> stringResource(R.string.pencapaian_cd_xp, angka)
    }

    // Ikon muncul dengan pantulan kecil.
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
                if (lencana != null) {
                    MedaliLencana(lencana.kode, lencana.terbuka, Modifier.padding(top = 4.dp).size(230.dp))
                } else {
                    IkonBeranimasi(streak != null, Modifier.padding(top = 14.dp).size(170.dp))
                    AngkaBesar("$angka", warnaAngka, Modifier.align(Alignment.BottomCenter).offset(y = 6.dp))
                }
            }
            Spacer(Modifier.height(22.dp))
            val terkunci = lencana?.terbuka == false
            Text(
                pil,
                Modifier.background(if (terkunci) PytWarna.permukaanLembut else PytWarna.chipPerintahBaruLatar, PytBentuk.r12)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .clearAndSetSemantics { contentDescription = cdPil },
                style = teks(15.sp, FontWeight.Black), color = if (terkunci) PytWarna.teksAbu else PytWarna.streakTeks,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                kalimat, Modifier.semantics { heading() },
                style = teks(21.sp, FontWeight.Black), color = PytWarna.teks, textAlign = TextAlign.Center,
            )
            if (lencana != null) DetailLencana(lencana)
            if (streak != null) {
                Spacer(Modifier.height(22.dp))
                Column(
                    Modifier.fillMaxWidth().background(PytWarna.chipPerintahBaruLatar, PytBentuk.r20).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BarisHariStreak(streak.sekarang, hariIni)
                    Text(
                        stringResource(R.string.pencapaian_streak_saran),
                        Modifier.fillMaxWidth(),
                        style = teks(13.sp, FontWeight.Bold), color = PytWarna.jenisOranyeTeks, textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
        TombolTebal(tombol, onTombol, Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 16.dp))
    }
}

/** Syarat lencana, dan untuk lencana terkunci juga bilah progresnya. */
@Composable
private fun DetailLencana(l: Lencana) {
    Spacer(Modifier.height(10.dp))
    Text(
        stringResource(if (l.terbuka) R.string.lencana_detail_terbuka else R.string.lencana_detail_terkunci, l.syarat),
        style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksSekunder, textAlign = TextAlign.Center,
    )
    if (!l.terbuka) {
        Spacer(Modifier.height(22.dp))
        Column(
            Modifier.fillMaxWidth().background(PytWarna.chipPerintahBaruLatar, PytBentuk.r20).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.lencana_detail_progres), style = teks(13.sp, FontWeight.Black), color = PytWarna.jenisOranyeTeks)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BilahPersen(l.progres.nilai.toFloat() / l.progres.target, PytWarna.lencanaHampir, Modifier.weight(1f), tinggi = 12.dp)
                Text(
                    stringResource(R.string.lencana_progres, l.progres.nilai, l.progres.target),
                    style = teks(14.sp, FontWeight.Black), color = PytWarna.teks,
                )
            }
        }
    }
}

/** Ikon Rive `ikon api` / `ikon petir` (berulang), atau gambar diam bila animasi dimatikan atau artboard tidak ada. */
@Composable
private fun IkonBeranimasi(api: Boolean, modifier: Modifier) {
    val diam: @Composable () -> Unit = {
        Box(modifier, contentAlignment = Alignment.Center) {
            Image(painterResource(if (api) R.drawable.ic_streak else R.drawable.ic_xp), null, Modifier.size(120.dp))
        }
    }
    if (!LocalTampilan.current.animasiPyt) {
        diam()
        return
    }
    RiveArtboard(
        RiveKontrak.Berkas.PYT,
        if (api) RiveKontrak.Artboard.IKON_API else RiveKontrak.Artboard.IKON_PETIR,
        modifier,
        cadangan = diam,
    )
}

/** Angka besar bergaris tepi putih tebal, seperti angka pada lencana referensi. */
@Composable
private fun AngkaBesar(nilai: String, warna: Color, modifier: Modifier) {
    val gaya = teks(64.sp, FontWeight.Black)
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(nilai, style = gaya.copy(drawStyle = Stroke(width = 28f)), color = PytWarna.permukaan)
        Text(nilai, style = gaya, color = warna)
    }
}
