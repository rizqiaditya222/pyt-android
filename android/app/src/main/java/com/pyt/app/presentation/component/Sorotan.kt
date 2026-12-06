package com.pyt.app.presentation.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pyt.app.R
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.ringkasan.KepalaPytBulat
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/**
 * Tutorial sorotan (keputusan pemilik proyek 2026-12-06): layar diredupkan, satu bagian dibiarkan terang,
 * lalu Pyt menjelaskannya lewat balon. Tidak ada desain di design/screens; tampilan memakai komponen yang ada.
 *
 * Bagian layar mendaftarkan posisinya lewat [targetSorotan]; [LapisanSorotan] membaca posisi itu dari
 * [LocalPencatatSorotan] yang disediakan layar.
 */
class PencatatSorotan {
    /** Batas setiap target dalam koordinat root. */
    val posisi = mutableStateMapOf<String, Rect>()

    /** Untuk menggulir target yang berada di luar layar (Beranda bisa digulir) ke dalam pandangan. */
    internal val peminta = mutableMapOf<String, BringIntoViewRequester>()
}

val LocalPencatatSorotan = staticCompositionLocalOf<PencatatSorotan?> { null }

/** Daftarkan batas elemen ini sebagai target sorotan [kunci]. Tanpa pencatat, modifier ini tidak berbuat apa pun. */
fun Modifier.targetSorotan(kunci: String): Modifier = composed {
    val pencatat = LocalPencatatSorotan.current ?: return@composed Modifier
    val peminta = remember { BringIntoViewRequester() }
    DisposableEffect(pencatat, kunci) {
        pencatat.peminta[kunci] = peminta
        onDispose { pencatat.peminta.remove(kunci); pencatat.posisi.remove(kunci) }
    }
    Modifier.bringIntoViewRequester(peminta).onGloballyPositioned { pencatat.posisi[kunci] = it.boundsInRoot() }
}

/** Satu langkah tur: [target] = kunci [targetSorotan], null = Pyt bicara tanpa sorotan. */
data class LangkahSorotan(val target: String?, val teks: String)

private val JARAK_LUBANG = 6.dp
private val RADIUS_LUBANG = 18.dp

/**
 * Lapisan tutorial di atas layar. Menelan semua sentuhan kecuali tombol Lanjut dan Lewati.
 * Panel Pyt diletakkan di sisi layar yang berseberangan dengan target agar tidak menutupinya.
 */
@Composable
fun LapisanSorotan(
    langkah: LangkahSorotan,
    nomor: Int,
    jumlah: Int,
    onLanjut: () -> Unit,
    onLewati: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pencatat = LocalPencatatSorotan.current
    var asal by remember { mutableStateOf(Offset.Zero) }
    var tinggi by remember { mutableFloatStateOf(0f) }
    val target = langkah.target?.let { pencatat?.posisi?.get(it) }?.translate(-asal)
    LaunchedEffect(langkah.target) { langkah.target?.let { pencatat?.peminta?.get(it)?.bringIntoView() } }
    Box(
        modifier
            .fillMaxSize()
            .testTag("lapisanSorotan")
            .onGloballyPositioned { asal = it.positionInRoot(); tinggi = it.size.height.toFloat() }
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val tirai = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                target?.let { addRoundRect(lubang(it, JARAK_LUBANG.toPx(), RADIUS_LUBANG.toPx())) }
            }
            drawPath(tirai, PytWarna.tiraiSorotan)
            target?.let {
                val garis = Path().apply { addRoundRect(lubang(it, JARAK_LUBANG.toPx(), RADIUS_LUBANG.toPx())) }
                drawPath(garis, PytWarna.kuning, style = Stroke(width = 3.dp.toPx()))
            }
        }
        val letak = when {
            target == null -> Alignment.Center
            target.center.y > tinggi / 2 -> Alignment.TopCenter
            else -> Alignment.BottomCenter
        }
        PanelPyt(langkah.teks, nomor, jumlah, onLanjut, onLewati, Modifier.align(letak))
    }
}

private fun lubang(r: Rect, jarak: Float, radius: Float) =
    RoundRect(r.inflate(jarak), CornerRadius(radius, radius))

@Composable
private fun PanelPyt(teks: String, nomor: Int, jumlah: Int, onLanjut: () -> Unit, onLewati: () -> Unit, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KepalaPytBulat(RiveKontrak.Ekspresi.GEMBIRA, R.drawable.pyt_senang, ukuran = 72.dp)
            Text(
                teks,
                Modifier
                    .weight(1f)
                    .bayanganTebal(PytWarna.garisLembut, PytBayangan.y3, PytBentuk.balonUcapan)
                    .background(PytWarna.permukaan, PytBentuk.balonUcapan)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = PytTeks.isiLembar,
                color = PytWarna.teks,
            )
        }
        val terakhir = nomor == jumlah
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!terakhir) {
                TombolTebal(
                    stringResource(R.string.tutorial_lewati), onLewati, Modifier.weight(1f),
                    varian = VarianTombol.PUTIH_BIRU, tinggi = 48.dp,
                )
            }
            TombolTebal(
                if (terakhir) stringResource(R.string.tutorial_selesai)
                else stringResource(R.string.tutorial_lanjut, nomor, jumlah),
                onLanjut, Modifier.weight(1f), tinggi = 48.dp,
            )
        }
    }
}
