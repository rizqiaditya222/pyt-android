package com.pyt.app.presentation.masuk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.repository.AuthRepository
import com.pyt.app.domain.repository.GalatMasuk
import com.pyt.app.domain.repository.HasilMasuk
import com.pyt.app.domain.repository.SesiRepository
import com.pyt.app.domain.usecase.GalatEmail
import com.pyt.app.domain.usecase.GalatSandi
import com.pyt.app.domain.usecase.SinkronkanData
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
    /** Galat dari server atau Credential Manager, tampil di bawah tombol. */
    val galatMasuk: GalatMasuk? = null,
    val sedangMasuk: Boolean = false,
    val tujuan: TujuanMasuk? = null,
)

/** Masuk dengan email (`POST /auth/masuk`) dan Google (`POST /auth/google`, ID token dari Credential Manager). */
@HiltViewModel
class MasukViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val sesi: SesiRepository,
    private val validasi: ValidasiMasuk,
    private val sinkronkan: SinkronkanData,
) : ViewModel() {

    private val _state = MutableStateFlow(MasukUiState())
    val state: StateFlow<MasukUiState> = _state.asStateFlow()

    fun ubahEmail(nilai: String) = _state.update { it.copy(email = nilai, galatEmail = null, galatMasuk = null) }
    fun ubahSandi(nilai: String) = _state.update { it.copy(sandi = nilai, galatSandi = null, galatMasuk = null) }

    fun masukEmail() {
        val s = _state.value
        val hasil = validasi(s.email, s.sandi)
        _state.update { it.copy(galatEmail = hasil.email, galatSandi = hasil.sandi) }
        if (hasil.sah) jalankan { auth.masukEmail(s.email.trim(), s.sandi) }
    }

    /** Dipanggil layar setelah Credential Manager memberi ID token. */
    fun masukGoogle(idToken: String) = jalankan { auth.masukGoogle(idToken) }

    /** Credential Manager gagal atau belum diatur. Dibatalkan pemain tidak dianggap galat. */
    fun googleGagal(galat: GalatMasuk) = _state.update { it.copy(galatMasuk = galat) }

    fun navigasiSelesai() = _state.update { it.copy(tujuan = null) }

    private fun jalankan(panggil: suspend () -> HasilMasuk) {
        if (_state.value.sedangMasuk) return
        _state.update { it.copy(sedangMasuk = true, galatMasuk = null) }
        viewModelScope.launch {
            when (val hasil = panggil()) {
                is HasilMasuk.Berhasil -> {
                    // Peta dan level akun ini diambil dulu, agar Peta langsung menampilkan progres server.
                    sinkronkan()
                    val tujuan = if (sesi.ceritaDilihat.first()) TujuanMasuk.PETA else TujuanMasuk.CERITA
                    _state.update { it.copy(sedangMasuk = false, tujuan = tujuan, sandi = "") }
                }
                is HasilMasuk.Gagal -> _state.update { s ->
                    when (hasil.galat) {
                        // Validasi lokal seharusnya sudah menangkap ini. Tampilkan di isiannya.
                        GalatMasuk.EMAIL_TIDAK_VALID -> s.copy(sedangMasuk = false, galatEmail = GalatEmail.TIDAK_VALID)
                        GalatMasuk.SANDI_TIDAK_VALID -> s.copy(sedangMasuk = false, galatSandi = GalatSandi.TERLALU_PENDEK)
                        else -> s.copy(sedangMasuk = false, galatMasuk = hasil.galat)
                    }
                }
            }
        }
    }
}
