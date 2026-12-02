package com.pyt.app.presentation.loading

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.SesiRepository
import com.pyt.app.domain.usecase.SinkronkanData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TujuanLoading { PILIH_MASUK, PETA }

data class LoadingUiState(
    val progres: Float = 0f,
    val tujuan: TujuanLoading? = null,
    val gagal: Boolean = false,
)

/**
 * Bila sudah masuk: segarkan peta dan level dari server (luring: pakai cache/assets).
 * Lalu muat level yang tersedia ke memori agar peragaan langsung mulai saat Jalankan (KNF-03).
 */
@HiltViewModel
class LoadingViewModel @Inject constructor(
    private val katalog: KatalogRepository,
    private val level: LevelRepository,
    private val sesi: SesiRepository,
    private val sinkronkan: SinkronkanData,
) : ViewModel() {

    private val _state = MutableStateFlow(LoadingUiState())
    val state: StateFlow<LoadingUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching {
                val sudahMasuk = sesi.sudahMasuk.first()
                if (sudahMasuk) sinkronkan { p -> _state.update { it.copy(progres = p * BAGIAN_SINKRON) } }
                val tersedia = katalog.level().filter { it.tersedia }
                tersedia.forEachIndexed { i, info ->
                    level.level(info.id)
                    level.jejak(info.id)
                    val p = (i + 1f) / tersedia.size
                    _state.update { it.copy(progres = BAGIAN_SINKRON + p * (1f - BAGIAN_SINKRON)) }
                }
                if (sudahMasuk) TujuanLoading.PETA else TujuanLoading.PILIH_MASUK
            }.onSuccess { tujuan ->
                _state.update { it.copy(progres = 1f, tujuan = tujuan) }
            }.onFailure { e ->
                Log.e(TAG, "Gagal memuat data level", e)
                _state.update { it.copy(gagal = true) }
            }
        }
    }

    private companion object {
        const val TAG = "Loading"
        const val BAGIAN_SINKRON = 0.5f
    }
}
