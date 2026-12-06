package com.pyt.app.presentation.peragaan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import com.pyt.app.R
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/**
 * Meter tenaga sayap di panggung L17 (docs/Alur 12 Level.md §Level 11): mengikuti nilai variabel `tenaga`
 * selama peragaan. Tidak ada di desain, jadi bentuknya mengikuti chip di theme.
 */
object MeterTenaga {
    /** Level yang menampilkan meter, beserta nama variabel yang diikuti. */
    private val VARIABEL = mapOf("L17" to "tenaga")

    /** Kotak yang selalu tampil. Nilai lebih besar (pengecoh `tenaga + 1`) ditampilkan sebagai angka saja. */
    const val KOTAK = 4

    fun variabel(levelId: String): String? = VARIABEL[levelId]

    /** Nilai meter dari teks tampilan variabel, `null` bila belum ada atau bukan bilangan bulat. */
    fun nilai(teks: String?): Int? = teks?.toIntOrNull()
}

@Composable
fun MeterTenagaPanggung(nilai: Int, modifier: Modifier = Modifier) {
    val deskripsi = stringResource(R.string.meter_tenaga_cd, nilai)
    Row(
        modifier
            .bayanganTebal(PytWarna.kuningBayangan, PytBayangan.y3, PytBentuk.pill)
            .background(PytWarna.kuningPucat, PytBentuk.pill)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clearAndSetSemantics { contentDescription = deskripsi },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.meter_tenaga_label), style = PytTeks.labelKecil, color = PytWarna.kuningTeksTua)
        repeat(MeterTenaga.KOTAK) { i ->
            Box(
                Modifier.size(width = 10.dp, height = 14.dp)
                    .background(if (i < nilai) PytWarna.kuning else PytWarna.kuningTrek, PytBentuk.pill),
            )
        }
        Text(nilai.toString(), style = PytTeks.labelKecil, color = PytWarna.kuningTeksTua)
    }
}

@Preview
@Composable
private fun MeterTenagaPreview() {
    PytTheme { MeterTenagaPanggung(2, Modifier.padding(8.dp)) }
}
