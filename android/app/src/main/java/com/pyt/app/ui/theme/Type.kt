package com.pyt.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pyt.app.R

private val beratNunito = listOf(700, 800, 900)
private val beratMono = listOf(400, 700)

private fun fontVariabel(resId: Int, berat: Int) = Font(
    resId = resId,
    weight = FontWeight(berat),
    variationSettings = FontVariation.Settings(FontVariation.weight(berat)),
)

/**
 * Nunito dan JetBrains Mono variabel (design/fonts). Berat diatur dengan FontVariation.
 * Variasi font baru berlaku di API 26+. Di API 24-25 berat tetap bawaan berkas (lihat docs/CATATAN.md).
 */
val Nunito = FontFamily(beratNunito.map { fontVariabel(R.font.nunito, it) })
val JetBrainsMono = FontFamily(beratMono.map { fontVariabel(R.font.jetbrains_mono, it) })

/**
 * Ligatur JetBrains Mono dimatikan untuk semua teks kode: `==` tidak boleh tampil menyatu karena bedanya
 * dengan `=` adalah miskonsepsi M-04 yang diajarkan (keputusan pemilik proyek 2026-12-04).
 */
const val TANPA_LIGATUR = "liga 0, calt 0"

/** Gaya teks dari docs/03 §Tipografi. 1 px desain = 1 sp. */
object PytTeks {
    val judulBesar = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 28.sp, lineHeight = 1.2.em)
    val judulLayar = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 26.sp, lineHeight = 1.2.em)
    val judulLembar = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 20.sp, lineHeight = 1.3.em)
    val narasi = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, lineHeight = 1.4.em)
    val tombol = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Black, fontSize = 19.sp, lineHeight = 1.2.em)
    val isiLembar = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 1.5.em)
    val kode = TextStyle(
        fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 1.4.em,
        fontFeatureSettings = TANPA_LIGATUR,
    )
    val label = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, lineHeight = 1.3.em)
    val labelKecil = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, lineHeight = 1.3.em)
}
