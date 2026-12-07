package com.pyt.app.presentation.puzzle

import com.pyt.app.presentation.component.LangkahSorotan
import com.pyt.app.presentation.component.LapisanSorotan
import com.pyt.app.presentation.component.LocalPencatatSorotan
import com.pyt.app.presentation.component.PencatatSorotan
import com.pyt.app.presentation.component.targetSorotan
import androidx.compose.runtime.CompositionLocalProvider
import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.pyt.app.presentation.component.AksiSusun
import com.pyt.app.presentation.component.BarisJendela
import com.pyt.app.presentation.component.BayanganSeret
import com.pyt.app.presentation.component.BilahAtasLevel
import com.pyt.app.presentation.component.BilahAtasSoal
import com.pyt.app.presentation.component.BlokKode
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.IkonLampu
import com.pyt.app.presentation.component.JendelaKode
import com.pyt.app.presentation.component.KeadaanSeret
import com.pyt.app.presentation.component.LembarBenar
import com.pyt.app.presentation.component.LembarSalah
import com.pyt.app.presentation.component.PapanSusunBlok
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.SlotKosong
import com.pyt.app.presentation.component.StatusSegmen
import com.pyt.app.presentation.component.SumberSeret
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.garisPutus
import com.pyt.app.presentation.component.kodeBerwarna
import com.pyt.app.presentation.component.teksBerkode
import com.pyt.app.presentation.gamifikasi.Efek
import com.pyt.app.presentation.gamifikasi.GetarSaatSalah
import com.pyt.app.presentation.gamifikasi.GetarRinganSaat
import com.pyt.app.presentation.gamifikasi.SuaraSaat
import com.pyt.app.presentation.peragaan.MeterTenagaPanggung
import com.pyt.app.presentation.peragaan.PanggungLevel
import com.pyt.app.presentation.peragaan.tinggiPanggungAlami
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Aksi layar Puzzle, agar isi layar bisa dipratinjau tanpa ViewModel. */
interface AksiPuzzle : AksiSusun {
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
    override fun seretMulai(sumber: SumberSeret) = this@sebagaiAksi.seretMulai(sumber)
    override fun lepasMeleset(sumber: SumberSeret) = this@sebagaiAksi.lepasMeleset(sumber)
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
    BackHandler(enabled = state.langkahTutorial != null) { vm.lewatiTutorial() }
    GetarSaatSalah(state.umpanBalik != null && !state.benar)
    SuaraSaat(state.umpanBalik != null && state.benar, Efek.BENAR)
    GetarRinganSaat(state.umpanBalik != null && state.benar)
    SuaraSaat(state.umpanBalik != null && !state.benar, Efek.SALAH)
    val aksi = remember(vm) { vm.sebagaiAksi() }
    PuzzleIsi(state, aksi, onLanjutTutorial = vm::lanjutTutorial, onLewatiTutorial = vm::lewatiTutorial)
}

/** Kunci target tur misi (2026-12-06). */
private object TargetPuzzle {
    const val MISI = "misi"
    const val PAPAN = "papan"
    const val JALANKAN = "jalankan"
    const val BILAH = "bilah"
}

/** Langkah tur misi, urut. Jumlahnya harus sama dengan [JUMLAH_LANGKAH_PUZZLE]. Teks perlu ditinjau pemilik. */
@Composable
private fun langkahTutorialPuzzle(): List<LangkahSorotan> = listOf(
    LangkahSorotan(TargetPuzzle.MISI, stringResource(R.string.tutorial_puzzle_misi)),
    LangkahSorotan(TargetPuzzle.PAPAN, stringResource(R.string.tutorial_puzzle_blok)),
    LangkahSorotan(TargetPuzzle.JALANKAN, stringResource(R.string.tutorial_puzzle_jalankan)),
    LangkahSorotan(TargetPuzzle.BILAH, stringResource(R.string.tutorial_puzzle_petunjuk)),
).also { check(it.size == JUMLAH_LANGKAH_PUZZLE) }

/** Main, Peragaan, Benar, Salah, Galat, Petunjuk (.dc.html) dalam satu layar. */
@Composable
fun PuzzleIsi(state: PuzzleUiState, aksi: AksiPuzzle, onLanjutTutorial: () -> Unit = {}, onLewatiTutorial: () -> Unit = {}) {
    val pencatat = remember { PencatatSorotan() }
    CompositionLocalProvider(LocalPencatatSorotan provides pencatat) {
        Box(Modifier.fillMaxSize()) {
            IsiPuzzle(state, aksi)
            state.langkahTutorial?.let { i ->
                val langkah = langkahTutorialPuzzle()
                LapisanSorotan(langkah[i], i + 1, langkah.size, onLanjutTutorial, onLewatiTutorial)
            }
        }
    }
}

@Composable
private fun IsiPuzzle(state: PuzzleUiState, aksi: AksiPuzzle) {
    val seret = remember { KeadaanSeret() }
    Box(
        Modifier.fillMaxSize().background(PytWarna.latarLangit).onGloballyPositioned { seret.akar = it },
    ) {
        val menyusun = state.mode == ModePuzzle.MENYUSUN || state.mode == ModePuzzle.MEMUAT
        // Artboard panggung utuh dari tepi atas layar (tanpa pita langit polos, uji perangkat 2026-12-04):
        // langit di atas adegan memuat status bar, bilah atas, dan balon.
        val tinggiPanggung = tinggiPanggungAlami()
        PanggungLevel(
            ekspresi = state.ekspresi,
            balon = state.keadaan?.balon.takeUnless { state.petunjukTampil },
            tinggi = tinggiPanggung,
            artboard = state.artboard,
            input = state.inputPanggung,
            scene = state.scenePanggung,
            versi = state.versiPanggung,
            tampilkanPyt = !state.petunjukTampil,
            papan = state.papanPanggung,
            tertutupBawah = 22.dp,
        )
        if (state.jumlahLatihan > 0) {
            // Misi = S7: semua segmen latihan selesai, bintang misi aktif (K27, mockup 15–20).
            BilahAtasSoal(
                segmen = List(state.jumlahLatihan) { StatusSegmen.SELESAI },
                misiAktif = true,
                deskripsi = stringResource(
                    R.string.latihan_cd_progres, state.jumlahLatihan + 1, state.jumlahLatihan + 1,
                    state.jumlahLatihan + if (state.benar) 1 else 0,
                ),
                onTutup = aksi::tutup,
                onPetunjuk = if (menyusun) aksi::bukaPetunjuk else null,
                modifier = Modifier.statusBarsPadding().padding(top = 6.dp).targetSorotan(TargetPuzzle.BILAH),
            )
        } else BilahAtasLevel(
            progres = if (state.progres > 0f) maxOf(state.progres, 0.04f) else 0f,
            deskripsiProgres = stringResource(
                if (state.benar) R.string.puzzle_cd_progres_selesai else R.string.puzzle_cd_progres,
                state.nomorSoal, state.jumlahSoal,
            ),
            onTutup = aksi::tutup,
            onPetunjuk = if (menyusun) aksi::bukaPetunjuk else null,
            modifier = Modifier.statusBarsPadding().padding(top = 6.dp).targetSorotan(TargetPuzzle.BILAH),
            warnaProgres = if (state.benar) PytWarna.sukses else PytWarna.primer,
        )
        if (menyusun) {
            AreaSusun(state, aksi, seret, Modifier.padding(top = tinggiPanggung - 22.dp))
        } else {
            AreaPeragaan(state, Modifier.padding(top = tinggiPanggung + 12.dp))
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
        // Meter tenaga L17 di atas jendela kode, bukan di panggung, agar tidak menutupi balon dan Pyt.
        state.nilaiMeter?.takeUnless { state.petunjukTampil }?.let { n ->
            MeterTenagaPanggung(n, Modifier.align(Alignment.End))
        }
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

// ---- Menyusun (docs/03 §Interaksi susun blok) ----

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
            if (state.teksMisi.isNotEmpty()) Box(Modifier.targetSorotan(TargetPuzzle.MISI)) { KartuTujuanMisi(state.teksMisi) }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.puzzle_judul), style = PytTeks.label.copy(fontSize = 18.sp, fontWeight = FontWeight.Black), color = PytWarna.teks)
                Text(teksBerkode(state.instruksi), style = PytTeks.label.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = PytWarna.teksSekunder)
            }
            if (papan != null) Box(Modifier.targetSorotan(TargetPuzzle.PAPAN)) { PapanSusunBlok(papan, aksi, seret, kodeAwal = state.kodeAwal) }
        }
        TombolTebal(
            stringResource(R.string.puzzle_jalankan), aksi::jalankan, Modifier.fillMaxWidth().targetSorotan(TargetPuzzle.JALANKAN),
            aktif = papan?.lengkap == true && state.mode == ModePuzzle.MENYUSUN,
            awal = { IkonGaris(PytIkon.jalankan, null, PytWarna.permukaan); Spacer(Modifier.width(10.dp)) },
        )
    }
}

/** Tujuan misi di atas papan susun: tanpa ini pemain hanya melihat "Susun kodenya" dan tidak tahu targetnya. */
@Composable
private fun KartuTujuanMisi(teks: String) {
    Column(
        Modifier.fillMaxWidth().background(PytWarna.permukaanLembut, PytBentuk.r16).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IkonGaris(PytIkon.target, null, PytWarna.teks, ukuran = 16.dp)
            Text(stringResource(R.string.misi_label), style = PytTeks.label.copy(fontWeight = FontWeight.Black), color = PytWarna.teks)
        }
        Text(teksBerkode(teks), style = PytTeks.label.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = PytWarna.teks)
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
                        .ketukBersuara(onClick = onBukaBerikut)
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
