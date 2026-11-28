package com.pyt.app.presentation.kosong

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pyt.app.R
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

/** Layar kosong bertema untuk M0: memastikan warna, font, dan bayangan tebal terpasang. */
@Composable
fun KosongScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PytWarna.latarLangit)
            .safeDrawingPadding()
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.kosong_judul), style = PytTeks.judulBesar, color = PytWarna.teks)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.kosong_isi), style = PytTeks.label, color = PytWarna.teksSekunder)
        Spacer(Modifier.height(32.dp))
        TombolTebal(
            teks = stringResource(R.string.kosong_tombol),
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun KosongScreenPreview() {
    PytTheme { KosongScreen() }
}
