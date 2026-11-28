package com.pyt.app.presentation.peta

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.usecase.SusunPeta
import com.pyt.app.presentation.component.BilahProgres
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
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
        PetaPenuh(peta.level, peta.bab, peta.levelAktif, onPilih, Modifier.fillMaxSize())
        KepalaPeta(peta.babAktif, peta.telurDitemukan, peta.telurTotal, peta.levelSelesai, peta.levelTotal)
        state.dipilih?.let {
            KartuLevel(it, onMain, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(start = 12.dp, end = 12.dp, bottom = 18.dp))
        }
    }
}

@Composable
private fun KepalaPeta(bab: Bab, telur: Int, telurTotal: Int, selesai: Int, total: Int) {
    Column(
        Modifier.fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp), ambientColor = PytWarna.bayanganLembut, spotColor = PytWarna.bayanganLembut)
            .background(PytWarna.permukaan.copy(alpha = 0.94f), RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.peta_bab, bab.urutan, bab.judul.uppercase()),
                    style = PytTeks.labelKecil.copy(fontSize = 12.sp), color = PytWarna.teksSekunder,
                )
                Text(bab.konsep, style = PytTeks.judulLembar.copy(fontSize = 22.sp), color = PytWarna.teks)
            }
            val cdTelur = stringResource(R.string.peta_cd_telur, telur, telurTotal)
            Row(
                Modifier.semantics { contentDescription = cdTelur }
                    .bayanganTebal(PytWarna.telurBayangan, PytBayangan.y3, RoundedCornerShape(20.dp))
                    .background(PytWarna.kuningPucat, RoundedCornerShape(20.dp))
                    .height(40.dp).padding(start = 8.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IkonTelur(22.dp)
                Text(stringResource(R.string.peta_telur, telur, telurTotal), style = PytTeks.label.copy(fontWeight = FontWeight.Black), color = PytWarna.teks)
            }
            // Layar akun belum masuk fase 1 (docs/01).
            TombolBulat(stringResource(R.string.peta_cd_akun), {}, latar = PytWarna.permukaanBiruMuda) {
                IkonGaris(PytIkon.akun, stringResource(R.string.peta_cd_akun), PytWarna.primer, ukuran = 22.dp)
            }
        }
        val cdProgres = stringResource(R.string.peta_cd_progres, selesai, total)
        Row(Modifier.semantics(mergeDescendants = true) { contentDescription = cdProgres }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BilahProgres(
                maxOf(selesai.toFloat() / total, 0.04f), Modifier.weight(1f),
                warnaTrek = PytWarna.trekNetral, tinggi = 10.dp, tebalIsi = 10.dp,
            )
            Text(stringResource(R.string.peta_progres, selesai, total), style = PytTeks.labelKecil, color = PytWarna.teksSekunder)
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

// ---- Peta penuh: koordinat dalam satuan desain 390 x 1640 (PetaPenuh.dc.html) ----

private const val LEBAR_PETA = 390f
private const val TINGGI_PETA = 1640f
/** Peta mulai di bawah kepala (top 96 di Peta.dc.html). */
private const val ATAS_PETA = 96f

/** Titik tengah node level 1..12. Satu tempat konstanta posisi (docs/04 §Peta). */
private val POSISI_NODE = listOf(
    Offset(90f, 109f), Offset(185f, 175f), Offset(265f, 250f),
    Offset(110f, 420f), Offset(95f, 540f), Offset(210f, 600f),
    Offset(105f, 830f), Offset(110f, 960f), Offset(220f, 1010f),
    Offset(95f, 1230f), Offset(170f, 1330f), Offset(255f, 1420f),
)

/** Batas atas tiap zona bab dan posisi label bab (kiri untuk bab 1–2, kanan untuk 3–4). */
private val ZONA_BAB = listOf(0f to 400f, 400f to 760f, 760f to 1180f, 1180f to TINGGI_PETA)
private val LABEL_BAB = listOf(160f, 452f, 940f, 1380f)

private val jalur = PathParser().parsePathString(
    "M90 110 Q 130 165 185 175 Q 245 188 265 250 Q 282 340 110 420 Q 58 470 95 540 Q 128 592 210 600 " +
        "Q 300 640 220 712 Q 120 770 105 830 Q 98 900 110 960 Q 150 1012 220 1010 Q 300 1040 210 1130 " +
        "Q 100 1170 95 1230 Q 98 1300 170 1330 Q 222 1350 255 1420",
).toPath()

@Composable
private fun PetaPenuh(level: List<LevelPeta>, bab: List<Bab>, aktif: LevelPeta, onPilih: (LevelPeta) -> Unit, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val s = maxWidth / LEBAR_PETA
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(s * (ATAS_PETA + TINGGI_PETA + 120f))) {
                Canvas(Modifier.fillMaxWidth().height(s * TINGGI_PETA).offset(y = s * ATAS_PETA)) {
                    val k = size.width / LEBAR_PETA
                    val warna = listOf(PytWarna.zonaBab1, PytWarna.zonaBab2, PytWarna.zonaBab3, PytWarna.zonaBab4)
                    ZONA_BAB.forEachIndexed { i, (atas, bawah) ->
                        drawRect(
                            Brush.verticalGradient(warna[i], startY = atas * k, endY = bawah * k),
                            Offset(0f, atas * k), Size(size.width, (bawah - atas) * k),
                        )
                    }
                    withTransform({ scale(k, k, pivot = Offset.Zero) }) {
                        drawPath(
                            jalur, Color.White,
                            style = Stroke(5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 13f))),
                        )
                    }
                }
                bab.forEachIndexed { i, b ->
                    LabelBab(b, kiri = i < 2, Modifier.offset(y = s * (ATAS_PETA + LABEL_BAB[i])).align(if (i < 2) Alignment.TopStart else Alignment.TopEnd))
                }
                level.forEach { l ->
                    val pusat = POSISI_NODE.getOrNull(l.info.nomor - 1) ?: return@forEach
                    NodeLevel(l, l.info.id == aktif.info.id, { onPilih(l) }, s, pusat)
                }
                POSISI_NODE.getOrNull(aktif.info.nomor - 1)?.let { p ->
                    // Pyt kecil di node aktif (Rive `pyt/head` di M3).
                    Image(
                        painterResource(R.drawable.loading_pyt), stringResource(R.string.cd_pyt),
                        Modifier.offset(x = s * (p.x + 40f), y = s * (ATAS_PETA + p.y - 49f)).size(s * 62f, s * 66f),
                        contentScale = ContentScale.Crop, alignment = Alignment.BottomStart,
                    )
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
        Modifier.offset(x = s * (pusat.x - lebar / 2), y = s * (ATAS_PETA + pusat.y - tinggi / 2))
            .size(s * lebar, s * (tinggi + 9f))
            .scale(skala)
            .semantics { contentDescription = cd }
            .clickable(role = Role.Button, onClick = onClick),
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
    val level = (1..12).map { n ->
        val id = "L" + n.toString().padStart(2, '0')
        InfoLevel(id, (n - 1) / 3 + 1, n, mapOf("L01" to "Menetas", "L02" to "Suara Pertama", "L03" to "Salam")[id], n <= 2)
    }
    val peta = SusunPeta()(bab, level, status, mapOf("L01" to 1, "L02" to 1))
    return PetaUiState(peta, peta.levelAktif)
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun PetaPreview() {
    PytTheme { PetaIsi(petaContoh(), {}, {}) }
}
