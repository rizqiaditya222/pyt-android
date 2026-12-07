package com.pyt.app.presentation.profil

import androidx.compose.ui.unit.em
import androidx.compose.ui.text.style.TextOverflow
import com.pyt.app.presentation.gamifikasi.pilihBersuara
import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.Penguasaan
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.model.Streak
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.domain.model.XpHari
import com.pyt.app.presentation.beranda.InfoChip
import com.pyt.app.presentation.beranda.LayarPencapaian
import com.pyt.app.presentation.beranda.Pencapaian
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.AvatarProfil
import com.pyt.app.presentation.gamifikasi.gambarFotoProfil
import com.pyt.app.presentation.gamifikasi.BilahPersen
import com.pyt.app.presentation.gamifikasi.PytSenangLatar
import com.pyt.app.presentation.gamifikasi.bayanganDalam
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.JetBrainsMono
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.TANPA_LIGATUR
import com.pyt.app.ui.theme.bayanganTebal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProfilScreen(
    kePengaturan: () -> Unit,
    keMain: () -> Unit = {},
    keBeriMakan: () -> Unit = {},
    vm: ProfilViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.segarkan() }
    ProfilIsi(state, kePengaturan, vm::pilihFoto, onMain = keMain, onBeriMakan = keBeriMakan)
}

/** Tinggi kepala Pyt di Profil. 140 dp terlalu pendek (uji pemilik proyek 2026-12-05), Pyt terpotong. */
private val TINGGI_KEPALA_PROFIL = 280.dp

@Composable
fun ProfilIsi(
    state: ProfilUiState,
    onPengaturan: () -> Unit,
    onPilihFoto: (FotoProfil) -> Unit = {},
    onMain: () -> Unit = {},
    onBeriMakan: () -> Unit = {},
) {
    var pilihFoto by remember { mutableStateOf(false) }
    // Kartu XP dan streak membuka layar pencapaian yang sama dengan chip Beranda (permintaan pemilik proyek 2026-12-06).
    var info by remember { mutableStateOf<InfoChip?>(null) }
    val p0 = state.profil
    val hariIniInfo = if (state.hariIni == LocalDate.MIN) LocalDate.now() else state.hariIni
    if (p0 != null) when (info) {
        InfoChip.STREAK -> LayarPencapaian(
            Pencapaian.Streak(state.streak, p0.streak.terbaik), hariIniInfo,
            tombol = stringResource(R.string.beranda_target_main),
            onTombol = { info = null; onMain() },
            onTutup = { info = null },
        )
        InfoChip.XP -> LayarPencapaian(
            Pencapaian.Xp(p0.totalXp), hariIniInfo,
            tombol = stringResource(R.string.beranda_xp_apel),
            onTombol = { info = null; onBeriMakan() },
            onTutup = { info = null },
        )
        else -> Unit
    }
    if (pilihFoto) {
        val konteks = LocalContext.current
        val diganti = stringResource(R.string.profil_foto_diganti)
        DialogFotoProfil(
            state.foto,
            onPilih = {
                onPilihFoto(it)
                pilihFoto = false
                Toast.makeText(konteks, diganti, Toast.LENGTH_SHORT).show()
            },
            onTutup = { pilihFoto = false },
        )
    }
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(PytWarna.ulangLangit[1], PytWarna.ulangLangit[2])))
            .verticalScroll(rememberScrollState()),
    ) {
        Box(Modifier.fillMaxWidth().height(TINGGI_KEPALA_PROFIL).clip(androidx.compose.ui.graphics.RectangleShape)) {
            PytSenangLatar(Modifier.fillMaxSize())
            TombolBulat(
                stringResource(R.string.profil_cd_pengaturan), onPengaturan,
                Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(top = 12.dp, end = 12.dp),
                latar = PytWarna.permukaan, bayangan = PytWarna.balonBayangan,
            ) { IkonGaris(PytIkon.pengaturan, stringResource(R.string.profil_cd_pengaturan), PytWarna.primer, ukuran = 22.dp) }
        }
        Identitas(state) { pilihFoto = true }
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
            // Gap mockup diukur dari tepi kartu; bayangan padat di sini ikut memakan ruang.
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val p = state.profil
            if (p == null) {
                if (state.gagal) {
                    Text(stringResource(R.string.profil_belum_ada), style = teks(14.sp, FontWeight.Bold), color = PytWarna.teksAbu)
                }
                return@Column
            }
            GridStatistik(p, state) { info = it }
            GrafikMinggu(p, state.hariIni)
            KartuPenguasaan(p.penguasaan)
        }
    }
}

@Composable
private fun Identitas(state: ProfilUiState, onUbahFoto: () -> Unit) {
    Row(
        Modifier.padding(horizontal = 18.dp).layout { ukur, batas ->
            val p = ukur.measure(batas)
            val naik = 40.dp.roundToPx()
            layout(p.width, p.height - naik) { p.place(0, -naik) }
        },
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val cdUbah = stringResource(R.string.profil_cd_ubah_foto)
        Box(
            Modifier.clearAndSetSemantics { contentDescription = cdUbah }
                .ketukBersuara(onClickLabel = cdUbah, onClick = onUbahFoto),
        ) {
            Box(
                Modifier.bayanganTebal(PytWarna.balonBayangan, PytBayangan.y5, PytBentuk.bulat)
                    .size(94.dp).background(PytWarna.permukaan, PytBentuk.bulat).padding(5.dp),
            ) { AvatarProfil(state.nama, state.foto, 84.dp, 34.sp) }
            Box(
                Modifier.align(Alignment.BottomEnd).size(30.dp)
                    .background(PytWarna.permukaan, PytBentuk.bulat).padding(3.dp)
                    .background(PytWarna.primer, PytBentuk.bulat),
                contentAlignment = Alignment.Center,
            ) { IkonGaris(PytIkon.pensil, null, PytWarna.permukaan, ukuran = 14.dp) }
        }
        Column(Modifier.weight(1f).padding(bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Nama lengkap, paling banyak dua baris (uji perangkat 2026-12-06: nama panjang mendorong elemen lain).
            Text(
                state.nama, Modifier.semantics { heading() }, style = teks(22.sp, FontWeight.Black).copy(lineHeight = 1.15.em),
                color = PytWarna.teks, maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            state.profil?.bergabung?.let { tgl ->
                val bulan = tgl.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.forLanguageTag("id")))
                Text(
                    stringResource(R.string.profil_sejak, bulan),
                    Modifier.bayanganTebal(PytWarna.garisLembut, 2.dp, PytBentuk.pill)
                        .background(PytWarna.permukaan, PytBentuk.pill).padding(horizontal = 10.dp, vertical = 3.dp),
                    style = teks(12.sp), color = PytWarna.teksAbu,
                )
            }
        }
    }
}

@Composable
private fun GridStatistik(p: Profil, state: ProfilUiState, onKetuk: (InfoChip) -> Unit) {
    val kosong = stringResource(R.string.profil_kosong)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KartuStat(R.drawable.ic_xp, PytWarna.chipPerintahBaruLatar, "%,d".format(Locale.forLanguageTag("id"), p.totalXp),
                stringResource(R.string.profil_total_xp), Modifier.weight(1f)) { onKetuk(InfoChip.XP) }
            KartuStat(R.drawable.ic_streak, PytWarna.fiturReviewLatar, stringResource(R.string.profil_streak_nilai, state.streak),
                stringResource(R.string.profil_streak, p.streak.terbaik), Modifier.weight(1f)) { onKetuk(InfoChip.STREAK) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KartuStat(R.drawable.ic_bendera, PytWarna.fiturKamusLatar, stringResource(R.string.profil_level_nilai, p.levelSelesai, state.levelTotal),
                stringResource(R.string.profil_level), Modifier.weight(1f))
            KartuStat(R.drawable.ic_sasaran, PytWarna.fiturTantanganLatar,
                p.akurasi?.let { stringResource(R.string.profil_akurasi_nilai, it) } ?: kosong,
                stringResource(R.string.profil_akurasi), Modifier.weight(1f))
        }
    }
}

@Composable
private fun KartuStat(
    @DrawableRes ikon: Int,
    latarIkon: Color,
    nilai: String,
    label: String,
    modifier: Modifier,
    onKetuk: (() -> Unit)? = null,
) {
    val ketuk = if (onKetuk != null) Modifier.ketukBersuara(onClick = onKetuk) else Modifier
    Row(
        modifier.kartuPutih(20.dp, PytBayangan.y5).then(ketuk).padding(horizontal = 12.dp, vertical = 10.dp)
            .clearAndSetSemantics { contentDescription = "$label: $nilai" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.size(40.dp).background(latarIkon, PytBentuk.r14), contentAlignment = Alignment.Center) {
            Image(painterResource(ikon), null, Modifier.size(24.dp))
        }
        Column {
            Text(nilai, style = teks(20.sp, FontWeight.Black), color = PytWarna.teks, maxLines = 1)
            Text(label, style = teks(11.sp), color = PytWarna.teksAbu, maxLines = 1)
        }
    }
}

@Composable
private fun GrafikMinggu(p: Profil, hariIni: LocalDate) {
    val minggu = AturanGamifikasi.xpMingguIni(p.xp7Hari, hariIni)
    val total = minggu.sumOf { it.second ?: 0 }
    val puncak = maxOf(p.targetHarian.target, minggu.maxOf { it.second ?: 0 }, 1)
    val namaHari = stringArrayResource(R.array.hari_pendek)
    Column(
        Modifier.fillMaxWidth().kartuPutih(22.dp).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(stringResource(R.string.profil_xp_minggu), Modifier.semantics { heading() }, style = teks(16.sp, FontWeight.Black), color = PytWarna.teks)
            Text(stringResource(R.string.profil_xp_nilai, total), style = teks(13.sp, FontWeight.Black), color = PytWarna.primer)
        }
        Row(Modifier.fillMaxWidth().height(116.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            minggu.forEach { (tanggal, xp) ->
                val nama = namaHari[AturanGamifikasi.indeksHari(tanggal)]
                val hariIniIni = tanggal == hariIni
                val cd = stringResource(R.string.profil_cd_grafik, nama, xp ?: 0)
                Column(
                    Modifier.weight(1f).clearAndSetSemantics { contentDescription = cd },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (hariIniIni) {
                        Text(
                            "${xp ?: 0}",
                            Modifier.background(PytWarna.targetLatar, PytBentuk.r8).padding(horizontal = 6.dp, vertical = 1.dp),
                            style = teks(11.sp, FontWeight.Black), color = PytWarna.permukaan,
                        )
                    }
                    val ada = xp != null && xp > 0
                    val tinggi = if (ada) (8f + 64f * xp!! / puncak).dp else 8.dp
                    val (isi, bayangan) = when {
                        !ada -> PytWarna.pilihanGaris to null
                        hariIniIni -> PytWarna.segmenAktif to PytWarna.bintangMisi
                        else -> PytWarna.statWaktu to PytWarna.grafikBayangan
                    }
                    val bentuk = if (ada) androidx.compose.foundation.shape.RoundedCornerShape(10.dp, 10.dp, 6.dp, 6.dp) else PytBentuk.r6
                    Box(
                        Modifier.fillMaxWidth().height(tinggi).background(isi, bentuk)
                            .then(if (bayangan != null) Modifier.bayanganDalam(bayangan, 5.dp, 6.dp) else Modifier),
                    )
                    Text(
                        nama, style = teks(11.sp, if (hariIniIni) FontWeight.Black else FontWeight.ExtraBold),
                        color = if (hariIniIni) PytWarna.teks else PytWarna.teksAbu,
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuPenguasaan(daftar: List<Penguasaan>) {
    Column(
        Modifier.fillMaxWidth().kartuPutih(22.dp).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Text(stringResource(R.string.profil_penguasaan), Modifier.semantics { heading() }, style = teks(16.sp, FontWeight.Black), color = PytWarna.teks)
        val kode = stringArrayResource(R.array.profil_kode_bab)
        daftar.forEach { k ->
            val rendah = k.persen != null && k.persen < BATAS_RENDAH
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Chip berisi token kode bab seperti mockup; nama konsep lengkap untuk pembaca layar.
                Text(
                    kode.getOrNull(k.bab - 1) ?: k.konsep,
                    Modifier.width(44.dp).semantics { contentDescription = k.konsep }.background(if (rendah) PytWarna.fiturReviewLatar else PytWarna.fiturKamusLatar, PytBentuk.r10)
                        .padding(vertical = 4.dp),
                    style = PytTeks.kode.copy(fontFamily = JetBrainsMono, fontSize = 12.sp, fontFeatureSettings = TANPA_LIGATUR),
                    color = if (rendah) PytWarna.jenisOranyeTeks else PytWarna.jenisBiruTeks,
                    textAlign = TextAlign.Center, maxLines = 1,
                )
                BilahPersen(
                    (k.persen ?: 0) / 100f,
                    if (rendah) PytWarna.penguasaanRendah else PytWarna.primer,
                    Modifier.weight(1f),
                    bayangan = if (rendah) PytWarna.penguasaanRendahBayangan else PytWarna.primerBayangan,
                )
                Text(
                    k.persen?.let { stringResource(R.string.profil_persen, it) } ?: stringResource(R.string.profil_kosong),
                    Modifier.width(36.dp), style = teks(13.sp, FontWeight.Black),
                    color = if (rendah) PytWarna.statXpNilai else PytWarna.teks, textAlign = TextAlign.End,
                )
            }
        }
    }
    Spacer(Modifier.height(4.dp))
}

/**
 * Pilihan empat foto profil (2026-12-06). Mengetuk foto hanya menandainya; foto baru dipakai setelah
 * "Simpan" ditekan (konfirmasi, permintaan pemilik proyek 2026-12-06).
 */
@Composable
private fun DialogFotoProfil(sekarang: FotoProfil?, onPilih: (FotoProfil) -> Unit, onTutup: () -> Unit) {
    var calon by remember { mutableStateOf(sekarang) }
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = PytWarna.permukaan,
        title = { Text(stringResource(R.string.profil_pilih_foto), style = teks(20.sp, FontWeight.Black), color = PytWarna.teks) },
        text = {
            val nama = stringArrayResource(R.array.profil_nama_foto)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FotoProfil.entries.chunked(2).forEach { baris ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        baris.forEach { f ->
                            val dipilih = f == calon
                            Column(
                                Modifier.weight(1f).clip(PytBentuk.r18)
                                    .background(if (dipilih) PytWarna.peringkatKamuLatar else Color.Transparent, PytBentuk.r18)
                                    .border(2.dp, if (dipilih) PytWarna.primer else PytWarna.garisLembut, PytBentuk.r18)
                                    .pilihBersuara(dipilih, role = Role.RadioButton) { calon = f }
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Image(
                                    painterResource(gambarFotoProfil(f)), null,
                                    Modifier.size(72.dp).clip(PytBentuk.bulat),
                                )
                                Text(nama.getOrElse(f.ordinal) { f.kode }, style = teks(14.sp, FontWeight.Black), color = PytWarna.teks)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val baru = calon?.takeIf { it != sekarang }
            TombolTebal(
                stringResource(R.string.profil_simpan_foto), { baru?.let(onPilih) },
                aktif = baru != null, tinggi = 48.dp, bentuk = PytBentuk.r14, bayangan = PytBayangan.y4,
            )
        },
        dismissButton = {
            TextButton(onTutup) { Text(stringResource(R.string.atur_batal), style = teks(15.sp, FontWeight.Black), color = PytWarna.primer) }
        },
    )
}

/** Di bawah ini bilah penguasaan berwarna oranye (Statistik.dc.html: 41% oranye, 72% biru). */
private const val BATAS_RENDAH = 50

/** Data contoh untuk Preview dan tangkapan layar (Statistik.dc.html), hari ini Kamis. */
val profilContoh: ProfilUiState = run {
    val kamis = LocalDate.of(2026, 12, 3)
    ProfilUiState(
        nama = "Rizqi",
        hariIni = kamis,
        streak = 7,
        levelTotal = 20,
        profil = Profil(
            email = "rizqi@contoh.id", bergabung = LocalDate.of(2026, 11, 2), totalXp = 1240, streak = Streak(7, 12),
            targetHarian = TargetHarian(50, 80, true), levelSelesai = 4, akurasi = 78,
            xp7Hari = listOf(
                XpHari(kamis.minusDays(6), 20), XpHari(kamis.minusDays(5), 30), XpHari(kamis.minusDays(4), 10),
                XpHari(kamis.minusDays(3), 45), XpHari(kamis.minusDays(2), 70), XpHari(kamis.minusDays(1), 25), XpHari(kamis, 80),
            ),
            penguasaan = listOf(Penguasaan(1, "Variabel", 88), Penguasaan(2, "Percabangan", 72), Penguasaan(3, "Perulangan for", 41), Penguasaan(4, "Perulangan while", null)),
            diperbarui = kamis,
        ),
    )
}

@Preview(widthDp = 390, heightDp = 760)
@Composable
private fun ProfilPreview() {
    PytTheme { ProfilIsi(profilContoh, {}) }
}
