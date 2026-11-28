package com.pyt.app.data.repository

import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.repository.SesiRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** M2: progres di memori. Diganti server + Room di M5. */
@Singleton
class ProgresMemoriRepository @Inject constructor(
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
}

/** M2: sesi di memori. M5: DataStore (`SesiDataStore`) dan token dari server. */
@Singleton
class SesiMemoriRepository @Inject constructor() : SesiRepository {
    private val _sudahMasuk = MutableStateFlow(false)
    private val _ceritaDilihat = MutableStateFlow(false)
    override val sudahMasuk: Flow<Boolean> = _sudahMasuk.asStateFlow()
    override val ceritaDilihat: Flow<Boolean> = _ceritaDilihat.asStateFlow()

    override suspend fun masuk(email: String) {
        _sudahMasuk.value = true
    }

    override suspend fun tandaiCeritaDilihat() {
        _ceritaDilihat.value = true
    }
}
