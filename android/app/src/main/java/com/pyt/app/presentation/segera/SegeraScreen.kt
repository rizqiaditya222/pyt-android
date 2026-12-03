package com.pyt.app.presentation.segera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.presentation.component.GambarSelebar
import com.pyt.app.presentation.gamifikasi.latarLangitM11
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

/** Tab Latihan (M12) dan Peringkat (M13) sebelum fiturnya ada (K15). */
@Composable
fun SegeraScreen(isi: String) {
    Column(
        Modifier.fillMaxSize().background(latarLangitM11).statusBarsPadding().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        GambarSelebar(R.drawable.misi_pyt_penasaran, 160.dp, stringResource(R.string.cd_pyt))
        Text(
            stringResource(R.string.segera_chip),
            Modifier.background(PytWarna.fiturTantanganLencana, PytBentuk.pill).padding(horizontal = 12.dp, vertical = 3.dp),
            style = teks(13.sp, FontWeight.Black), color = PytWarna.permukaan,
        )
        Text(stringResource(R.string.segera_judul), Modifier.semantics { heading() }, style = teks(24.sp, FontWeight.Black), color = PytWarna.teks)
        Text(isi, style = teks(16.sp, FontWeight.Bold), color = PytWarna.teksAbu, textAlign = TextAlign.Center)
    }
}

@Preview(widthDp = 390, heightDp = 760)
@Composable
private fun SegeraPreview() {
    PytTheme { SegeraScreen("Papan peringkat mingguan sedang disiapkan Pyt.") }
}
