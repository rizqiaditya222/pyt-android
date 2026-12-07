package com.pyt.app.presentation.component

import com.pyt.app.presentation.gamifikasi.ketukBersuara
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import com.pyt.app.domain.log.JenisLog
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Varian TombolTebal (docs/03 §Komponen). */
enum class VarianTombol(val isi: Color, val bayangan: Color, val teks: Color) {
    PRIMER(PytWarna.primer, PytWarna.primerBayangan, PytWarna.permukaan),
    AKSEN(PytWarna.kuning, PytWarna.kuningBayangan, PytWarna.teks),
    LEMBUT(PytWarna.kuningLembut, PytWarna.kuningLembutBayangan, PytWarna.kuningTeksTua),
    PUTIH(PytWarna.permukaan, PytWarna.suksesTua, PytWarna.suksesTua),
    /** Main di kartu level Beranda (Main.dc.html). */
    PUTIH_BIRU(PytWarna.permukaan, PytWarna.tombolPutihBayangan, PytWarna.jenisBiruTeks),
    /** Putih tembus 92% tanpa bayangan (Lewati di cerita). */
    KACA(PytWarna.permukaan.copy(alpha = 0.92f), Color.Transparent, PytWarna.teks),
    /** Lanjut di lembar umpan balik latihan (v2). */
    HIJAU(PytWarna.lembarBenarTombol, PytWarna.lembarBenarTombolBayangan, PytWarna.permukaan),
    MERAH(PytWarna.segmenSalah, PytWarna.lembarSalahTombolBayangan, PytWarna.permukaan),
    /** Coba lagi di layar soal ulang (SoalUlang.dc.html). */
    KUNING(PytWarna.tombolKuning, PytWarna.tombolKuningBayangan, PytWarna.chipPerintahBaruTeks),
    /** Latih di Review (Review.dc.html): biru muda tanpa bayangan. */
    BIRU_LEMBUT(PytWarna.jenisBiruLatar, Color.Transparent, PytWarna.primer),
}

/**
 * Tombol "tebal" dengan bayangan padat yang hilang saat ditekan.
 * Ukuran bawaan mengikuti tombol utama desain: tinggi 56, radius 16, bayangan 5.
 */
@Composable
fun TombolTebal(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    varian: VarianTombol = VarianTombol.PRIMER,
    aktif: Boolean = true,
    tinggi: Dp = 56.dp,
    bentuk: Shape = PytBentuk.r16,
    bayangan: Dp = PytBayangan.y5,
    gayaTeks: TextStyle = PytTeks.tombol,
    padding: PaddingValues = PaddingValues(horizontal = 22.dp),
    awal: (@Composable RowScope.() -> Unit)? = null,
    akhir: (@Composable RowScope.() -> Unit)? = null,
    susunan: Arrangement.Horizontal = Arrangement.Center,
) {
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val pencatat = LocalPencatatLog.current
    Row(
        modifier = modifier
            .bayanganTebal(varian.bayangan, bayangan, bentuk, ditekan = ditekan || !aktif)
            .background(if (aktif) varian.isi else varian.isi.copy(alpha = 0.5f), bentuk)
            .then(
                if (aktif) {
                    Modifier.ketukBersuara(interactionSource = interaksi, onClick = onClick)
                } else {
                    // Tombol belum aktif: ketukan dicatat (`tombol_nonaktif_diketuk`), bukan salah ketuk biasa.
                    Modifier
                        .clickable(interactionSource = interaksi, indication = null, role = Role.Button) {
                            pencatat.catat(
                                JenisLog.TOMBOL_NONAKTIF_DIKETUK,
                                mapOf("layar" to pencatat.layarSaatIni, "tombol" to teks.take(30)),
                            )
                        }
                        .semantics { disabled() }
                },
            )
            .heightIn(min = maxOf(tinggi, 48.dp))
            .padding(padding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = susunan,
    ) {
        awal?.invoke(this)
        Text(
            teks,
            style = gayaTeks,
            color = if (aktif) varian.teks else varian.teks.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
        )
        akhir?.invoke(this)
    }
}

/**
 * Tombol bulat 44 dp (tutup, kembali, petunjuk, akun). Area sentuh diperluas ke 48 dp
 * tanpa mengubah tampilan (docs/03 §Aksesibilitas).
 */
@Composable
fun TombolBulat(
    deskripsi: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    latar: Color = PytWarna.permukaan.copy(alpha = 0.9f),
    bayangan: Color? = null,
    isi: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .ketukBersuara(
                interactionSource = remember { MutableInteractionSource() },
                onClickLabel = deskripsi,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .then(if (bayangan != null) Modifier.bayanganTebal(bayangan, PytBayangan.y3, PytBentuk.bulat) else Modifier)
                .size(44.dp)
                .background(latar, PytBentuk.bulat),
            contentAlignment = Alignment.Center,
        ) { isi() }
    }
}

@Composable
fun IkonGaris(ikon: ImageVector, deskripsi: String?, warna: Color, modifier: Modifier = Modifier, ukuran: Dp = 20.dp) {
    Icon(ikon, contentDescription = deskripsi, tint = warna, modifier = modifier.size(ukuran))
}

@Composable
fun IkonLampu(ukuran: Dp, modifier: Modifier = Modifier) {
    GambarSelebar(R.drawable.ikon_lampu, ukuran, null, modifier)
}

/**
 * Gambar dengan lebar tetap dan tinggi mengikuti rasio aslinya (seperti `<img style="width: …">`).
 * PNG di drawable-nodpi tidak boleh bergantung pada ukuran intrinsik karena berubah dengan densitas layar.
 */
@Composable
fun GambarSelebar(@DrawableRes res: Int, lebar: Dp, deskripsi: String?, modifier: Modifier = Modifier) {
    val p = painterResource(res)
    Image(p, deskripsi, modifier.width(lebar).aspectRatio(p.intrinsicSize.width / p.intrinsicSize.height))
}

@Preview(widthDp = 390, backgroundColor = 0xFFDCEFFA, showBackground = true)
@Composable
private fun TombolTebalPreview() {
    PytTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            TombolTebal("Jalankan", {}, Modifier.fillMaxWidth(), awal = {
                IkonGaris(PytIkon.jalankan, null, PytWarna.permukaan)
                Box(Modifier.width(10.dp))
            })
            TombolTebal("Beri ia nama", {}, Modifier.fillMaxWidth(), varian = VarianTombol.AKSEN, tinggi = 54.dp,
                gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp))
            TombolTebal("Petunjuk", {}, varian = VarianTombol.LEMBUT, tinggi = 54.dp,
                gayaTeks = PytTeks.tombol.copy(fontSize = 16.sp), awal = { IkonLampu(20.dp); Box(Modifier.width(6.dp)) })
            Box(Modifier.background(PytWarna.sukses, RoundedCornerShape(16.dp)).padding(12.dp)) {
                TombolTebal("Lanjut", {}, Modifier.fillMaxWidth(), varian = VarianTombol.PUTIH, tinggi = 54.dp,
                    gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp))
            }
            TombolTebal("Jalankan", {}, Modifier.fillMaxWidth(), aktif = false)
            TombolBulat("Tutup", {}) { IkonGaris(PytIkon.tutup, null, PytWarna.teks) }
        }
    }
}
