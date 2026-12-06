package com.pyt.app.presentation.beranda

import com.pyt.app.presentation.component.LangkahSorotan
import com.pyt.app.presentation.component.LapisanSorotan
import com.pyt.app.presentation.component.LocalPencatatSorotan
import com.pyt.app.presentation.component.PencatatSorotan
import com.pyt.app.presentation.component.targetSorotan
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.style.TextOverflow
import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.PilihanTarget
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.VarianTombol
import com.pyt.app.presentation.gamifikasi.AvatarProfil
import com.pyt.app.presentation.gamifikasi.KeluargaPyt
import com.pyt.app.presentation.gamifikasi.barisKetuk
import com.pyt.app.presentation.gamifikasi.bayanganDalam
import com.pyt.app.presentation.gamifikasi.kartuPutih
import com.pyt.app.presentation.gamifikasi.latarLangitM11
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

@Composable
fun BerandaScreen(
    keLevel: (String) -> Unit,
    keProfil: () -> Unit,
    keLencana: () -> Unit,
    keOnboarding: () -> Unit,
    keReview: () -> Unit,
    keTantangan: () -> Unit,
    keKamus: () -> Unit,
    keBeriMakan: () -> Unit,
    vm: BerandaViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.segarkan() }
    LaunchedEffect(state.perluOnboarding) { if (state.perluOnboarding) keOnboarding() }
    BerandaIsi(
        state, keLevel, keProfil, keLencana, onBeriMakan = keBeriMakan,
        onLanjutTutorial = vm::lanjutTutorial, onLewatiTutorial = vm::lewatiTutorial,
    ) { f ->
        when (f) {
            FiturBeranda.REVIEW -> keReview()
            FiturBeranda.TANTANGAN -> keTantangan()
            FiturBeranda.KAMUS -> keKamus()
        }
    }
}

/** Kartu fitur M12 di Beranda (Main.dc.html). */
enum class FiturBeranda { REVIEW, TANTANGAN, KAMUS }

@Composable
fun BerandaIsi(
    state: BerandaUiState,
    onMain: (String) -> Unit,
    onProfil: () -> Unit,
    onLencana: () -> Unit,
    onBeriMakan: () -> Unit = {},
    onLanjutTutorial: () -> Unit = {},
    onLewatiTutorial: () -> Unit = {},
    onFitur: (FiturBeranda) -> Unit = {},
) {
    val pencatat = remember { PencatatSorotan() }
    CompositionLocalProvider(LocalPencatatSorotan provides pencatat) {
        Box(Modifier.fillMaxSize()) {
            IsiBeranda(state, onMain, onProfil, onLencana, onBeriMakan, onFitur)
            state.langkahTutorial?.let { i ->
                val langkah = langkahTutorialBeranda()
                LapisanSorotan(langkah[i], i + 1, langkah.size, onLanjutTutorial, onLewatiTutorial)
            }
        }
    }
}

/** Kunci target tur Beranda (2026-12-06). */
private object TargetBeranda {
    const val MISI = "misi"
    const val APEL = "apel"
    const val STREAK = "streak"
    const val LEVEL = "level"
    const val FITUR = "fitur"
}

/** Langkah tur Beranda, urut. Jumlahnya harus sama dengan [JUMLAH_LANGKAH_BERANDA]. Teks perlu ditinjau pemilik. */
@Composable
private fun langkahTutorialBeranda(): List<LangkahSorotan> = listOf(
    LangkahSorotan(null, stringResource(R.string.tutorial_beranda_sapa)),
    LangkahSorotan(TargetBeranda.MISI, stringResource(R.string.tutorial_beranda_misi, AturanGamifikasi.BONUS_TARGET)),
    LangkahSorotan(TargetBeranda.APEL, stringResource(R.string.tutorial_beranda_apel, AturanGamifikasi.XP_PER_APEL, AturanGamifikasi.XP_PER_APEL)),
    LangkahSorotan(TargetBeranda.STREAK, stringResource(R.string.tutorial_beranda_streak)),
    LangkahSorotan(TargetBeranda.LEVEL, stringResource(R.string.tutorial_beranda_level)),
    LangkahSorotan(TargetBeranda.FITUR, stringResource(R.string.tutorial_beranda_fitur)),
).also { check(it.size == JUMLAH_LANGKAH_BERANDA) }

@Composable
private fun IsiBeranda(
    state: BerandaUiState,
    onMain: (String) -> Unit,
    onProfil: () -> Unit,
    onLencana: () -> Unit,
    onBeriMakan: () -> Unit,
    onFitur: (FiturBeranda) -> Unit,
) {
    var info by remember { mutableStateOf<InfoChip?>(null) }
    when (info) {
        // Streak dan XP: layar pencapaian penuh dengan ikon Rive beranimasi (2026-12-06).
        InfoChip.STREAK -> LayarPencapaian(
            Pencapaian.Streak(state.streak, state.streakTerbaik), java.time.LocalDate.now(),
            tombol = stringResource(R.string.beranda_target_main),
            onTombol = { info = null; state.levelAktif?.let { l -> onMain(l.info.id) } },
            onTutup = { info = null },
        )
        InfoChip.XP -> LayarPencapaian(
            Pencapaian.Xp(state.totalXp), java.time.LocalDate.now(),
            tombol = stringResource(R.string.beranda_xp_apel),
            onTombol = { info = null; onBeriMakan() },
            onTutup = { info = null },
        )
        else -> Unit
    }
    if (info == InfoChip.TARGET) {
        DialogTarget(state, onTutup = { info = null }, onMain = { info = null; state.levelAktif?.let { l -> onMain(l.info.id) } })
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(latarLangitM11)) {
        // Kepala mengisi sisa tinggi layar agar kartu tidak menggantung di atas ruang kosong
        // (uji perangkat 2026-12-04). Minimal setinggi mockup, maksimal 380 dp agar kartu tetap terlihat.
        var tinggiIsi by remember { mutableStateOf(0.dp) }
        val kepadatan = LocalDensity.current
        val tinggiKepala = (maxHeight - tinggiIsi).coerceIn(TINGGI_KEPALA_MIN, TINGGI_KEPALA_MAKS)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Kepala(state, onProfil, tinggiKepala, onChip = { if (it == InfoChip.APEL) onBeriMakan() else info = it })
            Column(
                Modifier.offsetAtas(34.dp).onSizeChanged { tinggiIsi = with(kepadatan) { it.height.toDp() } }
                    .padding(horizontal = 16.dp),
                // Mockup: gap 14 diukur dari tepi kartu; bayangan padat 6 dp di sini ikut memakan ruang.
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.targetSorotan(TargetBeranda.MISI)) {
                    KartuMisiHarian(state.target ?: TargetHarian(PilihanTarget.BAWAAN.xp, 0, false)) { info = InfoChip.TARGET }
                }
                state.levelAktif?.let { Box(Modifier.targetSorotan(TargetBeranda.LEVEL)) { KartuLevel(it, state, onMain) } }
                Box(Modifier.targetSorotan(TargetBeranda.FITUR)) { GridFitur(state, onLencana, onFitur) }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

/** Naikkan isi [y] ke atas kepala (`margin-top: -34px`) tanpa menyisakan ruang di bawah. */
private fun Modifier.offsetAtas(y: androidx.compose.ui.unit.Dp): Modifier = this.layout { ukur, batas ->
    val p = ukur.measure(batas)
    val geser = y.roundToPx()
    layout(p.width, (p.height - geser).coerceAtLeast(0)) { p.place(0, -geser) }
}

private val TINGGI_KEPALA_MIN = 262.dp
private val TINGGI_KEPALA_MAKS = 380.dp

@Composable
private fun Kepala(state: BerandaUiState, onProfil: () -> Unit, tinggi: Dp, onChip: (InfoChip) -> Unit) {
    Box(Modifier.fillMaxWidth().height(tinggi).clip(androidx.compose.ui.graphics.RectangleShape)) {
        // Pyt sekeluarga (Rive `achievement family`): Pyt ditambah satu saudara per bab 2–4 yang tuntas. Ketuk naga untuk
        // membuatnya melompat. Tanpa balon sapaan (keputusan pemilik proyek 2026-12-05).
        KeluargaPyt(state.keluarga, Modifier.fillMaxSize(), datang = state.keluargaMasuk)
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 14.dp, end = 14.dp, top = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Nama depan saja dan pil boleh menyusut (uji perangkat 2026-12-06: nama panjang mendorong chip keluar).
            Row(
                Modifier.weight(1f, fill = false).padding(end = 8.dp)
                    .bayanganTebal(PytWarna.balonBayangan, PytBayangan.y4, PytBentuk.pill)
                    .background(PytWarna.permukaan, PytBentuk.pill)
                    .clip(PytBentuk.pill)
                    .barisKetuk(onProfil)
                    .heightIn(min = 44.dp)
                    .padding(start = 5.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AvatarProfil(state.nama, state.foto, 34.dp, 16.sp)
                Text(
                    AturanGamifikasi.namaDepan(state.nama), style = teks(15.sp, FontWeight.Black), color = PytWarna.teks,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipStatus(R.drawable.ic_streak, "${state.streak}", PytWarna.streakTeks, PytWarna.permukaan, PytWarna.balonBayangan,
                    stringResource(R.string.beranda_cd_streak, state.streak), Modifier.targetSorotan(TargetBeranda.STREAK)) { onChip(InfoChip.STREAK) }
                ChipStatus(R.drawable.ic_xp, "${state.totalXp}", PytWarna.jenisBiruTeks, PytWarna.permukaan, PytWarna.balonBayangan,
                    stringResource(R.string.beranda_cd_xp, state.totalXp)) { onChip(InfoChip.XP) }
                // Telur diganti apel (2026-12-05): ketuk untuk memberi makan Pyt.
                ChipStatus(
                    R.drawable.ic_apel, "${state.apel}",
                    PytWarna.jenisOranyeTeks, PytWarna.chipPerintahBaruLatar, PytWarna.kuningLembutBayangan,
                    stringResource(R.string.beranda_cd_apel, state.apel), Modifier.targetSorotan(TargetBeranda.APEL),
                ) { onChip(InfoChip.APEL) }
            }
        }
    }
}

@Composable
private fun ChipStatus(
    @DrawableRes ikon: Int, nilai: String, warna: Color, latar: Color, bayangan: Color, cd: String,
    modifier: Modifier = Modifier, onKetuk: () -> Unit,
) {
    Row(
        modifier.bayanganTebal(bayangan, PytBayangan.y4, PytBentuk.pill)
            .background(latar, PytBentuk.pill)
            .clip(PytBentuk.pill)
            .ketukBersuara(onClick = onKetuk)
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = cd; role = Role.Button; onClick { onKetuk(); true } },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Image(painterResource(ikon), null, Modifier.size(20.dp))
        Text(nilai, style = teks(15.sp, FontWeight.Black), color = warna)
    }
}

/** Chip status di kepala Beranda. Streak dan XP membuka [LayarPencapaian], apel membuka layar Beri Makan. TARGET: kartu target harian. */
enum class InfoChip { STREAK, XP, APEL, TARGET }

@Composable
private fun DialogTarget(state: BerandaUiState, onTutup: () -> Unit, onMain: () -> Unit) {
    val target = state.target ?: TargetHarian(PilihanTarget.BAWAAN.xp, 0, false)
    val ikon = if (target.tercapai) R.drawable.ic_peti_terbuka else R.drawable.ic_peti_tertutup
    val judul = stringResource(R.string.beranda_target_judul, minOf(target.xpHariIni, target.target), target.target)
    val isi = stringResource(R.string.beranda_target_isi, AturanGamifikasi.BONUS_TARGET)
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = PytWarna.permukaan,
        icon = { Image(painterResource(ikon), null, Modifier.size(44.dp)) },
        title = { Text(judul, style = teks(22.sp, FontWeight.Black), color = PytWarna.teks) },
        text = { Text(isi, style = teks(15.sp, FontWeight.Bold), color = PytWarna.teksRedup) },
        confirmButton = {
            if (state.levelAktif != null) {
                TextButton(onMain) { Text(stringResource(R.string.beranda_target_main), style = teks(15.sp, FontWeight.Black), color = PytWarna.primer) }
            }
        },
        dismissButton = {
            TextButton(onTutup) { Text(stringResource(R.string.beranda_tutup), style = teks(15.sp, FontWeight.Black), color = PytWarna.primer) }
        },
    )
}

@Composable
private fun KartuMisiHarian(target: TargetHarian, onKetuk: () -> Unit) {
    // Bisa diketuk untuk penjelasan cara mengisi (2026-12-06: kartu diam membingungkan pemilik proyek).
    Row(
        Modifier.fillMaxWidth().kartuPutih(24.dp).clip(PytBentuk.r24)
            .ketukBersuara(onClickLabel = stringResource(R.string.beranda_cd_target), onClick = onKetuk)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(painterResource(if (target.tercapai) R.drawable.ic_peti_terbuka else R.drawable.ic_peti_tertutup), null, Modifier.size(58.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text(stringResource(R.string.beranda_misi_harian), Modifier.semantics { heading() }, style = teks(17.sp, FontWeight.Black), color = PytWarna.teks)
                Text(stringResource(R.string.beranda_misi_xp, minOf(target.xpHariIni, target.target), target.target), style = teks(14.sp, FontWeight.Black), color = PytWarna.streakTeks)
            }
            val terisi = AturanGamifikasi.segmenTarget(target)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(5) { i ->
                    Box(
                        Modifier.weight(1f).height(14.dp)
                            .background(if (i < terisi) PytWarna.segmenAktif else PytWarna.pilihanGaris, PytBentuk.r6)
                            .then(if (i < terisi) Modifier.bayanganDalam(PytWarna.bintangMisi, 3.dp, 6.dp) else Modifier),
                    )
                }
            }
            Text(
                stringResource(if (target.tercapai) R.string.beranda_misi_tercapai else R.string.beranda_misi_peti, AturanGamifikasi.BONUS_TARGET),
                style = teks(12.sp), color = PytWarna.teksAbu,
            )
        }
    }
}

@Composable
private fun KartuLevel(level: LevelPeta, state: BerandaUiState, onMain: (String) -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .bayanganTebal(PytWarna.primerBayangan, PytBayangan.y6, PytBentuk.r24)
            .background(PytWarna.primer, PytBentuk.r24)
            .clip(PytBentuk.r24),
    ) {
        Canvas(Modifier.matchParentSize()) {
            val d = density
            drawCircle(PytWarna.kartuLevelLingkaran, 65f * d, Offset(size.width + 30f * d - 65f * d, -40f * d + 65f * d))
            drawCircle(PytWarna.kartuLevelLingkaran, 45f * d, Offset(size.width - 50f * d - 45f * d, size.height + 50f * d - 45f * d))
        }
        Row(
            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier.bayanganTebal(PytWarna.tombolKuningBayangan, PytBayangan.y6, PytBentuk.r20)
                    .size(62.dp, 56.dp).background(PytWarna.tombolKuning, PytBentuk.r20),
                contentAlignment = Alignment.Center,
            ) { Text("${level.info.nomor}", style = teks(28.sp, FontWeight.Black), color = PytWarna.statXpNilai) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                state.bab?.let {
                    Text(
                        stringResource(R.string.beranda_bab, it.urutan, it.judul.uppercase()),
                        style = teks(12.sp, FontWeight.Black).copy(letterSpacing = 0.05.em), color = PytWarna.kartuLevelLabel, maxLines = 1,
                    )
                }
                Text(
                    level.info.judul ?: stringResource(R.string.sesi_level, level.info.nomor),
                    style = teks(18.sp, FontWeight.Black).copy(lineHeight = 1.15.em), color = PytWarna.permukaan,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    state.levelBab.forEach { l ->
                        Box(
                            Modifier.size(22.dp, 8.dp).background(
                                if (l.status == StatusLevel.SELESAI) PytWarna.segmenAktif else PytWarna.kartuLevelTitikKosong, PytBentuk.r4,
                            ),
                        )
                    }
                }
            }
            TombolTebal(
                stringResource(if (level.status == StatusLevel.SELESAI) R.string.beranda_ulangi else R.string.beranda_main),
                { onMain(level.info.id) },
                varian = VarianTombol.PUTIH_BIRU, tinggi = 48.dp, padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                gayaTeks = teks(16.sp, FontWeight.Black), aktif = level.bisaDimainkan,
            )
        }
    }
}

@Composable
private fun GridFitur(state: BerandaUiState, onLencana: () -> Unit, onFitur: (FiturBeranda) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KartuFitur(
                R.drawable.ic_fitur_review, stringResource(R.string.beranda_review), stringResource(R.string.beranda_review_isi),
                PytWarna.fiturReviewLatar, PytWarna.fiturReviewBayangan, PytWarna.fiturReviewTeks,
                null, null, null, { onFitur(FiturBeranda.REVIEW) }, Modifier.weight(1f),
            )
            KartuFitur(
                R.drawable.ic_fitur_tantangan, stringResource(R.string.beranda_tantangan), stringResource(R.string.beranda_tantangan_isi),
                PytWarna.fiturTantanganLatar, PytWarna.fiturTantanganBayangan, PytWarna.fiturTantanganTeks,
                null, null, null, { onFitur(FiturBeranda.TANTANGAN) }, Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KartuFitur(
                R.drawable.ic_fitur_kamus, stringResource(R.string.beranda_kamus), stringResource(R.string.beranda_kamus_isi),
                PytWarna.fiturKamusLatar, PytWarna.fiturKamusBayangan, PytWarna.fiturKamusTeks,
                null, null, null, { onFitur(FiturBeranda.KAMUS) }, Modifier.weight(1f),
            )
            KartuFitur(
                R.drawable.ic_fitur_lencana, stringResource(R.string.beranda_lencana),
                stringResource(R.string.beranda_lencana_isi, state.lencanaTerbuka, state.lencanaTotal),
                PytWarna.fiturLencanaLatar, PytWarna.kuningLembutBayangan, PytWarna.fiturLencanaTeks,
                null, null, null, onLencana, Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun KartuFitur(
    @DrawableRes ikon: Int,
    judul: String,
    isi: String,
    latar: Color,
    bayangan: Color,
    warnaIsi: Color,
    latarChip: Color?,
    bayanganChip: Color?,
    chip: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier,
) {
    Box(
        modifier.bayanganTebal(bayangan, PytBayangan.y6, PytBentuk.r22)
            .background(latar, PytBentuk.r22)
            .clip(PytBentuk.r22)
            .then(if (onClick != null) Modifier.barisKetuk(onClick) else Modifier),
    ) {
        // Siluet lingkaran seperti kartu level biru (permintaan pemilik proyek 2026-12-06): satu besar terpotong di
        // kanan atas, satu kecil di kanan bawah, dari warna bayangan kartu yang ditipiskan.
        Canvas(Modifier.matchParentSize()) {
            val d = density
            val warna = bayangan.copy(alpha = ALFA_SILUET)
            drawCircle(warna, 46f * d, Offset(size.width + 22f * d - 46f * d, -30f * d + 46f * d))
            drawCircle(warna, 30f * d, Offset(size.width - 18f * d, size.height + 34f * d - 30f * d))
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Image(painterResource(ikon), null, Modifier.size(44.dp))
            Text(judul, style = teks(16.sp, FontWeight.Black), color = PytWarna.teks)
            Text(isi, style = teks(12.sp), color = warnaIsi, maxLines = 1)
        }
        if (chip != null && latarChip != null && bayanganChip != null) {
            Text(
                chip,
                Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 10.dp)
                    .bayanganTebal(bayanganChip, 2.dp, PytBentuk.pill)
                    .background(latarChip, PytBentuk.pill).padding(horizontal = 8.dp, vertical = 2.dp),
                style = teks(12.sp, FontWeight.Black), color = PytWarna.permukaan,
            )
        }
    }
}

/** Kepekatan siluet lingkaran di kartu fitur. */
private const val ALFA_SILUET = 0.35f

/** Data contoh untuk Preview dan tangkapan layar (Main.dc.html). */
val berandaContoh = BerandaUiState(
    nama = "Rizqi", streak = 7, totalXp = 340, apel = 4, telurDitemukan = 1, telurTotal = 5,
    target = TargetHarian(50, 30, false),
    levelAktif = LevelPeta(InfoLevel("L07", 2, 5, "Jamur yang Menyala", true), StatusLevel.TERBUKA, 6),
    bab = Bab(2, "Hutan Jamur", "Percabangan"),
    levelBab = listOf(
        LevelPeta(InfoLevel("L06", 2, 4, "a", true), StatusLevel.SELESAI, 6),
        LevelPeta(InfoLevel("L07", 2, 5, "b", true), StatusLevel.TERBUKA, 6),
        LevelPeta(InfoLevel("L10", 2, 6, "c", true), StatusLevel.TERKUNCI, 6),
    ),
    lencanaTerbuka = 3, lencanaTotal = 9,
)

@Preview(widthDp = 390, heightDp = 760)
@Composable
private fun BerandaPreview() {
    PytTheme { BerandaIsi(berandaContoh, {}, {}, {}) }
}
