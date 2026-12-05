package com.pyt.app.presentation.peta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.Peta
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.usecase.SusunPeta
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import com.pyt.app.presentation.peragaan.RiveKontrak
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PetaUiState(
    val peta: Peta? = null,
    /** Level di kartu bawah: level aktif, atau node yang diketuk pemain. */
    val dipilih: LevelPeta? = null,
    /** Ekspresi Pyt kecil di node aktif: gembira setelah level baru selesai, selain itu netral (docs/04). */
    val ekspresiPyt: String = RiveKontrak.Ekspresi.NETRAL,
)

@HiltViewModel
class PetaViewModel @Inject constructor(
    private val katalog: KatalogRepository,
    private val levelRepo: LevelRepository,
    private val progres: ProgresRepository,
    private val susunPeta: SusunPeta,
) : ViewModel() {

    private val _state = MutableStateFlow(PetaUiState())
    val state: StateFlow<PetaUiState> = _state.asStateFlow()

    /** Id level yang diketuk pemain. Diatur ulang setiap kali status progres berubah. */
    private var pilihanPemain: String? = null

    init {
        viewModelScope.launch {
            val jumlahSoal = mutableMapOf<String, Int>()
            var statusLama: Map<String, StatusLevel>? = null
            combine(progres.status, progres.levelBaruSelesai, ::Pair).collect { (status, baruSelesai) ->
                // Katalog dibaca ulang setiap status berubah: sinkron setelah cold start bisa membawa level baru.
                val bab = katalog.bab()
                val level = katalog.level()
                level.filter { it.tersedia && it.id !in jumlahSoal }.forEach { info ->
                    runCatching { jumlahSoal[info.id] = levelRepo.level(info.id).jumlahSoal }
                        .onFailure { Log.e(TAG, "Gagal memuat ${info.id}", it) }
                }
                val peta = susunPeta(bab, level, status, jumlahSoal.toMap())
                // Node yang diketuk pemain hanya bertahan sampai progres berubah. Setelah level selesai,
                // kartu kembali ke level aktif (uji perangkat 2026-12-02: kartu tertahan di L02 "Ulangi").
                if (status != statusLama) pilihanPemain = null
                statusLama = status
                _state.update { s ->
                    val dipilihBaru = pilihanPemain?.let { id -> peta.level.firstOrNull { it.info.id == id } }
                    s.copy(
                        peta = peta,
                        dipilih = dipilihBaru ?: peta.levelAktif,
                        ekspresiPyt = if (baruSelesai != null) RiveKontrak.Ekspresi.GEMBIRA else RiveKontrak.Ekspresi.NETRAL,
                    )
                }
            }
        }
    }

    fun pilih(level: LevelPeta) {
        pilihanPemain = level.info.id
        _state.update { it.copy(dipilih = level) }
    }

    private companion object {
        const val TAG = "Peta"
    }
}
