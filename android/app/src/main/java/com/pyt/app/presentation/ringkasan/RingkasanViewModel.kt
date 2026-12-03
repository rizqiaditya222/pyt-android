package com.pyt.app.presentation.ringkasan

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.Ringkasan
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.usecase.HitungRingkasan
import com.pyt.app.domain.usecase.SusunPeta
import com.pyt.app.presentation.navigation.Rute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RingkasanUiState(
    val ringkasan: Ringkasan? = null,
    val bab: Bab? = null,
    val levelBab: List<LevelPeta> = emptyList(),
) {
    val levelBabSelesai: Int get() = levelBab.count { it.status == StatusLevel.SELESAI }

    /** Nomor level bab yang belum selesai, untuk teks "Selesaikan level 2 dan 3 ...". */
    val nomorBelumSelesai: List<Int> get() = levelBab.filter { it.status != StatusLevel.SELESAI }.map { it.info.nomor }
}

@HiltViewModel
class RingkasanViewModel @Inject constructor(
    simpan: SavedStateHandle,
    private val levelRepo: LevelRepository,
    private val katalog: KatalogRepository,
    private val progres: ProgresRepository,
    private val hitung: HitungRingkasan,
    private val susunPeta: SusunPeta,
) : ViewModel() {

    private val levelId: String = checkNotNull(simpan[Rute.ARG_LEVEL])

    private val _state = MutableStateFlow(RingkasanUiState())
    val state: StateFlow<RingkasanUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                val level = levelRepo.level(levelId)
                val waktu = progres.waktuSesi(levelId)
                val ringkasan = hitung(level, progres.percobaan(levelId), progres.percobaanSoal(levelId), waktu.mulaiMs, waktu.selesaiMs)
                val peta = susunPeta(katalog.bab(), katalog.level(), progres.status.first())
                RingkasanUiState(
                    ringkasan = ringkasan,
                    bab = peta.bab.firstOrNull { it.urutan == level.bab },
                    levelBab = peta.level.filter { it.info.bab == level.bab },
                )
            }.onSuccess { s -> _state.value = s }
                .onFailure { e -> Log.e(TAG, "Gagal menghitung ringkasan $levelId", e) }
        }
    }

    private companion object {
        const val TAG = "Ringkasan"
    }
}
