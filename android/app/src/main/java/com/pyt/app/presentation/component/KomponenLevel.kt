package com.pyt.app.presentation.component

import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.domain.model.Chip
import com.pyt.app.domain.model.KeadaanPeragaan
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Bilah progres pill: latar putih 14 dp, isi 8 dp (Main.dc.html). */
@Composable
fun BilahProgres(
    nilai: Float,
    modifier: Modifier = Modifier,
    warnaIsi: Color = PytWarna.primer,
    warnaTrek: Color = PytWarna.permukaan.copy(alpha = 0.9f),
    tinggi: Dp = 14.dp,
    tebalIsi: Dp = 8.dp,
) {
    Box(
        modifier
            .height(tinggi)
            .background(warnaTrek, PytBentuk.pill)
            .padding((tinggi - tebalIsi) / 2),
    ) {
        if (nilai > 0f) {
            Box(Modifier.fillMaxWidth(nilai.coerceIn(0f, 1f)).fillMaxHeight().background(warnaIsi, PytBentuk.pill))
        }
    }
}

/**
 * Bilah atas level: tombol tutup, progres soal, tombol petunjuk (docs/03).
 * Tanpa tombol petunjuk (peragaan/hasil), kanan diberi ruang 44 dp seperti desain.
 */
@Composable
fun BilahAtasLevel(
    progres: Float,
    deskripsiProgres: String,
    onTutup: () -> Unit,
    onPetunjuk: (() -> Unit)?,
    modifier: Modifier = Modifier,
    warnaProgres: Color = PytWarna.primer,
) {
    Row(
        modifier.fillMaxWidth().padding(start = 6.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TombolBulat(stringResource(R.string.puzzle_cd_keluar), onTutup) {
            IkonGaris(PytIkon.tutup, stringResource(R.string.puzzle_cd_keluar), PytWarna.teks)
        }
        BilahProgres(
            progres,
            Modifier.weight(1f).padding(horizontal = 4.dp).semantics { contentDescription = deskripsiProgres },
            warnaIsi = warnaProgres,
        )
        if (onPetunjuk != null) {
            TombolBulat(
                stringResource(R.string.puzzle_cd_petunjuk),
                onPetunjuk,
                latar = PytWarna.kuningLembut,
                bayangan = PytWarna.kuningLembutBayangan,
            ) { IkonLampu(22.dp) }
        } else {
            Spacer(Modifier.width(48.dp))
        }
    }
}

/**
 * Balon ucapan Pyt: putih, sudut lancip 4 dp ke arah Pyt (kiri bawah, atau kanan bawah bila [ekorKanan]),
 * bayangan padat 3 dp (docs/03).
 */
@Composable
fun BalonUcapan(teks: String, modifier: Modifier = Modifier, lebarMaksimal: Dp = 220.dp, ekorKanan: Boolean = false) {
    val bentuk = if (ekorKanan) PytBentuk.balonUcapanKanan else PytBentuk.balonUcapan
    Text(
        teksBerkode(teks),
        modifier = modifier
            .widthIn(max = lebarMaksimal)
            .bayanganTebal(PytWarna.garisLembut, PytBayangan.y3, bentuk)
            .background(PytWarna.permukaan, bentuk)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        style = PytTeks.label.copy(fontSize = if (teks.length > 14) 15.sp else 18.sp, fontWeight = FontWeight.Black),
        color = PytWarna.teks,
    )
}

/** Satu baris di JendelaKode. */
data class BarisJendela(
    val kode: String,
    val status: StatusBaris = StatusBaris.BIASA,
    val chip: Chip? = null,
    /** Token yang disorot merah pada baris penyebab/berhenti. */
    val tokenSorot: String? = null,
    /** Nomor yang ditampilkan. `null` = urutan baris. Baris tetap (`kodeAwal`) memakai string kosong. */
    val nomor: String? = null,
)

/** Jendela kode peragaan: strip kepala 3 titik, baris bernomor dengan status dan chip (docs/03). */
@Composable
fun JendelaKode(baris: List<BarisJendela>, modifier: Modifier = Modifier) {
    val bentuk = PytBentuk.r22
    Column(
        modifier
            .bayanganTebal(PytWarna.garisLembut, PytBayangan.y4, bentuk)
            .background(PytWarna.permukaan, bentuk)
            .padding(4.dp)
            .background(PytWarna.permukaanKode, RoundedCornerShape(18.dp)),
    ) {
        Row(
            Modifier.fillMaxWidth().height(26.dp)
                .background(PytWarna.kepalaJendela, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(PytWarna.titikJendela1, PytWarna.titikJendela2, PytWarna.permukaan).forEach {
                Box(Modifier.size(10.dp).background(it, PytBentuk.bulat))
            }
        }
        Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            baris.forEachIndexed { i, b -> BarisKodeJendela(b.nomor ?: "${i + 1}", b) }
        }
    }
}

@Composable
private fun BarisKodeJendela(nomor: String, b: BarisJendela) {
    val bentuk = PytBentuk.r10
    val (latar, garis, label, warnaLabel) = when (b.status) {
        StatusBaris.BERJALAN -> GayaBaris(PytWarna.kuningLembut, PytWarna.kuningSorot, R.string.puzzle_status_berjalan, PytWarna.kuningTeks)
        StatusBaris.PENYEBAB -> GayaBaris(PytWarna.galatLatar, PytWarna.galat, R.string.puzzle_status_penyebab, PytWarna.galatTeks)
        StatusBaris.BERHENTI -> GayaBaris(PytWarna.galatLatar, PytWarna.galat, R.string.puzzle_status_berhenti, PytWarna.galatTeks)
        StatusBaris.BIASA, StatusBaris.REDUP -> GayaBaris(Color.Transparent, null, null, PytWarna.teks)
    }
    val redup = b.status == StatusBaris.REDUP
    Row(
        Modifier.fillMaxWidth().heightIn(min = 40.dp)
            .background(latar, bentuk)
            .then(if (garis != null) Modifier.border(2.dp, garis, bentuk) else Modifier)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            nomor,
            Modifier.width(14.dp),
            style = PytTeks.kode.copy(fontSize = 13.sp),
            color = if (redup) PytWarna.teksBarisRedup else PytWarna.teksRedup,
        )
        Text(
            if (redup) kodePolos(b.kode, PytWarna.teksBarisRedup) else kodeBerwarna(b.kode, sorot = b.tokenSorot),
            Modifier.weight(1f),
            style = PytTeks.kode,
        )
        if (label != null) {
            Text(stringResource(label), style = PytTeks.labelKecil, color = warnaLabel)
        } else if (b.chip != null) {
            ChipNilai(b.chip)
        }
    }
}

private data class GayaBaris(val latar: Color, val garis: Color?, val label: Int?, val warnaLabel: Color)

/**
 * Jendela kode peragaan soal latihan: baris kode bernomor dengan status dan chip dari [keadaan],
 * ditambah keterangan bila perulangan tidak berhenti. Puzzle memakai versinya sendiri (ada kodeAwal dan meter).
 */
@Composable
fun JendelaPeragaanSoal(kode: List<String>, keadaan: KeadaanPeragaan?, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        JendelaKode(
            kode.mapIndexed { i, k ->
                BarisJendela(
                    kode = k,
                    status = keadaan?.statusBaris?.getOrNull(i) ?: StatusBaris.BIASA,
                    chip = keadaan?.chip?.get(i + 1),
                )
            },
        )
        if (keadaan?.tidakBerhenti == true) {
            Text(stringResource(R.string.puzzle_tidak_berhenti), style = PytTeks.label, color = PytWarna.galatTeks)
        }
    }
}

/** Chip nilai: variabel `nama = Pyt`, keluaran `"Pyt"` (keputusan K4). */
@Composable
fun ChipNilai(chip: Chip, modifier: Modifier = Modifier) {
    val teks = when (chip) {
        is Chip.Variabel -> "${chip.nama} = ${chip.teks}"
        is Chip.Keluaran -> "\"${chip.teks}\""
    }
    Text(
        teks,
        modifier.background(PytWarna.chipNilai, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 2.dp),
        style = PytTeks.labelKecil,
        color = PytWarna.suksesTua,
        maxLines = 1,
    )
}

/**
 * Blok kode yang bisa diketuk/diseret. Penugasan kuning muda, selain itu biru muda (docs/03).
 * Bila kode memuat rumpang `__` dan [pilihan] diisi, rumpang tampil sebagai chip yang bisa diketuk untuk memilih isian.
 */
@Composable
fun BlokKode(
    kode: String,
    modifier: Modifier = Modifier,
    lebarPenuh: Boolean = false,
    token: String? = null,
    pilihan: List<String> = emptyList(),
    onPilih: ((String) -> Unit)? = null,
) {
    val penugasan = apakahPenugasan(kode)
    val bentuk = PytBentuk.r12
    Box(
        modifier
            .bayanganTebal(if (penugasan) PytWarna.kuningLembutBayangan else PytWarna.biruBlokBayangan, PytBayangan.y3, bentuk)
            .background(if (penugasan) PytWarna.kuningLembut else PytWarna.biruBlok, bentuk)
            .heightIn(min = 44.dp)
            .then(if (lebarPenuh) Modifier.fillMaxWidth() else Modifier)
            .padding(horizontal = if (lebarPenuh) 12.dp else 14.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val bagian = kode.split(RUMPANG, limit = 2)
        if (bagian.size == 2 && onPilih != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(kodeBerwarna(bagian[0]), style = PytTeks.kode)
                ChipRumpang(token, pilihan, onPilih)
                Text(kodeBerwarna(bagian[1]), style = PytTeks.kode)
            }
        } else {
            Text(kodeBerwarna(token?.let { kode.replace(RUMPANG, it) } ?: kode), style = PytTeks.kode)
        }
    }
}

private const val RUMPANG = "__"

/** Isian rumpang: kotak putus-putus "?" bila belum dipilih, ketuk untuk memilih dari [pilihan]. */
@Composable
private fun ChipRumpang(token: String?, pilihan: List<String>, onPilih: (String) -> Unit) {
    var buka by remember { mutableStateOf(false) }
    val cd = stringResource(R.string.puzzle_cd_pilih_isian, token ?: stringResource(R.string.puzzle_isian_kosong))
    Box {
        Box(
            Modifier.padding(horizontal = 2.dp)
                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = cd }
                .ketukBersuara { buka = true },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                token ?: stringResource(R.string.puzzle_isian_kosong),
                Modifier
                    .then(if (token == null) Modifier.garisPutus(PytWarna.primer, 6.dp) else Modifier.background(PytWarna.permukaan, PytBentuk.r10))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                style = PytTeks.kode,
                color = PytWarna.primer,
            )
        }
        DropdownMenu(expanded = buka, onDismissRequest = { buka = false }) {
            pilihan.forEach { p ->
                DropdownMenuItem(text = { Text(p, style = PytTeks.kode) }, onClick = { buka = false; onPilih(p) })
            }
        }
    }
}

/** `nama = ...` (bukan `==`). */
fun apakahPenugasan(kode: String): Boolean = Regex("^\\s*[A-Za-z_][A-Za-z0-9_]*\\s*=[^=]").containsMatchIn(kode)

/** Slot baris kosong: garis putus-putus "baris kosong". */
@Composable
fun SlotKosong(modifier: Modifier = Modifier, disorot: Boolean = false) {
    val warna = if (disorot) PytWarna.primer else PytWarna.garisSlot
    Box(
        modifier.fillMaxWidth().height(44.dp)
            .background(if (disorot) PytWarna.biruBlok else Color.Transparent, PytBentuk.r12)
            .drawBehind {
                val t = 2.dp.toPx()
                drawRoundRect(
                    warna,
                    topLeft = androidx.compose.ui.geometry.Offset(t / 2, t / 2),
                    size = androidx.compose.ui.geometry.Size(size.width - t, size.height - t),
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(t, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.puzzle_baris_kosong), style = PytTeks.label.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = PytWarna.teksRedup)
    }
}

/** Garis putus-putus di sekeliling kotak (area "Blok tersedia", tombol buka petunjuk). */
fun Modifier.garisPutus(warna: Color, radius: Dp, tebal: Dp = 2.dp): Modifier = drawBehind {
    val t = tebal.toPx()
    drawRoundRect(
        warna,
        topLeft = androidx.compose.ui.geometry.Offset(t / 2, t / 2),
        size = androidx.compose.ui.geometry.Size(size.width - t, size.height - t),
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(t, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
    )
}

@Preview(widthDp = 390, backgroundColor = 0xFFDCEFFA, showBackground = true)
@Composable
private fun KomponenLevelPreview() {
    PytTheme {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            BilahAtasLevel(0.33f, "Soal 1 dari 3", {}, {})
            BalonUcapan("Pyt")
            BalonUcapan("nama? Itu bukan namaku!")
            JendelaKode(
                listOf(
                    BarisJendela("nama = \"Pyt\"", chip = Chip.Variabel("nama", "Pyt")),
                    BarisJendela("print(nama)", StatusBaris.BERJALAN),
                ),
            )
            JendelaKode(
                listOf(
                    BarisJendela("print(nama)", StatusBaris.BERHENTI, tokenSorot = "nama"),
                    BarisJendela("nama = \"Pyt\"", StatusBaris.REDUP),
                ),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BlokKode("print(\"nama\")")
                BlokKode("nama = \"Pyt\"")
            }
            SlotKosong()
        }
    }
}
