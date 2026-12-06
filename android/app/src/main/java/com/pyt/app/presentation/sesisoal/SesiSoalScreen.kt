package com.pyt.app.presentation.sesisoal

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pyt.app.domain.model.AturanGamifikasi
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.HasilSesi
import com.pyt.app.presentation.component.GambarSelebar
import com.pyt.app.presentation.component.SumberSeret
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.VarianTombol
import com.pyt.app.presentation.gamifikasi.Efek
import com.pyt.app.presentation.gamifikasi.GetarSaatSalah
import com.pyt.app.presentation.gamifikasi.SuaraSaat
import com.pyt.app.presentation.gamifikasi.XpMelayang
import com.pyt.app.presentation.latihan.AksiLatihan
import com.pyt.app.presentation.latihan.LatihanIsi
import com.pyt.app.presentation.ringkasan.KartuLencanaBaru
import com.pyt.app.presentation.ringkasan.KartuPeti
import com.pyt.app.presentation.ringkasan.KartuStreak
import com.pyt.app.presentation.ringkasan.KepalaSesiSelesai
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal
import java.time.LocalDate

@Composable
fun SesiSoalScreen(tutup: () -> Unit, vm: SesiSoalViewModel = hiltViewModel()) {
    val state by vm.ui.collectAsStateWithLifecycle()
    BackHandler(onBack = tutup)
    GetarSaatSalah(state.latihan.hasil?.benar == false)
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
    SesiSoalIsi(state, aksi, tutup, vm::muatUlang, vm::kirim)
}

@Composable
fun SesiSoalIsi(state: SesiSoalUiState, aksi: AksiLatihan, onTutup: () -> Unit, onMuatUlang: () -> Unit, onKirimUlang: () -> Unit) {
    when (state.tahap) {
        TahapSesi.MAIN -> LatihanIsi(state.latihan, aksi, onTutup)
        TahapSesi.MEMUAT, TahapSesi.MENGIRIM -> LayarPesan(null, null) {
            CircularProgressIndicator(color = PytWarna.primer)
        }
        TahapSesi.GAGAL_MUAT -> LayarPesan(stringResource(R.string.sesi_soal_gagal_muat), stringResource(R.string.umum_coba_lagi), onMuatUlang, onTutup)
        TahapSesi.KOSONG -> LayarPesan(stringResource(R.string.review_kosong), stringResource(R.string.umum_kembali), onTutup)
        TahapSesi.GAGAL_KIRIM -> LayarPesan(stringResource(R.string.sesi_soal_gagal_kirim), stringResource(R.string.umum_coba_lagi), onKirimUlang, onTutup)
        TahapSesi.SELESAI -> LayarSelesai(state, onTutup)
    }
}

/** Pesan di tengah layar dengan Pyt, satu tombol utama, dan tombol kembali bila ada. */
@Composable
private fun LayarPesan(
    pesan: String?,
    tombol: String?,
    onTombol: () -> Unit = {},
    onKembali: (() -> Unit)? = null,
    isi: @Composable () -> Unit = {},
) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(0f to PytWarna.langitAtas, 0.6f to PytWarna.loadingLatar))
            .statusBarsPadding().navigationBarsPadding().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (pesan != null) {
                GambarSelebar(R.drawable.pyt_senang, 130.dp, null)
                Text(pesan, style = PytTeks.judulLembar, color = PytWarna.teks, textAlign = TextAlign.Center)
            }
            isi()
            if (tombol != null) TombolTebal(tombol, onTombol, Modifier.fillMaxWidth())
            if (onKembali != null && tombol != stringResource(R.string.umum_kembali)) {
                TombolTebal(stringResource(R.string.umum_kembali), onKembali, Modifier.fillMaxWidth(), varian = VarianTombol.PUTIH_BIRU)
            }
        }
    }
}

@Composable
private fun LayarSelesai(state: SesiSoalUiState, onTutup: () -> Unit) {
    SuaraSaat(true, Efek.SELESAI)
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to PytWarna.langitAtas, 0.6f to PytWarna.loadingLatar))) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    KepalaSesiSelesai()
                    state.hasil?.xp?.let { h -> h.xpDidapat.takeIf { it > 0 }?.let { XpMelayang(it, Modifier.align(Alignment.BottomCenter), h.apelDidapat) } }
                }
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource(if (state.jenis == JenisSesi.REVIEW) R.string.review_selesai else R.string.tantangan_selesai),
                        style = PytTeks.judulBesar, color = PytWarna.primer, textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.sesi_soal_jumlah, state.jumlahSoal),
                        style = PytTeks.label, color = PytWarna.teksSekunder,
                    )
                }
                val xp = state.hasil?.xp
                if (xp != null) {
                    Column(
                        Modifier.padding(horizontal = 14.dp).fillMaxWidth()
                            .bayanganTebal(PytWarna.ringkasanBayangan, PytBayangan.y6, PytBentuk.r26)
                            .background(PytWarna.permukaan, PytBentuk.r26)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            when {
                                xp.xpDidapat <= 0 -> stringResource(R.string.sesi_soal_tanpa_xp)
                                xp.apelDidapat == null -> stringResource(R.string.sesi_soal_xp, xp.xpDidapat)
                                else -> stringResource(R.string.hasil_apel_poin, xp.apelDidapat, xp.xpDidapat)
                            },
                            style = PytTeks.judulLembar, color = PytWarna.teks,
                        )
                        if (xp.xpDidapat > 0 && xp.apelDidapat != null && xp.poinApel != null) {
                            Text(
                                stringResource(R.string.hasil_poin_menuju_apel, xp.xpDidapat, AturanGamifikasi.XP_PER_APEL, xp.poinApel),
                                style = PytTeks.labelKecil.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = PytWarna.teksRedup,
                            )
                        }
                        KartuStreak(xp, LocalDate.now())
                        if (xp.targetTercapai) KartuPeti()
                        xp.lencanaBaru.forEach { KartuLencanaBaru(it) }
                    }
                }
            }
            TombolTebal(
                stringResource(R.string.sesi_lanjut), onTutup,
                Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 32.dp),
            )
        }
    }
}

@Preview
@Composable
private fun SesiSoalKosongPreview() {
    PytTheme { SesiSoalIsi(SesiSoalUiState(tahap = TahapSesi.KOSONG), PratinjauAksi, {}, {}, {}) }
}

@Preview
@Composable
internal fun SesiSoalSelesaiPreview() {
    PytTheme { SesiSoalIsi(SesiSoalUiState(tahap = TahapSesi.SELESAI, jumlahSoal = 5, hasil = HasilSesi(null)), PratinjauAksi, {}, {}, {}) }
}

private object PratinjauAksi : AksiLatihan {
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
