package com.pyt.app.data.repository

import android.util.Log
import com.pyt.app.data.local.CacheJson
import com.pyt.app.data.local.CacheJsonDao
import com.pyt.app.data.local.PengaturanDataStore
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.mapper.keDomain
import com.pyt.app.data.network.PytApi
import com.pyt.app.data.network.dto.DaftarLencanaDto
import com.pyt.app.data.network.dto.HasilDiterimaDto
import com.pyt.app.data.network.dto.ProfilDto
import com.pyt.app.data.network.dto.TargetDto
import com.pyt.app.domain.model.HasilXp
import com.pyt.app.domain.model.Lencana
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.repository.GamifikasiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/** Kunci cache_json (M11). */
internal object KunciCache {
    const val PROFIL = "profil"
    const val LENCANA = "lencana"
    fun hasil(idKlien: String) = "hasil:$idKlien"
}

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class GamifikasiRepositoryImpl @Inject constructor(
    private val api: PytApi,
    private val cache: CacheJsonDao,
    private val sesi: SesiDataStore,
    private val pengaturan: PengaturanDataStore,
    private val json: Json,
) : GamifikasiRepository {

    /** Cache [kunci] milik pengguna yang sedang masuk saja. */
    private fun milikPengguna(kunci: String): Flow<CacheJson?> = sesi.sesi.flatMapLatest { s ->
        if (s == null) flowOf(null) else cache.amati(kunci).map { it?.takeIf { c -> c.penggunaId == s.penggunaId } }
    }

    override val profil: Flow<Profil?> = milikPengguna(KunciCache.PROFIL).map { c ->
        c?.let { baca(ProfilDto.serializer(), it.isi)?.keDomain(tanggalLokal(it.diperbaruiMs)) }
    }

    override val lencana: Flow<List<Lencana>> = milikPengguna(KunciCache.LENCANA).map { c ->
        c?.let { baca(DaftarLencanaDto.serializer(), it.isi)?.lencana?.map { l -> l.keDomain() } }.orEmpty()
    }

    override val targetTertunda: Flow<Int?> = pengaturan.targetTertundaFlow

    override fun hasilXp(idKlien: String): Flow<HasilXp?> = milikPengguna(KunciCache.hasil(idKlien)).map { c ->
        c?.let { baca(HasilDiterimaDto.serializer(), it.isi)?.keHasilXp() }
    }

    override suspend fun segarkan(): Boolean {
        val s = sesi.sesiSekarang() ?: return false
        return try {
            pengaturan.targetTertunda()?.let { xp ->
                api.aturTarget(TargetDto(xp))
                pengaturan.aturTargetTertunda(null)
            }
            val sekarang = System.currentTimeMillis()
            val profilMentah = api.profil().string()
            val lencanaMentah = api.lencana().string()
            cache.simpan(CacheJson(KunciCache.PROFIL, s.penggunaId, profilMentah, sekarang))
            cache.simpan(CacheJson(KunciCache.LENCANA, s.penggunaId, lencanaMentah, sekarang))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Profil tidak diperbarui: ${e.javaClass.simpleName}")
            false
        }
    }

    override suspend fun aturTarget(xp: Int): Boolean {
        pengaturan.aturTargetTertunda(xp)
        return segarkan()
    }

    override suspend fun aturTargetNanti(xp: Int) = pengaturan.aturTargetTertunda(xp)

    private fun <T> baca(serializer: kotlinx.serialization.KSerializer<T>, isi: String): T? =
        runCatching { json.decodeFromString(serializer, isi) }
            .onFailure { Log.w(TAG, "Cache tidak terbaca: ${it.javaClass.simpleName}") }
            .getOrNull()

    private fun tanggalLokal(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()

    private companion object {
        const val TAG = "GamifikasiRepository"
    }
}

/** XP resmi, atau null bila server belum mengirim bagian gamifikasi. */
internal fun HasilDiterimaDto.keHasilXp(): HasilXp? {
    val xp = xpDidapat ?: return null
    return HasilXp(
        xpDidapat = xp,
        rincian = rincianXp.map { it.keDomain() },
        streak = (streak ?: return null).keDomain(),
        targetHarian = (targetHarian ?: return null).keDomain(),
        targetTercapai = targetTercapai,
        lencanaBaru = lencanaBaru.map { it.keDomain() },
    )
}
