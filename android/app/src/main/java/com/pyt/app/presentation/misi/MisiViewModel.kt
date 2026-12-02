package com.pyt.app.presentation.misi

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.Misi
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.RiveKontrak
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MisiUiState(
    val levelId: String = "",
    val levelUrutan: Int = 0,
    val soal: Int = 0,
    val jumlahSoal: Int = 0,
    val misi: Misi? = null,
    val gagal: Boolean = false,
    val mulai: Boolean = false,
    /** Panggung Rive level ini, sama dengan layar Puzzle. */
    val artboard: String = RiveKontrak.Artboard.PANGGUNG_LEVEL1,
)

@HiltViewModel
class MisiViewModel @Inject constructor(
    simpan: SavedStateHandle,
    private val levelRepo: LevelRepository,
    private val progres: ProgresRepository,
) : ViewModel() {

    private val levelId: String = checkNotNull(simpan[Rute.ARG_LEVEL])
    private val soal: Int = simpan[Rute.ARG_SOAL] ?: 0

    private val _state = MutableStateFlow(
        MisiUiState(
            levelId = levelId, soal = soal,
            artboard = RiveKontrak.Artboard.PANGGUNG[levelId] ?: RiveKontrak.Artboard.PANGGUNG_LEVEL1,
        ),
    )
    val state: StateFlow<MisiUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { levelRepo.level(levelId) }
                .onSuccess { level ->
                    _state.update {
                        it.copy(levelUrutan = level.urutan, jumlahSoal = level.puzzle.size, misi = level.puzzle[soal].misi)
                    }
                }
                .onFailure { e ->
                    Log.e(TAG, "Gagal memuat $levelId", e)
                    _state.update { it.copy(gagal = true) }
                }
        }
    }

    /** Mulai soal. Soal pertama memulai level dari awal (percobaan dihitung ulang). */
    fun mulai() {
        viewModelScope.launch {
            if (soal == 0) progres.mulaiLevel(levelId)
            _state.update { it.copy(mulai = true) }
        }
    }

    fun navigasiSelesai() = _state.update { it.copy(mulai = false) }

    private companion object {
        const val TAG = "Misi"
    }
}
