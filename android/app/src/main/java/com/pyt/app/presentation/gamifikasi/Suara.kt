package com.pyt.app.presentation.gamifikasi

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import com.pyt.app.R

/**
 * Efek suara (docs/08 M13). Sumber: Mixkit (docs/LISENSI-ASET.md), dipangkas dan dijadikan mono.
 * `jump` dan `finish` dari pemilik proyek (2026-12-06): naga diketuk lalu melompat, dan level selesai.
 */
enum class Efek(@param:RawRes val raw: Int, val volume: Float) {
    KETUK(R.raw.sfx_ketuk, 0.45f),
    BENAR(R.raw.sfx_benar, 0.8f),
    SALAH(R.raw.sfx_salah, 0.6f),
    SELESAI(R.raw.finish, 1f),
    LOMPAT(R.raw.jump, 0.7f),
}

/** SoundPool untuk suara pendek; dimuat sekali di akar aplikasi. */
class PemutarSuara(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
        )
        .build()
    private val id = Efek.entries.map { it.raw }.distinct().associateWith { pool.load(context, it, 1) }

    fun main(efek: Efek) {
        val s = id[efek.raw] ?: return
        if (pool.play(s, efek.volume, efek.volume, 1, 0, 1f) == 0) Log.w(TAG, "Suara $efek belum siap")
    }

    fun lepas() = pool.release()

    private companion object {
        const val TAG = "Suara"
    }
}

/** Memutar efek; tidak berbuat apa-apa bila Efek suara dimatikan atau di Preview/test. */
val LocalSuara = staticCompositionLocalOf<(Efek) -> Unit> { {} }

/** Menyediakan [LocalSuara] untuk seluruh aplikasi, mengikuti pengaturan [aktif]. */
@Composable
fun PenyediaSuara(aktif: Boolean, isi: @Composable () -> Unit) {
    val context = LocalContext.current
    val pemutar = remember { runCatching { PemutarSuara(context.applicationContext) }.getOrNull() }
    DisposableEffect(pemutar) { onDispose { pemutar?.lepas() } }
    val putar: (Efek) -> Unit = remember(aktif, pemutar) { if (aktif && pemutar != null) pemutar::main else { _ -> } }
    CompositionLocalProvider(LocalSuara provides putar, content = isi)
}

/** Putar [efek] sekali setiap [pemicu] berubah menjadi true. */
@Composable
fun SuaraSaat(pemicu: Boolean, efek: Efek) {
    val putar = LocalSuara.current
    LaunchedEffect(pemicu) { if (pemicu) putar(efek) }
}

/**
 * `clickable` yang memutar [Efek.KETUK] sebelum [onClick] (permintaan pemilik proyek 2026-12-06: bunyi ketuk di
 * setiap kartu dan tombol). Ikut pengaturan Efek suara lewat [LocalSuara].
 */
fun Modifier.ketukBersuara(
    enabled: Boolean = true,
    role: Role? = Role.Button,
    onClickLabel: String? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val putar = LocalSuara.current
    clickable(interactionSource, indication, enabled, onClickLabel, role) {
        putar(Efek.KETUK)
        onClick()
    }
}

/** `selectable` dengan bunyi ketuk, untuk tab dan pilihan. */
fun Modifier.pilihBersuara(
    selected: Boolean,
    role: Role? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val putar = LocalSuara.current
    selectable(selected, interactionSource, indication, role = role) {
        putar(Efek.KETUK)
        onClick()
    }
}
