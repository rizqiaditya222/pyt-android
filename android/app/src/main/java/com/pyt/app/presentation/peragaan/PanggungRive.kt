package com.pyt.app.presentation.peragaan

import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.Layout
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

    /** Adegan penutup panggung saat susunan benar (mis. raung lalu telur di L05): input dinyalakan satu per satu. */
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

/**
 * Panggung level: artboard Rive selebar layar, menempel di bawah. Bila panggung lebih pendek dari
 * artboard, langit bagian atas terpotong. Balon ucapan menempel di kepala Pyt dan mengikuti geraknya
 * ([TataPanggung.kepala]), dibatasi agar selalu di dalam panggung yang terlihat (2026-12-07).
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
    /** Papan nilai di panggung (nama variabel to nilai), mis. `angka = 7` di L10 ([PapanNilai]). */
    papan: Pair<String, String>? = null,
    /** Bagian bawah panggung yang tertutup lembar isi layar, agar balon tidak masuk ke bawahnya. */
    tertutupBawah: Dp = 0.dp,
) {
    val tinggiAnimasi by animateDpAsState(tinggi, label = "tinggiPanggung")
    BoxWithConstraints(modifier.fillMaxWidth().height(tinggiAnimasi).clipToBounds().background(PytWarna.langitLevel1)) {
        // penuh: bila panggung lebih tinggi dari artboard selebar layar, adegan diperbesar sampai penuh
        // (rata kiri-bawah, sisi kanan terpotong) agar tidak ada pita langit di atas adegan gelap
        // (uji perangkat 2026-12-04, L06). Bila lebih pendek, hasilnya sama dengan FIT_WIDTH.
        val skalaLebar = maxWidth / RiveKontrak.Ukuran.LEVEL1_LEBAR
        val skala = if (penuh) maxOf(skalaLebar, tinggiAnimasi / RiveKontrak.Ukuran.LEVEL1_TINGGI) else skalaLebar
        val tinggiArtboard = skala * RiveKontrak.Ukuran.LEVEL1_TINGGI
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
        val skalaF = skala.value
        val tinggiF = tinggiAnimasi.value
        if (papan != null) {
            TataPanggung.papan(artboard)?.let { t ->
                val (x, y) = TataPanggung.keLayar(t.x, t.y, skalaF, tinggiF)
                PapanNilaiPanggung(papan.first, papan.second, Modifier.posisiPanggung(x.dp, y.dp, rataBawahTengah = true))
            }
        }
        if (balon != null) {
            val kepala = TataPanggung.kepala(artboard, input, scene)
            val (hx, hy) = TataPanggung.keLayar(kepala.x, kepala.y, skalaF, tinggiF)
            val atasAman = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + BAWAH_BILAH_ATAS
            // Kepala di separuh kanan: balon di kiri kepala dengan ekor di kanan, agar tidak keluar layar.
            val ekorKanan = hx > maxWidth.value * 0.55f
            BalonDiKepala(
                teks = balon,
                kepalaX = hx.dp,
                kepalaY = hy.dp,
                setengahKepala = (kepala.setengahLebar * skalaF).dp,
                ekorKanan = ekorKanan,
                atasAman = atasAman,
                bawahAman = tinggiAnimasi - tertutupBawah - JARAK_TEPI,
            )
        }
    }
}

/** Jarak dari bawah status bar ke bawah bilah atas soal (tombol tutup 56 dp + padding atas 6–8 dp). */
private val BAWAH_BILAH_ATAS = 66.dp

/** Jarak minimal balon dari tepi panggung dan dari kepala Pyt. */
private val JARAK_TEPI = 12.dp
private val JARAK_KEPALA = 6.dp

/** Ekor balon (sudut lancip) sedikit ke dalam dari tengah kepala. */
private val GESER_EKOR = 14.dp

/**
 * Balon di atas kepala Pyt. Bila langit di atas kepala tidak cukup (Pyt terbang tinggi), balon pindah ke samping
 * kepala. Posisi selalu dijepit ke dalam panggung: [JARAK_TEPI] dari kiri/kanan, di bawah [atasAman], di atas
 * [bawahAman].
 */
@Composable
private fun BalonDiKepala(
    teks: String,
    kepalaX: Dp,
    kepalaY: Dp,
    setengahKepala: Dp,
    ekorKanan: Boolean,
    atasAman: Dp,
    bawahAman: Dp,
) {
    Layout(
        content = { BalonUcapan(teks, ekorKanan = ekorKanan, lebarMaksimal = LEBAR_BALON_MAKS) },
        modifier = Modifier.fillMaxSize(),
    ) { ukur, batas ->
        val lebarPanggung = batas.maxWidth
        val maks = minOf(LEBAR_BALON_MAKS.roundToPx(), lebarPanggung - 2 * JARAK_TEPI.roundToPx())
        val b = ukur.first().measure(Constraints(maxWidth = maks.coerceAtLeast(0)))
        val tepi = JARAK_TEPI.roundToPx()
        val atas = atasAman.roundToPx()
        val bawah = bawahAman.roundToPx()
        val kx = kepalaX.roundToPx()
        val ky = kepalaY.roundToPx()
        val ekor = GESER_EKOR.roundToPx()
        var x = if (ekorKanan) kx + ekor - b.width else kx - ekor
        var y = ky - JARAK_KEPALA.roundToPx() - b.height
        if (y < atas) {
            // Tidak muat di atas kepala: di samping kepala, sejajar puncak kepala.
            y = maxOf(atas, ky)
            val samping = setengahKepala.roundToPx() + JARAK_KEPALA.roundToPx()
            x = if (ekorKanan) kx - samping - b.width else kx + samping
        }
        x = x.coerceIn(tepi, maxOf(tepi, lebarPanggung - tepi - b.width))
        y = y.coerceIn(minOf(atas, bawah - b.height), maxOf(atas, bawah - b.height))
        layout(batas.maxWidth, batas.maxHeight) { b.place(x, y) }
    }
}

/** Lebar balon terbesar: kalimat panjang dipecah jadi beberapa baris, bukan menyeberangi seluruh panggung. */
private val LEBAR_BALON_MAKS = 250.dp

/** Menempatkan isi di titik panggung; [rataBawahTengah] = titik itu di tengah bawah isi. */
private fun Modifier.posisiPanggung(x: Dp, y: Dp, rataBawahTengah: Boolean) = layout { ukur, batas ->
    val p = ukur.measure(batas.copy(minWidth = 0, minHeight = 0))
    layout(p.width, p.height) {
        val px = x.roundToPx() - if (rataBawahTengah) p.width / 2 else 0
        val py = y.roundToPx() - if (rataBawahTengah) p.height else 0
        p.place(px, py)
    }
}

/** Tinggi panggung level bila artboard selebar layar tampil utuh (390 x 380, langit di atas adegan). */
@Composable
fun tinggiPanggungAlami(): Dp =
    LocalConfiguration.current.screenWidthDp.dp * (RiveKontrak.Ukuran.LEVEL1_TINGGI / RiveKontrak.Ukuran.LEVEL1_LEBAR)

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
