package com.pyt.app.presentation.ringkasan

import com.pyt.app.ui.theme.bayanganTebal
import com.pyt.app.ui.theme.PytBayangan
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.R
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.HasilXp
import com.pyt.app.domain.model.LencanaBaru
import com.pyt.app.presentation.component.GambarSelebar
import com.pyt.app.presentation.gamifikasi.LocalTampilan
import com.pyt.app.presentation.gamifikasi.gambarLencana
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytWarna
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * Kepala Sesi Selesai: sama dengan layar soal ulang (permintaan pemilik proyek 2026-12-05), yaitu awan Rive
 * `cloud` di belakang dan kepala Pyt (`head`) gembira dalam lingkaran, dengan `anim_fx_confetti` di atasnya.
 * Animasi Pyt mati: gambar diam tanpa awan dan confetti.
 */
@Composable
fun KepalaSesiSelesai(modifier: Modifier = Modifier) {
    val animasi = LocalTampilan.current.animasiPyt
    Box(modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
        if (animasi) LatarAwan(Modifier.align(Alignment.TopCenter))
        // Lingkaran di dasar kotak agar dekat judul dan tidak menempel status bar; wajah lebih kecil dari soal ulang
        // supaya tidak terpotong lingkaran (uji perangkat 2026-12-05).
        KepalaPytBulat(
            RiveKontrak.Ekspresi.GEMBIRA, R.drawable.pyt_senang,
            Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
            skala = SKALA_KEPALA_SELESAI,
        )
        if (animasi) {
            RiveArtboard(
                RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.FX_KONFETI,
                Modifier.align(Alignment.TopCenter).fillMaxWidth().aspectRatio(1f),
                fit = Fit.COVER,
            )
        }
    }
}

/** Awan Rive `cloud` selebar layar, dipakai di belakang kepala Pyt. */
@Composable
fun LatarAwan(modifier: Modifier = Modifier) {
    RiveArtboard(
        RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.AWAN,
        modifier.fillMaxWidth().aspectRatio(RiveKontrak.Ukuran.AWAN_LEBAR / RiveKontrak.Ukuran.AWAN_TINGGI),
        fit = Fit.FIT_WIDTH,
    )
}

/**
 * Wajah Pyt di artboard `head` (500 x 443) hanya mengisi sekitar setengah lebar dan agak ke kiri bawah.
 * Artboard digambar [SKALA_KEPALA] kali lingkaran lalu digeser agar wajah berada di tengah lingkaran.
 */
private const val SKALA_KEPALA = 1.6f
/** Skala kepala di Sesi Selesai: seluruh kepala (termasuk jambul) muat di dalam lingkaran. */
private const val SKALA_KEPALA_SELESAI = 1.15f
private const val PUSAT_WAJAH_X = 0.46f
private const val PUSAT_WAJAH_Y = 0.55f

/** Kepala Pyt (Rive `head`) dengan [ekspresi] dalam lingkaran putih. [cadangan] dipakai bila Rive tidak tersedia. */
@Composable
fun KepalaPytBulat(
    ekspresi: String,
    @DrawableRes cadangan: Int,
    modifier: Modifier = Modifier,
    ukuran: Dp = 210.dp,
    skala: Float = SKALA_KEPALA,
) {
    val gambarDiam: @Composable () -> Unit = {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(painterResource(cadangan), null, Modifier.size(ukuran * 0.7f), contentScale = ContentScale.Fit)
        }
    }
    Box(
        modifier.size(ukuran).bayanganTebal(PytWarna.balonBayangan, PytBayangan.y8, PytBentuk.bulat)
            .clip(PytBentuk.bulat).background(PytWarna.permukaan),
        contentAlignment = Alignment.Center,
    ) {
        if (!LocalTampilan.current.animasiPyt) {
            gambarDiam()
            return@Box
        }
        val lebar = ukuran * skala
        val tinggi = lebar * (RiveKontrak.Ukuran.KEPALA_TINGGI / RiveKontrak.Ukuran.KEPALA_LEBAR)
        RiveArtboard(
            RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.KEPALA,
            Modifier.requiredSize(lebar, tinggi)
                .offset(x = lebar * (0.5f - PUSAT_WAJAH_X), y = tinggi * (0.5f - PUSAT_WAJAH_Y)),
            ekspresi = ekspresi,
            properti = RiveKontrak.PYT_DIAM,
            deskripsi = stringResource(R.string.cd_pyt),
            cadangan = gambarDiam,
        )
    }
}

/** Kartu streak 7 hari (SesiSelesai.dc.html). */
@Composable
fun KartuStreak(hasil: HasilXp, hariIni: LocalDate) {
    val streak = hasil.streak.sekarang
    Column(
        Modifier.fillMaxWidth().background(PytWarna.chipPerintahBaruLatar, PytBentuk.r20).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(painterResource(R.drawable.ic_streak), null, Modifier.size(24.dp))
            Text(
                if (streak > 1) stringResource(R.string.sesi_streak, streak) else stringResource(R.string.sesi_streak_mulai),
                style = teks(17.sp, FontWeight.Black), color = PytWarna.jenisOranyeTeks,
            )
        }
        BarisHariStreak(streak, hariIni)
        if (!hasil.targetTercapai) {
            val t = hasil.targetHarian
            Text(
                stringResource(R.string.sesi_target_progres, minOf(t.xpHariIni, t.target), t.target),
                style = teks(13.sp, FontWeight.Bold), color = PytWarna.pengingatTeks,
            )
        }
    }
}

/**
 * Tujuh hari terakhir sampai [hariIni]: hari yang termasuk streak berjalan berwarna oranye, hari ini diberi cincin.
 * Dipakai kartu streak Sesi Selesai dan layar Streak di Beranda.
 */
@Composable
fun BarisHariStreak(streak: Int, hariIni: LocalDate, modifier: Modifier = Modifier) {
    val namaHari = stringArrayResource(R.array.hari_pendek)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        AturanGamifikasi.hariStreak(streak, hariIni).forEach { (tanggal, ada) ->
            val nama = namaHari[AturanGamifikasi.indeksHari(tanggal)]
            val hariIniIni = tanggal == hariIni
            val cd = stringResource(if (ada) R.string.sesi_cd_hari_streak else R.string.sesi_cd_hari_kosong, nama)
            Column(
                Modifier.clearAndSetSemantics { contentDescription = cd },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    Modifier.size(32.dp)
                        .then(
                            if (hariIniIni && ada) Modifier.drawBehind {
                                // `box-shadow: 0 0 0 3px #FFF2D6, 0 0 0 5px #E8740C`
                                drawCircle(PytWarna.streakHariIni, size.minDimension / 2 + 5.dp.toPx())
                                drawCircle(PytWarna.chipPerintahBaruLatar, size.minDimension / 2 + 3.dp.toPx())
                            } else Modifier,
                        )
                        .background(
                            when {
                                !ada -> PytWarna.pilihanGaris
                                hariIniIni -> PytWarna.streakHariIni
                                else -> PytWarna.lencanaHampir
                            },
                            PytBentuk.bulat,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (ada) Image(painterResource(R.drawable.ic_notifikasi), null, Modifier.size(18.dp))
                }
                Text(nama, style = teks(11.sp, if (hariIniIni) FontWeight.Black else FontWeight.ExtraBold), color = PytWarna.jenisOranyeTeks)
            }
        }
    }
}

/** Peti target harian: tertutup, lalu `Efek.mulai` membukanya sesaat setelah tampil. */
@Composable
fun KartuPeti() {
    val animasi = LocalTampilan.current.animasiPyt
    var pemicu by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(JEDA_BUKA_PETI_MS)
        pemicu = 1
    }
    Row(
        Modifier.fillMaxWidth().background(PytWarna.fiturLencanaLatar, PytBentuk.r20).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val cadangan: @Composable () -> Unit = { Image(painterResource(R.drawable.ic_peti_terbuka), null, Modifier.size(72.dp)) }
        if (animasi) {
            RiveArtboard(
                RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.FX_PETI, Modifier.size(80.dp),
                pemicu = mapOf(RiveKontrak.ViewModel.TRIGGER_MULAI to pemicu),
                cadangan = cadangan,
            )
        } else {
            cadangan()
        }
        Column {
            Text(stringResource(R.string.sesi_target_tercapai), style = teks(16.sp, FontWeight.Black), color = PytWarna.teks)
            Text(
                stringResource(R.string.sesi_target_bonus, AturanGamifikasi.BONUS_TARGET),
                style = teks(13.sp, FontWeight.Bold), color = PytWarna.fiturLencanaTeks,
            )
        }
    }
}

/** Satu lencana baru (SesiSelesai.dc.html). */
@Composable
fun KartuLencanaBaru(l: LencanaBaru) {
    Row(
        Modifier.fillMaxWidth().border(2.dp, PytWarna.pilihanGaris, PytBentuk.r18).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(painterResource(gambarLencana(l.kode, true)), null, Modifier.size(44.dp))
        Column {
            Text(
                stringResource(R.string.sesi_lencana_baru),
                style = teks(11.sp, FontWeight.Black).copy(letterSpacing = 0.05.em), color = PytWarna.lencanaBaruTeks,
            )
            Text(l.nama, style = teks(15.sp, FontWeight.Black), color = PytWarna.teks)
        }
    }
}

/** Peti dibuka setelah layar sempat terlihat tertutup. */
private const val JEDA_BUKA_PETI_MS = 700L
