package com.pyt.app.data.asset

import android.content.Context
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Membaca level yang dibundel di assets/levels (disalin task Gradle `salinLevel`). */
@Singleton
class LevelAssetSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val parser: LevelJsonParser,
) {
    suspend fun level(id: String): Level = parser.level(baca("$id.json"))

    suspend fun jejak(id: String): JejakLevel = parser.jejakLevel(baca("$id.jejak.json"))

    private suspend fun baca(nama: String): String = withContext(Dispatchers.IO) {
        context.assets.open("$FOLDER/$nama").bufferedReader().use { it.readText() }
    }

    private companion object {
        const val FOLDER = "levels"
    }
}
