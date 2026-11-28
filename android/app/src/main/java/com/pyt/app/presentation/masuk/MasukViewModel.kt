package com.pyt.app.presentation.masuk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.repository.SesiRepository
import com.pyt.app.domain.usecase.GalatEmail
import com.pyt.app.domain.usecase.GalatSandi
import com.pyt.app.domain.usecase.ValidasiMasuk
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TujuanMasuk { CERITA, PETA }

data class MasukUiState(
    val email: String = "",
    val sandi: String = "",
    val galatEmail: GalatEmail? = null,
    val galatSandi: GalatSandi? = null,
    val sedangMasuk: Boolean = false,
    val tujuan: TujuanMasuk? = null,
)

/**
 * Masuk dengan email (UI saja di M2) dan Google.
 * M2: belum ada server, jadi masuk hanya menandai sesi lokal. Disambungkan ke endpoint auth di M5.
 */
@HiltViewModel
class MasukViewModel @Inject constructor(
    private val sesi: SesiRepository,
    private val validasi: ValidasiMasuk,
) : ViewModel() {

    private val _state = MutableStateFlow(MasukUiState())
    val state: StateFlow<MasukUiState> = _state.asStateFlow()

    fun ubahEmail(nilai: String) = _state.update { it.copy(email = nilai, galatEmail = null) }
    fun ubahSandi(nilai: String) = _state.update { it.copy(sandi = nilai, galatSandi = null) }

    fun masukEmail() {
        val s = _state.value
        val hasil = validasi(s.email, s.sandi)
        _state.update { it.copy(galatEmail = hasil.email, galatSandi = hasil.sandi) }
        if (hasil.sah) selesaiMasuk(s.email.trim())
    }

    /** M2: Credential Manager belum dipasang (M5). Sementara langsung masuk sebagai sesi lokal. */
    fun masukGoogle() = selesaiMasuk(email = "")

    fun navigasiSelesai() = _state.update { it.copy(tujuan = null) }

    private fun selesaiMasuk(email: String) {
        if (_state.value.sedangMasuk) return
        _state.update { it.copy(sedangMasuk = true) }
        viewModelScope.launch {
            sesi.masuk(email)
            val tujuan = if (sesi.ceritaDilihat.first()) TujuanMasuk.PETA else TujuanMasuk.CERITA
            _state.update { it.copy(sedangMasuk = false, tujuan = tujuan) }
        }
    }
}
