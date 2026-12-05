package com.pyt.app.presentation.peragaan

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.R
import com.pyt.app.domain.peragaan.PanggungPeragaan
import com.pyt.app.presentation.component.BalonUcapan
import com.pyt.app.presentation.component.GambarSelebar
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import com.pyt.app.domain.peragaan.DurasiPeragaan

/**
 * Implementasi [PanggungPeragaan] untuk panggung Rive level (docs/04 §Implementasi di Compose).
 * Ekspresi dan input aksi disimpan sebagai state, lalu diterapkan ke artboard oleh [PanggungLevel].
 * Panggung tidak dimuat ulang saat mode susun, peragaan, dan hasil berganti. Karena input Rive hanya maju,
 * [versi] naik (artboard dimuat ulang) saat percobaan baru dimulai setelah ada input yang dinyalakan.
 */
/** Nilai View Model `Scene` panggung level 9–12: properti `posisi`, hitungan trigger, dan `activity` Pyt. */
data class KendaliScene(
    val angka: Map<String, Float> = emptyMap(),
    val pemicu: Map<String, Int> = emptyMap(),
    val aktivitas: String = RiveKontrak.Aktivitas.DIAM,
) {
    val kosong: Boolean get() = angka.isEmpty() && pemicu.isEmpty()
}

class PanggungRive(
    private val levelId: String,
    private val durasi: DurasiPeragaan = DurasiPeragaan(),
) : PanggungPeragaan {
    private val _ekspresi = MutableStateFlow(RiveKontrak.Ekspresi.NETRAL)
    val ekspresi: StateFlow<String> = _ekspresi.asStateFlow()

    private val _input = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val input: StateFlow<Map<String, Boolean>> = _input.asStateFlow()

    private val _versi = MutableStateFlow(0)
    val versi: StateFlow<Int> = _versi.asStateFlow()

    private val _scene = MutableStateFlow(KendaliScene())
    val scene: StateFlow<KendaliScene> = _scene.asStateFlow()

    private val hitungan = mutableMapOf<String, Int>()
    private var adegan = adeganBaru()

    private fun adeganBaru() = RiveKontrak.Scene.adegan(levelId)?.let(::AdeganScene)

    override suspend fun setEkspresi(ekspresi: String) {
        _ekspresi.value = ekspresi
    }

    /** Berkas tidak punya input bicara: fase 1 tanpa gerak mulut (docs/04 §Nama final). */
    override suspend fun bicara(aktif: Boolean) = Unit

    /** Menyalakan input Rive untuk perintah ini (bila ada), lalu menunggu durasi gerak (berkas tanpa event selesai). */
    override suspend fun aksi(perintah: String) {
        adegan?.gerak(perintah)?.let { g ->
            _scene.value = _scene.value.let { k ->
                k.copy(
                    angka = g.posisi?.let { k.angka + (RiveKontrak.Scene.POSISI to it.toFloat()) } ?: k.angka,
                    pemicu = g.pemicu?.let { k.pemicu + (it to (k.pemicu[it] ?: 0) + 1) } ?: k.pemicu,
                    aktivitas = g.aktivitas,
                )
            }
            delay(g.durasiMs)
            _scene.value = _scene.value.copy(aktivitas = g.setelah)
            return
        }
        val ke = (hitungan[perintah] ?: 0) + 1
        hitungan[perintah] = ke
        RiveKontrak.inputAksi(levelId, perintah, ke)?.let { nama -> _input.value = _input.value + (nama to true) }
        delay(durasi.aksiMs)
    }

    /** Adegan penutup panggung saat susunan benar (mis. raung lalu telur di L03): input dinyalakan satu per satu. */
    suspend fun benar() {
        RiveKontrak.inputBenar(levelId).forEach { nama ->
            _input.value = _input.value + (nama to true)
            delay(durasi.aksiMs)
        }
    }

    fun reset() {
        _ekspresi.value = RiveKontrak.Ekspresi.NETRAL
        hitungan.clear()
        adegan = adeganBaru()
        if (_input.value.isNotEmpty() || !_scene.value.kosong) {
            _input.value = emptyMap()
            _scene.value = KendaliScene()
            _versi.value += 1
        }
    }
}

/** Jarak dari bawah status bar ke bawah bilah atas soal (tombol tutup 56 dp + padding atas 6–8 dp). */
private val BAWAH_BILAH_ATAS = 66.dp

/** Tinggi panggung level bila artboard selebar layar tampil utuh (390 x 380, langit di atas adegan). */
@Composable
fun tinggiPanggungAlami(): Dp =
    LocalConfiguration.current.screenWidthDp.dp * (RiveKontrak.Ukuran.LEVEL1_TINGGI / RiveKontrak.Ukuran.LEVEL1_LEBAR)

/**
 * Panggung level: artboard Rive selebar layar, menempel di bawah. Bila panggung lebih pendek dari
 * artboard, langit bagian atas terpotong. Balon ucapan ditempatkan per artboard
 * ([RiveKontrak.Artboard.tempatBalon]) agar tidak menutupi tokoh.
 */
@Composable
fun PanggungLevel(
    ekspresi: String,
    balon: String?,
    tinggi: Dp,
    modifier: Modifier = Modifier,
    artboard: String = RiveKontrak.Artboard.PANGGUNG_LEVEL1,
    input: Map<String, Boolean> = emptyMap(),
    scene: KendaliScene = KendaliScene(),
    versi: Int = 0,
    tampilkanPyt: Boolean = true,
    penuh: Boolean = false,
    /** Tempat balon. Layar tanpa peragaan (Pembuka, Latihan) memakai [RiveKontrak.Artboard.tempatBalonDiam]. */
    tempatBalon: RiveKontrak.TempatBalon = RiveKontrak.Artboard.tempatBalon(artboard),
) {
    val tinggiAnimasi by animateDpAsState(tinggi, label = "tinggiPanggung")
    BoxWithConstraints(modifier.fillMaxWidth().height(tinggiAnimasi).clipToBounds().background(PytWarna.langitLevel1)) {
        // penuh: bila panggung lebih tinggi dari artboard selebar layar, adegan diperbesar sampai penuh
        // (rata kiri-bawah, sisi kanan terpotong) agar tidak ada pita langit di atas adegan gelap
        // (uji perangkat 2026-12-04, L04). Bila lebih pendek, hasilnya sama dengan FIT_WIDTH.
        val skalaLebar = maxWidth / RiveKontrak.Ukuran.LEVEL1_LEBAR
        val skala = if (penuh) maxOf(skalaLebar, tinggiAnimasi / RiveKontrak.Ukuran.LEVEL1_TINGGI) else skalaLebar
        val tinggiArtboard = skala * RiveKontrak.Ukuran.LEVEL1_TINGGI
        val atasArtboard = tinggiAnimasi - tinggiArtboard
        // Versi baru = artboard dimuat ulang (input Rive hanya maju).
        key(artboard, versi) { RiveArtboard(
            berkas = RiveKontrak.Berkas.PYT,
            artboard = artboard,
            input = input,
            angka = scene.angka,
            pemicu = scene.pemicu,
            // Saat petunjuk terbuka Pyt tidak ditampilkan (docs/03), tanpa membuang instance Rive.
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(minOf(tinggiArtboard, tinggiAnimasi))
                .alpha(if (tampilkanPyt) 1f else 0f),
            fit = if (penuh) Fit.COVER else Fit.FIT_WIDTH,
            alignment = if (penuh) app.rive.runtime.kotlin.core.Alignment.BOTTOM_LEFT else app.rive.runtime.kotlin.core.Alignment.BOTTOM_CENTER,
            ekspresi = ekspresi,
            properti = RiveKontrak.PYT_DIAM + (RiveKontrak.ViewModel.PROPERTI_AKTIVITAS to scene.aktivitas),
            deskripsi = stringResource(R.string.cd_pyt),
            cadangan = { PanggungCadangan(ekspresi, tampilkanPyt) },
        ) }
        if (balon != null) {
            val bawahBilah = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + BAWAH_BILAH_ATAS
            val lebarAtas = maxWidth - skala * BALON_X_MIN - 16.dp
            when (tempatBalon) {
                RiveKontrak.TempatBalon.KANAN_ATAS -> BalonUcapan(
                    balon, Modifier.align(Alignment.TopEnd).padding(top = bawahBilah, end = 16.dp), lebarMaksimal = lebarAtas,
                )
                RiveKontrak.TempatBalon.KIRI_ATAS -> BalonUcapan(
                    balon, Modifier.align(Alignment.TopStart).padding(top = bawahBilah, start = 16.dp), lebarMaksimal = lebarAtas,
                )
                RiveKontrak.TempatBalon.TEBING -> BalonUcapan(
                    balon,
                    // Rata bawah di kaki tebing dan tumbuh ke atas, agar kalimat panjang tidak masuk ke bawah lembar.
                    Modifier.align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = maxHeight - atasArtboard - skala * RiveKontrak.Ukuran.BALON_TEBING_BAWAH),
                    lebarMaksimal = skala * RiveKontrak.Ukuran.BALON_TEBING_LEBAR - 12.dp,
                )
            }
        }
    }
}

/** Balon di langit atas paling jauh mulai dari x ini (satuan artboard), agar tidak menutupi tokoh di sisi lain. */
private const val BALON_X_MIN = 180f

/** Gambar Pyt PNG per ekspresi untuk cadangan, posisi dalam koordinat adegan 390 x 300 (design/html). */
private data class GambarPyt(@param:DrawableRes val res: Int, val x: Float, val y: Float, val lebar: Float)

private fun gambarUntuk(ekspresi: String) = when (ekspresi) {
    RiveKontrak.Ekspresi.GEMBIRA, RiveKontrak.Ekspresi.MERAUNG -> GambarPyt(R.drawable.pyt_bersorak, 76f, 126f, 84f)
    RiveKontrak.Ekspresi.KAGET, RiveKontrak.Ekspresi.BINGUNG -> GambarPyt(R.drawable.pyt_kaget, 86f, 146f, 70f)
    else -> GambarPyt(R.drawable.pyt_berdiri, 92f, 150f, 58f)
}

private const val LEBAR_ADEGAN = 390f
private const val TINGGI_ADEGAN = 300f

/** Cadangan bila Rive tidak tersedia (test JVM, Preview, atau berkas gagal dimuat): SVG Main.dc.html + PNG. */
@Composable
private fun PanggungCadangan(ekspresi: String, tampilkanPyt: Boolean) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val skala = maxWidth / LEBAR_ADEGAN
        val geserY = maxHeight / skala - TINGGI_ADEGAN
        Canvas(Modifier.fillMaxSize()) { gambarAdegan(skala.toPx(), geserY) }
        if (tampilkanPyt) {
            val g = gambarUntuk(ekspresi)
            GambarSelebar(g.res, skala * g.lebar, null, Modifier.offset(x = skala * g.x, y = skala * (g.y + geserY)))
        }
    }
}

private val pathRumput = PathParser().parsePathString("M30 262 l-4 -9 M36 262 l3 -10 M330 270 l-4 -9 M336 270 l3 -10").toPath()
private val pathRanting = PathParser().parsePathString("M60 232 l120 6 M66 240 l110 -8 M72 228 l96 12").toPath()
private val pathCangkang = PathParser().parsePathString("M156 226 l7 -13 l6 8 l6 -10 l6 15 z").toPath()

/** Menggambar ulang SVG panggung Main.dc.html. [skala] px per unit adegan. */
private fun DrawScope.gambarAdegan(skala: Float, geserY: Float) {
    drawRect(Brush.verticalGradient(listOf(PytWarna.langitAtas, PytWarna.langitBawah)))
    withTransform({
        scale(skala, skala, pivot = Offset.Zero)
        translate(top = geserY)
    }) {
        awan(30f, 30f, 0.9f)
        awan(262f, 62f, 0.75f)
        drawCircle(PytWarna.panggungBukit, 34f, Offset(18f, 186f))
        drawCircle(PytWarna.panggungBukitMuda, 26f, Offset(62f, 196f))
        drawCircle(PytWarna.panggungBukit, 36f, Offset(372f, 182f))
        drawCircle(PytWarna.panggungBukitMuda, 24f, Offset(330f, 196f))
        drawRect(PytWarna.panggungTanah, Offset(0f, 204f), Size(LEBAR_ADEGAN, 96f + 200f))
        drawRect(PytWarna.panggungTanahTepi, Offset(0f, 204f), Size(LEBAR_ADEGAN, 10f))
        drawPath(pathRumput, PytWarna.panggungRumput, style = Stroke(3f, cap = StrokeCap.Round))
        drawOval(PytWarna.panggungTanahTepi, Offset(270f - 36f, 244f - 9f), Size(72f, 18f))
        drawOval(PytWarna.sarangLuar, Offset(120f - 74f, 238f - 20f), Size(148f, 40f))
        drawOval(PytWarna.sarangDalam, Offset(120f - 66f, 230f - 14f), Size(132f, 28f))
        drawPath(pathRanting, PytWarna.sarangRanting, style = Stroke(3f, cap = StrokeCap.Round))
        drawPath(pathCangkang, PytWarna.latarBawahLevel)
        drawPath(pathCangkang, Color.White, style = Stroke(2f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.awan(x: Float, y: Float, s: Float) {
    translate(x, y) {
        withTransform({ scale(s, s, pivot = Offset.Zero) }) {
            drawRoundRect(PytWarna.awan, Offset(0f, 22f), Size(120f, 30f), androidx.compose.ui.geometry.CornerRadius(15f))
            drawCircle(PytWarna.awan, 22f, Offset(38f, 26f))
            drawCircle(PytWarna.awan, 28f, Offset(72f, 20f))
        }
    }
}

@Preview(widthDp = 390, heightDp = 383)
@Composable
private fun PanggungLevelPreview() {
    PytTheme { PanggungLevel(RiveKontrak.Ekspresi.GEMBIRA, "Namaku Pyt!", 383.dp) }
}
