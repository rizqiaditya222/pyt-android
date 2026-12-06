package com.pyt.app.presentation.pembuka

import com.pyt.app.presentation.peragaan.PapanNilai
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.AturanXp
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.model.PERKIRAAN_MENIT_LEVEL
import com.pyt.app.domain.model.SoalLatihan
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

/** Tujuan setelah Mulai: soal latihan, atau langsung misi bila level belum punya soal latihan. */
enum class TujuanPembuka { LATIHAN, MISI }

data class PembukaUiState(
    val levelId: String = "",
    val artboard: String = RiveKontrak.Artboard.PANGGUNG_LEVEL1,
    val urutan: Int = 0,
    val bab: Int = 0,
    val judul: String = "",
    /** Kalimat Pyt dari `adeganPembuka`, tampil sebagai balon ucapan. */
    val balon: String? = null,
    /** Papan nilai di panggung (L10: `angka = 7`), `null` bila level ini tidak punya papan. */
    val papan: Pair<String, String>? = null,
    val perintahBaru: List<String> = emptyList(),
    val jumlahLatihan: Int = 0,
    val menit: Int = PERKIRAAN_MENIT_LEVEL,
    val xpMaksimal: Int = 0,
    val dimuat: Boolean = false,
    val tujuan: TujuanPembuka? = null,
    val gagal: Boolean = false,
)

/** Pembuka level (PembukaLevel.dc.html, docs/08 M8): memulai sesi 7 soal. */
@HiltViewModel
class PembukaViewModel @Inject constructor(
    simpan: SavedStateHandle,
    private val levelRepo: LevelRepository,
    private val progres: ProgresRepository,
) : ViewModel() {

    private val levelId: String = checkNotNull(simpan[Rute.ARG_LEVEL])

    private val _state = MutableStateFlow(
        PembukaUiState(levelId = levelId, artboard = RiveKontrak.Artboard.PANGGUNG[levelId] ?: RiveKontrak.Artboard.PANGGUNG_LEVEL1),
    )
    val state: StateFlow<PembukaUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { levelRepo.level(levelId) }
                .onSuccess { level -> _state.update { dariLevel(it, level) } }
                .onFailure { e ->
                    Log.e(TAG, "Gagal memuat $levelId", e)
                    _state.update { it.copy(gagal = true) }
                }
        }
    }

    /** Mulai level dari awal: percobaan dan jawaban sesi sebelumnya tidak dihitung lagi. */
    fun mulai() {
        val s = _state.value
        if (!s.dimuat) return
        viewModelScope.launch {
            progres.mulaiLevel(levelId)
            _state.update { it.copy(tujuan = if (s.jumlahLatihan > 0) TujuanPembuka.LATIHAN else TujuanPembuka.MISI) }
        }
    }

    fun navigasiSelesai() = _state.update { it.copy(tujuan = null) }

    companion object {
        private const val TAG = "Pembuka"
        const val PEMBICARA_PYT = "Pyt"

        fun dariLevel(awal: PembukaUiState, level: Level): PembukaUiState {
            val latihan = level.soal.count { it is SoalLatihan }
            return awal.copy(
                urutan = level.urutan,
                bab = level.bab,
                judul = level.judul,
                balon = level.adeganPembuka.lastOrNull { it.pembicara == PEMBICARA_PYT }?.teks,
                papan = PapanNilai.isi(PapanNilai.variabel(level.id), level.puzzle.firstOrNull()?.kodeAwal.orEmpty()),
                perintahBaru = level.puzzle.flatMap { it.misi.perintahBaru }.map { it.kode }.distinct(),
                jumlahLatihan = latihan,
                xpMaksimal = AturanXp.maksimal(latihan),
                dimuat = true,
            )
        }
    }
}
