package com.pyt.app.data.kirim

import android.util.Log
import com.pyt.app.data.local.AntreanHasilDao
import com.pyt.app.data.local.CacheJson
import com.pyt.app.data.local.CacheJsonDao
import com.pyt.app.data.local.PetaCache
import com.pyt.app.data.local.PetaDao
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.network.PytApi
import com.pyt.app.data.network.dto.HasilDiterimaDto
import com.pyt.app.data.network.kodeGalat
import com.pyt.app.data.repository.KunciCache
import com.pyt.app.data.repository.PetaTersimpan
import com.pyt.app.data.repository.denganStatus
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.domain.log.catatPerolehan
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Hasil satu putaran pengiriman antrean. */
enum class HasilPengiriman {
    /** Antrean pengguna ini kosong. */
    SELESAI,

    /** Gagal sementara (luring, server galat). Coba lagi nanti. */
    ULANGI,

    /** Tidak ada sesi lagi. Antrean ditinggalkan. */
    BERHENTI,
}

/**
 * Mengirim antrean hasil satu per satu, dari yang paling lama (docs/02).
 * Body dikirim apa adanya, jadi `idKlien` sama di setiap pengiriman ulang dan server tidak
 * memproses dua kali (docs/06). Hasil yang ditolak permanen (4xx selain 401/429) dibuang dari
 * antrean agar tidak menghalangi hasil berikutnya.
 */
@Singleton
class PengirimAntrean @Inject constructor(
    private val api: PytApi,
    private val antreanDao: AntreanHasilDao,
    private val petaDao: PetaDao,
    private val cache: CacheJsonDao,
    private val petaTersimpan: PetaTersimpan,
    private val sesi: SesiDataStore,
    private val json: Json,
    private val pencatat: PencatatLog = PencatatLog.Kosong,
) {
    suspend fun kirimSemua(): HasilPengiriman {
        val s = sesi.sesiSekarang() ?: return HasilPengiriman.BERHENTI
        for (item in antreanDao.milik(s.penggunaId)) {
            try {
                val diterima = api.kirimHasil(item.levelId, item.isi.toRequestBody(JSON))
                terapkanKePeta(s.penggunaId, diterima)
                // XP resmi (M10) untuk Sesi Selesai, disimpan per kiriman.
                cache.simpan(
                    CacheJson(
                        KunciCache.hasil(item.idKlien), s.penggunaId,
                        json.encodeToString(HasilDiterimaDto.serializer(), diterima), System.currentTimeMillis(),
                    ),
                )
                antreanDao.hapus(item.idKlien)
                if (!diterima.duplikat) {
                    pencatat.catatPerolehan("level", diterima.xpDidapat, diterima.streak?.sekarang, diterima.lencanaBaru.map { it.kode })
                }
            } catch (e: IOException) {
                return HasilPengiriman.ULANGI
            } catch (e: HttpException) {
                val kode = e.code()
                when {
                    kode == HTTP_UNAUTHORIZED ->
                        // Authenticator sudah mencoba refresh. Tanpa sesi berarti pengguna harus masuk lagi.
                        return if (sesi.sesiSekarang() == null) HasilPengiriman.BERHENTI else HasilPengiriman.ULANGI
                    kode == HTTP_TOO_MANY || kode >= HTTP_SERVER_ERROR -> return HasilPengiriman.ULANGI
                    else -> {
                        Log.w(TAG, "Hasil ${item.levelId} ditolak server ($kode ${e.kodeGalat(json)}), dibuang dari antrean")
                        pencatat.catat(JenisLog.GALAT_APLIKASI, mapOf("kode" to "hasil_ditolak_$kode", "layar" to pencatat.layarSaatIni, "pesan_singkat" to "kirim_hasil"))
                        antreanDao.hapus(item.idKlien)
                    }
                }
            }
        }
        return HasilPengiriman.SELESAI
    }

    /** Status di peta tersimpan langsung mengikuti respons, agar peta tidak mundur saat item antrean dihapus. */
    private suspend fun terapkanKePeta(penggunaId: String, diterima: HasilDiterimaDto) {
        val cache = petaDao.ambil()?.takeIf { it.penggunaId == penggunaId } ?: return
        val peta = petaTersimpan.baca(cache.isi) ?: return
        val perubahan = buildMap {
            put(diterima.levelId, diterima.status)
            diterima.levelBerikutnya?.let { put(it.id, it.status) }
        }
        petaDao.simpan(PetaCache(penggunaId = penggunaId, isi = petaTersimpan.tulis(peta.denganStatus(perubahan))))
    }

    private companion object {
        const val TAG = "PengirimAntrean"
        const val HTTP_UNAUTHORIZED = 401
        const val HTTP_TOO_MANY = 429
        const val HTTP_SERVER_ERROR = 500
        val JSON = "application/json; charset=utf-8".toMediaType()
    }
}
