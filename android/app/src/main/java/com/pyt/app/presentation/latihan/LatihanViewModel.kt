package com.pyt.app.presentation.latihan

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.RiveKontrak
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Soal latihan S1–S6 satu level, lalu ulangan soal yang salah sampai benar (docs/08 K20).
 * Setiap jawaban dicatat sebagai [PercobaanSoal] dan ikut terkirim bersama hasil level.
 */
@HiltViewModel
class LatihanViewModel @Inject constructor(
    simpan: SavedStateHandle,
    private val levelRepo: LevelRepository,
    private val progres: ProgresRepository,
    nilai: NilaiJawaban,
) : PemutarSoalViewModel(
    nilai,
    LatihanUiState(
        levelId = checkNotNull(simpan[Rute.ARG_LEVEL]),
        artboard = RiveKontrak.Artboard.PANGGUNG[simpan[Rute.ARG_LEVEL]] ?: RiveKontrak.Artboard.PANGGUNG_LEVEL1,
    ),
) {

    private val levelId: String = checkNotNull(simpan[Rute.ARG_LEVEL])

    init {
        viewModelScope.launch {
            runCatching {
                val level = levelRepo.level(levelId)
                level to levelRepo.jejak(levelId)
            }.onSuccess { (level, jejak) ->
                val latihan = level.soal.filterIsInstance<SoalLatihan>()
                _state.update { it.copy(jumlahSoal = level.soal.size) }
                if (latihan.isEmpty()) {
                    _state.update { it.copy(keMisi = true) }
                } else {
                    mulai(latihan, jejak.latihan, jejak.peragaanSoal.mapNotNull { (id, v) -> v.firstOrNull()?.let { id to it } }.toMap())
                }
            }.onFailure { e ->
                Log.e(TAG, "Gagal memuat $levelId", e)
                _state.update { it.copy(gagal = true) }
            }
        }
    }

    override fun catat(soal: SoalLatihan, percobaan: PercobaanSoal) {
        viewModelScope.launch { progres.catatPercobaanSoal(levelId, percobaan) }
    }

    override fun selesai() = _state.update { it.copy(keMisi = true) }

    fun navigasiSelesai() = _state.update { it.copy(keMisi = false) }

    private companion object {
        const val TAG = "Latihan"
    }
}
