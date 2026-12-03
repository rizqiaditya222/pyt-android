package com.pyt.app.presentation.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.pyt.app.R
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.model.PilihanTarget
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.PengaturanRepository
import com.pyt.app.domain.repository.PenjadwalPengingat
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolTebal
import com.pyt.app.presentation.gamifikasi.Sakelar
import com.pyt.app.presentation.gamifikasi.barisKetuk
import com.pyt.app.presentation.gamifikasi.formatJam
import com.pyt.app.presentation.gamifikasi.latarLangitM11
import com.pyt.app.presentation.gamifikasi.namaTarget
import com.pyt.app.presentation.gamifikasi.rememberMintaIzinNotifikasi
import com.pyt.app.presentation.gamifikasi.teks
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTheme
import com.pyt.app.ui.theme.PytWarna
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val pilihan: PilihanTarget = PilihanTarget.BAWAAN,
    val pengingat: Boolean = Pengaturan().pengingatAktif,
    val jamPengingat: Int = Pengaturan().jamPengingat,
    val selesai: Boolean = false,
)

/** Onboarding target harian (K24: setelah Cerita 6, atau sekali di Beranda bagi pengguna lama). */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val gamifikasi: GamifikasiRepository,
    private val atur: PengaturanRepository,
    private val penjadwal: PenjadwalPengingat,
) : ViewModel() {
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun pilih(p: PilihanTarget) = _state.update { it.copy(pilihan = p) }
    fun aturPengingat(aktif: Boolean) = _state.update { it.copy(pengingat = aktif) }

    /** [bolehNotifikasi] = izin POST_NOTIFICATIONS diberikan (atau tidak diperlukan). */
    fun simpan(bolehNotifikasi: Boolean) {
        if (_state.value.selesai) return
        val s = _state.value
        val pengingat = s.pengingat && bolehNotifikasi
        viewModelScope.launch {
            // Target dikirim saat Beranda menyegarkan profil, agar layar tidak menunggu jaringan.
            gamifikasi.aturTargetNanti(s.pilihan.xp)
            atur.aturPengingat(pengingat)
            penjadwal.atur(pengingat, s.jamPengingat)
            atur.tandaiOnboardingSelesai()
            _state.update { it.copy(pengingat = pengingat, selesai = true) }
        }
    }
}

@Composable
fun OnboardingScreen(selesai: () -> Unit, vm: OnboardingViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.selesai) { if (state.selesai) selesai() }
    val mintaIzin = rememberMintaIzinNotifikasi { boleh -> vm.simpan(boleh) }
    OnboardingIsi(
        state, vm::pilih, vm::aturPengingat,
        onLanjut = { if (state.pengingat) mintaIzin() else vm.simpan(false) },
    )
}

@Composable
fun OnboardingIsi(
    state: OnboardingUiState,
    onPilih: (PilihanTarget) -> Unit,
    onPengingat: (Boolean) -> Unit,
    onLanjut: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(PytWarna.permukaan).statusBarsPadding().navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painterResource(R.drawable.ill_pyt_wajah), stringResource(R.string.cd_pyt),
                    Modifier.size(120.dp, 118.dp).clip(PytBentuk.r24).background(latarLangitM11), contentScale = ContentScale.Crop,
                )
                Text(
                    stringResource(R.string.onboarding_tanya),
                    Modifier.padding(bottom = 24.dp)
                        .background(PytWarna.isianLatar, BALON)
                        .border(2.dp, PytWarna.pernyataanGaris, BALON)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    style = teks(16.sp).copy(lineHeight = 1.35.em), color = PytWarna.teks,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PilihanTarget.entries.forEach { p -> TombolPilihanTarget(p, p == state.pilihan) { onPilih(p) } }
            }
            val status = stringResource(if (state.pengingat) R.string.cd_aktif else R.string.cd_nonaktif)
            Row(
                Modifier.fillMaxWidth().clip(PytBentuk.r18).background(PytWarna.chipPerintahBaruLatar)
                    .barisKetuk({ onPengingat(!state.pengingat) }, Role.Switch)
                    .semantics { stateDescription = status }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IkonGaris(PytIkon.lonceng, null, PytWarna.statXpNilai, ukuran = 24.dp)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.onboarding_pengingat), style = teks(15.sp, FontWeight.Black), color = PytWarna.teks)
                    Text(stringResource(R.string.onboarding_pengingat_jam, formatJam(state.jamPengingat)), style = teks(13.sp, FontWeight.Bold), color = PytWarna.pengingatTeks)
                }
                Sakelar(state.pengingat, lebar = 52.dp)
            }
        }
        Spacer(Modifier.heightIn(min = 16.dp))
        TombolTebal(stringResource(R.string.onboarding_lanjut), onLanjut, Modifier.fillMaxWidth(), bentuk = PytBentuk.r18)
    }
}

/** Satu pilihan target: garis 2, garis bawah 5, radius 18 (Onboarding.dc.html). */
@Composable
fun TombolPilihanTarget(p: PilihanTarget, dipilih: Boolean, onClick: () -> Unit) {
    val garis = if (dipilih) PytWarna.primer else PytWarna.pilihanGaris
    val latar = if (dipilih) PytWarna.jenisBiruLatar else PytWarna.permukaan
    Box(
        Modifier.fillMaxWidth().clip(PytBentuk.r18).background(garis)
            .selectable(dipilih, onClick = onClick, role = Role.RadioButton, interactionSource = null, indication = null)
            .padding(start = 2.dp, top = 2.dp, end = 2.dp, bottom = 5.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().background(latar, DALAM).heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(namaTarget(p), style = teks(16.sp, FontWeight.Black), color = if (dipilih) PytWarna.jenisBiruTeks else PytWarna.teks)
            Text(
                stringResource(R.string.onboarding_pilihan, p.menit, p.xp),
                style = teks(16.sp, if (dipilih) FontWeight.ExtraBold else FontWeight.Bold),
                color = if (dipilih) PytWarna.jenisBiruTeks else PytWarna.teksAbu,
            )
        }
    }
}

private val BALON = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 4.dp)
private val DALAM = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 14.dp, bottomStart = 14.dp)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingPreview() {
    PytTheme { OnboardingIsi(OnboardingUiState(), {}, {}, {}) }
}
