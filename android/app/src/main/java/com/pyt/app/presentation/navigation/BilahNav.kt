package com.pyt.app.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.pyt.app.R
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna

/** Lima tab bilah bawah (K15, persis Main.dc.html). */
enum class Tab(val rute: Rute, @StringRes val label: Int, @DrawableRes val ikon: Int, @DrawableRes val ikonAktif: Int) {
    BERANDA(Rute.Beranda, R.string.nav_beranda, R.drawable.ic_nav_beranda, R.drawable.ic_nav_beranda_aktif),
    PETA(Rute.Peta, R.string.nav_peta, R.drawable.ic_nav_peta, R.drawable.ic_nav_peta_aktif),
    LATIHAN(Rute.LatihanTab, R.string.nav_latihan, R.drawable.ic_nav_latihan, R.drawable.ic_nav_latihan_aktif),
    PERINGKAT(Rute.Peringkat, R.string.nav_peringkat, R.drawable.ic_nav_peringkat, R.drawable.ic_nav_peringkat_aktif),
    PROFIL(Rute.Profil, R.string.nav_profil, R.drawable.ic_nav_profil, R.drawable.ic_nav_profil_aktif),
    ;

    companion object {
        fun dari(tujuan: NavDestination?): Tab? = when {
            tujuan == null -> null
            tujuan.hasRoute<Rute.Beranda>() -> BERANDA
            tujuan.hasRoute<Rute.Peta>() -> PETA
            tujuan.hasRoute<Rute.LatihanTab>() -> LATIHAN
            tujuan.hasRoute<Rute.Peringkat>() -> PERINGKAT
            tujuan.hasRoute<Rute.Profil>() -> PROFIL
            else -> null
        }
    }
}

@Composable
fun BilahNav(aktif: Tab, onPilih: (Tab) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .shadow(16.dp, PytBentuk.bilahNav, ambientColor = PytWarna.bayanganLembut, spotColor = PytWarna.bayanganLembut)
            .background(PytWarna.permukaan, PytBentuk.bilahNav)
            .navigationBarsPadding()
            .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 14.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        Tab.entries.forEach { t ->
            val dipilih = t == aktif
            Column(
                Modifier.clip(PytBentuk.r16)
                    .selectable(dipilih, role = Role.Tab, interactionSource = null, indication = null) { onPilih(t) }
                    .then(if (dipilih) Modifier.background(PytWarna.jenisBiruLatar) else Modifier)
                    .defaultMinSize(minWidth = 52.dp, minHeight = 48.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Image(painterResource(if (dipilih) t.ikonAktif else t.ikon), null, Modifier.size(24.dp))
                Text(
                    stringResource(t.label),
                    style = teks(11.sp, if (dipilih) FontWeight.Black else FontWeight.ExtraBold),
                    color = if (dipilih) PytWarna.primer else PytWarna.teksAbu,
                )
            }
        }
    }
}

@Preview(widthDp = 390)
@Composable
private fun BilahNavPreview() {
    PytTheme { BilahNav(Tab.BERANDA) {} }
}
