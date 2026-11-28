package com.pyt.app.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Varian TombolTebal (docs/03 §Komponen). Ikon (email, Google, lampu, panah) menyusul di M2. */
enum class VarianTombol(val isi: Color, val bayangan: Color, val teks: Color) {
    PRIMER(PytWarna.primer, PytWarna.primerBayangan, PytWarna.permukaan),
    AKSEN(PytWarna.kuning, PytWarna.kuningBayangan, PytWarna.teks),
    LEMBUT(PytWarna.kuningLembut, PytWarna.kuningLembutBayangan, PytWarna.kuningTeks),
    PUTIH(PytWarna.permukaan, PytWarna.suksesTua, PytWarna.suksesTua),
}

/** Tombol "tebal" dengan bayangan padat yang hilang saat ditekan. Tinggi minimal 56 dp. */
@Composable
fun TombolTebal(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    varian: VarianTombol = VarianTombol.PRIMER,
    aktif: Boolean = true,
) {
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val bentuk = PytBentuk.r22
    Box(
        modifier = modifier
            .bayanganTebal(varian.bayangan, PytBayangan.y5, bentuk, ditekan = ditekan || !aktif)
            .background(if (aktif) varian.isi else varian.isi.copy(alpha = 0.5f), bentuk)
            .clickable(
                interactionSource = interaksi,
                indication = null,
                enabled = aktif,
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 56.dp)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(teks, style = PytTeks.tombol, color = varian.teks, textAlign = TextAlign.Center)
    }
}

@Preview(widthDp = 390, backgroundColor = 0xFFDCEFFA, showBackground = true)
@Composable
private fun TombolTebalPreview() {
    PytTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            VarianTombol.entries.forEach { v ->
                TombolTebal(teks = v.name.lowercase(), onClick = {}, varian = v, modifier = Modifier.fillMaxWidth())
            }
            TombolTebal(teks = "nonaktif", onClick = {}, aktif = false, modifier = Modifier.fillMaxWidth())
        }
    }
}
