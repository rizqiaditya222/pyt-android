package com.pyt.app.data.repository

import android.util.Log
import com.pyt.app.data.kirim.PenjadwalKirim
import com.pyt.app.data.local.AntreanHasil
import com.pyt.app.data.local.AntreanHasilDao
import com.pyt.app.data.local.PetaCache
import com.pyt.app.data.local.PetaDao
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.mapper.keDto
import com.pyt.app.data.mapper.statusLevel
import com.pyt.app.data.network.PytApi
import com.pyt.app.data.network.dto.KirimHasilDto
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.repository.WaktuSesi
import com.pyt.app.domain.usecase.StatusDenganAntrean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import java.util.TimeZone
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Progres pemain (docs/02, docs/06): status dari cache `GET /peta` (Room) ditambah hasil yang masih
 * di antrean. Hasil level selalu lewat antrean, lalu dikirim oleh [PenjadwalKirim] (WorkManager).
 * Percobaan level yang sedang dimainkan cukup di memori (untuk Ringkasan dan kiriman hasil).
 */
@Singleton
class ProgresRepositoryImpl @Inject constructor(
    private val api: PytApi,
    private val petaDao: PetaDao,
    private val antreanDao: AntreanHasilDao,
    private val petaTersimpan: PetaTersimpan,
    private val sesi: SesiDataStore,
    private val katalog: KatalogRepository,
    private val statusDenganAntrean: StatusDenganAntrean,
    private val penjadwal: PenjadwalKirim,
    private val json: Json,
    private val pencatat: PencatatLog = PencatatLog.Kosong,
) : ProgresRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val status: Flow<Map<String, StatusLevel>> =
        sesi.sesi.map { it?.penggunaId }.distinctUntilChanged().flatMapLatest { penggunaId ->
            if (penggunaId == null) {
                flowOf(emptyMap())
            } else {
                combine(petaDao.amati(), antreanDao.amati(penggunaId)) { cache, antrean ->
                    val peta = cache?.takeIf { it.penggunaId == penggunaId }?.let { petaTersimpan.baca(it.isi) }
                    val nomor = peta?.level?.map { it.id to it.urutan } ?: katalog.level().map { it.id to it.nomor }
                    statusDenganAntrean(
                        statusServer = peta?.statusLevel().orEmpty(),
                        urutanLevel = nomor.sortedBy { it.second }.map { it.first },
                        selesaiDiAntrean = antrean.filter { it.selesai }.map { it.levelId },
                    )
                }
            }
        }.distinctUntilChanged()

    private val _baruSelesai = MutableStateFlow<String?>(null)
    override val levelBaruSelesai: StateFlow<String?> = _baruSelesai.asStateFlow()

    private val percobaanPerLevel = MutableStateFlow<Map<String, List<Percobaan>>>(emptyMap())
    private val percobaanSoalPerLevel = MutableStateFlow<Map<String, List<PercobaanSoal>>>(emptyMap())
    private val waktuPerLevel = MutableStateFlow<Map<String, WaktuSesi>>(emptyMap())
    private val kirimanTerakhir = MutableStateFlow<Map<String, String>>(emptyMap())

    override suspend fun mulaiLevel(levelId: String) {
        _baruSelesai.value = null
        percobaanPerLevel.update { it + (levelId to emptyList()) }
        percobaanSoalPerLevel.update { it + (levelId to emptyList()) }
        waktuPerLevel.update { it + (levelId to WaktuSesi(mulaiMs = System.currentTimeMillis())) }
        pencatat.catat(JenisLog.LEVEL_MULAI, mapOf("id_level" to levelId))
    }

    override suspend fun catatPercobaanSoal(levelId: String, percobaan: PercobaanSoal) {
        percobaanSoalPerLevel.update { it + (levelId to (it[levelId].orEmpty() + percobaan)) }
    }

    override suspend fun percobaanSoal(levelId: String): List<PercobaanSoal> = percobaanSoalPerLevel.value[levelId].orEmpty()

    override suspend fun waktuSesi(levelId: String): WaktuSesi = waktuPerLevel.value[levelId] ?: WaktuSesi()

    override suspend fun idKirimanTerakhir(levelId: String): String? = kirimanTerakhir.value[levelId]

    override suspend fun catatPercobaan(levelId: String, percobaan: Percobaan) {
        percobaanPerLevel.update { it + (levelId to (it[levelId].orEmpty() + percobaan)) }
    }

    override suspend fun percobaan(levelId: String): List<Percobaan> = percobaanPerLevel.value[levelId].orEmpty()

    override suspend fun selesaikanLevel(levelId: String) {
        _baruSelesai.value = levelId
        waktuPerLevel.update { it + (levelId to (it[levelId] ?: WaktuSesi()).copy(selesaiMs = System.currentTimeMillis())) }
        val waktu = waktuPerLevel.value[levelId]
        pencatat.catat(
            JenisLog.LEVEL_SELESAI,
            mapOf(
                "id_level" to levelId,
                "total_percobaan" to percobaan(levelId).size + percobaanSoal(levelId).size,
                "durasi_ms" to if (waktu?.mulaiMs != null && waktu.selesaiMs != null) waktu.selesaiMs - waktu.mulaiMs else null,
            ),
        )
        val s = sesi.sesiSekarang()
        if (s == null) {
            Log.w(TAG, "Level selesai tanpa sesi, hasil tidak dikirim")
            return
        }
        val kiriman = KirimHasilDto(
            idKlien = UUID.randomUUID().toString(),
            selesai = true,
            percobaan = percobaan(levelId).map { it.keDto() },
            jawabanSoal = percobaanSoal(levelId).map { it.keDto() },
            zonaWaktu = TimeZone.getDefault().id,
        )
        kirimanTerakhir.update { it + (levelId to kiriman.idKlien) }
        antreanDao.tambah(
            AntreanHasil(
                idKlien = kiriman.idKlien,
                penggunaId = s.penggunaId,
                levelId = levelId,
                selesai = true,
                isi = json.encodeToString(KirimHasilDto.serializer(), kiriman),
                dibuatMs = System.currentTimeMillis(),
            ),
        )
        penjadwal.jadwalkan()
    }

    override suspend fun segarkan(): Boolean {
        val s = sesi.sesiSekarang() ?: return false
        return try {
            val isi = api.peta().string()
            checkNotNull(petaTersimpan.baca(isi)) { "Bentuk /peta tidak dikenal" }
            // Sesi bisa berganti selama permintaan berjalan.
            if (sesi.sesiSekarang()?.penggunaId == s.penggunaId) {
                petaDao.simpan(PetaCache(penggunaId = s.penggunaId, isi = isi))
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Peta tidak bisa disegarkan: ${e.javaClass.simpleName}")
            false
        }
    }

    /** Lupakan percobaan dan tanda "baru selesai" milik pengguna sebelumnya (dipanggil saat keluar). */
    fun bersihkanMemori() {
        _baruSelesai.value = null
        percobaanPerLevel.value = emptyMap()
        percobaanSoalPerLevel.value = emptyMap()
        waktuPerLevel.value = emptyMap()
    }

    private companion object {
        const val TAG = "Progres"
    }
}
