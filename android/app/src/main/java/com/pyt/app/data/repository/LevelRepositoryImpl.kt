package com.pyt.app.data.repository

import com.pyt.app.data.asset.LevelAssetSource
import com.pyt.app.data.asset.LevelJsonParser
import com.pyt.app.data.local.JejakCache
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
        jejakMemori.getOrPut(id) {
            dao.jejak(id)?.let { runCatching { parser.jejakLevel(it.isi) }.getOrNull() } ?: asset.jejak(id)
        }
    }

    /**
     * Spesifikasi dan jejak hanya disimpan bila keduanya berhasil diunduh dan dibaca, karena
     * kunci susunan di jejak bergantung pada blok di spesifikasi. Jejak memakai ETag.
     */
    override suspend fun sinkronkan(id: String) {
        val spesifikasi = api.level(id).string()
        val level = parser.level(spesifikasi)

        val respons = api.jejak(id, dao.versiJejak(id))
        val jejakBaru: Pair<JejakCache, JejakLevel>? = when {
            respons.code() == HTTP_NOT_MODIFIED -> null
            respons.isSuccessful -> {
                val isi = checkNotNull(respons.body()).string()
                JejakCache(id, isi, respons.headers()["ETag"]) to parser.jejakLevel(isi)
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
        const val HTTP_NOT_MODIFIED = 304
    }
}
