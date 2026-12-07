package com.pyt.app.presentation.peringkat

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.Peringkat
import com.pyt.app.domain.repository.LatihanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PeringkatUiState(val memuat: Boolean = true, val gagal: Boolean = false, val peringkat: Peringkat? = null)

/** Peringkat pekan ini (Peringkat.dc.html, docs/08 M13, K23). */
@HiltViewModel
class PeringkatViewModel @Inject constructor(
    private val latihan: LatihanRepository,
    private val pencatat: com.pyt.app.domain.log.PencatatLog = com.pyt.app.domain.log.PencatatLog.Kosong,
) : ViewModel() {
    private val _state = MutableStateFlow(PeringkatUiState())
    val state: StateFlow<PeringkatUiState> = _state.asStateFlow()

    fun muat() {
        _state.update { it.copy(memuat = it.peringkat == null, gagal = false) }
        viewModelScope.launch {
            try {
                val p = latihan.peringkat()
                _state.update { PeringkatUiState(memuat = false, peringkat = p) }
                pencatat.catat(com.pyt.app.domain.log.JenisLog.PERINGKAT_DILIHAT, mapOf("id" to p.mulai.toString()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Peringkat tidak dimuat: ${e.javaClass.simpleName}")
                _state.update { it.copy(memuat = false, gagal = it.peringkat == null) }
            }
        }
    }

    private companion object {
        const val TAG = "Peringkat"
    }
}
