package com.pyt.app.presentation.beranda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.GalatMakan
import com.pyt.app.domain.model.HasilBeriMakan
import com.pyt.app.domain.repository.GamifikasiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class BeriMakanUiState(
    val apel: Int = 0,
    val totalXp: Int = 0,
    /** Poin menuju apel berikutnya (0..9). */
    val poinApel: Int = 0,
    /** Null sampai profil pernah dimuat. */
    val dimuat: Boolean = false,
    val sedangMakan: Boolean = false,
    /** Naik setiap kali Pyt selesai makan: layar memicu lompat dan menampilkan +XP. */
    val nomorMakan: Int = 0,
    val xpTerakhir: Int = 0,
    val galat: GalatMakan? = null,
)

/** Layar Beri Makan (2026-12-05): satu apel diseret ke mulut Pyt = 10 XP (`POST /profil/makan`). */
@HiltViewModel
class BeriMakanViewModel @Inject constructor(
    private val gamifikasi: GamifikasiRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(BeriMakanUiState())
    val state: StateFlow<BeriMakanUiState> = _state.asStateFlow()

    /** idKlien yang belum dijawab server, dipakai ulang agar apel tidak terpotong dua kali saat dicoba lagi. */
    private var idTertunda: String? = null

    init {
        viewModelScope.launch {
            gamifikasi.profil.collect { p ->
                if (p != null) {
                    _state.update {
                        // Saat menunggu server, angka optimistis di layar tidak ditimpa cache lama.
                        if (it.sedangMakan) it else it.copy(apel = p.apel, totalXp = p.totalXp, poinApel = p.poinApel, dimuat = true)
                    }
                }
            }
        }
        viewModelScope.launch { gamifikasi.segarkan() }
    }

    /** Apel sampai di mulut Pyt. False bila tidak ada apel atau masih menunggu suapan sebelumnya. */
    fun makan(): Boolean {
        val s = _state.value
        if (s.sedangMakan || s.apel < 1) return false
        val id = idTertunda ?: UUID.randomUUID().toString().also { idTertunda = it }
        _state.update { it.copy(sedangMakan = true, galat = null, apel = it.apel - 1) }
        viewModelScope.launch {
            when (val h = gamifikasi.beriMakan(id)) {
                is HasilBeriMakan.Berhasil -> {
                    idTertunda = null
                    _state.update {
                        it.copy(
                            sedangMakan = false, apel = h.hasil.apel, totalXp = h.hasil.totalXp, poinApel = h.hasil.poinApel,
                            nomorMakan = it.nomorMakan + 1, xpTerakhir = h.hasil.xpDidapat,
                        )
                    }
                }
                is HasilBeriMakan.Gagal -> {
                    // Apel kurang berarti server sudah menolak idKlien ini; galat lain boleh dicoba ulang dengan id yang sama.
                    if (h.galat == GalatMakan.APEL_KURANG) idTertunda = null
                    _state.update {
                        it.copy(
                            sedangMakan = false, galat = h.galat,
                            apel = if (h.galat == GalatMakan.APEL_KURANG) 0 else it.apel + 1,
                        )
                    }
                }
            }
        }
        return true
    }

    fun tutupGalat() = _state.update { it.copy(galat = null) }
}
