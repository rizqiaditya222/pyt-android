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
import androidx.compose.ui.platform.LocalContext
import com.pyt.app.R

/**
 * Efek suara (docs/08 M13). Sumber: Mixkit (docs/LISENSI-ASET.md), dipangkas dan dijadikan mono.
 * Level selesai memakai suara benar sampai ada suara khusus.
 */
enum class Efek(@param:RawRes val raw: Int, val volume: Float) {
    KETUK(R.raw.sfx_ketuk, 0.45f),
    BENAR(R.raw.sfx_benar, 0.8f),
    SALAH(R.raw.sfx_salah, 0.6f),
    SELESAI(R.raw.sfx_benar, 1f),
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
