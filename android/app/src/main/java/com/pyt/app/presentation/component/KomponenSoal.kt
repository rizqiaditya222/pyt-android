package com.pyt.app.presentation.component

import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.domain.model.RUMPANG_SOAL
import com.pyt.app.domain.model.TabelLacak
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

// Komponen soal latihan (docs/08 M8, design/screens/v2 10–20).

/** Keadaan satu segmen bilah level (K27). */
enum class StatusSegmen { BELUM, AKTIF, SALAH, SELESAI }

/** Keadaan kartu pilihan sebelum dan sesudah diperiksa. */
enum class KeadaanPilihan { BIASA, DIPILIH, BENAR, SALAH }

/** Bilah level: satu segmen per soal latihan, lalu bintang misi (K27). */
@Composable
fun BilahSegmen(segmen: List<StatusSegmen>, misiAktif: Boolean, deskripsi: String, modifier: Modifier = Modifier, bintang: Boolean = true) {
    Row(
        modifier.semantics(mergeDescendants = true) { contentDescription = deskripsi },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        segmen.forEach { s ->
            val warna = when (s) {
                StatusSegmen.BELUM -> PytWarna.segmenKosong
                StatusSegmen.AKTIF -> PytWarna.segmenAktif
                StatusSegmen.SALAH -> PytWarna.segmenSalah
                StatusSegmen.SELESAI -> PytWarna.primer
            }
            Box(
                Modifier.weight(1f).height(12.dp)
                    .then(if (s == StatusSegmen.AKTIF) Modifier.border(2.dp, PytWarna.permukaan, PytBentuk.pill) else Modifier)
                    .background(warna, PytBentuk.pill),
            )
        }
        if (bintang) {
            Box(
                Modifier.size(24.dp).background(if (misiAktif) PytWarna.segmenAktif else PytWarna.segmenKosong, PytBentuk.bulat),
                contentAlignment = Alignment.Center,
            ) { IkonGaris(PytIkon.bintang, null, PytWarna.bintangMisi, ukuran = 13.dp) }
        }
    }
}

/** Bilah atas soal: tutup, bilah segmen, dan bohlam bila soal punya petunjuk (K26). */
@Composable
fun BilahAtasSoal(
    segmen: List<StatusSegmen>,
    misiAktif: Boolean,
    deskripsi: String,
    onTutup: () -> Unit,
    onPetunjuk: (() -> Unit)?,
    modifier: Modifier = Modifier,
    bintang: Boolean = true,
) {
    Row(modifier.fillMaxWidth().padding(start = 6.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        TombolBulat(stringResource(R.string.puzzle_cd_keluar), onTutup, latar = PytWarna.permukaan) {
            IkonGaris(PytIkon.tutup, stringResource(R.string.puzzle_cd_keluar), PytWarna.teks)
        }
        BilahSegmen(segmen, misiAktif, deskripsi, Modifier.weight(1f).padding(horizontal = 6.dp), bintang)
        if (onPetunjuk != null) {
            TombolBulat(
                stringResource(R.string.puzzle_cd_petunjuk), onPetunjuk,
                latar = PytWarna.tombolKuning, bayangan = PytWarna.tombolKuningBayangan,
            ) { IkonLampu(22.dp) }
        } else {
            Spacer(Modifier.width(48.dp))
        }
    }
}

/** Label jenis soal dan "Soal n dari 7" (BenarSalah.dc.html). */
@Composable
fun KepalaSoal(jenis: String, latar: Color, warna: Color, nomor: String, diulang: Boolean, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            jenis,
            Modifier.background(latar, PytBentuk.r10).padding(horizontal = 8.dp, vertical = 3.dp),
            style = PytTeks.labelKecil.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
            color = warna,
        )
        Text(nomor, style = PytTeks.labelKecil, color = PytWarna.teksSekunder)
        if (diulang) {
            Text(
                stringResource(R.string.latihan_diulang),
                Modifier.background(PytWarna.jenisOranyeLatar, PytBentuk.pill).padding(horizontal = 10.dp, vertical = 3.dp),
                style = PytTeks.labelKecil.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
                color = PytWarna.jenisOranyeTeks,
            )
        }
    }
}

/** Kotak kode soal. Penanda rumpang `__` diganti kotak isian (terisi bila [isian] tidak null). */
@Composable
fun KotakKodeSoal(kode: String, modifier: Modifier = Modifier, isian: String? = null, ukuran: Int = 15) {
    Column(
        modifier.fillMaxWidth().background(PytWarna.permukaanKode, PytBentuk.r18).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        val gaya = PytTeks.kode.copy(fontSize = ukuran.sp, fontWeight = FontWeight.Medium, lineHeight = 1.6.em)
        kode.lines().forEach { baris ->
            val i = baris.indexOf(RUMPANG_SOAL)
            if (i < 0) {
                Text(kodeBerwarna(baris), style = gaya)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(kodeBerwarna(baris.substring(0, i)), style = gaya)
                    SlotIsian(isian)
                    Text(kodeBerwarna(baris.substring(i + RUMPANG_SOAL.length)), style = gaya)
                }
            }
        }
    }
}

/** Kotak isian: terisi biru, kosong bergaris putus dengan tanda tanya (LacakVariabel.dc.html). */
@Composable
fun SlotIsian(isian: String?, modifier: Modifier = Modifier) {
    val gaya = PytTeks.kode.copy(fontSize = 15.sp)
    if (isian != null) {
        Text(
            isian,
            modifier.widthIn(min = 34.dp).border(2.dp, PytWarna.primer, PytBentuk.r10)
                .background(PytWarna.jenisBiruLatar, PytBentuk.r10).padding(horizontal = 8.dp, vertical = 1.dp),
            style = gaya, color = PytWarna.jenisBiruTeks, textAlign = TextAlign.Center,
        )
    } else {
        val cd = stringResource(R.string.latihan_cd_sel_kosong)
        Text(
            "?",
            modifier.widthIn(min = 40.dp).garisPutus(PytWarna.garisSlot, 10.dp).padding(horizontal = 8.dp, vertical = 1.dp)
                .semantics { contentDescription = cd },
            style = gaya, color = PytWarna.teksRedup, textAlign = TextAlign.Center,
        )
    }
}

/** Warna kartu per keadaan: latar, garis, teks. */
private data class WarnaKartu(val latar: Color, val garis: Color, val teks: Color)

private fun warnaKartu(k: KeadaanPilihan) = when (k) {
    KeadaanPilihan.BIASA -> WarnaKartu(PytWarna.permukaan, PytWarna.pilihanGaris, PytWarna.teks)
    KeadaanPilihan.DIPILIH -> WarnaKartu(PytWarna.pilihanDipilihLatar, PytWarna.primer, PytWarna.jenisBiruTeks)
    KeadaanPilihan.BENAR -> WarnaKartu(PytWarna.pilihanBenarLatar, PytWarna.pilihanBenarGaris, PytWarna.pilihanBenarTeks)
    KeadaanPilihan.SALAH -> WarnaKartu(PytWarna.pilihanSalahLatar, PytWarna.pilihanSalahGaris, PytWarna.pilihanSalahTeks)
}

/** Kartu bergaris tebal: garis 2 dp dan bayangan bawah sewarna garis (border-bottom 5 px di desain). */
private fun Modifier.kartuTebal(w: WarnaKartu, bentuk: androidx.compose.ui.graphics.Shape) =
    bayanganTebal(w.garis, PytBayangan.y3, bentuk).border(2.dp, w.garis, bentuk).background(w.latar, bentuk)

/**
 * Kartu pilihan tebak output (TebakOutput.dc.html). Keluaran beberapa baris ditampilkan `0 · 1 · 2`
 * (SalahLatihan.dc.html). Setelah diperiksa, pilihan pemain dan kunci diberi ikon.
 */
@Composable
fun KartuPilihan(teks: String, keadaan: KeadaanPilihan, onClick: () -> Unit, modifier: Modifier = Modifier, aktif: Boolean = true) {
    val w = warnaKartu(keadaan)
    val cdKeadaan = when (keadaan) {
        KeadaanPilihan.BENAR -> stringResource(R.string.latihan_cd_jawaban_benar)
        KeadaanPilihan.SALAH -> stringResource(R.string.latihan_cd_jawabanmu)
        else -> null
    }
    Row(
        modifier.fillMaxWidth().kartuTebal(w, PytBentuk.r16)
            .ketukBersuara(enabled = aktif, role = Role.RadioButton, onClick = onClick)
            .semantics { selected = keadaan == KeadaanPilihan.DIPILIH }
            .heightIn(min = 48.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            teks.replace("\n", " · "),
            Modifier.weight(1f),
            style = PytTeks.kode.copy(fontWeight = if (keadaan == KeadaanPilihan.BIASA) FontWeight.Normal else FontWeight.Bold),
            color = w.teks,
        )
        when (keadaan) {
            KeadaanPilihan.BENAR -> IkonGaris(PytIkon.centang, cdKeadaan, PytWarna.pilihanBenarGaris)
            KeadaanPilihan.SALAH -> IkonGaris(PytIkon.tutup, cdKeadaan, PytWarna.pilihanSalahGaris)
            else -> Unit
        }
    }
}

/** Kartu Benar / Salah (BenarSalah.dc.html): ikon bulat di atas label. */
@Composable
fun KartuBenarSalah(nilai: Boolean, keadaan: KeadaanPilihan, onClick: () -> Unit, modifier: Modifier = Modifier, aktif: Boolean = true) {
    val w = when (keadaan) {
        KeadaanPilihan.BIASA -> WarnaKartu(PytWarna.permukaan, PytWarna.pilihanGaris, if (nilai) PytWarna.jenisHijauTeks else PytWarna.pilihanSalahTeks)
        else -> warnaKartu(keadaan)
    }
    val label = stringResource(if (nilai) R.string.latihan_benar else R.string.latihan_salah)
    Column(
        modifier.kartuTebal(w, PytBentuk.r22)
            .ketukBersuara(enabled = aktif, role = Role.RadioButton, onClick = onClick)
            .semantics { selected = keadaan == KeadaanPilihan.DIPILIH }
            .padding(vertical = 18.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier.size(48.dp).background(if (nilai) PytWarna.jenisHijauLatar else PytWarna.pilihanSalahIkonLatar, PytBentuk.bulat),
            contentAlignment = Alignment.Center,
        ) {
            IkonGaris(
                if (nilai) PytIkon.centang else PytIkon.tutup, null,
                if (nilai) PytWarna.pilihanBenarGaris else PytWarna.pilihanSalahGaris, ukuran = 24.dp,
            )
        }
        Text(label, style = PytTeks.tombol.copy(fontSize = 18.sp), color = w.teks)
    }
}

/** Pernyataan benar/salah dalam kotak bergaris biru, kode bertanda backtick (BenarSalah.dc.html). */
@Composable
fun KotakPernyataan(teks: String, modifier: Modifier = Modifier) {
    Text(
        teksBerkode(teks, PytWarna.primer),
        modifier.fillMaxWidth().border(2.dp, PytWarna.pernyataanGaris, PytBentuk.r22)
            .background(PytWarna.permukaanKode, PytBentuk.r22).padding(horizontal = 16.dp, vertical = 18.dp),
        style = PytTeks.label.copy(fontSize = 17.sp, lineHeight = 1.5.em),
        color = PytWarna.teks,
        textAlign = TextAlign.Center,
    )
}

/**
 * Chip isian untuk isi rumpang dan lacak variabel (IsiRumpang.dc.html). Pilihan yang sedang dipakai
 * tampil bergaris putus; ketuk lagi untuk mengembalikannya.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PilihanIsian(
    pilihan: List<Pair<Int, String>>,
    dipakai: Int?,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
) {
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        pilihan.forEach { (indeks, teks) ->
            val pakai = indeks == dipakai
            val bentuk = PytBentuk.r16
            val gaya = PytTeks.kode.copy(fontSize = 20.sp)
            val dasar = Modifier.widthIn(min = 64.dp).heightIn(min = 56.dp)
                .ketukBersuara(enabled = aktif) { onPilih(indeks) }
            if (pakai) {
                val cd = stringResource(R.string.latihan_cd_sudah_dipakai, teks)
                Box(
                    dasar.garisPutus(PytWarna.pilihanPakaiGaris, 16.dp).background(PytWarna.pilihanPakaiLatar, bentuk)
                        .padding(horizontal = 16.dp).semantics { contentDescription = cd },
                    contentAlignment = Alignment.Center,
                ) { Text(teks, style = gaya, color = PytWarna.pilihanPakaiTeks) }
            } else {
                Box(
                    Modifier.kartuTebal(warnaKartu(KeadaanPilihan.BIASA), bentuk).then(dasar).padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(teks, style = gaya, color = PytWarna.teks) }
            }
        }
    }
}

/** Tabel lacak variabel (LacakVariabel.dc.html): kepala kolom abu, sel kosong diisi chip. */
@Composable
fun TabelLacakSoal(tabel: TabelLacak, isian: String?, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().border(2.dp, PytWarna.pilihanGaris, PytBentuk.r18)) {
        Row(Modifier.fillMaxWidth().background(PytWarna.tabelKepala, PytBentuk.r18).padding(vertical = 8.dp)) {
            tabel.kolom.forEach {
                Text(it, Modifier.weight(1f), style = PytTeks.labelKecil, color = PytWarna.teksSekunder, textAlign = TextAlign.Center)
            }
        }
        tabel.baris.forEach { baris ->
            Box(Modifier.fillMaxWidth().height(2.dp).background(PytWarna.tabelGaris))
            Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                baris.forEach { sel ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        if (sel == null) SlotIsian(isian)
                        else Text(sel, style = PytTeks.kode.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium), color = PytWarna.teks)
                    }
                }
            }
        }
    }
}

/**
 * Kode cari bug (CariBug.dc.html): setiap baris bernomor bisa diketuk. Setelah diperiksa,
 * [barisBenar] hijau dan pilihan yang keliru merah.
 */
@Composable
fun KodeBisaDiketuk(
    kode: String,
    dipilih: Int?,
    barisBenar: Set<Int>?,
    onKetuk: (Int) -> Unit,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
) {
    Column(
        modifier.fillMaxWidth().background(PytWarna.permukaanKode, PytBentuk.r18).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        kode.lines().forEachIndexed { i, baris ->
            val nomor = i + 1
            val keadaan = when {
                barisBenar != null && nomor in barisBenar -> KeadaanPilihan.BENAR
                barisBenar != null && nomor == dipilih -> KeadaanPilihan.SALAH
                nomor == dipilih -> KeadaanPilihan.DIPILIH
                else -> KeadaanPilihan.BIASA
            }
            val w = warnaKartu(keadaan)
            val cd = stringResource(R.string.latihan_cd_baris, nomor)
            Row(
                Modifier.fillMaxWidth()
                    .then(
                        if (keadaan == KeadaanPilihan.BIASA) Modifier
                        else Modifier.border(2.dp, w.garis, PytBentuk.r10).background(w.latar, PytBentuk.r10),
                    )
                    .ketukBersuara(enabled = aktif, role = Role.RadioButton, onClickLabel = cd) { onKetuk(nomor) }
                    .semantics { selected = keadaan == KeadaanPilihan.DIPILIH }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "$nomor", Modifier.width(16.dp),
                    style = PytTeks.kode.copy(fontWeight = FontWeight.Medium),
                    color = if (keadaan == KeadaanPilihan.BIASA) PytWarna.nomorBarisSoal else w.teks,
                )
                Text(kodeBerwarna(baris), style = PytTeks.kode.copy(fontWeight = FontWeight.Medium))
            }
        }
    }
}

/** Target keluaran susun blok (SusunLatihan.dc.html): kotak gelap, baris dipisah titik tengah. */
@Composable
fun KotakTarget(keluaran: List<String>, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().background(PytWarna.targetLatar, PytBentuk.r14).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(R.string.latihan_target), style = PytTeks.labelKecil.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = PytWarna.targetLabel)
        Text(keluaran.joinToString(" · "), style = PytTeks.kode.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium), color = PytWarna.permukaan)
    }
}

/**
 * Lembar umpan balik soal latihan (SalahLatihan.dc.html, CariBug.dc.html). Benar: hijau muda
 * "Tepat sekali!" dengan perbaikan opsional. Salah: merah muda "Hampir!" dan pengingat soal akan diulang.
 */
@Composable
fun LembarUmpanBalikSoal(
    benar: Boolean,
    penjelasan: String,
    onLanjut: () -> Unit,
    modifier: Modifier = Modifier,
    perbaikan: String? = null,
    tambahan: String? = null,
    /** "Lihat Pyt menjalankannya" (null = soal tanpa peragaan). Cari bug: kode awal. */
    onLihatPyt: (() -> Unit)? = null,
    /** Cari bug: jalankan kode yang sudah diperbaiki. */
    onLihatPerbaikan: (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth()
            .background(if (benar) PytWarna.lembarBenarLatar else PytWarna.lembarSalahLatar, PytBentuk.lembarBawah)
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.size(36.dp).background(if (benar) PytWarna.lembarBenarTombol else PytWarna.segmenSalah, PytBentuk.bulat),
                contentAlignment = Alignment.Center,
            ) { IkonGaris(if (benar) PytIkon.centang else PytIkon.tutup, null, PytWarna.permukaan) }
            Text(
                stringResource(if (benar) R.string.latihan_tepat else R.string.latihan_hampir),
                style = PytTeks.judulLembar, color = if (benar) PytWarna.lembarBenarJudul else PytWarna.lembarSalahJudul,
            )
        }
        val warnaTeks = if (benar) PytWarna.pilihanBenarTeks else PytWarna.lembarSalahTeks
        Text(teksBerkode(penjelasan), style = PytTeks.label.copy(fontWeight = FontWeight.Bold, lineHeight = 1.4.em), color = warnaTeks)
        tambahan?.let { Text(teksBerkode(it), style = PytTeks.labelKecil.copy(fontWeight = FontWeight.Bold), color = warnaTeks) }
        if (perbaikan != null) {
            Text(stringResource(R.string.latihan_perbaikan), style = PytTeks.labelKecil, color = warnaTeks)
            Column(Modifier.fillMaxWidth().background(PytWarna.permukaan, PytBentuk.r12).padding(horizontal = 12.dp, vertical = 8.dp)) {
                perbaikan.lines().forEach { Text(kodeBerwarna(it), style = PytTeks.kode.copy(fontWeight = FontWeight.Medium)) }
            }
        }
        if (!benar) {
            Row(
                Modifier.fillMaxWidth().background(PytWarna.permukaan, PytBentuk.r12).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IkonGaris(PytIkon.ulang, null, PytWarna.lembarSalahTeks, ukuran = 16.dp)
                Text(stringResource(R.string.latihan_muncul_lagi), style = PytTeks.labelKecil, color = PytWarna.lembarSalahTeks)
            }
        }
        TombolPeragaan(onLihatPyt, onLihatPerbaikan)
        TombolTebal(
            stringResource(R.string.lanjut), onLanjut, Modifier.fillMaxWidth(),
            varian = if (benar) VarianTombol.HIJAU else VarianTombol.MERAH, tinggi = 54.dp, bentuk = PytBentuk.r18,
            gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp),
        )
    }
}

/** Tombol peragaan di lembar umpan balik: satu tombol, atau dua untuk cari bug (kode awal dan perbaikan). */
@Composable
private fun TombolPeragaan(onLihatPyt: (() -> Unit)?, onLihatPerbaikan: (() -> Unit)?) {
    if (onLihatPyt == null && onLihatPerbaikan == null) return
    val gaya = PytTeks.tombol.copy(fontSize = 15.sp)
    val padding = PaddingValues(horizontal = 10.dp)
    if (onLihatPerbaikan == null) {
        TombolTebal(
            stringResource(R.string.latihan_lihat_pyt), onLihatPyt!!, Modifier.fillMaxWidth(),
            varian = VarianTombol.LEMBUT, tinggi = 48.dp, bentuk = PytBentuk.r18, gayaTeks = gaya, padding = padding,
        )
        return
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        onLihatPyt?.let {
            TombolTebal(
                stringResource(R.string.latihan_lihat_kode_awal), it, Modifier.weight(1f),
                varian = VarianTombol.LEMBUT, tinggi = 48.dp, bentuk = PytBentuk.r18, gayaTeks = gaya, padding = padding,
            )
        }
        TombolTebal(
            stringResource(R.string.latihan_lihat_perbaikan), onLihatPerbaikan, Modifier.weight(1f),
            varian = VarianTombol.LEMBUT, tinggi = 48.dp, bentuk = PytBentuk.r18, gayaTeks = gaya, padding = padding,
        )
    }
}

@Preview(widthDp = 390, heightDp = 1300, showBackground = true)
@Composable
private fun KomponenSoalPreview() {
    PytTheme {
        Column(Modifier.background(PytWarna.langitLevel1).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BilahSegmen(
                listOf(StatusSegmen.SELESAI, StatusSegmen.SALAH, StatusSegmen.AKTIF, StatusSegmen.BELUM, StatusSegmen.BELUM, StatusSegmen.BELUM),
                misiAktif = false, deskripsi = "",
            )
            Column(Modifier.background(PytWarna.permukaan).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                KepalaSoal("TEBAK OUTPUT", PytWarna.jenisBiruLatar, PytWarna.jenisBiruTeks, "Soal 1 dari 7", diulang = true)
                KotakKodeSoal("for i in range(3):\n    print(i)")
                KartuPilihan("1\n2\n3", KeadaanPilihan.SALAH, {})
                KartuPilihan("0\n1\n2", KeadaanPilihan.BENAR, {})
                KartuPilihan("Galat", KeadaanPilihan.DIPILIH, {})
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KartuBenarSalah(true, KeadaanPilihan.BIASA, {}, Modifier.weight(1f))
                    KartuBenarSalah(false, KeadaanPilihan.DIPILIH, {}, Modifier.weight(1f))
                }
                KotakPernyataan("`range(1, 4)` menghasilkan 1, 2, 3, 4")
                KotakKodeSoal("for i in range(__):\n    pyt.lompat()", isian = "4")
                PilihanIsian(listOf(0 to "3", 1 to "4", 2 to "5"), dipakai = 1, onPilih = {})
                TabelLacakSoal(TabelLacak(listOf("Putaran", "i", "total"), listOf(listOf("1", "1", "1"), listOf("2", "2", null))), isian = null)
                KodeBisaDiketuk("suhu = 30\nif suhu > 25\n    print(\"Panas!\")", dipilih = 3, barisBenar = setOf(2), onKetuk = {})
                KotakTarget(listOf("1", "2", "3", "Selesai"))
            }
            LembarUmpanBalikSoal(false, "`range(3)` dimulai dari 0 dan berhenti sebelum 3.", {})
            LembarUmpanBalikSoal(true, "Baris 2 kurang tanda titik dua.", {}, perbaikan = "if suhu > 25:")
        }
    }
}
