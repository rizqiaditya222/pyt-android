package com.pyt.app.data

import android.app.Application
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.pyt.app.data.asset.LevelAssetSource
import com.pyt.app.data.asset.LevelJsonParser
import com.pyt.app.data.kirim.PengirimAntrean
import com.pyt.app.data.local.PengaturanDataStore
import com.pyt.app.data.local.PytDatabase
import com.pyt.app.data.local.Sesi
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.network.AuthInterceptor
import com.pyt.app.data.network.PytApi
import com.pyt.app.data.network.RefreshApi
import com.pyt.app.data.network.TokenAuthenticator
import com.pyt.app.data.repository.AuthRepositoryImpl
import com.pyt.app.data.repository.GamifikasiRepositoryImpl
import com.pyt.app.data.repository.KatalogLokal
import com.pyt.app.data.repository.KatalogRepositoryImpl
import com.pyt.app.data.repository.LevelRepositoryImpl
import com.pyt.app.data.repository.PetaTersimpan
import com.pyt.app.data.repository.ProgresRepositoryImpl
import com.pyt.app.domain.usecase.StatusDenganAntrean
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit

/**
 * Rangkaian lapisan data yang sama dengan aplikasi (DataModule), tapi dengan MockWebServer,
 * Room di memori, dan DataStore di folder sementara.
 */
class JaringanUji : AutoCloseable {
    val server = MockWebServer().apply { start() }
    val json = Json { ignoreUnknownKeys = true }
    private val folder: File = Files.createTempDirectory("pyt-uji").toFile()
    val sesi = SesiDataStore(PreferenceDataStoreFactory.create { File(folder, "sesi.preferences_pb") })
    private val context = ApplicationProvider.getApplicationContext<Application>()
    val db: PytDatabase = Room.inMemoryDatabaseBuilder(context, PytDatabase::class.java)
        .allowMainThreadQueries().build()

    private val dasar = OkHttpClient.Builder().callTimeout(5, TimeUnit.SECONDS).build()
    private fun retrofit(klien: OkHttpClient) = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .client(klien)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val refreshApi: RefreshApi = retrofit(dasar).create(RefreshApi::class.java)
    val api: PytApi = retrofit(
        dasar.newBuilder()
            .addInterceptor(AuthInterceptor(sesi))
            .authenticator(TokenAuthenticator(sesi, refreshApi, json))
            .build(),
    ).create(PytApi::class.java)

    var jumlahJadwal = 0
    val parser = LevelJsonParser()
    val petaTersimpan = PetaTersimpan(db.petaDao(), sesi, json)
    val katalog = KatalogRepositoryImpl(petaTersimpan, KatalogLokal(context))
    val progres = ProgresRepositoryImpl(
        api, db.petaDao(), db.antreanHasilDao(), petaTersimpan, sesi, katalog,
        StatusDenganAntrean(), { jumlahJadwal++ }, json,
    )
    val pengirim = PengirimAntrean(api, db.antreanHasilDao(), db.petaDao(), db.cacheJsonDao(), petaTersimpan, sesi, json)
    val auth = AuthRepositoryImpl(
        api, sesi, db.petaDao(), db.antreanHasilDao(), db.cacheJsonDao(), pengirim, progres, { jumlahJadwal++ }, json,
    )
    val pengaturan = PengaturanDataStore(PreferenceDataStoreFactory.create { File(folder, "pengaturan.preferences_pb") })
    val pengirimLog = com.pyt.app.data.log.PengirimLog(api, db.logAktivitasDao(), sesi) { com.pyt.app.domain.log.PencatatLog.Kosong }
    val gamifikasi = GamifikasiRepositoryImpl(api, db.cacheJsonDao(), sesi, pengaturan, json)
    val level = LevelRepositoryImpl(LevelAssetSource(context, parser), db.levelDao(), api, parser)

    fun masukSebagai(id: String = PENGGUNA, akses: String = "akses-1", refresh: String = "refresh-1") = runBlocking {
        sesi.simpan(Sesi(akses, refresh, id, "pyt@contoh.id"))
    }

    fun jawab(kode: Int, body: String = "", vararg header: Pair<String, String>) {
        val r = MockResponse.Builder().code(kode).body(body)
        header.forEach { (k, v) -> r.addHeader(k, v) }
        if (body.isNotEmpty()) r.addHeader("Content-Type", "application/json")
        server.enqueue(r.build())
    }

    fun galat(kode: Int, kodeGalat: String) = jawab(kode, """{"galat":{"kode":"$kodeGalat","pesan":"-"}}""")

    override fun close() {
        server.close()
        db.close()
        folder.deleteRecursively()
    }

    companion object {
        const val PENGGUNA = "pengguna-1"

        /** Bentuk `GET /peta` dari docs/06 untuk 3 level bab 1. */
        fun peta(l01: String = "TERBUKA", l02: String = "TERKUNCI", l03: String = "TERKUNCI") = """
            {"bab":[{"urutan":1,"judul":"Bukit Sarang","konsep":"Variabel","levelSelesai":0,"jumlahLevel":3}],
             "level":[
               {"id":"L01","bab":1,"urutan":1,"judul":"Menetas","status":"$l01","tersedia":true},
               {"id":"L02","bab":1,"urutan":2,"judul":"Suara Pertama","status":"$l02","tersedia":true},
               {"id":"L05","bab":1,"urutan":3,"judul":"Salam","status":"$l03","tersedia":false}]}
        """.trimIndent()
    }
}
