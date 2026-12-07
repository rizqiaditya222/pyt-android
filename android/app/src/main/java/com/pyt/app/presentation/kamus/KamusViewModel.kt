package com.pyt.app.presentation.kamus

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LatihanRepository
import com.pyt.app.presentation.navigation.Rute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class BagianKamus(val bab: Bab?, val kartu: List<KartuKamus>)

data class KamusUiState(
    val bagian: List<BagianKamus> = emptyList(),
    val terkumpul: Int = 0,
    val total: Int = 0,
    val cari: String = "",
    /** Kartu dari level selesai terakhir, disorot "Baru!" (Kamus.dc.html). */
    val baru: Set<String> = emptySet(),
)

/** Saringan pencarian: judul, ringkasan, atau kode konsep, tanpa membedakan huruf besar-kecil. */
internal fun cocok(k: KartuKamus, cari: String): Boolean {
    val q = cari.trim()
    if (q.isEmpty()) return true
    return listOf(k.judul, k.ringkas, k.konsep).any { it.contains(q, ignoreCase = true) }
}

/** Kamus Pyt (Kamus.dc.html, docs/08 M12): 20 kartu konsep per bab, terbuka sesuai progres. */
@HiltViewModel
class KamusViewModel @Inject constructor(
    latihan: LatihanRepository,
    katalog: KatalogRepository,
) : ViewModel() {

    private val cari = MutableStateFlow("")
    private val bab = flow { emit(katalog.bab().associateBy { it.urutan }) }

    val state: StateFlow<KamusUiState> = combine(latihan.kamus, bab, cari) { kartu, bab, q ->
        val terakhir = kartu.filter { it.terbuka }.maxOfOrNull { it.level }
        KamusUiState(
            bagian = kartu.filter { cocok(it, q) }.groupBy { it.bab }.toSortedMap().map { (b, k) -> BagianKamus(bab[b], k) },
            terkumpul = kartu.count { it.terbuka },
            total = kartu.size,
            cari = q,
            baru = kartu.filter { it.terbuka && it.level == terakhir }.map { it.konsep }.toSet(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KamusUiState())

    fun ubahCari(teks: String) {
        cari.value = teks
    }
}

data class KartuKamusUiState(val kartu: KartuKamus? = null)

@HiltViewModel
class KartuKamusViewModel @Inject constructor(
    simpan: SavedStateHandle,
    latihan: LatihanRepository,
    pencatat: com.pyt.app.domain.log.PencatatLog = com.pyt.app.domain.log.PencatatLog.Kosong,
) : ViewModel() {
    private val konsep: String = checkNotNull(simpan[Rute.ARG_KONSEP])

    init {
        pencatat.catat(com.pyt.app.domain.log.JenisLog.KARTU_KAMUS_DIBUKA, mapOf("id" to konsep))
    }

    val state: StateFlow<KartuKamusUiState> = latihan.kamus
        .map { daftar -> KartuKamusUiState(daftar.firstOrNull { it.konsep == konsep }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KartuKamusUiState())
}
