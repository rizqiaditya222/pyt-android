package com.pyt.app.presentation.peta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.Peta
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.AuthRepository
import com.pyt.app.domain.repository.HasilKeluar
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.SesiRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.usecase.SusunPeta
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import com.pyt.app.presentation.peragaan.RiveKontrak
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PetaUiState(
    val peta: Peta? = null,
    /** Level di kartu bawah: level aktif, atau node yang diketuk pemain. */
    val dipilih: LevelPeta? = null,
    /** Ekspresi Pyt kecil di node aktif: gembira setelah level baru selesai, selain itu netral (docs/04). */
    val ekspresiPyt: String = RiveKontrak.Ekspresi.NETRAL,
    /** Dialog akun (tombol akun di kepala peta), null bila tertutup. */
    val akun: AkunUiState? = null,
)

data class AkunUiState(
    val email: String? = null,
    val sedangKeluar: Boolean = false,
    /** Keluar ditahan karena masih ada hasil di antrean dan server tidak terjangkau. */
    val belumTerkirim: Boolean = false,
)

@HiltViewModel
class PetaViewModel @Inject constructor(
    private val katalog: KatalogRepository,
    private val levelRepo: LevelRepository,
    private val progres: ProgresRepository,
    private val susunPeta: SusunPeta,
    private val sesi: SesiRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(PetaUiState())
    val state: StateFlow<PetaUiState> = _state.asStateFlow()

    /** Id level yang diketuk pemain. Diatur ulang setiap kali status progres berubah. */
    private var pilihanPemain: String? = null

    init {
        viewModelScope.launch {
            val bab = katalog.bab()
            val level = katalog.level()
            val jumlahSoal = level.filter { it.tersedia }.mapNotNull { info ->
                runCatching { info.id to levelRepo.level(info.id).puzzle.size }
                    .onFailure { Log.e(TAG, "Gagal memuat ${info.id}", it) }
                    .getOrNull()
            }.toMap()
            var statusLama: Map<String, StatusLevel>? = null
            combine(progres.status, progres.levelBaruSelesai, ::Pair).collect { (status, baruSelesai) ->
                val peta = susunPeta(bab, level, status, jumlahSoal)
                // Node yang diketuk pemain hanya bertahan sampai progres berubah. Setelah level selesai,
                // kartu kembali ke level aktif (uji perangkat 2026-12-02: kartu tertahan di L02 "Ulangi").
                if (status != statusLama) pilihanPemain = null
                statusLama = status
                _state.update { s ->
                    val dipilihBaru = pilihanPemain?.let { id -> peta.level.firstOrNull { it.info.id == id } }
                    s.copy(
                        peta = peta,
                        dipilih = dipilihBaru ?: peta.levelAktif,
                        ekspresiPyt = if (baruSelesai != null) RiveKontrak.Ekspresi.GEMBIRA else RiveKontrak.Ekspresi.NETRAL,
                    )
                }
            }
        }
    }

    fun pilih(level: LevelPeta) {
        pilihanPemain = level.info.id
        _state.update { it.copy(dipilih = level) }
    }

    fun bukaAkun() {
        _state.update { it.copy(akun = AkunUiState()) }
        viewModelScope.launch {
            val email = sesi.email.first()
            _state.update { s -> s.copy(akun = s.akun?.copy(email = email)) }
        }
    }

    fun tutupAkun() = _state.update { if (it.akun?.sedangKeluar == true) it else it.copy(akun = null) }

    /** Berhasil keluar: sesi terhapus, lalu NavGraph membawa pemain ke PilihMasuk. */
    fun keluar() {
        if (_state.value.akun?.sedangKeluar != false) return
        _state.update { it.copy(akun = it.akun?.copy(sedangKeluar = true, belumTerkirim = false)) }
        viewModelScope.launch {
            val hasil = auth.keluar()
            _state.update { s ->
                when (hasil) {
                    HasilKeluar.BERHASIL -> s.copy(akun = null)
                    HasilKeluar.HASIL_BELUM_TERKIRIM -> s.copy(akun = s.akun?.copy(sedangKeluar = false, belumTerkirim = true))
                }
            }
        }
    }

    private companion object {
        const val TAG = "Peta"
    }
}
