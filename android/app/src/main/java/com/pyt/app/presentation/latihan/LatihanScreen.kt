package com.pyt.app.presentation.latihan

import com.pyt.app.presentation.ringkasan.KepalaPytBulat
import com.pyt.app.presentation.ringkasan.LatarAwan
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.presentation.component.AksiSusun
import com.pyt.app.presentation.component.BayanganSeret
import com.pyt.app.presentation.component.BilahAtasSoal
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.IkonStatusBarTerang
import com.pyt.app.presentation.component.KartuBenarSalah
import com.pyt.app.presentation.component.KartuPilihan
import com.pyt.app.presentation.component.KeadaanPilihan
import com.pyt.app.presentation.component.KeadaanSeret
import com.pyt.app.presentation.component.KepalaSoal
import com.pyt.app.presentation.component.KodeBisaDiketuk
import com.pyt.app.presentation.component.JendelaPeragaanSoal
import com.pyt.app.presentation.component.KotakKodeSoal
import com.pyt.app.presentation.component.KotakPernyataan
import com.pyt.app.presentation.component.KotakTarget
import com.pyt.app.presentation.component.LembarUmpanBalikSoal
import com.pyt.app.presentation.component.PapanSusunBlok
import com.pyt.app.presentation.component.PilihanIsian
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.StatusSegmen
import com.pyt.app.presentation.component.SumberSeret
import com.pyt.app.presentation.component.TabelLacakSoal
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.VarianTombol
import com.pyt.app.presentation.component.teksBerkode
import com.pyt.app.presentation.gamifikasi.Efek
import com.pyt.app.presentation.gamifikasi.GetarSaatSalah
import com.pyt.app.presentation.gamifikasi.GetarRinganSaat
import com.pyt.app.presentation.gamifikasi.SuaraSaat
import com.pyt.app.presentation.gamifikasi.goyangSaat
import com.pyt.app.presentation.peragaan.PanggungLevel
import com.pyt.app.presentation.peragaan.tinggiPanggungAlami
import com.pyt.app.presentation.peragaan.RiveKontrak
import androidx.compose.foundation.layout.aspectRatio
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Aksi layar latihan, agar isi layar bisa dipratinjau tanpa ViewModel. */
interface AksiLatihan : AksiSusun {
    fun pilih(indeks: Int)
    fun pilihBenarSalah(nilai: Boolean)
    fun ketukBarisKode(nomor: Int)
    fun bukaPetunjuk()
    fun periksa()
    fun lanjut()
    fun cobaLagi()
    fun lihatPeragaan()
    fun lihatPerbaikan()
}

@Composable
fun LatihanScreen(keMisi: (String) -> Unit, tutup: () -> Unit, vm: LatihanViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.keMisi) {
        if (state.keMisi) {
            keMisi(state.levelId)
            vm.navigasiSelesai()
        }
    }
    LaunchedEffect(state.gagal) { if (state.gagal) tutup() }
    GetarSaatSalah(state.hasil?.benar == false)
    BackHandler(onBack = tutup)
    val aksi = remember(vm) {
        object : AksiLatihan {
            override fun pilih(indeks: Int) = vm.pilih(indeks)
            override fun pilihBenarSalah(nilai: Boolean) = vm.pilihBenarSalah(nilai)
            override fun ketukBarisKode(nomor: Int) = vm.ketukBarisKode(nomor)
            override fun bukaPetunjuk() = vm.bukaPetunjuk()
            override fun periksa() = vm.periksa()
            override fun lanjut() = vm.lanjut()
            override fun cobaLagi() = vm.cobaLagi()
            override fun lihatPeragaan() = vm.lihatPeragaan()
            override fun lihatPerbaikan() = vm.lihatPerbaikan()
            override fun ketukTersedia(blokId: String) = vm.ketukTersedia(blokId)
            override fun ketukBaris(indeks: Int) = vm.ketukBaris(indeks)
            override fun geser(indeks: Int, arah: Int) = vm.geser(indeks, arah)
            override fun pilihToken(blokId: String, nilai: String) = vm.pilihToken(blokId, nilai)
            override fun lepasDiBaris(sumber: SumberSeret, indeks: Int) = vm.lepasDiBaris(sumber, indeks)
            override fun lepasDiTersedia(sumber: SumberSeret) = vm.lepasDiTersedia(sumber)
        }
    }
    LatihanIsi(state, aksi, tutup)
}

@Composable
fun LatihanIsi(state: LatihanUiState, aksi: AksiLatihan, onTutup: () -> Unit) {
    val ulang = state.ulang
    if (ulang != null) {
        SoalUlangIsi(state, ulang, aksi::cobaLagi, onTutup)
        return
    }
    IkonStatusBarTerang(state.artboard in RiveKontrak.Artboard.PANGGUNG_GELAP)
    SuaraSaat(state.hasil?.benar == true, Efek.BENAR)
    GetarRinganSaat(state.hasil?.benar == true)
    SuaraSaat(state.hasil?.benar == false, Efek.SALAH)
    val soal = state.soal
    val seret = remember { KeadaanSeret() }
    val deskripsi = stringResource(R.string.latihan_cd_progres, state.nomor, state.jumlahSoal, state.soalSelesai)
    Box(Modifier.fillMaxSize().background(PytWarna.permukaan).onGloballyPositioned { seret.akar = it }) {
        // Panggung utuh untuk semua jenis soal (uji perangkat 2026-12-04: panggung mockup 190–250 dp terlalu
        // sempit, balon menutupi tokoh). Lembar soal menumpuk 26 dp di bawah panggung, isinya bisa digulir.
        val tinggiPanggung = tinggiPanggungAlami()
        val diperagakan = state.peragaan != null
        PanggungLevel(
            ekspresi = state.ekspresi, balon = state.balon, tinggi = tinggiPanggung, artboard = state.artboard,
            input = state.inputPanggung, scene = state.scenePanggung, versi = state.versiPanggung, penuh = true,
            // Saat diperagakan Pyt bergerak, jadi balon mengikuti tempat peragaan seperti di misi.
            tempatBalon = if (diperagakan) {
                RiveKontrak.Artboard.tempatBalon(state.artboard)
            } else {
                RiveKontrak.Artboard.tempatBalonDiam(state.artboard)
            },
        )
        Column(Modifier.fillMaxSize().padding(top = tinggiPanggung - 26.dp)) {
            if (soal != null) {
                Column(
                    Modifier.weight(1f).fillMaxWidth()
                        .goyangSaat(state.hasil?.benar == false)
                        .background(PytWarna.permukaan, PytBentuk.lembarBawah)
                        .navigationBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (diperagakan) {
                            JendelaPeragaanSoal(state.kodePeragaan, state.peragaan)
                        } else {
                            IsiSoal(state, soal, aksi, seret)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    val susun = soal is SoalSusunBlok
                    if (!diperagakan) TombolTebal(
                        stringResource(if (susun) R.string.puzzle_jalankan else R.string.latihan_periksa),
                        aksi::periksa,
                        Modifier.fillMaxWidth(),
                        aktif = state.bisaPeriksa,
                        bentuk = PytBentuk.r18,
                        awal = if (susun) {
                            { IkonGaris(PytIkon.jalankan, null, PytWarna.permukaan); Spacer(Modifier.size(10.dp)) }
                        } else null,
                    )
                }
            }
        }
        BilahAtasSoal(
            segmen = state.segmen,
            misiAktif = false,
            deskripsi = deskripsi,
            onTutup = onTutup,
            onPetunjuk = if ((soal as? SoalSusunBlok)?.petunjuk?.isNotEmpty() == true && state.hasil == null) aksi::bukaPetunjuk else null,
            modifier = Modifier.statusBarsPadding().padding(top = 8.dp),
            bintang = state.adaMisi,
        )
        AnimatedVisibility(
            visible = state.hasil != null && soal != null && !state.memeragakan,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
        ) {
            val h = state.hasil
            if (h != null && soal != null) LembarHasilSoal(soal, h, state, aksi)
        }
        BayanganSeret(seret)
    }
}

@Composable
private fun LembarHasilSoal(soal: SoalLatihan, h: HasilSoal, state: LatihanUiState, aksi: AksiLatihan) {
    val perbaikan = (soal as? SoalCariBug)?.takeIf { h.benar }?.let { bug ->
        val awal = bug.kode.lines()
        val baru = bug.perbaikan.lines()
        // Baris yang sama jumlahnya: tampilkan baris yang diperbaiki saja (CariBug.dc.html).
        val berubah = if (awal.size == baru.size) awal.indices.filter { awal[it] != baru[it] } else emptyList()
        if (berubah.size == 1) baru[berubah.single()] else bug.perbaikan
    }
    val tambahan = if (soal is SoalSusunBlok && !h.benar) {
        when {
            h.galat -> stringResource(R.string.latihan_susunan_galat)
            h.keluaran != null -> stringResource(
                R.string.latihan_keluaran_susunan,
                h.keluaran.joinToString(" · ").ifEmpty { stringResource(R.string.latihan_tidak_ada_keluaran) },
            )
            else -> null
        }
    } else null
    LembarUmpanBalikSoal(
        h.benar, soal.umpanBalik, aksi::lanjut, perbaikan = perbaikan, tambahan = tambahan,
        onLihatPyt = if (state.bisaDiperagakan) aksi::lihatPeragaan else null,
        onLihatPerbaikan = if (state.adaPerbaikan) aksi::lihatPerbaikan else null,
    )
}

private data class GayaJenis(val label: Int, val nama: Int, val latar: Color, val teks: Color)

private fun gayaJenis(soal: SoalLatihan) = when (soal) {
    is SoalTebakOutput -> GayaJenis(R.string.latihan_jenis_tebak_output, R.string.latihan_nama_tebak_output, PytWarna.jenisBiruLatar, PytWarna.jenisBiruTeks)
    is SoalBenarSalah -> GayaJenis(R.string.latihan_jenis_benar_salah, R.string.latihan_nama_benar_salah, PytWarna.jenisUnguLatar, PytWarna.jenisUnguTeks)
    is SoalIsiRumpang -> GayaJenis(R.string.latihan_jenis_isi_rumpang, R.string.latihan_nama_isi_rumpang, PytWarna.biruBlok, PytWarna.jenisBiruTeks)
    is SoalLacakVariabel -> GayaJenis(R.string.latihan_jenis_lacak_variabel, R.string.latihan_nama_lacak_variabel, PytWarna.jenisHijauLatar, PytWarna.jenisHijauTeks)
    is SoalCariBug -> GayaJenis(R.string.latihan_jenis_cari_bug, R.string.latihan_nama_cari_bug, PytWarna.pilihanSalahLatar, PytWarna.pilihanSalahTeks)
    is SoalSusunBlok -> GayaJenis(R.string.latihan_jenis_susun_blok, R.string.latihan_nama_susun_blok, PytWarna.jenisOranyeLatar, PytWarna.jenisOranyeTeks)
}

@Composable
private fun IsiSoal(state: LatihanUiState, soal: SoalLatihan, aksi: AksiLatihan, seret: KeadaanSeret) {
    val g = gayaJenis(soal)
    KepalaSoal(
        stringResource(g.label), g.latar, g.teks,
        stringResource(R.string.latihan_soal_ke, state.nomor, state.jumlahSoal),
        diulang = state.mengulang,
    )
    val pertanyaan = when (soal) {
        is SoalTebakOutput -> soal.pertanyaan ?: stringResource(R.string.latihan_tanya_tebak_output)
        is SoalBenarSalah -> stringResource(R.string.latihan_tanya_benar_salah)
        is SoalIsiRumpang -> soal.pertanyaan
        is SoalLacakVariabel -> soal.pertanyaan ?: stringResource(R.string.latihan_tanya_lacak_variabel)
        is SoalCariBug -> soal.pertanyaan ?: stringResource(R.string.latihan_tanya_cari_bug)
        is SoalSusunBlok -> stringResource(R.string.latihan_tanya_susun_blok)
    }
    Text(teksBerkode(pertanyaan, PytWarna.primer), style = PytTeks.judulLembar.copy(fontSize = 20.sp), color = PytWarna.teks)
    val diperiksa = state.hasil != null
    when (soal) {
        is SoalTebakOutput -> {
            KotakKodeSoal(soal.kode)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.urutanPilihan.forEach { i ->
                    KartuPilihan(soal.pilihan[i], keadaanPilihan(state, soal, i), { aksi.pilih(i) }, aktif = !diperiksa)
                }
            }
        }
        is SoalBenarSalah -> {
            KotakPernyataan(soal.pernyataan)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(true, false).forEach { v ->
                    val k = when {
                        diperiksa && v == soal.jawaban -> KeadaanPilihan.BENAR
                        diperiksa && v == state.benarSalah -> KeadaanPilihan.SALAH
                        v == state.benarSalah -> KeadaanPilihan.DIPILIH
                        else -> KeadaanPilihan.BIASA
                    }
                    KartuBenarSalah(v, k, { aksi.pilihBenarSalah(v) }, Modifier.weight(1f), aktif = !diperiksa)
                }
            }
        }
        is SoalIsiRumpang -> {
            KotakKodeSoal(soal.kode, isian = state.dipilih?.let(soal.pilihan::get), ukuran = 17)
            Text(stringResource(R.string.latihan_pilih_isian), style = PytTeks.label.copy(fontSize = 14.sp), color = PytWarna.teksSekunder)
            PilihanIsianSoal(state, soal, aksi, diperiksa)
        }
        is SoalLacakVariabel -> {
            KotakKodeSoal(soal.kode)
            soal.tabel?.let { TabelLacakSoal(it, state.dipilih?.let(soal.pilihan::get)) }
            Text(stringResource(R.string.latihan_pilih_nilai), style = PytTeks.label.copy(fontSize = 14.sp), color = PytWarna.teksSekunder)
            PilihanIsianSoal(state, soal, aksi, diperiksa)
        }
        is SoalCariBug -> KodeBisaDiketuk(
            soal.kode, state.dipilih, barisBenar = soal.barisSalah.takeIf { diperiksa }, onKetuk = aksi::ketukBarisKode, aktif = !diperiksa,
        )
        is SoalSusunBlok -> {
            soal.target.keluaran?.let { KotakTarget(it) }
            state.papan?.let { PapanSusunBlok(it, aksi, seret) }
        }
    }
}

private fun keadaanPilihan(state: LatihanUiState, soal: SoalPilihan, i: Int): KeadaanPilihan {
    val diperiksa = state.hasil != null
    return when {
        diperiksa && i == soal.jawaban && (state.hasil?.benar == true || i != state.dipilih) -> KeadaanPilihan.BENAR
        diperiksa && i == state.dipilih -> KeadaanPilihan.SALAH
        i == state.dipilih -> KeadaanPilihan.DIPILIH
        else -> KeadaanPilihan.BIASA
    }
}

/** Isi rumpang dan lacak variabel: chip. Setelah diperiksa, jawaban yang benar ditampilkan sebagai kartu. */
@Composable
private fun PilihanIsianSoal(state: LatihanUiState, soal: SoalPilihan, aksi: AksiLatihan, diperiksa: Boolean) {
    if (!diperiksa) {
        PilihanIsian(state.urutanPilihan.map { it to soal.pilihan[it] }, state.dipilih, aksi::pilih)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.dipilih?.takeIf { it != soal.jawaban }?.let { KartuPilihan(soal.pilihan[it], KeadaanPilihan.SALAH, {}, aktif = false) }
            KartuPilihan(soal.pilihan[soal.jawaban], KeadaanPilihan.BENAR, {}, aktif = false)
        }
    }
}

/** "Satu lagi sebelum misi!" (SoalUlang.dc.html). */
@Composable
private fun SoalUlangIsi(state: LatihanUiState, ulang: List<SoalUlang>, onCobaLagi: () -> Unit, onTutup: () -> Unit) {
    val deskripsi = stringResource(R.string.latihan_cd_progres, state.nomor, state.jumlahSoal, state.soalSelesai)
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(0f to PytWarna.ulangLangit[0], 0.55f to PytWarna.ulangLangit[1], 1f to PytWarna.ulangLangit[2])),
    ) {
    // Awan Rive `cloud` di belakang isi (permintaan pemilik proyek 2026-12-05).
    LatarAwan(Modifier.statusBarsPadding().padding(top = 40.dp))
    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding().navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        BilahAtasSoal(state.segmen, misiAktif = false, deskripsi = deskripsi, onTutup = onTutup, onPetunjuk = null)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
        ) {
            Box {
                // Rive `head` kaget, menggantikan gambar PNG (permintaan pemilik proyek 2026-12-05).
                KepalaPytBulat(RiveKontrak.Ekspresi.KAGET, R.drawable.pyt_kaget)
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = (-6).dp).size(52.dp)
                        .background(PytWarna.permukaan, PytBentuk.bulat).padding(4.dp).background(PytWarna.ulangLencana, PytBentuk.bulat),
                    contentAlignment = Alignment.Center,
                ) { IkonGaris(PytIkon.ulang, null, PytWarna.permukaan, ukuran = 24.dp) }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    pluralStringResource(R.plurals.ulang_judul, ulang.size, ulang.size),
                    style = PytTeks.judulLayar, color = PytWarna.teks, textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(R.string.ulang_isi), Modifier.widthIn(max = 300.dp),
                    style = PytTeks.isiLembar.copy(lineHeight = 1.4.em), color = PytWarna.teksSekunder, textAlign = TextAlign.Center,
                )
            }
            ulang.forEach { KartuSoalUlang(it) }
        }
        TombolTebal(
            stringResource(R.string.ulang_coba), onCobaLagi, Modifier.fillMaxWidth(),
            varian = VarianTombol.KUNING, bentuk = PytBentuk.r18, gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp),
        )
    }
    }
}

@Composable
private fun KartuSoalUlang(u: SoalUlang) {
    val g = gayaJenis(u.soal)
    Row(
        Modifier.fillMaxWidth().bayanganTebal(PytWarna.balonBayangan, PytBayangan.y6, PytBentuk.r22)
            .background(PytWarna.permukaan, PytBentuk.r22).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).background(PytWarna.jenisBiruLatar, PytBentuk.r12), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.sesi_soal_nomor, u.nomor), style = PytTeks.kode, color = PytWarna.jenisBiruTeks)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(g.nama), style = PytTeks.label.copy(fontWeight = FontWeight.Black), color = PytWarna.teks)
            ringkasSoal(u.soal)?.let {
                Text(it, style = PytTeks.kode.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium), color = PytWarna.teksSekunder, maxLines = 1)
            }
        }
        Text(
            stringResource(R.string.latihan_diulang),
            Modifier.background(PytWarna.jenisOranyeLatar, PytBentuk.pill).padding(horizontal = 10.dp, vertical = 3.dp),
            style = PytTeks.labelKecil.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
            color = PytWarna.jenisOranyeTeks,
        )
    }
}

/** Baris pertama kode soal, untuk kartu soal ulang. */
private fun ringkasSoal(s: SoalLatihan): String? = when (s) {
    is SoalTebakOutput -> s.kode
    is SoalIsiRumpang -> s.kode
    is SoalLacakVariabel -> s.kode
    is SoalCariBug -> s.kode
    is SoalBenarSalah -> null
    is SoalSusunBlok -> s.blok.firstOrNull()?.kode
}?.lineSequence()?.firstOrNull { it.isNotBlank() }?.trim()

// ---- Preview ----

private object AksiKosong : AksiLatihan {
    override fun pilih(indeks: Int) = Unit
    override fun pilihBenarSalah(nilai: Boolean) = Unit
    override fun ketukBarisKode(nomor: Int) = Unit
    override fun bukaPetunjuk() = Unit
    override fun periksa() = Unit
    override fun lanjut() = Unit
    override fun cobaLagi() = Unit
    override fun lihatPeragaan() = Unit
    override fun lihatPerbaikan() = Unit
    override fun ketukTersedia(blokId: String) = Unit
    override fun ketukBaris(indeks: Int) = Unit
    override fun geser(indeks: Int, arah: Int) = Unit
    override fun pilihToken(blokId: String, nilai: String) = Unit
    override fun lepasDiBaris(sumber: SumberSeret, indeks: Int) = Unit
    override fun lepasDiTersedia(sumber: SumberSeret) = Unit
}

/** Aksi tanpa efek, untuk Preview dan tangkapan layar. */
val aksiLatihanKosong: AksiLatihan = AksiKosong

/** Contoh soal L12-S1 untuk Preview. */
val latihanContoh = LatihanUiState(
    levelId = "L12", jumlahSoal = 7, nomor = 1,
    segmen = listOf(StatusSegmen.AKTIF) + List(5) { StatusSegmen.BELUM },
    soal = SoalTebakOutput(
        "L12-S1", "for-range", "Batunya kuhitung dari nol!", null,
        "for i in range(3):\n    print(i)", listOf("0\n1\n2", "1\n2\n3", "0\n1\n2\n3"), 0,
        "`range(3)` dimulai dari 0 dan berhenti sebelum 3.",
    ),
    urutanPilihan = listOf(1, 0, 2), dipilih = 1,
)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LatihanPreview() {
    PytTheme { LatihanIsi(latihanContoh, aksiLatihanKosong) {} }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun LatihanSalahPreview() {
    PytTheme { LatihanIsi(latihanContoh.copy(hasil = HasilSoal(false), segmen = listOf(StatusSegmen.SALAH) + List(5) { StatusSegmen.BELUM }), aksiLatihanKosong) {} }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun SoalUlangPreview() {
    PytTheme { LatihanIsi(latihanContoh.copy(ulang = listOf(SoalUlang(1, latihanContoh.soal!!))), aksiLatihanKosong) {} }
}
