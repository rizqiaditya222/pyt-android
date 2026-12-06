package com.pyt.app.presentation.peta

import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.LaunchedEffect
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.usecase.SusunPeta
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

@Composable
fun PetaScreen(keMisi: (String) -> Unit, vm: PetaViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    PetaIsi(state, onPilih = vm::pilih, onMain = keMisi)
}

/** Peta.dc.html + PetaPenuh.dc.html */
@Composable
fun PetaIsi(state: PetaUiState, onPilih: (LevelPeta) -> Unit, onMain: (String) -> Unit) {
    val peta = state.peta
    Box(Modifier.fillMaxSize().background(PytWarna.latarPeta)) {
        if (peta == null) return@Box
        PetaPenuh(peta.level, peta.bab, peta.levelAktif, state.ekspresiPyt, onPilih, Modifier.fillMaxSize())
        state.dipilih?.let {
            KartuLevel(it, onMain, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(start = 12.dp, end = 12.dp, bottom = 18.dp))
        }
    }
}

/** Ikon telur bab (SVG 22x26 di desain). */
@Composable
fun IkonTelur(lebar: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(lebar, lebar * 26f / 22f)) {
        val s = size.width / 22f
        withTransform({ scale(s, s, pivot = Offset.Zero) }) {
            drawOval(PytWarna.telurLatar, Offset(2f, 3f), Size(18f, 22f))
            drawOval(PytWarna.permukaan, Offset(2f, 3f), Size(18f, 22f), style = Stroke(2f))
            drawCircle(PytWarna.telurBintik, 2.2f, Offset(8f, 11f))
            drawCircle(PytWarna.telurBintik, 2.6f, Offset(14f, 16f))
        }
    }
}

// ---- Peta penuh: latar Rive per bab (docs/04 §Peta), koordinat dalam satuan artboard (lebar 390) ----

private const val LEBAR_PETA = RiveKontrak.Ukuran.BAB_LEBAR
private const val TINGGI_BAB = RiveKontrak.Ukuran.BAB_TINGGI
/** Awan `pyt/cloud` (441 x 283) ditampilkan selebar peta. */
private const val TINGGI_AWAN = RiveKontrak.Ukuran.AWAN_TINGGI * LEBAR_PETA / RiveKontrak.Ukuran.AWAN_LEBAR
/**
 * Peta mulai sedikit di bawah status bar. Dulu 96 (di bawah kartu kepala bab/telur, Peta.dc.html); kartu itu
 * dibuang atas permintaan pemilik proyek 2026-12-06.
 */
private const val ATAS_DESAIN = 16f

/**
 * Jarak antara bawah satu bab dan atas bab berikutnya. Dulu setinggi awan (~250), terlalu jauh antarbab
 * (uji perangkat 2026-12-04). Awan kini berpusat di sambungan dan menumpang di belakang tepi kedua bab.
 */
private const val JARAK_BAB = 90f

/** Posisi atas artboard bab ke-i (0..3) dari awal peta: bab, sambungan berawan, bab, ... */
private fun atasBab(i: Int) = i * (TINGGI_BAB + JARAK_BAB)

/** Posisi atas awan di sambungan setelah bab ke-i. */
private fun atasAwan(i: Int) = atasBab(i) + TINGGI_BAB + (JARAK_BAB - TINGGI_AWAN) / 2
private val TINGGI_PETA = atasBab(3) + TINGGI_BAB

/** Jumlah level per bab (perluasan 2026-12-06: 4 bab x 5 level). */
private const val LEVEL_PER_BAB = 5

/**
 * Titik tengah node level 1..20, relatif terhadap artboard babnya (390 x 419).
 * Satu tempat konstanta posisi (docs/04 §Peta). Disesuaikan dengan isi `chapter1`–`chapter4`.
 */
private val NODE_PER_BAB = listOf(
    // chapter1: langit kiri, lalu zig-zag turun di depan pulau sarang
    listOf(Offset(80f, 100f), Offset(185f, 170f), Offset(85f, 245f), Offset(190f, 310f), Offset(305f, 360f)),
    // chapter2: langit kanan atas (tidak menimpa topi jamur), lalu zig-zag di rumput
    listOf(Offset(235f, 60f), Offset(120f, 150f), Offset(215f, 230f), Offset(100f, 310f), Offset(285f, 355f)),
    // chapter3: langit kiri, lalu sungai di antara batu, sampai semak kanan bawah
    listOf(Offset(85f, 100f), Offset(185f, 170f), Offset(90f, 245f), Offset(190f, 305f), Offset(305f, 350f)),
    // chapter4: langit kiri, lalu naik ke sisi kanan tebing
    listOf(Offset(80f, 100f), Offset(185f, 155f), Offset(95f, 225f), Offset(220f, 255f), Offset(325f, 300f)),
)

/** Posisi label bab di dalam artboard babnya (kiri untuk bab 1–2, kanan untuk 3–4). */
private const val LABEL_Y = 24f

private const val LEBAR_KEPALA_PYT = 110f

/**
 * Kiri atas kepala Pyt untuk node di [node]: di kanan atas node, atau tepat di atasnya bila tidak muat di layar
 * (node L20 di tepi kanan; di kirinya ada node L17).
 */
private fun posisiKepalaPyt(node: Offset): Offset =
    if (node.x + 26f + LEBAR_KEPALA_PYT <= LEBAR_PETA) {
        Offset(node.x + 26f, node.y - 84f)
    } else {
        Offset(minOf(node.x - LEBAR_KEPALA_PYT / 2, LEBAR_PETA - LEBAR_KEPALA_PYT), node.y - 140f)
    }

private fun posisiNode(nomor: Int): Offset? {
    val bab = (nomor - 1) / LEVEL_PER_BAB
    val p = NODE_PER_BAB.getOrNull(bab)?.getOrNull((nomor - 1) % LEVEL_PER_BAB) ?: return null
    return Offset(p.x, atasBab(bab) + p.y)
}

/** Jalur titik-titik yang melewati semua node, dihaluskan dengan kurva kuadrat di antara titik tengah. */
private fun jalurNode(): Path {
    val titik = (1..NODE_PER_BAB.size * LEVEL_PER_BAB).mapNotNull(::posisiNode)
    return Path().apply {
        moveTo(titik.first().x, titik.first().y)
        for (i in 1 until titik.lastIndex) {
            val tengah = Offset((titik[i].x + titik[i + 1].x) / 2, (titik[i].y + titik[i + 1].y) / 2)
            quadraticTo(titik[i].x, titik[i].y, tengah.x, tengah.y)
        }
        lineTo(titik.last().x, titik.last().y)
    }
}

@Composable
private fun PetaPenuh(
    level: List<LevelPeta>,
    bab: List<Bab>,
    aktif: LevelPeta,
    ekspresiPyt: String,
    onPilih: (LevelPeta) -> Unit,
    modifier: Modifier,
) {
    BoxWithConstraints(modifier) {
        val s = maxWidth / LEBAR_PETA
        // Peta dimulai di bawah status bar.
        val atasPeta = ATAS_DESAIN + WindowInsets.statusBars.asPaddingValues().calculateTopPadding() / s
        val gulir = rememberScrollState()
        val tinggiLayar = with(LocalDensity.current) { maxHeight.toPx() }
        val pxPerUnit = with(LocalDensity.current) { s.toPx() }
        val jalur = remember { jalurNode() }
        // Gulir ke level aktif saat peta dibuka atau level aktif berganti (uji perangkat 2026-12-04).
        LaunchedEffect(aktif.info.nomor) {
            val p = posisiNode(aktif.info.nomor) ?: return@LaunchedEffect
            val maks = snapshotFlow { gulir.maxValue }.first { it in 1 until Int.MAX_VALUE }
            val tujuan = ((atasPeta + p.y) * pxPerUnit - tinggiLayar * 0.45f).toInt()
            gulir.scrollTo(tujuan.coerceIn(0, maks))
        }
        /** Bagian (atas, tinggi dalam unit) terlihat di layar? Bagian tak terlihat dijeda agar hemat (docs/04). */
        fun terlihat(atas: Float, tinggi: Float): Boolean {
            val a = (atasPeta + atas) * pxPerUnit - gulir.value
            return a + tinggi * pxPerUnit > -200 && a < tinggiLayar + 200
        }
        Box(Modifier.fillMaxSize().verticalScroll(gulir)) {
            // Tanpa ruang di bawah bab 4: semaknya menyentuh tepi bawah area peta, di belakang kartu level
            // (uji perangkat 2026-12-04: dulu 130 unit langit polos). Node L20 dinaikkan agar tetap di atas kartu.
            Box(Modifier.fillMaxWidth().height(s * (atasPeta + TINGGI_PETA))) {
                // Lapisan dasar: gradien zona per bab. Artboard bab berlatar transparan (docs/04 §Nama final).
                Canvas(Modifier.fillMaxWidth().height(s * TINGGI_PETA).offset(y = s * atasPeta)) {
                    val k = size.width / LEBAR_PETA
                    val zona = listOf(PytWarna.zonaBab1, PytWarna.zonaBab2, PytWarna.zonaBab3, PytWarna.zonaBab4)
                    repeat(4) { i ->
                        val atas = atasBab(i) * k
                        drawRect(Brush.verticalGradient(zona[i], startY = atas, endY = atas + TINGGI_BAB * k), Offset(0f, atas), Size(size.width, TINGGI_BAB * k))
                        if (i < 3) {
                            val a2 = atas + TINGGI_BAB * k
                            drawRect(
                                Brush.verticalGradient(listOf(zona[i].last(), zona[i + 1].first()), startY = a2, endY = a2 + JARAK_BAB * k),
                                Offset(0f, a2), Size(size.width, JARAK_BAB * k),
                            )
                        }
                    }
                }
                // Awan digambar dulu agar berada di belakang tepi bab (artboard bab berlatar transparan).
                repeat(3) { i ->
                    val a = atasAwan(i)
                    RiveArtboard(
                        RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.AWAN,
                        Modifier.offset(y = s * (atasPeta + a)).fillMaxWidth().height(s * TINGGI_AWAN),
                        fit = Fit.FIT_WIDTH, jeda = !terlihat(a, TINGGI_AWAN),
                    )
                }
                repeat(4) { i ->
                    val atas = atasBab(i)
                    RiveArtboard(
                        RiveKontrak.Berkas.STORY, RiveKontrak.Artboard.BAB[i],
                        Modifier.offset(y = s * (atasPeta + atas)).fillMaxWidth().height(s * TINGGI_BAB),
                        fit = Fit.FIT_WIDTH, jeda = !terlihat(atas, TINGGI_BAB),
                    )
                }
                Canvas(Modifier.fillMaxWidth().height(s * TINGGI_PETA).offset(y = s * atasPeta)) {
                    val k = size.width / LEBAR_PETA
                    withTransform({ scale(k, k, pivot = Offset.Zero) }) {
                        drawPath(
                            jalur, Color.White,
                            style = Stroke(5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 13f))),
                        )
                    }
                }
                bab.forEachIndexed { i, b ->
                    LabelBab(
                        b, kiri = i < 2,
                        Modifier.offset(y = s * (atasPeta + atasBab(i) + LABEL_Y)).align(if (i < 2) Alignment.TopStart else Alignment.TopEnd),
                    )
                }
                level.forEach { l ->
                    val pusat = posisiNode(l.info.nomor) ?: return@forEach
                    NodeLevel(l, l.info.id == aktif.info.id, { onPilih(l) }, s, Offset(pusat.x, atasPeta + pusat.y))
                }
                posisiNode(aktif.info.nomor)?.let { p ->
                    // Pyt kecil di node aktif: Rive `pyt/head`, neutral, atau excited setelah level baru selesai (docs/04).
                    RiveArtboard(
                        RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.KEPALA,
                        Modifier.offset(x = s * posisiKepalaPyt(p).x, y = s * (atasPeta + posisiKepalaPyt(p).y)).size(s * LEBAR_KEPALA_PYT, s * 98f),
                        ekspresi = ekspresiPyt,
                        properti = RiveKontrak.PYT_DIAM,
                        deskripsi = stringResource(R.string.cd_pyt),
                    ) {
                        Image(
                            painterResource(R.drawable.loading_pyt), null, Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop, alignment = Alignment.BottomStart,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabelBab(bab: Bab, kiri: Boolean, modifier: Modifier) {
    val bentuk = if (kiri) RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp) else RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
    Row(
        modifier.shadow(12.dp, bentuk, ambientColor = PytWarna.bayanganLembut, spotColor = PytWarna.bayanganLembut)
            .background(PytWarna.permukaan.copy(alpha = 0.92f), bentuk)
            .padding(start = if (kiri) 12.dp else 14.dp, end = if (kiri) 14.dp else 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(26.dp).background(PytWarna.lencanaBab[(bab.urutan - 1) % 4], PytBentuk.bulat), contentAlignment = Alignment.Center) {
            Text("${bab.urutan}", style = PytTeks.labelKecil.copy(fontWeight = FontWeight.Black), color = PytWarna.permukaan)
        }
        Column {
            Text(bab.judul, style = PytTeks.label.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = PytWarna.teks)
            Text(bab.konsep, style = PytTeks.labelKecil.copy(fontSize = 11.sp), color = PytWarna.teksSekunder)
        }
    }
}

@Composable
private fun NodeLevel(level: LevelPeta, aktif: Boolean, onClick: () -> Unit, s: Dp, pusat: Offset) {
    val terkunci = level.status == StatusLevel.TERKUNCI || !level.info.tersedia
    val (lebar, tinggi) = if (aktif) 76f to 58f else 68f to 52f
    val denyut = rememberInfiniteTransition(label = "denyut")
    val skala by denyut.animateFloat(1f, if (aktif && !terkunci) 1.06f else 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "skala")
    val n = level.info.nomor
    val judul = level.info.judul ?: stringResource(R.string.peta_segera)
    val cd = when {
        !level.info.tersedia -> stringResource(R.string.peta_cd_level_segera, n)
        level.status == StatusLevel.TERKUNCI -> stringResource(R.string.peta_cd_level_terkunci, n)
        level.status == StatusLevel.SELESAI -> stringResource(R.string.peta_cd_level_selesai, n, judul)
        else -> stringResource(R.string.peta_cd_level_terbuka, n, judul)
    }
    val bentuk = PytBentuk.pill
    Box(
        Modifier.offset(x = s * (pusat.x - lebar / 2), y = s * (pusat.y - tinggi / 2))
            .size(s * lebar, s * (tinggi + 9f))
            .scale(skala)
            .semantics { contentDescription = cd }
            .ketukBersuara(onClick = onClick),
    ) {
        Column(
            Modifier.size(s * lebar, s * tinggi)
                .bayanganTebal(if (terkunci) PytWarna.nodeTerkunciBayangan else PytWarna.nodeAktifBayangan, if (aktif) 9.dp else PytBayangan.y8, bentuk)
                .background(
                    Brush.verticalGradient(
                        if (terkunci) listOf(PytWarna.nodeTerkunciAtas, PytWarna.nodeTerkunciBawah)
                        else listOf(PytWarna.nodeAktifAtas, PytWarna.nodeAktifBawah),
                    ),
                    bentuk,
                ),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "$n",
                style = PytTeks.judulLayar.copy(fontSize = if (aktif) 30.sp else 20.sp, lineHeight = if (aktif) 30.sp else 20.sp),
                color = if (terkunci) PytWarna.nodeTerkunciTeks else PytWarna.nodeAktifTeks,
            )
            when {
                terkunci -> IkonGaris(PytIkon.kunci, null, PytWarna.nodeTerkunciIkon, ukuran = 14.dp)
                level.status == StatusLevel.SELESAI -> IkonGaris(PytIkon.centang, null, PytWarna.nodeAktifTeks, ukuran = 14.dp)
            }
        }
    }
}

@Composable
private fun KartuLevel(level: LevelPeta, onMain: (String) -> Unit, modifier: Modifier) {
    val bentuk = RoundedCornerShape(22.dp)
    val n = level.info.nomor
    Row(
        modifier.fillMaxWidth()
            .shadow(24.dp, bentuk, ambientColor = PytWarna.bayanganLembut, spotColor = PytWarna.bayanganLembut)
            .background(PytWarna.permukaan, bentuk)
            .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.bayanganTebal(PytWarna.nodeAktifBayangan, PytBayangan.y5, PytBentuk.pill)
                .size(48.dp, 40.dp)
                .background(Brush.verticalGradient(listOf(PytWarna.nodeAktifAtas, PytWarna.nodeAktifBawah)), PytBentuk.pill),
            contentAlignment = Alignment.Center,
        ) {
            Text("$n", style = PytTeks.label.copy(fontSize = 18.sp, fontWeight = FontWeight.Black), color = PytWarna.nodeAktifTeks)
        }
        Column(Modifier.weight(1f)) {
            val label = when {
                !level.bisaDimainkan -> stringResource(R.string.peta_kartu_terkunci, n)
                else -> stringResource(
                    R.string.peta_kartu_label, n,
                    pluralStringResource(R.plurals.peta_soal, level.jumlahSoal ?: 1, level.jumlahSoal ?: 1),
                )
            }
            Text(label, style = PytTeks.labelKecil.copy(fontSize = 12.sp), color = PytWarna.primer)
            Text(level.info.judul ?: stringResource(R.string.peta_segera), style = PytTeks.label.copy(fontSize = 17.sp, fontWeight = FontWeight.Black), color = PytWarna.teks)
        }
        TombolTebal(
            stringResource(if (level.status == StatusLevel.SELESAI) R.string.peta_ulangi else R.string.peta_main),
            { onMain(level.info.id) },
            aktif = level.bisaDimainkan,
            tinggi = 48.dp, bentuk = PytBentuk.r14, bayangan = PytBayangan.y4,
            gayaTeks = PytTeks.tombol.copy(fontSize = 17.sp),
        )
    }
}

/** Peta contoh untuk Preview dan tangkapan layar: L01 terbuka, L01–L02 tersedia. */
fun petaContoh(status: Map<String, StatusLevel> = emptyMap()): PetaUiState {
    val bab = listOf(
        Bab(1, "Bukit Sarang", "Variabel"), Bab(2, "Hutan Jamur", "Percabangan"),
        Bab(3, "Sungai Batu", "Perulangan for"), Bab(4, "Tebing Angin", "Perulangan while"),
    )
    val level = (1..20).map { n ->
        val id = "L" + n.toString().padStart(2, '0')
        InfoLevel(id, (n - 1) / 5 + 1, n, mapOf("L01" to "Menetas", "L02" to "Suara Pertama", "L03" to "Hari Kedua")[id], n <= 2)
    }
    val peta = SusunPeta()(bab, level, status, mapOf("L01" to 1, "L02" to 1))
    return PetaUiState(peta, peta.levelAktif)
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun PetaPreview() {
    PytTheme { PetaIsi(petaContoh(), {}, {}) }
}
