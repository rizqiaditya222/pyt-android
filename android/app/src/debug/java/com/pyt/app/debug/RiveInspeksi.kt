package com.pyt.app.debug

import android.content.Context
import android.util.Log
import androidx.annotation.RawRes
import app.rive.runtime.kotlin.core.File
import app.rive.runtime.kotlin.core.SMIBoolean
import app.rive.runtime.kotlin.core.SMINumber
import app.rive.runtime.kotlin.core.SMITrigger
import app.rive.runtime.kotlin.core.SMIInput
import app.rive.runtime.kotlin.core.StateMachineInstance
import app.rive.runtime.kotlin.core.ViewModel

/** Hasil inspeksi satu berkas .riv, dibaca dari runtime, bukan ditebak (docs/04 §Langkah pertama di M3). */
data class HasilInspeksi(
    val berkas: String,
    val artboard: List<InfoArtboard>,
    val viewModel: List<InfoViewModel>,
    val enum: List<InfoEnum>,
)

data class InfoArtboard(
    val nama: String,
    val lebar: Float,
    val tinggi: Float,
    val jumlahAnimasi: Int,
    val stateMachine: List<InfoStateMachine>,
    /** View Model bawaan artboard (null bila tidak terikat). */
    val viewModelBawaan: String?,
)

data class InfoStateMachine(
    val nama: String,
    val input: List<InfoInput>,
    /** Event yang dilaporkan selama dijalankan tanpa input selama [DETIK_JALAN] detik. */
    val eventOtomatis: List<String>,
)

data class InfoInput(val nama: String, val tipe: String)

data class InfoViewModel(
    val nama: String,
    val properti: List<Pair<String, String>>,
    val instance: List<String>,
)

data class InfoEnum(val nama: String, val nilai: List<String>)

private const val TAG = "RiveInspector"
private const val DETIK_JALAN = 6f
private const val LANGKAH = 1f / 60f

object RiveInspeksi {

    fun periksa(context: Context, @RawRes res: Int, namaBerkas: String): HasilInspeksi {
        val bytes = context.resources.openRawResource(res).use { it.readBytes() }
        val file = File(bytes)
        try {
            val artboard = file.artboardNames.map { nama -> periksaArtboard(file, nama) }
            val viewModel = (0 until file.viewModelCount).map { periksaViewModel(file.getViewModelByIndex(it)) }
            val enum = file.enums.map { InfoEnum(it.name, it.values) }
            return HasilInspeksi(namaBerkas, artboard, viewModel, enum)
        } finally {
            file.release()
        }
    }

    private fun periksaArtboard(file: File, nama: String): InfoArtboard {
        val ab = file.artboard(nama)
        val vmBawaan = runCatching { file.defaultViewModelForArtboard(ab).name }.getOrNull()
        val sm = (0 until ab.stateMachineCount).map { i ->
            val inst = ab.stateMachine(i)
            InfoStateMachine(inst.name, inst.inputs.map(::infoInput), jalankan(file, ab, inst))
        }
        return InfoArtboard(nama, ab.width, ab.height, ab.animationCount, sm, vmBawaan)
    }

    private fun infoInput(i: SMIInput) = InfoInput(
        i.name,
        when (i) {
            is SMIBoolean -> "Boolean"
            is SMITrigger -> "Trigger"
            is SMINumber -> "Number"
            else -> i.javaClass.simpleName
        },
    )

    /** Menjalankan state machine tanpa layar, dengan View Model bawaan terikat, dan mencatat event. */
    private fun jalankan(file: File, ab: app.rive.runtime.kotlin.core.Artboard, sm: StateMachineInstance): List<String> {
        runCatching {
            val vm = file.defaultViewModelForArtboard(ab).createDefaultInstance()
            sm.viewModelInstance = vm
        }
        val event = mutableListOf<String>()
        var t = 0f
        while (t < DETIK_JALAN) {
            sm.advance(LANGKAH)
            ab.advance(LANGKAH)
            sm.eventsReported.forEach { e -> event += "${e.name} (${e.type}, t=${"%.2f".format(t)}s, data=${e.data})" }
            t += LANGKAH
        }
        return event
    }

    private fun periksaViewModel(vm: ViewModel): InfoViewModel {
        val instance = (0 until vm.instanceCount).map { i -> runCatching { vm.createInstanceFromIndex(i).name }.getOrElse { "#$i (gagal: ${it.message})" } }
        return InfoViewModel(vm.name, vm.properties.map { it.name to it.type.name }, instance)
    }

    /** Laporan teks untuk layar dan Logcat. */
    fun laporan(h: HasilInspeksi): String = buildString {
        appendLine("=== ${h.berkas} ===")
        appendLine("Artboard (${h.artboard.size}):")
        h.artboard.forEach { a ->
            appendLine("- ${a.nama}  [${a.lebar.toInt()}x${a.tinggi.toInt()}]  animasi=${a.jumlahAnimasi}  viewModelBawaan=${a.viewModelBawaan ?: "-"}")
            if (a.stateMachine.isEmpty()) appendLine("    state machine: (tidak ada)")
            a.stateMachine.forEach { s ->
                appendLine("    state machine \"${s.nama}\"")
                if (s.input.isEmpty()) appendLine("      input: (tidak ada)")
                s.input.forEach { appendLine("      input \"${it.nama}\" : ${it.tipe}") }
                if (s.eventOtomatis.isEmpty()) appendLine("      event (${DETIK_JALAN.toInt()} dtk tanpa input): (tidak ada)")
                s.eventOtomatis.forEach { appendLine("      event: $it") }
            }
        }
        appendLine("View Model (${h.viewModel.size}):")
        h.viewModel.forEach { v ->
            appendLine("- ${v.nama}  instance=${v.instance}")
            v.properti.forEach { (n, t) -> appendLine("    properti \"$n\" : $t") }
        }
        appendLine("Enum (${h.enum.size}):")
        h.enum.forEach { appendLine("- ${it.nama} = ${it.nilai}") }
    }

    fun log(teks: String) = teks.lines().forEach { Log.i(TAG, it) }
}
