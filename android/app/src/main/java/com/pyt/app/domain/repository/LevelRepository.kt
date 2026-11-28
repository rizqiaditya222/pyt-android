package com.pyt.app.domain.repository

import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level

/** Sumber data level. M1: assets. M5: server dengan cache Room, assets sebagai cadangan. */
interface LevelRepository {
    suspend fun level(id: String): Level
    suspend fun jejak(id: String): JejakLevel
}
