package com.pyt.app.ui.theme

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/** Tinggi bayangan padat yang dipakai desain (docs/03 §Bentuk dan bayangan). */
object PytBayangan {
    val y3 = 3.dp
    val y4 = 4.dp
    val y5 = 5.dp
    val y6 = 6.dp
    val y8 = 8.dp
}

/**
 * Bayangan padat `0 Y 0 warna`: bentuk yang sama digambar digeser [y] ke bawah, di belakang komponen.
 * Ruang [y] dicadangkan di bawah komponen agar tata letak tidak bergeser saat ditekan.
 * Saat [ditekan], isi turun [y] dan bayangan hilang (efek tombol fisik).
 *
 * Pasang sebelum `background`/`clip` milik komponen:
 * `Modifier.bayanganTebal(warna, PytBayangan.y5, bentuk).background(isi, bentuk)`.
 */
fun Modifier.bayanganTebal(
    warna: Color,
    y: Dp,
    bentuk: Shape,
    ditekan: Boolean = false,
): Modifier = this
    .padding(bottom = y)
    .offset { IntOffset(0, if (ditekan) y.roundToPx() else 0) }
    .drawBehind {
        if (!ditekan) {
            val garis = bentuk.createOutline(size, layoutDirection, this)
            translate(top = y.toPx()) { drawOutline(garis, warna) }
        }
    }
