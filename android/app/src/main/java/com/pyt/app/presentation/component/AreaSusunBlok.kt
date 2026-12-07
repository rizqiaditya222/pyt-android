package com.pyt.app.presentation.component

import com.pyt.app.presentation.gamifikasi.ketukBersuara
import com.pyt.app.presentation.gamifikasi.masukSlot
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.domain.model.Blok
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytWarna

// Area susun blok: ketuk dan seret (docs/03 §Interaksi susun blok).

/** Asal blok yang diseret. */
sealed interface SumberSeret {
    data class Tersedia(val blokId: String) : SumberSeret
    data class Baris(val indeks: Int) : SumberSeret
}

/** Aksi papan susun, dipakai layar Puzzle dan soal latihan susun blok. */
interface AksiSusun {
    fun ketukTersedia(blokId: String)
    fun ketukBaris(indeks: Int)
    fun geser(indeks: Int, arah: Int)
    fun pilihToken(blokId: String, nilai: String)
    fun lepasDiBaris(sumber: SumberSeret, indeks: Int)
    fun lepasDiTersedia(sumber: SumberSeret)

    /** Seretan dimulai (log). Bawaan: tidak melakukan apa-apa. */
    fun seretMulai(sumber: SumberSeret) = Unit

    /** Blok dilepas di luar baris dan area tersedia (log `drop_meleset`). */
    fun lepasMeleset(sumber: SumberSeret) = Unit
}

/**
 * Baris susunan bernomor (dengan baris tetap `kodeAwal` di atasnya) dan area "Blok tersedia".
 * Dipakai layar Puzzle (misi) dan soal latihan susun blok.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PapanSusunBlok(
    papan: PapanSusun,
    aksiAsli: AksiSusun,
    seret: KeadaanSeret,
    modifier: Modifier = Modifier,
    kodeAwal: List<String> = emptyList(),
) {
    // Bunyi ketuk saat blok masuk ke baris (M13).
    val putar = com.pyt.app.presentation.gamifikasi.LocalSuara.current
    val haptik = androidx.compose.ui.platform.LocalHapticFeedback.current
    val getar = com.pyt.app.presentation.gamifikasi.LocalTampilan.current.getaran
    val ketuk = {
        putar(com.pyt.app.presentation.gamifikasi.Efek.KETUK)
        if (getar) haptik.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.SegmentTick)
    }
    val aksi = androidx.compose.runtime.remember(aksiAsli, putar, getar) {
        object : AksiSusun by aksiAsli {
            override fun ketukTersedia(blokId: String) {
                ketuk()
                aksiAsli.ketukTersedia(blokId)
            }

            override fun lepasDiBaris(sumber: SumberSeret, indeks: Int) {
                ketuk()
                aksiAsli.lepasDiBaris(sumber, indeks)
            }
        }
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            Modifier.fillMaxWidth().background(PytWarna.permukaanLembut, PytBentuk.r18)
                .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            kodeAwal.forEach { BarisTetap(it) }
            papan.baris.indices.forEach { i ->
                BarisSusun(i, papan.blokDi(i), papan.indent[i], papan.indentMaksimal, papan.token, aksi, seret)
            }
        }
        Column(
            Modifier.fillMaxWidth()
                .onGloballyPositioned { seret.tersedia = it.boundsInRoot() }
                .garisPutus(PytWarna.garisLembut, 18.dp)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.puzzle_blok_tersedia), style = PytTeks.label.copy(fontSize = 14.sp), color = PytWarna.teksSekunder)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                papan.tersedia.forEach { b -> BlokTersedia(b, papan.token[b.id], aksi, seret) }
            }
            // Tinggi minimum agar area tetap bisa jadi sasaran seret saat kosong.
            if (papan.tersedia.isEmpty()) Spacer(Modifier.height(44.dp))
        }
    }
}

/** Keadaan seret bersama: posisi jari dalam koordinat akar, sasaran jatuh, dan bayangan blok. */
class KeadaanSeret {
    var akar: LayoutCoordinates? = null
    var sumber by mutableStateOf<SumberSeret?>(null)
    var kode by mutableStateOf("")
    var lebarPenuh by mutableStateOf(false)
    var jari by mutableStateOf(Offset.Zero)
    var pegangan by mutableStateOf(Offset.Zero)
    val slot = mutableStateMapOf<Int, Rect>()
    var tersedia by mutableStateOf<Rect?>(null)

    fun slotDiJari(): Int? = slot.entries.firstOrNull { it.value.contains(jari) }?.key
}

private fun Modifier.bisaDiseret(
    seret: KeadaanSeret,
    sumber: SumberSeret,
    kode: String,
    lebarPenuh: Boolean,
    aksi: AksiSusun,
): Modifier {
    var koordinat: LayoutCoordinates? = null
    return this
        .onGloballyPositioned { koordinat = it }
        .pointerInput(sumber, kode) {
            detectDragGestures(
                onDragStart = { titik ->
                    val k = koordinat ?: return@detectDragGestures
                    aksi.seretMulai(sumber)
                    seret.sumber = sumber
                    seret.kode = kode
                    seret.lebarPenuh = lebarPenuh
                    seret.pegangan = titik
                    seret.jari = k.positionInRoot() + titik
                },
                onDrag = { perubahan, geser ->
                    perubahan.consume()
                    seret.jari += geser
                },
                onDragEnd = {
                    val sasaran = seret.slotDiJari()
                    when {
                        sasaran != null -> aksi.lepasDiBaris(sumber, sasaran)
                        seret.tersedia?.contains(seret.jari) == true -> aksi.lepasDiTersedia(sumber)
                        else -> aksi.lepasMeleset(sumber)
                    }
                    seret.sumber = null
                },
                onDragCancel = { seret.sumber = null },
            )
        }
}

@Composable
private fun BarisTetap(kode: String) {
    // Baris dari lingkungan (mis. `angka = 7`): tidak bisa dipindah, tanpa nomor.
    val cd = stringResource(R.string.puzzle_cd_kode_awal, kode)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Spacer(Modifier.width(18.dp))
        Box(
            Modifier.weight(1f).heightIn(min = 44.dp).semantics { contentDescription = cd }
                .background(PytWarna.trekNetral, PytBentuk.r12).padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) { Text(kodeBerwarna(kode), style = PytTeks.kode) }
    }
}

@Composable
private fun BarisSusun(
    indeks: Int,
    blok: Blok?,
    indent: Int,
    indentMaksimal: Int,
    token: Map<String, String>,
    aksi: AksiSusun,
    seret: KeadaanSeret,
) {
    val disorot = seret.sumber != null && seret.slotDiJari() == indeks
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "${indeks + 1}", Modifier.width(18.dp),
            style = PytTeks.kode.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal),
            color = PytWarna.teksRedup, textAlign = TextAlign.End,
        )
        Box(
            Modifier.weight(1f).onGloballyPositioned { seret.slot[indeks] = it.boundsInRoot() }
                .padding(start = LEBAR_GESER * indent),
        ) {
            if (blok == null) {
                val cd = stringResource(R.string.puzzle_cd_baris_kosong, indeks + 1)
                SlotKosong(Modifier.semantics { contentDescription = cd }, disorot = disorot)
            } else {
                val sumber = SumberSeret.Baris(indeks)
                val cd = stringResource(R.string.puzzle_cd_baris, indeks + 1) + ": " + blok.kode
                BlokKode(
                    blok.kode,
                    Modifier
                        .masukSlot(blok.id)
                        .alpha(if (seret.sumber == sumber) 0.3f else 1f)
                        .semantics { contentDescription = cd }
                        .ketukBersuara { aksi.ketukBaris(indeks) }
                        .bisaDiseret(seret, sumber, blok.kode, lebarPenuh = true, aksi),
                    lebarPenuh = true,
                    token = token[blok.id],
                    pilihan = blok.rumpang?.pilihan.orEmpty(),
                    onPilih = blok.rumpang?.let { { t: String -> aksi.pilihToken(blok.id, t) } },
                )
            }
        }
        // Tombol geser hanya bila level memakai indentasi (docs/03).
        if (indentMaksimal > 0) {
            val cdKiri = stringResource(R.string.puzzle_cd_geser_kiri, indeks + 1)
            val cdKanan = stringResource(R.string.puzzle_cd_geser_kanan, indeks + 1)
            TombolGeser(cdKiri, aktif = blok != null && indent > 0, kiri = true) { aksi.geser(indeks, -1) }
            TombolGeser(cdKanan, aktif = blok != null && indent < indentMaksimal, kiri = false) { aksi.geser(indeks, +1) }
        }
    }
}

/** Lebar satu langkah geser di area susun. */
private val LEBAR_GESER = 24.dp

@Composable
private fun TombolGeser(deskripsi: String, aktif: Boolean, kiri: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(width = 32.dp, height = 48.dp)
            .semantics { contentDescription = deskripsi }
            .ketukBersuara(enabled = aktif, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        IkonGaris(
            if (kiri) PytIkon.kembali else PytIkon.lanjut, null,
            if (aktif) PytWarna.primer else PytWarna.garisLembut, ukuran = 20.dp,
        )
    }
}

@Composable
private fun BlokTersedia(blok: Blok, token: String?, aksi: AksiSusun, seret: KeadaanSeret) {
    val sumber = SumberSeret.Tersedia(blok.id)
    val cd = stringResource(R.string.puzzle_cd_blok, blok.kode)
    BlokKode(
        blok.kode,
        Modifier
            .alpha(if (seret.sumber == sumber) 0.3f else 1f)
            .semantics { contentDescription = cd }
            .clickable(role = Role.Button) { aksi.ketukTersedia(blok.id) }
            .bisaDiseret(seret, sumber, blok.kode, lebarPenuh = false, aksi),
        token = token,
        pilihan = blok.rumpang?.pilihan.orEmpty(),
        onPilih = blok.rumpang?.let { { t: String -> aksi.pilihToken(blok.id, t) } },
    )
}

/** Blok yang sedang diseret, mengikuti jari. */
@Composable
fun BoxScope.BayanganSeret(seret: KeadaanSeret) {
    if (seret.sumber == null) return
    val akar = seret.akar?.positionInRoot() ?: Offset.Zero
    val posisi = seret.jari - seret.pegangan - akar
    val lebar = with(LocalDensity.current) { seret.slot.values.firstOrNull()?.width?.toDp() }
    Box(Modifier.offset { IntOffset(posisi.x.toInt(), posisi.y.toInt()) }.alpha(0.9f)) {
        BlokKode(seret.kode, if (seret.lebarPenuh && lebar != null) Modifier.width(lebar) else Modifier)
    }
}
