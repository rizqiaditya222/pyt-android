package com.pyt.app.presentation.ringkasan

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
 * Kepala Sesi Selesai (docs/08 M11): `anim_pyt_rayakan` dengan `anim_fx_confetti` di atasnya.
 * Animasi Pyt mati: gambar diam tanpa confetti.
 */
@Composable
fun KepalaSesiSelesai(modifier: Modifier = Modifier) {
    val animasi = LocalTampilan.current.animasiPyt
    val diam: @Composable () -> Unit = {
        Box(Modifier.fillMaxWidth().fillMaxHeight(), contentAlignment = Alignment.Center) {
            GambarSelebar(R.drawable.pyt_senang, 150.dp, null)
        }
    }
    Box(modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.BottomCenter) {
        if (!animasi) {
            diam()
            return@Box
        }
        RiveArtboard(
            RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.PYT_RAYAKAN,
            Modifier.fillMaxHeight().aspectRatio(RiveKontrak.Ukuran.RAYAKAN_LEBAR / RiveKontrak.Ukuran.RAYAKAN_TINGGI),
            deskripsi = stringResource(R.string.cd_pyt),
            cadangan = diam,
        )
        RiveArtboard(
            RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.FX_KONFETI,
            Modifier.align(Alignment.TopCenter).fillMaxWidth().aspectRatio(1f),
            fit = Fit.COVER,
        )
    }
}

/** Kartu streak 7 hari (SesiSelesai.dc.html). */
@Composable
fun KartuStreak(hasil: HasilXp, hariIni: LocalDate) {
    val namaHari = stringArrayResource(R.array.hari_pendek)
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
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
        if (!hasil.targetTercapai) {
            val t = hasil.targetHarian
            Text(
                stringResource(R.string.sesi_target_progres, minOf(t.xpHariIni, t.target), t.target),
                style = teks(13.sp, FontWeight.Bold), color = PytWarna.pengingatTeks,
            )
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
