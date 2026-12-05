package com.pyt.app.presentation.review

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.Review
import com.pyt.app.domain.model.SoalLatihan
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

data class ReviewUiState(
    val memuat: Boolean = true,
    /** Gagal memuat (biasanya luring). */
    val gagal: Boolean = false,
    val review: Review? = null,
    val bab: Map<Int, Bab> = emptyMap(),
    /** Isi soal "Sering keliru" dari data level. */
    val soalKeliru: SoalLatihan? = null,
)

/** Mode Review di tab Latihan (Review.dc.html, docs/08 M12). */
@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val latihan: LatihanRepository,
    private val katalog: KatalogRepository,
    private val level: LevelRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    /** Dipanggil setiap layar tampil, agar ringkasan ikut berubah setelah sesi Review. */
    fun muat() {
        _state.update { it.copy(memuat = it.review == null, gagal = false) }
        viewModelScope.launch {
            try {
                val r = latihan.review()
                val bab = katalog.bab().associateBy { it.urutan }
                val keliru = r.seringKeliru?.soal?.let { ref ->
                    runCatching { level.level(ref.levelId).soal.filterIsInstance<SoalLatihan>().firstOrNull { it.id == ref.soalId } }.getOrNull()
                }
                _state.update { ReviewUiState(memuat = false, review = r, bab = bab, soalKeliru = keliru) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Review tidak dimuat: ${e.javaClass.simpleName}")
                _state.update { it.copy(memuat = false, gagal = it.review == null) }
            }
        }
    }

    private companion object {
        const val TAG = "Review"
    }
}
