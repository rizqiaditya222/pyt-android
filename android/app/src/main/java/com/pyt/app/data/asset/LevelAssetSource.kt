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
    /** Level bundel beserta variannya bila ada `<id>.varian.json` (docs/05 §Varian soal). */
    suspend fun level(id: String): Level {
        val level = parser.level(baca("$id.json"))
        val varian = bacaBila("$id.varian.json") ?: return level
        return level.copy(varianSoal = parser.varian(varian))
    }

    suspend fun jejak(id: String): JejakLevel = parser.jejakLevel(baca("$id.jejak.json"))

    private suspend fun baca(nama: String): String = withContext(Dispatchers.IO) {
        context.assets.open("$FOLDER/$nama").bufferedReader().use { it.readText() }
    }

    private suspend fun bacaBila(nama: String): String? = withContext(Dispatchers.IO) {
        if (context.assets.list(FOLDER)?.contains(nama) == true) baca(nama) else null
    }

    private companion object {
        const val FOLDER = "levels"
    }
}
