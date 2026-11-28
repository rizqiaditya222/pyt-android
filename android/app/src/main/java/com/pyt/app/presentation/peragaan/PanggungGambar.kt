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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pyt.app.R
import com.pyt.app.domain.peragaan.PanggungPeragaan
import com.pyt.app.presentation.component.BalonUcapan
import com.pyt.app.presentation.component.GambarSelebar
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Panggung sementara M2: implementasi [PanggungPeragaan] yang hanya menyimpan ekspresi.
 * Diganti `PanggungRive` (artboard `level1`) di M3.
 */
class PanggungGambar : PanggungPeragaan {
    private val _ekspresi = MutableStateFlow(RiveKontrak.Ekspresi.NETRAL)
    val ekspresi: StateFlow<String> = _ekspresi.asStateFlow()

    override suspend fun setEkspresi(ekspresi: String) {
        _ekspresi.value = ekspresi
    }

    /** Fase 1 tanpa gerak mulut (docs/04). */
    override suspend fun bicara(aktif: Boolean) = Unit

    /** Belum ada aksi di L01–L02. */
    override suspend fun aksi(perintah: String) = Unit

    fun reset() {
        _ekspresi.value = RiveKontrak.Ekspresi.NETRAL
    }
}

/** Gambar Pyt per ekspresi, posisi dalam koordinat adegan 390 x 300 (dari design/html). */
private data class GambarPyt(@param:DrawableRes val res: Int, val x: Float, val y: Float, val lebar: Float)

private fun gambarUntuk(ekspresi: String) = when (ekspresi) {
    RiveKontrak.Ekspresi.GEMBIRA, RiveKontrak.Ekspresi.MERAUNG -> GambarPyt(R.drawable.pyt_bersorak, 76f, 126f, 84f)
    RiveKontrak.Ekspresi.KAGET, RiveKontrak.Ekspresi.BINGUNG -> GambarPyt(R.drawable.pyt_kaget, 86f, 146f, 70f)
    else -> GambarPyt(R.drawable.pyt_berdiri, 92f, 150f, 58f)
}

/** Titik kiri atas balon dalam koordinat adegan (Peragaan.dc.html: 162,130 dengan panggung 330). [tentukan] di M3. */
private val JANGKAR_BALON = Offset(160f, 100f)

private const val LEBAR_ADEGAN = 390f
private const val TINGGI_ADEGAN = 300f

/**
 * Panggung level: langit, awan, bukit, sarang, Pyt, dan balon ucapan.
 * Adegan menempel di bawah, jadi menambah [tinggi] (300 → 330 saat peragaan) menambah langit di atas.
 */
@Composable
fun PanggungLevel(
    ekspresi: String,
    balon: String?,
    tinggi: Dp,
    modifier: Modifier = Modifier,
    tampilkanPyt: Boolean = true,
) {
    val tinggiAnimasi by animateDpAsState(tinggi, label = "tinggiPanggung")
    BoxWithConstraints(modifier.fillMaxWidth().height(tinggiAnimasi).clipToBounds()) {
        val skala = maxWidth / LEBAR_ADEGAN
        val geserY = tinggiAnimasi / skala - TINGGI_ADEGAN
        Canvas(Modifier.fillMaxSize()) { gambarAdegan(skala.toPx(), geserY) }
        if (tampilkanPyt) {
            val g = gambarUntuk(ekspresi)
            GambarSelebar(
                g.res, skala * g.lebar, stringResource(R.string.cd_pyt),
                Modifier.offset(x = skala * g.x, y = skala * (g.y + geserY)),
            )
        }
        if (balon != null) {
            Box(Modifier.offset(x = skala * JANGKAR_BALON.x, y = skala * (JANGKAR_BALON.y + geserY))) {
                BalonUcapan(balon)
            }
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

@Preview(widthDp = 390, heightDp = 330)
@Composable
private fun PanggungLevelPreview() {
    PytTheme { PanggungLevel(RiveKontrak.Ekspresi.GEMBIRA, "Namaku Pyt!", 330.dp) }
}
