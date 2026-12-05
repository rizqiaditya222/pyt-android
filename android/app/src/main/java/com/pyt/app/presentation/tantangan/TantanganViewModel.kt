package com.pyt.app.presentation.tantangan

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.Tantangan
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LatihanRepository
import com.pyt.app.domain.repository.LevelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Satu baris daftar tantangan: jenis soal dan konsep bab asalnya ("Tebak output · Variabel"). */
data class BarisTantangan(val soal: SoalLatihan, val konsepBab: String)

data class TantanganUiState(
    val memuat: Boolean = true,
    val gagal: Boolean = false,
    val tantangan: Tantangan? = null,
    val baris: List<BarisTantangan> = emptyList(),
)

/** Tantangan Harian (Tantangan.dc.html, docs/08 M12). */
@HiltViewModel
class TantanganViewModel @Inject constructor(
    private val latihan: LatihanRepository,
    private val katalog: KatalogRepository,
    private val level: LevelRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(TantanganUiState())
    val state: StateFlow<TantanganUiState> = _state.asStateFlow()

    fun muat() {
        _state.update { it.copy(memuat = it.tantangan == null, gagal = false) }
        viewModelScope.launch {
            try {
                val t = latihan.tantangan()
                val bab = katalog.bab().associate { it.urutan to it.konsep }
                val babLevel = katalog.level().associate { it.id to it.bab }
                val baris = t.soal.mapNotNull { ref ->
                    val s = level.level(ref.levelId).soal.filterIsInstance<SoalLatihan>().firstOrNull { it.id == ref.soalId }
                    s?.let { BarisTantangan(it, bab[babLevel[ref.levelId]].orEmpty()) }
                }
                _state.update { TantanganUiState(memuat = false, tantangan = t, baris = baris) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Tantangan tidak dimuat: ${e.javaClass.simpleName}")
                _state.update { it.copy(memuat = false, gagal = it.tantangan == null) }
            }
        }
    }

    private companion object {
        const val TAG = "Tantangan"
    }
}
