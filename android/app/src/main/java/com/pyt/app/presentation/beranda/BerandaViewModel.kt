package com.pyt.app.presentation.beranda

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.LevelPeta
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class BerandaUiState(
    val nama: String = "",
    val foto: FotoProfil? = null,
    val streak: Int = 0,
    val totalXp: Int = 0,
    val streakTerbaik: Int = 0,
    /** Apel yang bisa diberikan ke Pyt (2026-12-05). */
    val apel: Int = 0,
    val telurDitemukan: Int = 0,
    val telurTotal: Int = 0,
    /** Naga yang tampil di kepala Beranda (1 = Pyt saja, 4 = sekeluarga). */
    val keluarga: Int = 1,
    /**
     * Saudara baru saja datang: Rive memutar animasi datang (`langsung` = false). Selain itu keluarga langsung
     * tampil di posisi akhir, agar animasi datang tidak terulang setiap Beranda dibuka.
     */
    val keluargaMasuk: Boolean = false,
    /** Peta sudah disusun, jadi [keluarga] bukan nilai bawaan lagi. */
    val petaDimuat: Boolean = false,
    /** Null sampai profil pernah dimuat. */
    val target: TargetHarian? = null,
    val levelAktif: LevelPeta? = null,
    val bab: Bab? = null,
    val levelBab: List<LevelPeta> = emptyList(),
    val lencanaTerbuka: Int = 0,
    val lencanaTotal: Int = 0,
    /** Pengguna lama yang belum memilih target harian (K24): Onboarding tampil sekali. */
    val perluOnboarding: Boolean = false,
)

/** Animasi `stage N` di `achievement family` 1 detik; diberi jeda sebelum kembali ke pose akhir. */
private const val ANIMASI_DATANG_MS = 2_000L

@HiltViewModel
class BerandaViewModel @Inject constructor(
    private val gamifikasi: GamifikasiRepository,
    private val pengaturan: PengaturanRepository,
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
            combine(
                _state.map { it.keluarga to it.petaDimuat }.distinctUntilChanged(),
                pengaturan.pengaturan.map { it.keluargaDilihat }.distinctUntilChanged(),
            ) { (keluarga, dimuat), dilihat -> Triple(keluarga, dimuat, dilihat) }
                .collect { (keluarga, dimuat, dilihat) ->
                    if (!dimuat || keluarga == dilihat) return@collect
                    if (keluarga > dilihat) {
                        _state.update { it.copy(keluargaMasuk = true) }
                        pengaturan.tandaiKeluargaDilihat(keluarga)
                        delay(ANIMASI_DATANG_MS)
                        _state.update { it.copy(keluargaMasuk = false) }
                    } else {
                        // Progres berkurang (mis. akun lain): saudara berikutnya tetap disambut animasi datang.
                        pengaturan.tandaiKeluargaDilihat(keluarga)
                    }
                }
        }

        viewModelScope.launch {
            combine(
                gamifikasi.profil, gamifikasi.lencana, sesi.email, pengaturan.pengaturan,
                combine(gamifikasi.targetTertunda, gamifikasi.fotoTertunda, ::Pair),
            ) { p, l, email, atur, (tunda, fotoTunda) ->
                val hariIni = LocalDate.now(jam)
                _state.update { s ->
                    s.copy(
                        nama = p?.nama ?: email?.let(AturanGamifikasi::namaTampilan) ?: p?.email?.let(AturanGamifikasi::namaTampilan).orEmpty(),
                        streak = p?.let { AturanGamifikasi.streakHariIni(it, hariIni) } ?: 0,
                        totalXp = p?.totalXp ?: 0,
                        streakTerbaik = p?.streak?.terbaik ?: 0,
                        apel = p?.apel ?: 0,
                        // Target baru yang belum terkirim sudah berlaku di layar (server memakainya setelah terkirim).
                        target = p?.let { AturanGamifikasi.targetHariIni(it, hariIni) }
                            ?.let { t -> if (tunda != null) t.copy(target = tunda, tercapai = t.xpHariIni >= tunda) else t }
                            ?: tunda?.let { TargetHarian(it, 0, false) },
                        lencanaTerbuka = l.count { it.terbuka },
                        lencanaTotal = l.size,
                        perluOnboarding = !atur.onboardingSelesai,
                        foto = fotoTunda ?: p?.fotoProfil,
                    )
                }
            }.collect {}
        }
        viewModelScope.launch {
            runCatching {
                progres.status.collect { status ->
                    // Katalog dibaca ulang setiap status berubah: sinkron pertama setelah cold start bisa membawa
                    // level baru (uji perangkat 2026-12-04: "semua level tuntas" tampil sebelum L15–L20 dimuat).
                    val peta = susunPeta(katalog.bab(), katalog.level(), status)
                    _state.update { s ->
                        s.copy(
                            telurDitemukan = peta.telurDitemukan,
                            telurTotal = peta.telurTotal,
                            keluarga = peta.keluarga,
                            petaDimuat = true,
                            levelAktif = peta.levelAktif,
                            bab = peta.bab.firstOrNull { it.urutan == peta.levelAktif.info.bab },
                            levelBab = peta.level.filter { it.info.bab == peta.levelAktif.info.bab },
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
