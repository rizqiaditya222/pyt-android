package com.pyt.app.data.repository

import com.pyt.app.data.asset.LevelAssetSource
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.repository.LevelRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** M1: level dan jejak dari assets, disimpan di memori setelah dibaca sekali. */
@Singleton
class LevelRepositoryImpl @Inject constructor(
    private val asset: LevelAssetSource,
) : LevelRepository {

    private val kunci = Mutex()
    private val levelCache = mutableMapOf<String, Level>()
    private val jejakCache = mutableMapOf<String, JejakLevel>()

    override suspend fun level(id: String): Level = kunci.withLock {
        levelCache.getOrPut(id) { asset.level(id) }
    }

    override suspend fun jejak(id: String): JejakLevel = kunci.withLock {
        jejakCache.getOrPut(id) { asset.jejak(id) }
    }
}
