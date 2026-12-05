package com.pyt.app.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.repository.PengaturanRepository
import com.pyt.app.domain.repository.PenjadwalPengingat
import com.pyt.app.presentation.gamifikasi.Tampilan
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Pengaturan yang berlaku untuk seluruh aplikasi, dibaca sekali di akar NavGraph. */
@HiltViewModel
class TampilanViewModel @Inject constructor(
    pengaturan: PengaturanRepository,
    penjadwal: PenjadwalPengingat,
) : ViewModel() {

    /** Null selama DataStore belum terbaca. */
    val pengaturan: StateFlow<Pengaturan?> = pengaturan.pengaturan.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val tampilan: StateFlow<Tampilan> = pengaturan.pengaturan
        .map { Tampilan(it.animasiPyt, it.getaran, it.efekSuara) }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, Tampilan())

    init {
        // Jadwal pengingat dipasang ulang setiap aplikasi dibuka (mis. setelah zona waktu berubah).
        viewModelScope.launch {
            val a = pengaturan.pengaturan.first()
            if (a.onboardingSelesai) penjadwal.atur(a.pengingatAktif, a.jamPengingat)
        }
    }
}
