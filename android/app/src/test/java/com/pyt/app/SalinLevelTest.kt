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
        ) + listOf(File(folderData, "generated/$id.varian.json")).filter { it.exists() }
    }

    @Test
    fun varian_soal_ikut_dibundel() {
        assertTrue(File(folderAsset, "L12.varian.json").exists())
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

    @Test
    fun kamus_dibundel_utuh_dan_terbaca_aplikasi() {
        val folderKamus = File(System.getProperty("pyt.kamusAssetDir")!!)
        val sumber = File(folderData, "kamus").listFiles { f -> f.name.endsWith(".json") }.orEmpty().sortedBy { it.name }
        assertEquals(20, sumber.size)
        assertEquals(sumber.map { it.name }, folderKamus.listFiles().orEmpty().map { it.name }.sorted())
        val json = Json { ignoreUnknownKeys = true }
        sumber.forEach { f ->
            val salinan = File(folderKamus, f.name)
            assertTrue("${f.name} tidak sama dengan sumbernya", f.readBytes().contentEquals(salinan.readBytes()))
            val k = json.decodeFromString(com.pyt.app.data.network.dto.KartuKamusDto.serializer(), salinan.readText())
            assertEquals(f.nameWithoutExtension, k.konsep)
            assertTrue(k.level in levelTerbundel)
        }
    }
}
