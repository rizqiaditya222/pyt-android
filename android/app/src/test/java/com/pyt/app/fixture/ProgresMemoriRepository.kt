package com.pyt.app.fixture

import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.ProgresRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Progres palsu di memori untuk test ViewModel (implementasi M2, sebelum server). */
class ProgresMemoriRepository(
    private val katalog: KatalogRepository,
) : ProgresRepository {

    private val _status = MutableStateFlow<Map<String, StatusLevel>>(emptyMap())
    override val status: StateFlow<Map<String, StatusLevel>> = _status.asStateFlow()

    private val _baruSelesai = MutableStateFlow<String?>(null)
    override val levelBaruSelesai: StateFlow<String?> = _baruSelesai.asStateFlow()

    private val percobaanPerLevel = MutableStateFlow<Map<String, List<Percobaan>>>(emptyMap())

    override suspend fun mulaiLevel(levelId: String) {
        _baruSelesai.value = null
        percobaanPerLevel.update { it + (levelId to emptyList()) }
    }

    override suspend fun catatPercobaan(levelId: String, percobaan: Percobaan) {
        percobaanPerLevel.update { it + (levelId to (it[levelId].orEmpty() + percobaan)) }
    }

    override suspend fun percobaan(levelId: String): List<Percobaan> = percobaanPerLevel.value[levelId].orEmpty()

    override suspend fun selesaikanLevel(levelId: String) {
        val urut = katalog.level().sortedBy { it.nomor }
        val berikut = urut.getOrNull(urut.indexOfFirst { it.id == levelId } + 1)?.id
        _baruSelesai.value = levelId
        _status.update { s ->
            val baru = s + (levelId to StatusLevel.SELESAI)
            if (berikut != null && baru[berikut] != StatusLevel.SELESAI) baru + (berikut to StatusLevel.TERBUKA) else baru
        }
    }

    override suspend fun segarkan(): Boolean = true
}
