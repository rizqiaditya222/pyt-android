package com.pyt.app.presentation.puzzle

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.Blok
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.presentation.component.BarisJendela
import com.pyt.app.presentation.component.BilahAtasLevel
import com.pyt.app.presentation.component.BlokKode
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.IkonLampu
import com.pyt.app.presentation.component.JendelaKode
import com.pyt.app.presentation.component.LembarBenar
import com.pyt.app.presentation.component.LembarSalah
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.SlotKosong
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.garisPutus
import com.pyt.app.presentation.component.kodeBerwarna
import com.pyt.app.presentation.component.teksBerkode
import com.pyt.app.presentation.peragaan.PanggungLevel
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Aksi layar Puzzle, agar isi layar bisa dipratinjau tanpa ViewModel. */
interface AksiPuzzle {
    fun ketukTersedia(blokId: String)
    fun ketukBaris(indeks: Int)
    fun geser(indeks: Int, arah: Int)
    fun pilihToken(blokId: String, nilai: String)
    fun lepasDiBaris(sumber: SumberSeret, indeks: Int)
    fun lepasDiTersedia(sumber: SumberSeret)
    fun jalankan()
    fun cobaLagi()
    fun lanjut()
    fun tutup()
    fun bukaPetunjuk()
    fun bukaTingkatBerikut()
    fun tutupPetunjuk()
    fun kembaliMenyusun()

    companion object {
        /** Aksi kosong untuk Preview dan tangkapan layar. */
        val KOSONG = object : AksiPuzzle {
            override fun ketukTersedia(blokId: String) = Unit
            override fun ketukBaris(indeks: Int) = Unit
            override fun geser(indeks: Int, arah: Int) = Unit
            override fun pilihToken(blokId: String, nilai: String) = Unit
            override fun lepasDiBaris(sumber: SumberSeret, indeks: Int) = Unit
            override fun lepasDiTersedia(sumber: SumberSeret) = Unit
            override fun jalankan() = Unit
            override fun cobaLagi() = Unit
            override fun lanjut() = Unit
            override fun tutup() = Unit
            override fun bukaPetunjuk() = Unit
            override fun bukaTingkatBerikut() = Unit
            override fun tutupPetunjuk() = Unit
            override fun kembaliMenyusun() = Unit
        }
    }
}

private fun PuzzleViewModel.sebagaiAksi() = object : AksiPuzzle {
    override fun ketukTersedia(blokId: String) = this@sebagaiAksi.ketukTersedia(blokId)
    override fun ketukBaris(indeks: Int) = this@sebagaiAksi.ketukBaris(indeks)
    override fun geser(indeks: Int, arah: Int) = this@sebagaiAksi.geser(indeks, arah)
    override fun pilihToken(blokId: String, nilai: String) = this@sebagaiAksi.pilihToken(blokId, nilai)
    override fun lepasDiBaris(sumber: SumberSeret, indeks: Int) = this@sebagaiAksi.lepasDiBaris(sumber, indeks)
    override fun lepasDiTersedia(sumber: SumberSeret) = this@sebagaiAksi.lepasDiTersedia(sumber)
    override fun jalankan() = this@sebagaiAksi.jalankan()
    override fun cobaLagi() = this@sebagaiAksi.cobaLagi()
    override fun lanjut() = this@sebagaiAksi.lanjut()
    override fun tutup() = this@sebagaiAksi.tutup()
    override fun bukaPetunjuk() = this@sebagaiAksi.bukaPetunjuk()
    override fun bukaTingkatBerikut() = this@sebagaiAksi.bukaTingkatBerikut()
    override fun tutupPetunjuk() = this@sebagaiAksi.tutupPetunjuk()
    override fun kembaliMenyusun() = this@sebagaiAksi.kembaliMenyusun()
}

@Composable
fun PuzzleScreen(keNavigasi: (NavigasiPuzzle) -> Unit, vm: PuzzleViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.navigasi) {
        state.navigasi?.let { keNavigasi(it); vm.navigasiSelesai() }
    }
    BackHandler(enabled = state.petunjukTampil) { vm.tutupPetunjuk() }
    val aksi = remember(vm) { vm.sebagaiAksi() }
    PuzzleIsi(state, aksi)
}

/** Main, Peragaan, Benar, Salah, Galat, Petunjuk (.dc.html) dalam satu layar. */
@Composable
fun PuzzleIsi(state: PuzzleUiState, aksi: AksiPuzzle) {
    val seret = remember { KeadaanSeret() }
    Box(
        Modifier.fillMaxSize().background(PytWarna.latarLangit).onGloballyPositioned { seret.akar = it },
    ) {
        val menyusun = state.mode == ModePuzzle.MENYUSUN || state.mode == ModePuzzle.MEMUAT
        // Ukuran desain (390 x 844) sudah memuat status bar 44 dp. Di perangkat, status bar ditambahkan
        // agar Pyt di artboard `level1` tidak tertutup bilah atas.
        val atasStatus = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        PanggungLevel(
            ekspresi = state.ekspresi,
            balon = state.keadaan?.balon.takeUnless { state.petunjukTampil },
            tinggi = (if (menyusun) 300.dp else 330.dp) + atasStatus,
            artboard = state.artboard,
            input = state.inputPanggung,
            versi = state.versiPanggung,
            tampilkanPyt = !state.petunjukTampil,
        )
        BilahAtasLevel(
            progres = if (state.progres > 0f) maxOf(state.progres, 0.04f) else 0f,
            deskripsiProgres = stringResource(
                if (state.benar) R.string.puzzle_cd_progres_selesai else R.string.puzzle_cd_progres,
                state.nomorSoal, state.jumlahSoal,
            ),
            onTutup = aksi::tutup,
            onPetunjuk = if (menyusun) aksi::bukaPetunjuk else null,
            modifier = Modifier.statusBarsPadding().padding(top = 6.dp),
            warnaProgres = if (state.benar) PytWarna.sukses else PytWarna.primer,
        )
        if (menyusun) {
            AreaSusun(state, aksi, seret, Modifier.padding(top = 278.dp + atasStatus))
        } else {
            AreaPeragaan(state, Modifier.padding(top = 344.dp + atasStatus))
        }
        AnimatedVisibility(
            state.mode == ModePuzzle.HASIL && !state.petunjukTampil,
            Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it }, exit = slideOutVertically { it },
        ) { LembarUntuk(state, aksi) }
        if (state.petunjukTampil) {
            LembarPetunjuk(
                state.petunjuk, state.petunjukTerbuka,
                onBukaBerikut = aksi::bukaTingkatBerikut,
                onKembali = aksi::kembaliMenyusun,
                onTutup = aksi::tutupPetunjuk,
            )
        }
        BayanganSeret(seret)
    }
}

@Composable
private fun LembarUntuk(state: PuzzleUiState, aksi: AksiPuzzle) {
    val ub = state.umpanBalik
    when {
        state.galatData -> LembarSalah(
            stringResource(R.string.puzzle_galat_data_judul), stringResource(R.string.puzzle_galat_data_isi),
            aksi::bukaPetunjuk, aksi::cobaLagi,
        )
        ub == null -> Unit
        state.benar -> LembarBenar(ub.judul, ub.isi, aksi::lanjut)
        else -> LembarSalah(ub.judul, ub.isi, aksi::bukaPetunjuk, aksi::cobaLagi)
    }
}

// ---- Peragaan dan hasil ----

@Composable
private fun AreaPeragaan(state: PuzzleUiState, modifier: Modifier) {
    val papan = state.papan ?: return
    val keadaan = state.keadaan
    Column(modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        JendelaKode(
            // Baris tetap (kodeAwal) tanpa nomor, chip-nya di baris 0 jejak. Lalu baris susunan 1..n.
            state.kodeAwal.map { BarisJendela(kode = it, chip = keadaan?.chip?.get(0), nomor = "") } +
                papan.baris.indices.map { i ->
                    BarisJendela(
                        kode = papan.kodeTampil(i),
                        status = keadaan?.statusBaris?.getOrNull(i) ?: StatusBaris.BIASA,
                        chip = keadaan?.chip?.get(i + 1),
                        tokenSorot = state.tokenSorot[i + 1],
                    )
                },
        )
        if (keadaan?.tidakBerhenti == true) {
            Text(stringResource(R.string.puzzle_tidak_berhenti), style = PytTeks.label, color = PytWarna.galatTeks)
        }
    }
}

// ---- Menyusun: ketuk dan seret (docs/03 §Interaksi susun blok) ----

/** Keadaan seret bersama: posisi jari dalam koordinat akar, sasaran jatuh, dan bayangan blok. */
private class KeadaanSeret {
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
    aksi: AksiPuzzle,
): Modifier {
    var koordinat: LayoutCoordinates? = null
    return this
        .onGloballyPositioned { koordinat = it }
        .pointerInput(sumber, kode) {
            detectDragGestures(
                onDragStart = { titik ->
                    val k = koordinat ?: return@detectDragGestures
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
                    }
                    seret.sumber = null
                },
                onDragCancel = { seret.sumber = null },
            )
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AreaSusun(state: PuzzleUiState, aksi: AksiPuzzle, seret: KeadaanSeret, modifier: Modifier) {
    val papan = state.papan
    Column(
        modifier.fillMaxSize()
            .background(PytWarna.permukaan, PytBentuk.lembarBawah)
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.puzzle_judul), style = PytTeks.label.copy(fontSize = 18.sp, fontWeight = FontWeight.Black), color = PytWarna.teks)
                Text(state.instruksi, style = PytTeks.label.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = PytWarna.teksSekunder)
            }
            if (papan != null) {
                Column(
                    Modifier.fillMaxWidth().background(PytWarna.permukaanLembut, PytBentuk.r18)
                        .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.kodeAwal.forEach { BarisTetap(it) }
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
        TombolTebal(
            stringResource(R.string.puzzle_jalankan), aksi::jalankan, Modifier.fillMaxWidth(),
            aktif = papan?.lengkap == true && state.mode == ModePuzzle.MENYUSUN,
            awal = { IkonGaris(PytIkon.jalankan, null, PytWarna.permukaan); Spacer(Modifier.width(10.dp)) },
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
    aksi: AksiPuzzle,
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
                        .alpha(if (seret.sumber == sumber) 0.3f else 1f)
                        .semantics { contentDescription = cd }
                        .clickable(role = Role.Button) { aksi.ketukBaris(indeks) }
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
            .clickable(enabled = aktif, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        IkonGaris(
            if (kiri) PytIkon.kembali else PytIkon.lanjut, null,
            if (aktif) PytWarna.primer else PytWarna.garisLembut, ukuran = 20.dp,
        )
    }
}

@Composable
private fun BlokTersedia(blok: Blok, token: String?, aksi: AksiPuzzle, seret: KeadaanSeret) {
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
private fun BoxScope.BayanganSeret(seret: KeadaanSeret) {
    if (seret.sumber == null) return
    val akar = seret.akar?.positionInRoot() ?: Offset.Zero
    val posisi = seret.jari - seret.pegangan - akar
    val lebar = with(LocalDensity.current) { seret.slot.values.firstOrNull()?.width?.toDp() }
    Box(Modifier.offset { IntOffset(posisi.x.toInt(), posisi.y.toInt()) }.alpha(0.9f)) {
        BlokKode(seret.kode, if (seret.lebarPenuh && lebar != null) Modifier.width(lebar) else Modifier)
    }
}

// ---- Petunjuk (Petunjuk.dc.html, docs/05 §Petunjuk) ----

@Composable
private fun BoxScope.LembarPetunjuk(
    petunjuk: List<String>,
    terbuka: Int,
    onBukaBerikut: () -> Unit,
    onKembali: () -> Unit,
    onTutup: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(PytWarna.tirai).clickable(onClick = onTutup, indication = null, interactionSource = null))
    Column(
        Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            .background(PytWarna.permukaan, PytBentuk.lembarBawah)
            .clickable(onClick = {}, indication = null, interactionSource = null)
            .navigationBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.align(Alignment.CenterHorizontally).width(44.dp).height(5.dp).background(PytWarna.garisLembut, PytBentuk.pill))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IkonLampu(24.dp)
                Text(stringResource(R.string.petunjuk_judul), style = PytTeks.judulLembar.copy(fontSize = 22.sp), color = PytWarna.teks)
            }
            val cd = stringResource(R.string.petunjuk_cd_progres, terbuka, petunjuk.size)
            Row(Modifier.semantics { contentDescription = cd }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                petunjuk.indices.forEach { i ->
                    Box(Modifier.width(26.dp).height(8.dp).background(if (i < terbuka) PytWarna.kuningSorot else PytWarna.trekNetral, PytBentuk.pill))
                }
            }
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            petunjuk.take(terbuka).forEachIndexed { i, teks -> KartuPetunjuk(i, teks, terbaru = i == terbuka - 1) }
            if (terbuka < petunjuk.size) {
                Row(
                    Modifier.fillMaxWidth().height(54.dp)
                        .garisPutus(PytWarna.kuningSorot, 16.dp)
                        .clickable(role = Role.Button, onClick = onBukaBerikut)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(if (terbuka + 1 >= 3) R.string.petunjuk_buka_3 else R.string.petunjuk_buka_2),
                        Modifier.weight(1f), style = PytTeks.label.copy(fontSize = 16.sp), color = PytWarna.kuningTeks,
                    )
                    IkonGaris(PytIkon.kunci, null, PytWarna.kuningTeks)
                }
            }
        }
        TombolTebal(stringResource(R.string.petunjuk_kembali), onKembali, Modifier.fillMaxWidth(), gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp))
    }
}

@Composable
private fun KartuPetunjuk(indeks: Int, teks: String, terbaru: Boolean) {
    val label = when (indeks) {
        0 -> R.string.petunjuk_label_1
        1 -> R.string.petunjuk_label_2
        else -> R.string.petunjuk_label_3
    }
    val contohKode = indeks >= 2
    Column(
        Modifier.fillMaxWidth()
            .then(if (terbaru) Modifier.bayanganTebal(PytWarna.kuningPucatBayangan, PytBayangan.y4, PytBentuk.r18) else Modifier)
            .background(if (terbaru) PytWarna.kuningPucat else PytWarna.permukaanLembut, PytBentuk.r18)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(stringResource(label), style = PytTeks.labelKecil.copy(fontWeight = FontWeight.Black), color = if (terbaru) PytWarna.kuningTeks else PytWarna.teksSekunder)
        if (contohKode) {
            Column(
                Modifier.fillMaxWidth().background(PytWarna.permukaanKode, PytBentuk.r12).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                teks.lines().forEach { Text(kodeBerwarna(it), style = PytTeks.kode) }
            }
            // Tingkat 3 adalah contoh serupa, bukan jawaban (keputusan pemilik proyek 2026-12-02).
            Text(
                stringResource(R.string.petunjuk_contoh_catatan),
                style = PytTeks.label,
                color = if (terbaru) PytWarna.kuningTeks else PytWarna.teksSekunder,
            )
        } else {
            Text(
                teksBerkode(teks),
                style = PytTeks.isiLembar,
                color = if (terbaru) PytWarna.teks else PytWarna.teksSekunder,
            )
        }
    }
}
