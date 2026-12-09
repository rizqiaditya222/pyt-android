package com.pyt.app.presentation.peragaan

import android.os.Build
import android.util.Log
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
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
import app.rive.runtime.kotlin.core.ViewModelInstance
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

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
    /**
     * Properti enum View Model lain, mis. [RiveKontrak.PYT_DIAM]. Di artboard `Scene` (level 9–12) nama tanpa
     * jalur diarahkan ke Pyt bersarang (`activity` → `Pyt/activity`).
     */
    properti: Map<String, String> = emptyMap(),
    /** Properti Number View Model, mis. `posisi` di `Scene`. */
    angka: Map<String, Float> = emptyMap(),
    /** Properti Boolean View Model, mis. `pejam` di `Dragon`. */
    boolean: Map<String, Boolean> = emptyMap(),
    /** Properti String View Model, mis. papan `papanKiri` di `Scene` (`level 6`). */
    teks: Map<String, String> = emptyMap(),
    input: Map<String, Boolean> = emptyMap(),
    /**
     * Trigger View Model: nama → hitungan. Trigger ditembak setiap kali hitungannya naik,
     * mis. `mapOf(RiveKontrak.ViewModel.TRIGGER_MULAI to n)` untuk `anim_fx_peti`.
     */
    pemicu: Map<String, Int> = emptyMap(),
    jeda: Boolean = false,
    deskripsi: String? = null,
    /** Trigger View Model yang didengar (boleh berjalur, mis. `Pyt/lompat`): [onPemicuRive] dipanggil setiap trigger itu ditembak dari dalam Rive (mis. listener ketuk). */
    dengar: Set<String> = emptySet(),
    onPemicuRive: (String) -> Unit = {},
    cadangan: @Composable () -> Unit = {},
) {
    var gagal by remember(berkas, artboard) { mutableStateOf(false) }
    var tampilan by remember(berkas, artboard) { mutableStateOf<RiveAnimationView?>(null) }
    val panggil by rememberUpdatedState(onPemicuRive)
    LaunchedEffect(tampilan, dengar) {
        val v = tampilan ?: return@LaunchedEffect
        if (dengar.isEmpty()) return@LaunchedEffect
        var vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        while (vmi == null) {
            delay(50)
            vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        }
        coroutineScope {
            dengar.forEach { nama ->
                launch {
                    // Nilai awal StateFlow bukan tembakan; tiap tembakan berikutnya membuat TriggerUnit baru.
                    val trigger = runCatching { vmi.bersarang(nama).let { (induk, t) -> induk.getTriggerProperty(t) } }
                        .onFailure { Log.w(TAG, "Trigger '$nama' tidak bisa didengar", it) }
                        .getOrNull() ?: return@launch
                    trigger.valueFlow.drop(1).collect { panggil(nama) }
                }
            }
        }
    }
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
                    tampilan = v
                }.onFailure {
                    Log.w(TAG, "Gagal memuat artboard $artboard", it)
                    gagal = true
                }
            }
        },
        update = { v ->
            val semua = if (ekspresi != null) properti + (RiveKontrak.ViewModel.PROPERTI_EKSPRESI to ekspresi) else properti
            terapan.enum(v, if (artboard in RiveKontrak.Scene.ARTBOARD) semua.mapKeys { RiveKontrak.Scene.jalurPyt(it.key) } else semua)
            terapan.angka(v, angka)
            terapan.boolean(v, boolean)
            terapan.teks(v, teks)
            terapan.input(v, input)
            terapan.pemicu(v, pemicu)
            terapan.jeda(v, jeda)
        },
        modifier = modifier.then(semantik),
    )
}

/** Menerapkan nilai hanya saat berubah, agar input yang hanya maju tidak ditembak berulang. */
private class Terapan {
    private val enumTerakhir = mutableMapOf<String, String>()
    private val inputTerakhir = mutableMapOf<String, Boolean>()
    private var jedaTerakhir = false
    private val pemicuTerakhir = mutableMapOf<String, Int>()
    private val angkaTerakhir = mutableMapOf<String, Float>()
    private val booleanTerakhir = mutableMapOf<String, Boolean>()
    private val teksTerakhir = mutableMapOf<String, String>()

    fun enum(v: RiveAnimationView, nilai: Map<String, String>) {
        val berubah = nilai.filter { (nama, n) -> enumTerakhir[nama] != n }
        if (berubah.isEmpty()) return
        val vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        if (vmi == null) {
            // State machine belum siap: coba lagi setelah frame berikutnya.
            v.post { enum(v, nilai) }
            return
        }
        berubah.forEach { (nama, n) ->
            runCatching { vmi.bersarang(nama).let { (induk, p) -> induk.getEnumProperty(p).value = n } }
                .onSuccess { enumTerakhir[nama] = n }
                .onFailure {
                    // Catat sekali agar tidak dicoba ulang setiap recomposition.
                    enumTerakhir[nama] = n
                    Log.w(TAG, "Properti '$nama'='$n' tidak bisa diterapkan", it)
                }
        }
    }

    fun angka(v: RiveAnimationView, nilai: Map<String, Float>) {
        val berubah = nilai.filter { (nama, n) -> angkaTerakhir[nama] != n }
        if (berubah.isEmpty()) return
        val vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        if (vmi == null) {
            v.post { angka(v, nilai) }
            return
        }
        berubah.forEach { (nama, n) ->
            angkaTerakhir[nama] = n
            runCatching { vmi.getNumberProperty(nama).value = n }
                .onFailure { Log.w(TAG, "Properti angka '$nama'=$n tidak bisa diterapkan", it) }
        }
    }

    fun boolean(v: RiveAnimationView, nilai: Map<String, Boolean>) {
        val berubah = nilai.filter { (nama, b) -> booleanTerakhir[nama] != b }
        if (berubah.isEmpty()) return
        val vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        if (vmi == null) {
            v.post { boolean(v, nilai) }
            return
        }
        berubah.forEach { (nama, b) ->
            booleanTerakhir[nama] = b
            runCatching { vmi.getBooleanProperty(nama).value = b }
                .onFailure { Log.w(TAG, "Properti boolean '$nama'=$b tidak bisa diterapkan", it) }
        }
    }

    fun teks(v: RiveAnimationView, nilai: Map<String, String>) {
        val berubah = nilai.filter { (nama, t) -> teksTerakhir[nama] != t }
        if (berubah.isEmpty()) return
        val vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        if (vmi == null) {
            v.post { teks(v, nilai) }
            return
        }
        berubah.forEach { (nama, t) ->
            teksTerakhir[nama] = t
            runCatching { vmi.getStringProperty(nama).value = t }
                .onFailure { Log.w(TAG, "Properti teks '$nama'='$t' tidak bisa diterapkan", it) }
        }
    }

    fun input(v: RiveAnimationView, nilai: Map<String, Boolean>) {
        nilai.forEach { (nama, b) ->
            if (inputTerakhir[nama] == b) return@forEach
            runCatching { v.setBooleanState(RiveKontrak.STATE_MACHINE, nama, b) }
                .onSuccess { inputTerakhir[nama] = b }
                .onFailure { Log.w(TAG, "Input '$nama' tidak ada", it) }
        }
    }

    fun pemicu(v: RiveAnimationView, hitungan: Map<String, Int>) {
        val naik = hitungan.filter { (nama, n) -> n > (pemicuTerakhir[nama] ?: 0) }
        if (naik.isEmpty()) return
        val vmi = v.stateMachines.firstOrNull()?.viewModelInstance
        if (vmi == null) {
            v.post { pemicu(v, hitungan) }
            return
        }
        naik.forEach { (nama, n) ->
            pemicuTerakhir[nama] = n
            runCatching { vmi.getTriggerProperty(nama).trigger() }
                .onFailure { Log.w(TAG, "Trigger '$nama' tidak bisa ditembak", it) }
        }
    }

    fun jeda(v: RiveAnimationView, jeda: Boolean) {
        if (jeda == jedaTerakhir) return
        jedaTerakhir = jeda
        runCatching { if (jeda) v.pause() else v.play(Loop.AUTO, app.rive.runtime.kotlin.core.Direction.AUTO, true) }
            .onFailure { Log.w(TAG, "Gagal mengubah jeda", it) }
    }
}

/** View Model induk dan nama properti untuk jalur `A/B/nama` (View Model bersarang, mis. `Pyt/expression`). */
private fun ViewModelInstance.bersarang(jalur: String): Pair<ViewModelInstance, String> {
    val bagian = jalur.split('/')
    return bagian.dropLast(1).fold(this) { vm, nama -> vm.getInstanceProperty(nama) } to bagian.last()
}
