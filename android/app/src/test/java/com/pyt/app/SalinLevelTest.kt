package com.pyt.app

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Memastikan task Gradle `salinLevel` membundel data level ke assets/levels apa adanya
 * (docs/07 M0: salinan dibuat oleh build, bukan manual).
 */
class SalinLevelTest {

    private val folderAsset = File(System.getProperty("pyt.levelAssetDir")!!)
    private val folderData = File(System.getProperty("pyt.dataDir")!!)
    private val levelTerbundel = System.getProperty("pyt.levelTerbundel")!!.split(",")

    private fun berkasDiharapkan() = levelTerbundel.flatMap { id ->
        listOf(
            File(folderData, "spec/$id.json"),
            File(folderData, "generated/$id.jejak.json"),
        )
    }

    @Test
    fun asset_berisi_spec_dan_jejak_setiap_level_terbundel() {
        val ada = folderAsset.listFiles().orEmpty().map { it.name }.sorted()
        assertEquals(berkasDiharapkan().map { it.name }.sorted(), ada)
    }

    @Test
    fun isi_asset_sama_persis_dengan_data_sumber() {
        berkasDiharapkan().forEach { sumber ->
            val salinan = File(folderAsset, sumber.name)
            assertTrue("${sumber.name} tidak sama dengan sumbernya", sumber.readBytes().contentEquals(salinan.readBytes()))
        }
    }

    @Test
    fun spec_dan_jejak_merujuk_level_yang_sama() {
        levelTerbundel.forEach { id ->
            val spec = Json.parseToJsonElement(File(folderAsset, "$id.json").readText()).jsonObject
            val jejak = Json.parseToJsonElement(File(folderAsset, "$id.jejak.json").readText()).jsonObject
            assertEquals(id, spec["id"]!!.jsonPrimitive.content)
            assertEquals(id, jejak["level"]!!.jsonPrimitive.content)
            assertTrue((jejak["puzzle"] as JsonObject).isNotEmpty())
        }
    }
}
