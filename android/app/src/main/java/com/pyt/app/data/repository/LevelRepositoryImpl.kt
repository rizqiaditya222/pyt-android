package com.pyt.app.data.repository

import com.pyt.app.data.asset.LevelAssetSource
import com.pyt.app.data.asset.LevelJsonParser
import android.database.sqlite.SQLiteException
import android.util.Log
import com.pyt.app.data.local.JejakCache
import com.pyt.app.data.local.JejakTerkemas
import com.pyt.app.data.local.LevelCache
import com.pyt.app.data.local.LevelDao
import com.pyt.app.data.network.PytApi
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.repository.LevelRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Level dan jejak (docs/02): memori, lalu cache Room dari server, lalu assets sebagai cadangan.
 * Membaca tidak memakai jaringan. Jaringan hanya dipakai [sinkronkan].
 */
@Singleton
class LevelRepositoryImpl @Inject constructor(
    private val asset: LevelAssetSource,
    private val dao: LevelDao,
    private val api: PytApi,
    private val parser: LevelJsonParser,
) : LevelRepository {

    private val kunci = Mutex()
    private val levelMemori = mutableMapOf<String, Level>()
    private val jejakMemori = mutableMapOf<String, JejakLevel>()

    override suspend fun level(id: String): Level = kunci.withLock {
        levelMemori.getOrPut(id) {
            dao.level(id)?.let { runCatching { parser.level(it.spesifikasi) }.getOrNull() } ?: asset.level(id)
        }
    }

    override suspend fun jejak(id: String): JejakLevel = kunci.withLock {
        jejakMemori.getOrPut(id) { jejakTersimpan(id) ?: asset.jejak(id) }
    }

    /**
     * Jejak dari cache Room, `null` bila tidak ada atau tidak terbaca. Baris yang tidak terbaca (mis. jejak besar
     * yang tersimpan tanpa kemasan sebelum 2026-12-04, SQLiteBlobTooBigException) dihapus agar
     * [sinkronkan] berikutnya mengunduhnya ulang, bukan mendapat 304 untuk baris yang rusak.
     */
    private suspend fun jejakTersimpan(id: String): JejakLevel? {
        val cache = barisJejak(id) ?: return null
        return runCatching { parser.jejakLevel(JejakTerkemas.buka(cache.isi)) }.getOrNull()
    }

    private suspend fun barisJejak(id: String): JejakCache? = try {
        dao.jejak(id)
    } catch (e: SQLiteException) {
        Log.w(TAG, "Jejak $id di cache tidak terbaca, dihapus", e)
        dao.hapusJejak(id)
        null
    }

    /**
     * Spesifikasi dan jejak hanya disimpan bila keduanya berhasil diunduh dan dibaca, karena
     * kunci susunan di jejak bergantung pada blok di spesifikasi. Jejak memakai ETag.
     */
    override suspend fun sinkronkan(id: String) {
        val spesifikasi = api.level(id).string()
        val level = parser.level(spesifikasi)

        // ETag hanya dikirim bila baris cache terbaca: baris rusak harus diunduh ulang.
        val versi = barisJejak(id)?.versi
        val respons = api.jejak(id, versi)
        val jejakBaru: Pair<JejakCache, JejakLevel>? = when {
            respons.code() == HTTP_NOT_MODIFIED -> null
            respons.isSuccessful -> {
                val isi = checkNotNull(respons.body()).string()
                JejakCache(id, JejakTerkemas.kemas(isi), respons.headers()["ETag"]) to parser.jejakLevel(isi)
            }
            else -> throw HttpException(respons)
        }

        kunci.withLock {
            jejakBaru?.let { (cache, jejak) ->
                dao.simpanJejak(cache)
                jejakMemori[id] = jejak
            }
            dao.simpanLevel(LevelCache(id, spesifikasi))
            levelMemori[id] = level
        }
    }

    private companion object {
        const val TAG = "LevelRepository"
        const val HTTP_NOT_MODIFIED = 304
    }
}
