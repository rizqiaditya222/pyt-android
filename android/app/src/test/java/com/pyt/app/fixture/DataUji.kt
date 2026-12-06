package com.pyt.app.fixture

import com.pyt.app.data.asset.LevelJsonParser
import com.pyt.app.domain.model.BarisSusunan
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.model.Puzzle
import com.pyt.app.domain.model.Susunan
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

/**
 * Fixture dari data asli: data/spec dan data/generated (bukan salinan).
 * Lokasi folder diberikan build lewat system property `pyt.dataDir`.
 */
object DataUji {
    val folderData = File(System.getProperty("pyt.dataDir") ?: error("pyt.dataDir tidak diset"))
    val levelFase1 = listOf("L01", "L02")

    /** Level yang datanya sudah dibuat (L01–L20). */
    val levelTersedia = (1..20).map { "L" + it.toString().padStart(2, '0') }

    /** Statistik precompute per puzzle, dibaca langsung dari JSON. */
    fun statistik(id: String, puzzleId: String): Map<String, Int> =
        Json.parseToJsonElement(teksJejak(id)).jsonObject["puzzle"]!!.jsonObject[puzzleId]!!
            .jsonObject["statistik"]!!.jsonObject.mapValues { it.value.jsonPrimitive.content.toInt() }

    private val parser = LevelJsonParser()

    fun teksSpec(id: String) = File(folderData, "spec/$id.json").readText()
    fun teksJejak(id: String) = File(folderData, "generated/$id.jejak.json").readText()

    /** Bentuk `GET /level/:id` setelah seed: `templat` dibuang, varian digabung sebagai `varianSoal` (docs/06). */
    fun teksSpecServer(id: String): String {
        val spec = Json.parseToJsonElement(teksSpec(id)).jsonObject
        val soal = JsonArray(spec.getValue("soal").jsonArray.map { s -> JsonObject(s.jsonObject - "templat") })
        val varian = File(folderData, "generated/$id.varian.json").takeIf { it.exists() }
            ?.let { Json.parseToJsonElement(it.readText()).jsonObject.getValue("soal") }
        return JsonObject(spec + ("soal" to soal) + listOfNotNull(varian?.let { "varianSoal" to it })).toString()
    }

    /** Level beserta variannya bila ada, seperti LevelAssetSource. */
    fun level(id: String): Level {
        val level = parser.level(teksSpec(id))
        val varian = File(folderData, "generated/$id.varian.json").takeIf { it.exists() } ?: return level
        return level.copy(varianSoal = parser.varian(varian.readText()))
    }
    fun jejak(id: String): JejakLevel = parser.jejakLevel(teksJejak(id))

    /** Peta kunci susunan -> id jejak, dibaca langsung dari JSON tanpa lewat parser aplikasi. */
    fun kunciMentah(id: String, puzzleId: String): Map<String, String> =
        Json.parseToJsonElement(teksJejak(id)).jsonObject["puzzle"]!!.jsonObject[puzzleId]!!
            .jsonObject["susunan"]!!.jsonObject
            .mapValues { it.value.jsonPrimitive.content }

    /** Semua (level, puzzle, kunci, id jejak) dari berkas jejak fase 1. Harus 18. */
    fun semuaSusunan(levelIds: List<String> = levelFase1): List<KasusSusunan> = levelIds.flatMap { levelId ->
        val level = level(levelId)
        val jejakLevel = jejak(levelId)
        level.puzzle.flatMap { puzzle ->
            val jp = jejakLevel.puzzle.getValue(puzzle.id)
            kunciMentah(levelId, puzzle.id).map { (kunci, jejakId) ->
                KasusSusunan(level, puzzle, jp, kunci, jejakId)
            }
        }
    }

    /**
     * Membentuk susunan dari kunci dengan memilih blok sungguhan dari puzzle.
     * Blok kembar (kunci sama) diambil bergantian, sama seperti pemain menaruh dua blok kembar.
     */
    fun susunanDariKunci(puzzle: Puzzle, kunci: String): Susunan {
        val terpakai = mutableSetOf<String>()
        val baris = kunci.split("|").map { bagian ->
            val p = bagian.split(":")
            val blok = puzzle.semuaBlok.first { it.kunciBlok == p[0] && it.id !in terpakai }
            terpakai += blok.id
            BarisSusunan(blok = blok, indent = p[1].toInt(), token = p.getOrNull(2))
        }
        return Susunan(baris)
    }
}

data class KasusSusunan(
    val level: Level,
    val puzzle: Puzzle,
    val jejakPuzzle: com.pyt.app.domain.model.JejakPuzzle,
    val kunci: String,
    val jejakId: String,
) {
    val jejak get() = jejakPuzzle.jejak.getValue(jejakId)
    override fun toString() = "${puzzle.id} [$kunci]"
}
