package com.pyt.app.presentation.gamifikasi

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.ui.theme.PytWarna
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// Efek kecil M13 (docs/08): getar kartu saat salah, blok masuk slot, XP melayang, haptic ringan.

/** Kartu bergoyang ke kiri-kanan sekali setiap [pemicu] menjadi true. */
fun Modifier.goyangSaat(pemicu: Boolean): Modifier = composed {
    val x = remember { Animatable(0f) }
    LaunchedEffect(pemicu) {
        if (pemicu) {
            x.animateTo(
                0f,
                keyframes {
                    durationMillis = 360
                    -10f at 50
                    10f at 120
                    -7f at 190
                    6f at 260
                    -2f at 320
                },
            )
        }
    }
    val kepadatan = androidx.compose.ui.platform.LocalDensity.current.density
    offset { IntOffset((x.value * kepadatan).roundToInt(), 0) }
}

/** Blok yang baru masuk ke baris membesar sedikit lalu kembali (memantul), setiap [kunci] berubah. */
fun Modifier.masukSlot(kunci: Any?): Modifier = composed {
    val skala = remember { Animatable(1f) }
    LaunchedEffect(kunci) {
        if (kunci != null) {
            skala.snapTo(0.86f)
            skala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }
    graphicsLayer { scaleX = skala.value; scaleY = skala.value }
}

/** "+N XP" yang naik dan memudar sekali saat tampil. */
@Composable
fun XpMelayang(xp: Int, modifier: Modifier = Modifier, apel: Int? = null) {
    val naik = remember { Animatable(0f) }
    val pudar = remember { Animatable(1f) }
    LaunchedEffect(xp) {
        naik.snapTo(0f)
        pudar.snapTo(1f)
        launch { naik.animateTo(1f, tween(1400)) }
        launch { pudar.animateTo(0f, tween(600, delayMillis = 800)) }
    }
    Text(
        // Sejak 2026-12-05 poin belajar menjadi apel; XP baru didapat saat apel dimakan Pyt.
        when {
            apel == null -> stringResource(R.string.sesi_soal_xp, xp)
            apel > 0 -> stringResource(R.string.hasil_apel, apel)
            else -> stringResource(R.string.hasil_poin, xp)
        },
        modifier.graphicsLayer {
            translationY = -naik.value * 60.dp.toPx()
            alpha = pudar.value
            val s = 1f + 0.2f * naik.value
            scaleX = s
            scaleY = s
        },
        style = teks(28.sp, FontWeight.Black), color = PytWarna.statXpNilai,
    )
}

/** Getar ringan (bila Getaran aktif) setiap [pemicu] menjadi true, mis. jawaban benar. */
@Composable
fun GetarRinganSaat(pemicu: Boolean) {
    val haptik = LocalHapticFeedback.current
    val boleh = LocalTampilan.current.getaran
    LaunchedEffect(pemicu) {
        if (pemicu && boleh) haptik.performHapticFeedback(HapticFeedbackType.Confirm)
    }
}
