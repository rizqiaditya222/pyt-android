package com.pyt.app.presentation.peragaan

import android.os.Build
import android.util.Log
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.AndroidView
import app.rive.runtime.kotlin.RiveAnimationView
import app.rive.runtime.kotlin.core.Alignment
import app.rive.runtime.kotlin.core.Fit
import app.rive.runtime.kotlin.core.Loop

private const val TAG = "RiveArtboard"

/** Robolectric dan Preview tidak punya pustaka native Rive. */
private val riveTersedia: Boolean get() = Build.FINGERPRINT != "robolectric"

/**
 * Pembungkus umum satu artboard Rive (docs/04 §Implementasi di Compose).
 * - Berkas dimuat sekali saat view dibuat. Mengubah [ekspresi] atau [input] tidak memuat ulang artboard.
 * - Bila artboard, input, atau properti tidak ada: tidak crash, catat peringatan di Logcat.
 *   Bila berkas gagal dimuat, [cadangan] ditampilkan.
 * - Di Preview dan test JVM, [cadangan] yang tampil.
 */
@Composable
fun RiveArtboard(
    @RawRes berkas: Int,
    artboard: String,
    modifier: Modifier = Modifier,
    fit: Fit = Fit.CONTAIN,
    alignment: Alignment = Alignment.CENTER,
    ekspresi: String? = null,
    input: Map<String, Boolean> = emptyMap(),
    jeda: Boolean = false,
    deskripsi: String? = null,
    cadangan: @Composable () -> Unit = {},
) {
    var gagal by remember(berkas, artboard) { mutableStateOf(false) }
    val semantik = if (deskripsi != null) Modifier.semantics { contentDescription = deskripsi } else Modifier
    if (LocalInspectionMode.current || !riveTersedia || gagal) {
        Box(modifier.then(semantik)) { cadangan() }
        return
    }
    val terapan = remember(berkas, artboard) { Terapan() }
    AndroidView(
        factory = { ctx ->
            RiveAnimationView(ctx).also { v ->
                runCatching {
                    v.setRiveResource(berkas, artboard, null, RiveKontrak.STATE_MACHINE, true, true, fit, alignment, Loop.AUTO)
                }.onFailure {
                    Log.w(TAG, "Gagal memuat artboard $artboard", it)
                    gagal = true
                }
            }
        },
        update = { v ->
            terapan.ekspresi(v, ekspresi)
            terapan.input(v, input)
            terapan.jeda(v, jeda)
        },
        modifier = modifier.then(semantik),
    )
}

/** Menerapkan nilai hanya saat berubah, agar input yang hanya maju tidak ditembak berulang. */
private class Terapan {
    private var ekspresiTerakhir: String? = null
    private val inputTerakhir = mutableMapOf<String, Boolean>()
    private var jedaTerakhir = false

    fun ekspresi(v: RiveAnimationView, nilai: String?) {
        if (nilai == null || nilai == ekspresiTerakhir) return
        val vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        if (vmi == null) {
            // State machine belum siap: coba lagi setelah frame berikutnya.
            v.post { ekspresi(v, nilai) }
            return
        }
        runCatching { vmi.getEnumProperty(RiveKontrak.ViewModel.PROPERTI_EKSPRESI).value = nilai }
            .onSuccess { ekspresiTerakhir = nilai }
            .onFailure { Log.w(TAG, "Ekspresi '$nilai' tidak bisa diterapkan", it) }
    }

    fun input(v: RiveAnimationView, nilai: Map<String, Boolean>) {
        nilai.forEach { (nama, b) ->
            if (inputTerakhir[nama] == b) return@forEach
            runCatching { v.setBooleanState(RiveKontrak.STATE_MACHINE, nama, b) }
                .onSuccess { inputTerakhir[nama] = b }
                .onFailure { Log.w(TAG, "Input '$nama' tidak ada", it) }
        }
    }

    fun jeda(v: RiveAnimationView, jeda: Boolean) {
        if (jeda == jedaTerakhir) return
        jedaTerakhir = jeda
        runCatching { if (jeda) v.pause() else v.play(Loop.AUTO, app.rive.runtime.kotlin.core.Direction.AUTO, true) }
            .onFailure { Log.w(TAG, "Gagal mengubah jeda", it) }
    }
}
