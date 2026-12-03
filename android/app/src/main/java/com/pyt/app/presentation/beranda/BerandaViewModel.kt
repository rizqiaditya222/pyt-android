package com.pyt.app.presentation.beranda

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.PengaturanRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.repository.SesiRepository
import com.pyt.app.domain.usecase.SusunPeta
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class BerandaUiState(
    val nama: String = "",
    val streak: Int = 0,
    val totalXp: Int = 0,
    val telurDitemukan: Int = 0,
    val telurTotal: Int = 0,
    /** Null sampai profil pernah dimuat. */
    val target: TargetHarian? = null,
    val levelAktif: LevelPeta? = null,
    val bab: Bab? = null,
    val levelBab: List<LevelPeta> = emptyList(),
    val semuaSelesai: Boolean = false,
    val lencanaTerbuka: Int = 0,
    val lencanaTotal: Int = 0,
    /** Pengguna lama yang belum memilih target harian (K24): Onboarding tampil sekali. */
    val perluOnboarding: Boolean = false,
)

@HiltViewModel
class BerandaViewModel @Inject constructor(
    private val gamifikasi: GamifikasiRepository,
    pengaturan: PengaturanRepository,
    private val katalog: KatalogRepository,
    private val progres: ProgresRepository,
    private val susunPeta: SusunPeta,
    sesi: SesiRepository,
    private val jam: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(BerandaUiState())
    val state: StateFlow<BerandaUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(gamifikasi.profil, gamifikasi.lencana, sesi.email, pengaturan.pengaturan, gamifikasi.targetTertunda) { p, l, email, atur, tunda ->
                val hariIni = LocalDate.now(jam)
                _state.update { s ->
                    s.copy(
                        nama = email?.let(AturanGamifikasi::namaTampilan) ?: p?.email?.let(AturanGamifikasi::namaTampilan).orEmpty(),
                        streak = p?.let { AturanGamifikasi.streakHariIni(it, hariIni) } ?: 0,
                        totalXp = p?.totalXp ?: 0,
                        // Target baru yang belum terkirim sudah berlaku di layar (server memakainya setelah terkirim).
                        target = p?.let { AturanGamifikasi.targetHariIni(it, hariIni) }
                            ?.let { t -> if (tunda != null) t.copy(target = tunda, tercapai = t.xpHariIni >= tunda) else t }
                            ?: tunda?.let { TargetHarian(it, 0, false) },
                        lencanaTerbuka = l.count { it.terbuka },
                        lencanaTotal = l.size,
                        perluOnboarding = !atur.onboardingSelesai,
                    )
                }
            }.collect {}
        }
        viewModelScope.launch {
            runCatching {
                val bab = katalog.bab()
                val level = katalog.level()
                progres.status.collect { status ->
                    val peta = susunPeta(bab, level, status)
                    val semuaSelesai = peta.level.filter { it.info.tersedia }.all { it.status == StatusLevel.SELESAI }
                    _state.update { s ->
                        s.copy(
                            telurDitemukan = peta.telurDitemukan,
                            telurTotal = peta.telurTotal,
                            levelAktif = peta.levelAktif,
                            bab = peta.bab.firstOrNull { it.urutan == peta.levelAktif.info.bab },
                            levelBab = peta.level.filter { it.info.bab == peta.levelAktif.info.bab },
                            semuaSelesai = semuaSelesai,
                        )
                    }
                }
            }.onFailure { Log.e(TAG, "Gagal memuat peta", it) }
        }
    }

    /** Dipanggil setiap kali Beranda tampil: profil dan lencana dari server, cache bila luring. */
    fun segarkan() {
        viewModelScope.launch { gamifikasi.segarkan() }
    }

    private companion object {
        const val TAG = "Beranda"
    }
}
