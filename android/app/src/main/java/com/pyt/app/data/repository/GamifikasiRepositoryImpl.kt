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
import com.pyt.app.data.network.dto.MakanApelDto
import com.pyt.app.data.network.dto.FotoProfilDto
import com.pyt.app.data.network.dto.ProfilDto
import com.pyt.app.data.network.dto.TargetDto
import com.pyt.app.data.network.dto.TutorialDto
import com.pyt.app.domain.model.BagianTutorial
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.GalatMakan
import com.pyt.app.domain.model.GalatPeti
import com.pyt.app.domain.model.HasilBukaPeti
import com.pyt.app.domain.model.HasilPeti
import com.pyt.app.domain.model.HasilBeriMakan
import com.pyt.app.domain.model.HasilMakan
import com.pyt.app.domain.model.HasilXp
import com.pyt.app.domain.model.Lencana
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.repository.GamifikasiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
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

    override val fotoTertunda: Flow<FotoProfil?> = pengaturan.fotoTertundaFlow

    override val tutorialDilihat: Flow<Set<BagianTutorial>?> =
        combine(profil, pengaturan.tutorialTertundaFlow, pengaturan.tutorialUlangFlow) { p, tertunda, ulang ->
            p?.let { pr ->
                pr.tutorialDilihat + tertunda.mapNotNull { BagianTutorial.dariKode(it) } -
                    ulang.mapNotNull { BagianTutorial.dariKode(it) }.toSet()
            }
        }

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
            pengaturan.fotoTertunda()?.let { foto ->
                api.aturFoto(FotoProfilDto(foto.kode))
                pengaturan.aturFotoTertunda(null)
            }
            val tutorialTerkirim = pengaturan.tutorialTertunda()
            tutorialTerkirim.forEach { api.tandaiTutorial(TutorialDto(it)) }
            val sekarang = System.currentTimeMillis()
            val profilMentah = api.profil().string()
            val lencanaMentah = api.lencana().string()
            cache.simpan(CacheJson(KunciCache.PROFIL, s.penggunaId, profilMentah, sekarang))
            cache.simpan(CacheJson(KunciCache.LENCANA, s.penggunaId, lencanaMentah, sekarang))
            // Dihapus setelah profil baru tersimpan, agar tur tidak sempat muncul lagi.
            if (tutorialTerkirim.isNotEmpty()) pengaturan.hapusTutorialTertunda(tutorialTerkirim)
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

    override suspend fun aturFoto(foto: FotoProfil): Boolean {
        pengaturan.aturFotoTertunda(foto)
        return segarkan()
    }

    override suspend fun tandaiTutorial(bagian: BagianTutorial): Boolean {
        pengaturan.tambahTutorialTertunda(bagian.kode)
        return segarkan()
    }

    override suspend fun ulangiTutorial() = pengaturan.aturTutorialUlang(BagianTutorial.entries.map { it.kode }.toSet())

    override suspend fun aturTargetNanti(xp: Int) = pengaturan.aturTargetTertunda(xp)

    override suspend fun beriMakan(idKlien: String): HasilBeriMakan = try {
        val h = api.beriMakan(MakanApelDto(idKlien))
        // Profil (apel, XP) di cache diperbarui di belakang; kegagalannya tidak membatalkan hasil.
        segarkan()
        HasilBeriMakan.Berhasil(HasilMakan(h.xpDidapat, h.totalXp, h.apel, h.apelDimakan, h.poinApel))
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        HasilBeriMakan.Gagal(if (e.code() == 409) GalatMakan.APEL_KURANG else GalatMakan.LAINNYA)
    } catch (e: IOException) {
        HasilBeriMakan.Gagal(GalatMakan.TANPA_KONEKSI)
    } catch (e: Exception) {
        Log.w(TAG, "Memberi makan gagal: ${e.javaClass.simpleName}")
        HasilBeriMakan.Gagal(GalatMakan.LAINNYA)
    }

    override suspend fun bukaPeti(): HasilBukaPeti = try {
        val h = api.bukaPeti()
        segarkan()
        HasilBukaPeti.Berhasil(HasilPeti(h.baru, h.bonus, h.apelDidapat, h.apel, h.poinApel))
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        HasilBukaPeti.Gagal(if (e.code() == 409) GalatPeti.BELUM_PENUH else GalatPeti.LAINNYA)
    } catch (e: IOException) {
        HasilBukaPeti.Gagal(GalatPeti.TANPA_KONEKSI)
    } catch (e: Exception) {
        Log.w(TAG, "Membuka peti gagal: ${e.javaClass.simpleName}")
        HasilBukaPeti.Gagal(GalatPeti.LAINNYA)
    }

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
        apelDidapat = apelDidapat,
        apel = apel,
        poinApel = poinApel,
    )
}
