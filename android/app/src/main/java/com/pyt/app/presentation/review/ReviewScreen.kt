package com.pyt.app.presentation.review

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.presentation.ringkasan.KepalaPytBulat
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.Kekuatan
import com.pyt.app.domain.model.KekuatanBab
import com.pyt.app.domain.model.RefSoal
import com.pyt.app.domain.model.Review
import com.pyt.app.domain.model.SeringKeliru
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.presentation.component.KotakKodeSoal
import com.pyt.app.presentation.component.KotakPernyataan
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.VarianTombol
import com.pyt.app.presentation.component.teksBerkode
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.presentation.ringkasan.LatarAwan
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

@Composable
fun ReviewScreen(mulai: (bab: Int) -> Unit, vm: ReviewViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.muat() }
    ReviewIsi(state, mulai, vm::muat)
}

/** [onMulai] dengan bab 0 = sesi Review umum. */
@Composable
fun ReviewIsi(state: ReviewUiState, onMulai: (bab: Int) -> Unit, onMuatUlang: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(PytWarna.ulangLangit[1], PytWarna.ulangLangit[2])))) {
    // Awan Rive `cloud` di belakang isi (permintaan pemilik proyek 2026-12-06).
    LatarAwan(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 40.dp))
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        KepalaTab(stringResource(R.string.review_label), stringResource(R.string.review_judul))
        Column(
            Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val r = state.review
            when {
                r == null && state.memuat -> Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PytWarna.primer)
                }
                r == null -> KartuPesan(stringResource(R.string.review_gagal), stringResource(R.string.umum_coba_lagi), onMuatUlang)
                r.dikerjakan == 0 -> KartuPesan(stringResource(R.string.review_kosong), null, {})
                else -> {
                    KartuMulai(r) { onMulai(0) }
                    if (r.perBab.isNotEmpty()) {
                        JudulBagian(stringResource(R.string.review_per_konsep))
                        KartuPerBab(r.perBab, state.bab, onMulai)
                    }
                    if (r.seringKeliru != null && state.soalKeliru != null) {
                        JudulBagian(stringResource(R.string.review_sering_keliru))
                        KartuSeringKeliru(r.seringKeliru, state.soalKeliru)
                    }
                }
            }
        }
    }
    }
}

/**
 * Kepala tab (Review.dc.html, Peringkat.dc.html): label kecil dan judul besar. Lembar putih membulat di
 * belakangnya dibuang atas permintaan pemilik proyek 2026-12-06, jadi teks langsung di atas langit.
 */
@Composable
fun KepalaTab(judul: String, subjudul: String? = null, tengah: Boolean = false) {
    Column(
        Modifier.fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 18.dp),
        horizontalAlignment = if (tengah) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(judul, Modifier.semantics { heading() }, style = teks(24.sp, FontWeight.Black), color = PytWarna.teks)
        if (subjudul != null) Text(subjudul, style = teks(14.sp, FontWeight.Bold), color = PytWarna.teksAbu)
    }
}

@Composable
private fun JudulBagian(teks: String) {
    Text(teks, Modifier.padding(top = 6.dp).semantics { heading() }, style = teks(16.sp, FontWeight.Black), color = PytWarna.teks)
}

@Composable
private fun KartuPesan(pesan: String, tombol: String?, onTombol: () -> Unit) {
    Column(Modifier.fillMaxWidth().kartuPutih(24.dp).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(pesan, style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksAbu)
        if (tombol != null) TombolTebal(tombol, onTombol, Modifier.fillMaxWidth())
    }
}

@Composable
private fun KartuMulai(r: Review, onMulai: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .bayanganTebal(PytWarna.primerBayangan, PytBayangan.y6, PytBentuk.r28)
            .background(PytWarna.primer, PytBentuk.r28)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Kepala Pyt Rive (permintaan pemilik proyek 2026-12-06): gambar PNG sebelumnya terpotong dan tidak sejajar.
        KepalaPytBulat(RiveKontrak.Ekspresi.GEMBIRA, R.drawable.pyt_senang, ukuran = 84.dp)
        // Judul dan tombol memakai jumlah soal sesi yang sama (uji pengguna 2026-12-06: judul "3 soal menunggu"
        // tetapi tombol "Mulai 5 soal"). Sesi diisi soal yang pernah salah dulu, lalu soal lain yang pernah dikerjakan.
        val jumlah = minOf(r.soal.size, r.dikerjakan)
        val salahDiSesi = minOf(r.menunggu, jumlah)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.review_siap, jumlah), style = teks(18.sp, FontWeight.Black), color = PytWarna.permukaan)
            Text(
                when {
                    r.menunggu > jumlah -> stringResource(R.string.review_keterangan_banyak, r.menunggu, jumlah)
                    salahDiSesi > 0 -> stringResource(R.string.review_keterangan_salah, salahDiSesi)
                    else -> stringResource(R.string.review_keterangan)
                },
                style = teks(13.sp, FontWeight.Bold), color = PytWarna.permukaan.copy(alpha = 0.85f),
            )
            Spacer(Modifier.height(2.dp))
            TombolTebal(
                stringResource(R.string.review_mulai, jumlah), onMulai, Modifier.fillMaxWidth(),
                varian = VarianTombol.KUNING, tinggi = 48.dp, bentuk = PytBentuk.r14, bayangan = 4.dp,
                gayaTeks = teks(15.sp, FontWeight.Black),
            )
        }
    }
}

@Composable
private fun KartuPerBab(perBab: List<KekuatanBab>, bab: Map<Int, Bab>, onLatih: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().kartuPutih(24.dp).clip(PytBentuk.r24)) {
        perBab.forEachIndexed { i, k ->
            if (i > 0) HorizontalDivider(color = PytWarna.tabelGaris, thickness = 2.dp)
            BarisKekuatan(k, bab[k.bab]?.konsep ?: stringResource(R.string.review_bab, k.bab)) { onLatih(k.bab) }
        }
    }
}

@Composable
private fun BarisKekuatan(k: KekuatanBab, nama: String, onLatih: () -> Unit) {
    val (label, warna, teksWarna) = when (k.kekuatan) {
        Kekuatan.KUAT -> Triple(R.string.review_kuat, PytWarna.kekuatanKuat, PytWarna.jenisHijauTeks)
        Kekuatan.SEDANG -> Triple(R.string.review_sedang, PytWarna.kekuatanSedang, PytWarna.jenisBiruTeks)
        Kekuatan.PERLU_LATIHAN -> Triple(R.string.review_perlu_latihan, PytWarna.kekuatanLemah, PytWarna.statXpNilai)
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(nama, Modifier.weight(1f), style = teks(15.sp, FontWeight.Black), color = PytWarna.teks)
                Text(stringResource(label), style = teks(12.sp, FontWeight.Black), color = teksWarna)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(4) { i ->
                    Box(Modifier.weight(1f).height(8.dp).background(if (i < k.segmen) warna else PytWarna.trekKekuatan, PytBentuk.pill))
                }
            }
        }
        TombolTebal(
            stringResource(R.string.review_latih), onLatih,
            varian = if (k.kekuatan == Kekuatan.PERLU_LATIHAN) VarianTombol.KUNING else VarianTombol.BIRU_LEMBUT,
            tinggi = 48.dp, bentuk = PytBentuk.r12, bayangan = 3.dp, gayaTeks = teks(14.sp, FontWeight.Black),
            padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
        )
    }
}

@Composable
private fun KartuSeringKeliru(k: SeringKeliru, soal: SoalLatihan) {
    Column(Modifier.fillMaxWidth().kartuPutih(24.dp).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when (soal) {
            is SoalTebakOutput -> KotakKodeSoal(soal.kode)
            is SoalIsiRumpang -> KotakKodeSoal(soal.kode)
            is SoalLacakVariabel -> KotakKodeSoal(soal.kode)
            is SoalCariBug -> KotakKodeSoal(soal.kode)
            is SoalBenarSalah -> KotakPernyataan(soal.pernyataan)
            is SoalSusunBlok -> Unit
        }
        Text(
            stringResource(R.string.review_salah_kali, k.salah) + " · " + teksBerkode(soal.umpanBalik).text,
            style = teks(14.sp, FontWeight.Bold), color = PytWarna.teksAbu,
        )
    }
}

@Preview(heightDp = 844)
@Composable
internal fun ReviewPreview() {
    PytTheme {
        ReviewIsi(
            ReviewUiState(
                memuat = false,
                review = Review(
                    soal = List(5) { RefSoal("L01", "L01-S${it + 1}") }, menunggu = 3, dikerjakan = 18,
                    perBab = listOf(
                        KekuatanBab(1, 92, Kekuatan.KUAT, 4), KekuatanBab(2, 64, Kekuatan.SEDANG, 3),
                        KekuatanBab(3, 30, Kekuatan.PERLU_LATIHAN, 1),
                    ),
                    seringKeliru = null, xp = 5,
                ),
                bab = mapOf(1 to Bab(1, "Bukit Sarang", "Variabel"), 2 to Bab(2, "Hutan Jamur", "Percabangan"), 3 to Bab(3, "Sungai Batu", "Perulangan for")),
            ),
            {}, {},
        )
    }
}
