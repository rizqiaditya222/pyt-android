package com.pyt.app.presentation.latihan

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.RiveKontrak
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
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
    pencatat: com.pyt.app.domain.log.PencatatLog = com.pyt.app.domain.log.PencatatLog.Kosong,
) : PemutarSoalViewModel(
    nilai,
    LatihanUiState(
        levelId = checkNotNull(simpan[Rute.ARG_LEVEL]),
        artboard = RiveKontrak.Artboard.PANGGUNG[simpan[Rute.ARG_LEVEL]] ?: RiveKontrak.Artboard.PANGGUNG_LEVEL1,
    ),
    pencatat,
) {

    private val levelId: String = checkNotNull(simpan[Rute.ARG_LEVEL])

    init {
        viewModelScope.launch {
            runCatching {
                val level = levelRepo.level(levelId)
                Triple(level, levelRepo.jejak(levelId), progres.status.first()[levelId] == StatusLevel.SELESAI)
            }.onSuccess { (level, jejak, diulang) ->
                val asli = level.soal.filterIsInstance<SoalLatihan>()
                _state.update { it.copy(jumlahSoal = level.soal.size) }
                if (asli.isEmpty()) {
                    _state.update { it.copy(keMisi = true) }
                } else {
                    // Main pertama memakai soal asli; level yang diulang memakai varian acak bila ada (docs/05 §Varian soal).
                    val varian = asli.associate { s ->
                        val n = level.varianSoal[s.id]?.size ?: 0
                        s.id to if (diulang && n > 0) 1 + acak.nextInt(n) else 0
                    }
                    val latihan = asli.map { s -> level.soalVarian(s.id, varian.getValue(s.id)) ?: s }
                    val peragaan = asli.mapNotNull { s ->
                        jejak.peragaanSoal[s.id]?.getOrNull(varian.getValue(s.id))?.let { s.id to it }
                    }.toMap()
                    mulai(latihan, jejak.latihan, peragaan, varian.filterValues { it > 0 })
                }
            }.onFailure { e ->
                Log.e(TAG, "Gagal memuat $levelId", e)
                pencatat.catat(com.pyt.app.domain.log.JenisLog.GALAT_APLIKASI, mapOf("kode" to "gagal_muat_level", "layar" to "latihan", "pesan_singkat" to e.javaClass.simpleName))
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
