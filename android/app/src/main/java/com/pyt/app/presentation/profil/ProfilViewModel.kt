package com.pyt.app.presentation.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.SesiRepository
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

data class ProfilUiState(
    val nama: String = "",
    val profil: Profil? = null,
    val hariIni: LocalDate = LocalDate.MIN,
    /** Streak yang masih berlaku hari ini (profil cache bisa dari kemarin). */
    val streak: Int = 0,
    val levelTotal: Int = 0,
    /** Profil belum pernah termuat dan pemuatan terakhir gagal. */
    val gagal: Boolean = false,
    val foto: FotoProfil? = null,
)

@HiltViewModel
class ProfilViewModel @Inject constructor(
    private val gamifikasi: GamifikasiRepository,
    private val katalog: KatalogRepository,
    sesi: SesiRepository,
    private val jam: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfilUiState())
    val state: StateFlow<ProfilUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val total = runCatching { katalog.level().size }.getOrDefault(0)
            _state.update { it.copy(levelTotal = total) }
        }
        viewModelScope.launch {
            combine(gamifikasi.profil, sesi.email, gamifikasi.fotoTertunda, ::Triple).collect { (p, email, tunda) ->
                val hariIni = LocalDate.now(jam)
                _state.update {
                    it.copy(
                        nama = p?.nama ?: (email ?: p?.email)?.let(AturanGamifikasi::namaTampilan).orEmpty(),
                        profil = p,
                        hariIni = hariIni,
                        streak = p?.let { pr -> AturanGamifikasi.streakHariIni(pr, hariIni) } ?: 0,
                        gagal = it.gagal && p == null,
                        // Foto yang belum terkirim sudah berlaku di layar (terkirim saat segarkan berikutnya).
                        foto = tunda ?: p?.fotoProfil,
                    )
                }
            }
        }
    }

    fun pilihFoto(foto: FotoProfil) {
        viewModelScope.launch { gamifikasi.aturFoto(foto) }
    }

    fun segarkan() {
        viewModelScope.launch {
            val berhasil = gamifikasi.segarkan()
            _state.update { it.copy(gagal = !berhasil && it.profil == null) }
        }
    }
}
