package com.pyt.app.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pyt.app.R
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Lembar hasil Benar: hijau, ikon bintang, tombol putih Lanjut (Benar.dc.html). */
@Composable
fun LembarBenar(judul: String, isi: String, onLanjut: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth()
                .background(PytWarna.sukses, PytBentuk.lembarBawah)
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 26.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(teksBerkode(judul), style = PytTeks.judulLembar.copy(fontSize = 24.sp), color = PytWarna.permukaan)
                Text(teksBerkode(isi), style = PytTeks.isiLembar.copy(lineHeight = 1.45.em), color = PytWarna.suksesTeksLembut)
            }
            TombolTebal(
                stringResource(R.string.lanjut), onLanjut, Modifier.fillMaxWidth(),
                varian = VarianTombol.PUTIH, tinggi = 54.dp, gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp),
            )
        }
        GambarSelebar(R.drawable.ikon_bintang, 50.dp, null, Modifier.align(Alignment.TopEnd).offset(x = (-26).dp, y = (-22).dp))
    }
}

/** Lembar hasil Salah/Galat: putih, ikon seru, judul merah bata, tombol Petunjuk + Coba lagi. */
@Composable
fun LembarSalah(
    judul: String,
    isi: String,
    onPetunjuk: () -> Unit,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth()
            .shadow(20.dp, PytBentuk.lembarBawah, ambientColor = PytWarna.bayanganLembut, spotColor = PytWarna.bayanganLembut)
            .background(PytWarna.permukaan, PytBentuk.lembarBawah)
            .navigationBarsPadding()
            .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(36.dp).background(PytWarna.galatIkonLatar, PytBentuk.bulat), contentAlignment = Alignment.Center) {
                IkonGaris(PytIkon.seru, null, PytWarna.galatIkon)
            }
            Text(teksBerkode(judul), style = PytTeks.judulLembar, color = PytWarna.galatJudul)
        }
        Text(teksBerkode(isi), style = PytTeks.isiLembar, color = PytWarna.teks)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TombolTebal(
                stringResource(R.string.puzzle_petunjuk), onPetunjuk,
                varian = VarianTombol.LEMBUT, tinggi = 54.dp, gayaTeks = PytTeks.tombol.copy(fontSize = 16.sp),
                padding = PaddingValues(horizontal = 16.dp),
                awal = { IkonLampu(20.dp); Spacer(Modifier.width(6.dp)) },
            )
            TombolTebal(
                stringResource(R.string.puzzle_coba_lagi), onCobaLagi, Modifier.weight(1f),
                tinggi = 54.dp, gayaTeks = PytTeks.tombol.copy(fontSize = 18.sp),
            )
        }
    }
}

/** Kotak narasi cerita: kartu putih, label pembicara hitam, teks 19 sp (Cerita*.dc.html). */
@Composable
fun KotakNarasi(
    pembicara: String,
    teks: String,
    modifier: Modifier = Modifier,
    tombol: @Composable () -> Unit,
) {
    val bentuk = PytBentuk.r26
    Box(modifier.fillMaxWidth().padding(top = 16.dp)) {
        Column(
            Modifier.fillMaxWidth()
                .bayanganTebal(PytWarna.garisLembut, PytBayangan.y6, bentuk)
                .background(PytWarna.permukaan, bentuk)
                .padding(start = 20.dp, end = 20.dp, top = 30.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(teks, style = PytTeks.narasi, color = PytWarna.teksNarasi)
            tombol()
        }
        Text(
            pembicara,
            Modifier.offset(x = 18.dp, y = (-16).dp)
                .background(PytWarna.teks, PytBentuk.r14)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            style = PytTeks.label.copy(fontWeight = FontWeight.Black),
            color = PytWarna.permukaan,
        )
    }
}

@Preview(widthDp = 390, heightDp = 700, backgroundColor = 0xFFDCEFFA, showBackground = true)
@Composable
private fun LembarHasilPreview() {
    PytTheme {
        Column(verticalArrangement = Arrangement.spacedBy(30.dp)) {
            Spacer(Modifier.size(10.dp))
            LembarBenar("Berhasil!", "Baris 1 mengisi `nama` dengan \"Pyt\", lalu `print(nama)` membuat Pyt menyebut isinya.", {})
            LembarSalah("Pyt menyebut kata \"nama\"", "Tulis `nama` tanpa tanda kutip.", {}, {})
            KotakNarasi("Narator", "Jauh di atas awan, ada sebuah negeri bernama Kepulauan Awan.", Modifier.padding(14.dp)) {
                TombolTebal("Lanjut", {})
            }
        }
    }
}
