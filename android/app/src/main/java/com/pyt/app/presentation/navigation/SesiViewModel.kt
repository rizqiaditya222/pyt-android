package com.pyt.app.presentation.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.domain.repository.SesiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Status masuk untuk NavGraph. Null selama DataStore belum terbaca. */
@HiltViewModel
class SesiViewModel @Inject constructor(sesi: SesiRepository, val pencatat: PencatatLog) : ViewModel() {
    val sudahMasuk: StateFlow<Boolean?> = sesi.sudahMasuk.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
