package com.pyt.app.debug

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import app.rive.runtime.kotlin.RiveAnimationView
import app.rive.runtime.kotlin.controllers.RiveFileController
import app.rive.runtime.kotlin.core.Alignment
import app.rive.runtime.kotlin.core.Fit
import app.rive.runtime.kotlin.core.Loop
import app.rive.runtime.kotlin.core.RiveEvent
import com.pyt.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * RiveInspector (hanya debug): mencetak isi story.riv dan pyt.riv ke layar dan Logcat (tag RiveInspector),
 * lalu menyediakan pratinjau hidup dengan tombol untuk setiap input dan properti View Model.
 */
class RiveInspectorActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val hasil = listOf(
            RiveInspeksi.periksa(this, R.raw.story, "story.riv"),
            RiveInspeksi.periksa(this, R.raw.pyt, "pyt.riv"),
        )
        hasil.forEach { RiveInspeksi.log(RiveInspeksi.laporan(it)) }
        // Mode langsung: adb shell am start -n com.pyt.app/.debug.RiveInspectorActivity --es berkas pyt.riv --es artboard level3
        val awalBerkas = intent.getStringExtra("berkas")
        val awalArtboard = intent.getStringExtra("artboard")
        setContent { Inspektor(hasil, awalBerkas, awalArtboard) }
    }
}

private val resBerkas = mapOf("story.riv" to R.raw.story, "pyt.riv" to R.raw.pyt)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Inspektor(hasil: List<HasilInspeksi>, awalBerkas: String?, awalArtboard: String?) {
    val ringkas = awalArtboard != null
    var berkas by remember { mutableStateOf(hasil.firstOrNull { it.berkas == awalBerkas } ?: hasil.last()) }
    var artboard by remember { mutableStateOf(berkas.artboard.firstOrNull { it.nama == awalArtboard } ?: berkas.artboard.firstOrNull()) }
    var view by remember { mutableStateOf<RiveAnimationView?>(null) }
    val log = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()

    fun catat(s: String) {
        Log.i("RiveInspector", s)
        log.add(0, s)
    }

    val pendengar = remember {
        object : RiveFileController.RiveEventListener {
            override fun notifyEvent(event: RiveEvent) = catat("EVENT ${event.name} type=${event.type} data=${event.data} props=${event.properties}")
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color.White).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!ringkas) Text("Berkas", fontSize = 13.sp)
        if (!ringkas) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            hasil.forEach { h ->
                Pilihan(h.berkas, h == berkas) { berkas = h; artboard = h.artboard.firstOrNull() }
            }
        }
        if (!ringkas) Text("Artboard", fontSize = 13.sp)
        if (!ringkas) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            berkas.artboard.forEach { a -> Pilihan(a.nama, a == artboard) { artboard = a } }
        }

        val ab = artboard?.takeIf { it in berkas.artboard }
        val sm = ab?.stateMachine?.firstOrNull()
        if (ab != null) {
            AndroidView(
                factory = { ctx -> RiveAnimationView(ctx).also { v -> v.addEventListener(pendengar); view = v } },
                update = { v ->
                    runCatching {
                        v.setRiveResource(resBerkas.getValue(berkas.berkas), ab.nama, null, sm?.nama, true, true, Fit.CONTAIN, Alignment.CENTER, Loop.AUTO)
                    }.onFailure { catat("GAGAL muat ${ab.nama}: ${it.message}") }
                },
                modifier = Modifier.fillMaxWidth().height(if (ringkas) 280.dp else 300.dp).background(Color(0xFFDCEFFA)),
            )
            LaunchedEffect(berkas, ab) { catat("muat ${berkas.berkas} / ${ab.nama} / sm=${sm?.nama}") }

            if (sm != null) {
                Text("Input state machine \"${sm.nama}\"", fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    sm.input.forEach { i ->
                        when (i.tipe) {
                            "Boolean" -> {
                                Tombol("${i.nama}=true") { view?.setBooleanState(sm.nama, i.nama, true); catat("set ${i.nama}=true") }
                                Tombol("${i.nama}=false") { view?.setBooleanState(sm.nama, i.nama, false); catat("set ${i.nama}=false") }
                            }
                            "Trigger" -> Tombol("fire ${i.nama}") { view?.fireState(sm.nama, i.nama); catat("fire ${i.nama}") }
                            "Number" -> Tombol("${i.nama}=1") { view?.setNumberState(sm.nama, i.nama, 1f); catat("set ${i.nama}=1") }
                        }
                    }
                }
            }

            val vm = berkas.viewModel.firstOrNull { it.nama == ab.viewModelBawaan }
            if (vm != null) {
                Text("View Model \"${vm.nama}\" (terikat otomatis)", fontSize = 13.sp)
                vm.properti.forEach { (nama, tipe) ->
                    when (tipe) {
                        "ENUM" -> FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            berkas.enum.flatMap { it.nilai }.forEach { nilai ->
                                Tombol("$nama=$nilai") { setEnum(view, nama, nilai, ::catat) }
                            }
                        }
                        "BOOLEAN" -> FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(true, false).forEach { b ->
                                Tombol("$nama=$b") {
                                    runCatching { instansi(view)?.getBooleanProperty(nama)?.value = b }
                                        .onSuccess { catat("vm $nama=$b") }.onFailure { catat("GAGAL vm $nama: ${it.message}") }
                                }
                            }
                        }
                        "TRIGGER" -> Tombol("trigger $nama") {
                            runCatching { instansi(view)?.getTriggerProperty(nama)?.trigger() }
                                .onSuccess { catat("vm trigger $nama") }.onFailure { catat("GAGAL vm $nama: ${it.message}") }
                        }
                        "VIEW_MODEL" -> FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // View Model bersarang (mis. Scene.Pyt): coba atur properti enum yang dikenal.
                            listOf("activity" to listOf("idle", "fly", "jump", "walk"), "expression" to listOf("neutral", "excited", "roar")).forEach { (p, nilai) ->
                                nilai.forEach { n ->
                                    Tombol("$nama.$p=$n") {
                                        runCatching { instansi(view)?.getInstanceProperty(nama)?.getEnumProperty(p)?.value = n }
                                            .onSuccess { catat("vm $nama.$p=$n") }.onFailure { catat("GAGAL vm $nama.$p=$n: ${it.message}") }
                                    }
                                }
                            }
                        }
                        else -> Text("properti $nama : $tipe (tanpa kontrol)", fontSize = 12.sp)
                    }
                }
            }

            Button(onClick = {
                scope.launch {
                    catat("--- uji otomatis ${berkas.berkas}/${ab.nama} ---")
                    sm?.input?.forEach { i ->
                        when (i.tipe) {
                            "Boolean" -> { view?.setBooleanState(sm.nama, i.nama, true); catat("set ${i.nama}=true") }
                            "Trigger" -> { view?.fireState(sm.nama, i.nama); catat("fire ${i.nama}") }
                        }
                        delay(2500)
                    }
                    vm?.properti?.filter { it.second == "ENUM" }?.forEach { (nama, _) ->
                        berkas.enum.flatMap { it.nilai }.forEach { nilai -> setEnum(view, nama, nilai, ::catat); delay(2000) }
                    }
                    catat("--- selesai ---")
                }
            }) { Text("Uji otomatis (semua input dan nilai enum)") }
        }

        Text("Log event dan aksi (terbaru di atas)", fontSize = 13.sp)
        log.take(40).forEach { Text(it, fontSize = 11.sp, fontFamily = FontFamily.Monospace) }

        Text("Hasil inspeksi", fontSize = 13.sp)
        hasil.forEach { Text(RiveInspeksi.laporan(it), fontSize = 11.sp, fontFamily = FontFamily.Monospace) }
    }
}

private fun instansi(view: RiveAnimationView?) = view?.stateMachines?.firstOrNull()?.viewModelInstance

private fun setEnum(view: RiveAnimationView?, nama: String, nilai: String, catat: (String) -> Unit) {
    runCatching { instansi(view)?.getEnumProperty(nama)?.value = nilai }
        .onSuccess { catat("vm $nama=$nilai") }
        .onFailure { catat("GAGAL vm $nama=$nilai: ${it.message}") }
}

@Composable
private fun Pilihan(teks: String, aktif: Boolean, onClick: () -> Unit) {
    if (aktif) Button(onClick) { Text(teks, fontSize = 12.sp) } else OutlinedButton(onClick) { Text(teks, fontSize = 12.sp) }
}

@Composable
private fun Tombol(teks: String, onClick: () -> Unit) {
    OutlinedButton(onClick) { Text(teks, fontSize = 11.sp) }
}
