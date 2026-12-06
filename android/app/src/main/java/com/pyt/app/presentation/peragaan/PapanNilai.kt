package com.pyt.app.presentation.peragaan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/**
 * Papan nilai di panggung (2026-12-07): cerita L10 menyebut "angka 7 di papan", tetapi artboard `level 6` tidak
 * punya papan. Papan ini digambar di atas panggung dan menampilkan nilai variabelnya, mengikuti peragaan.
 * Letaknya di [TataPanggung.papan].
 */
object PapanNilai {
    /** Level yang menampilkan papan, beserta nama variabel yang ditampilkan. */
    private val VARIABEL = mapOf("L10" to "angka")

    fun variabel(levelId: String): String? = VARIABEL[levelId]

    /**
     * Isi papan: nilai saat peragaan bila sudah ada di [variabel], selain itu nilai awal dari baris `kodeAwal`
     * seperti `angka = 7`. `null` bila level ini tidak punya papan ([nama] dari [variabel] level).
     */
    fun isi(nama: String?, kodeAwal: List<String>, variabel: Map<String, String>? = null): Pair<String, String>? {
        if (nama == null) return null
        val nilai = variabel?.get(nama) ?: kodeAwal.firstNotNullOfOrNull { baris ->
            baris.split("=", limit = 2).takeIf { it.size == 2 && it[0].trim() == nama }?.get(1)?.trim()
        } ?: return null
        return nama to nilai
    }
}

/** Papan kayu kecil bertiang: nama variabel di atas, nilainya besar di bawah. */
@Composable
fun PapanNilaiPanggung(nama: String, nilai: String, modifier: Modifier = Modifier) {
    val deskripsi = stringResource(R.string.papan_cd, nama, nilai)
    Column(modifier.clearAndSetSemantics { contentDescription = deskripsi }, horizontalAlignment = Alignment.CenterHorizontally) {
        Column(
            Modifier
                .bayanganTebal(PytWarna.sarangRanting, PytBayangan.y3, PytBentuk.r10)
                .background(PytWarna.sarangLuar, PytBentuk.r10)
                .border(2.dp, PytWarna.sarangRanting, PytBentuk.r10)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((-2).dp),
        ) {
            Text(nama, style = PytTeks.labelKecil, color = PytWarna.kuningPucat)
            Text(nilai, style = PytTeks.label.copy(fontSize = 24.sp), color = PytWarna.permukaan)
        }
        Box(Modifier.size(width = 6.dp, height = 18.dp).background(PytWarna.sarangRanting))
    }
}

@Preview
@Composable
private fun PapanNilaiPreview() {
    PytTheme { PapanNilaiPanggung("angka", "7", Modifier.padding(8.dp)) }
}
