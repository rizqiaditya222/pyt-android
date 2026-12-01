package com.pyt.app.presentation.cerita

import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pyt.app.R
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.KotakNarasi
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.component.VarianTombol
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

/** Satu bagian cerita. PNG hanya cadangan bila Rive gagal dimuat. */
private data class BagianCerita(
    @param:DrawableRes val gambar: Int,
    @param:StringRes val teks: Int,
    @param:StringRes val deskripsi: Int,
    val latar: Color,
)

private val BAGIAN = listOf(
    BagianCerita(R.drawable.cerita1_kepulauan_awan, R.string.cerita_1, R.string.cerita_cd_1, PytWarna.ceritaMalam),
    BagianCerita(R.drawable.cerita2_empat_telur, R.string.cerita_2, R.string.cerita_cd_2, PytWarna.ceritaPagi),
    BagianCerita(R.drawable.cerita3_badai, R.string.cerita_3, R.string.cerita_cd_3, PytWarna.ceritaBadai),
    BagianCerita(R.drawable.cerita4_tinggal_satu, R.string.cerita_4, R.string.cerita_cd_4, PytWarna.ceritaBadai),
    BagianCerita(R.drawable.cerita5_pagi, R.string.cerita_5, R.string.cerita_cd_5, PytWarna.ceritaPagi),
    BagianCerita(R.drawable.cerita6_menetas, R.string.cerita_6, R.string.cerita_cd_6, PytWarna.ceritaPagi),
)

@Composable
fun CeritaScreen(keMisiPertama: () -> Unit, vm: CeritaViewModel = hiltViewModel()) {
    val bagian by vm.bagian.collectAsStateWithLifecycle()
    // Mundur antarbagian dinonaktifkan (keputusan M0 #6).
    BackHandler {}
    CeritaIsi(bagian, onLanjut = vm::lanjut, onSelesai = { vm.selesai(keMisiPertama) })
}

/** Cerita1–6.dc.html */
@Composable
fun CeritaIsi(bagian: Int, onLanjut: () -> Unit, onSelesai: () -> Unit) {
    val terakhir = bagian == BAGIAN.lastIndex
    Box(Modifier.fillMaxSize()) {
        // Urutan prolog (docs/04): bagian 1 `story/prolog1`, bagian 2–5 satu instance `story/prolog2`
        // yang inputnya dinyalakan bertahap (hanya maju), bagian 6 `story/hatch` dengan `isOpen`.
        val b = BAGIAN[bagian]
        val grup = when (bagian) {
            0 -> RiveKontrak.Artboard.PROLOG1
            BAGIAN.lastIndex -> RiveKontrak.Artboard.MENETAS
            else -> RiveKontrak.Artboard.PROLOG2
        }
        Crossfade(grup, label = "cerita") { artboard ->
            // Semua artboard cerita (termasuk `hatch`) ada di story.riv sejak revisi 2026-12-02.
            val berkas = RiveKontrak.Berkas.STORY
            val input = when (artboard) {
                RiveKontrak.Artboard.PROLOG2 -> mapOf(
                    RiveKontrak.Input.HUJAN to (bagian >= 2),
                    RiveKontrak.Input.HILANG to (bagian >= 3),
                    RiveKontrak.Input.PAGI to (bagian >= 4),
                ).filterValues { it }
                RiveKontrak.Artboard.MENETAS -> mapOf(RiveKontrak.Input.TERBUKA to true)
                else -> emptyMap()
            }
            RiveArtboard(
                berkas, artboard, Modifier.fillMaxSize().background(b.latar),
                fit = Fit.COVER, input = input,
                properti = if (artboard == RiveKontrak.Artboard.MENETAS) RiveKontrak.PYT_DIAM else emptyMap(), deskripsi = stringResource(b.deskripsi),
            ) {
                Image(painterResource(b.gambar), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
        }
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 16.dp, top = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val cd = stringResource(R.string.cerita_cd_bagian, bagian + 1, BAGIAN.size)
            Row(Modifier.weight(1f).semantics { contentDescription = cd }, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                BAGIAN.indices.forEach { i ->
                    Box(
                        Modifier.weight(1f).height(4.dp).background(
                            if (i <= bagian) PytWarna.permukaan else PytWarna.permukaan.copy(alpha = 0.35f),
                            PytBentuk.pill,
                        ),
                    )
                }
            }
            if (!terakhir) {
                TombolTebal(
                    stringResource(R.string.cerita_lewati), onSelesai,
                    varian = VarianTombol.KACA, tinggi = 44.dp, bentuk = PytBentuk.pill, bayangan = 0.dp,
                    gayaTeks = PytTeks.label.copy(fontSize = 14.sp), padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
                )
            }
        }
        KotakNarasi(
            stringResource(R.string.cerita_narator),
            stringResource(b.teks),
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(start = 14.dp, end = 14.dp, bottom = 30.dp),
        ) {
            if (terakhir) {
                TombolTebal(
                    stringResource(R.string.cerita_beri_nama), onSelesai, Modifier.fillMaxWidth(),
                    varian = VarianTombol.AKSEN, tinggi = 54.dp, gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp),
                )
            } else {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TombolTebal(
                        stringResource(R.string.lanjut), onLanjut,
                        tinggi = 48.dp, bentuk = PytBentuk.r14, bayangan = PytBayangan.y4,
                        gayaTeks = PytTeks.tombol.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold),
                        akhir = { Spacer(Modifier.width(8.dp)); IkonGaris(PytIkon.lanjut, null, PytWarna.permukaan, ukuran = 18.dp) },
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun Cerita1Preview() {
    PytTheme { CeritaIsi(0, {}, {}) }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun Cerita6Preview() {
    PytTheme { CeritaIsi(5, {}, {}) }
}
