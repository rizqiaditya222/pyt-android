package com.pyt.app.presentation.materi

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.LatihanRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.usecase.PilihMateri
import com.pyt.app.presentation.navigation.Rute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MateriUiState(
    val levelId: String = "",
    val urutan: Int = 0,
    val judul: String = "",
    val kartu: List<KartuKamus> = emptyList(),
    /** Level sudah pernah selesai: materi boleh dilewati. */
    val bisaLewati: Boolean = false,
    /** Sesudah materi langsung ke misi (level tanpa soal latihan). */
    val keMisi: Boolean = false,
    val dimuat: Boolean = false,
    /** Materi selesai dibaca, dilewati, atau kosong: lanjut ke soal. */
    val selesai: Boolean = false,
)

/** Materi pengantar sebelum soal level (2026-12-06): kartu Kamus konsep level ini, digeser satu per satu. */
@HiltViewModel
class MateriViewModel @Inject constructor(
    simpan: SavedStateHandle,
    private val levelRepo: LevelRepository,
    private val latihan: LatihanRepository,
    private val progres: ProgresRepository,
    private val pilihMateri: PilihMateri,
) : ViewModel() {

    private val levelId: String = checkNotNull(simpan[Rute.ARG_LEVEL])
    private val keMisi: Boolean = simpan[Rute.ARG_KE_MISI] ?: false

    private val _state = MutableStateFlow(MateriUiState(levelId = levelId, keMisi = keMisi))
    val state: StateFlow<MateriUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                val level = levelRepo.level(levelId)
                val konsepSoal = level.soal.filterIsInstance<SoalLatihan>().map { it.konsep }
                val kartu = pilihMateri(latihan.kamus.first(), levelId, konsepSoal)
                val selesaiSebelumnya = progres.status.first()[levelId] == StatusLevel.SELESAI
                _state.update {
                    it.copy(
                        urutan = level.urutan, judul = level.judul, kartu = kartu,
                        bisaLewati = selesaiSebelumnya, dimuat = true, selesai = kartu.isEmpty(),
                    )
                }
            }.onFailure { e ->
                // Materi tidak boleh menghalangi level: langsung ke soal.
                Log.w(TAG, "Materi $levelId tidak termuat", e)
                _state.update { it.copy(selesai = true) }
            }
        }
    }

    fun lanjutKeSoal() = _state.update { it.copy(selesai = true) }

    fun navigasiSelesai() = _state.update { it.copy(selesai = false) }

    private companion object {
        const val TAG = "Materi"
    }
}
