package com.pyt.app.presentation.cerita

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.repository.SesiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Cerita pembuka 6 bagian. Hanya maju: mundur antarbagian dinonaktifkan (keputusan M0 #6),
 * karena input `prolog2` di M3 belum tentu bisa dibalik.
 */
@HiltViewModel
class CeritaViewModel @Inject constructor(
    private val simpan: SavedStateHandle,
    private val sesi: SesiRepository,
) : ViewModel() {

    val bagian: StateFlow<Int> = simpan.getStateFlow(KUNCI_BAGIAN, 0)

    fun lanjut() {
        if (bagian.value < JUMLAH_BAGIAN - 1) simpan[KUNCI_BAGIAN] = bagian.value + 1
    }

    /** Lewati atau "Beri ia nama": cerita tidak muncul lagi. */
    fun selesai(lalu: () -> Unit) {
        viewModelScope.launch {
            sesi.tandaiCeritaDilihat()
            lalu()
        }
    }

    companion object {
        const val JUMLAH_BAGIAN = 6
        private const val KUNCI_BAGIAN = "bagian"
    }
}
