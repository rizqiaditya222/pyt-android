package com.pyt.app.di

import android.content.Context
import androidx.room.Room
import com.pyt.app.BuildConfig
import com.pyt.app.data.local.AntreanHasilDao
import com.pyt.app.data.local.CacheJsonDao
import com.pyt.app.data.local.LevelDao
import com.pyt.app.data.local.LogAktivitasDao
import com.pyt.app.data.local.PengaturanDataStore
import com.pyt.app.data.local.PengaturanDataStore.Companion.dataStorePengaturan
import com.pyt.app.data.local.PetaDao
import com.pyt.app.data.local.PytDatabase
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.local.SesiDataStore.Companion.dataStoreSesi
import com.pyt.app.data.network.AuthInterceptor
import com.pyt.app.data.network.PytApi
import com.pyt.app.data.network.RefreshApi
import com.pyt.app.data.network.TokenAuthenticator
import com.pyt.app.domain.repository.PengaturanRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.time.Clock
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun sesiDataStore(@ApplicationContext context: Context): SesiDataStore = SesiDataStore(context.dataStoreSesi)

    /** Jam sistem, zona perangkat (K16). Diganti di test. */
    @Provides
    fun jam(): Clock = Clock.systemDefaultZone()

    @Provides
    @Singleton
    fun pengaturanDataStore(@ApplicationContext context: Context): PengaturanDataStore =
        PengaturanDataStore(context.dataStorePengaturan)

    @Provides
    fun pengaturanRepository(store: PengaturanDataStore): PengaturanRepository = store

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): PytDatabase =
        Room.databaseBuilder(context, PytDatabase::class.java, PytDatabase.NAMA).build()

    @Provides
    fun levelDao(db: PytDatabase): LevelDao = db.levelDao()

    @Provides
    fun petaDao(db: PytDatabase): PetaDao = db.petaDao()

    @Provides
    fun antreanHasilDao(db: PytDatabase): AntreanHasilDao = db.antreanHasilDao()

    @Provides
    fun cacheJsonDao(db: PytDatabase): CacheJsonDao = db.cacheJsonDao()

    @Provides
    fun logAktivitasDao(db: PytDatabase): LogAktivitasDao = db.logAktivitasDao()

    /** Klien dasar tanpa token. Dipakai langsung hanya untuk refresh token. */
    @Provides
    @Singleton
    fun okHttpDasar(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(BATAS_SAMBUNG_DETIK, TimeUnit.SECONDS)
        .readTimeout(BATAS_BACA_DETIK, TimeUnit.SECONDS)
        .callTimeout(BATAS_PANGGILAN_DETIK, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun refreshApi(dasar: OkHttpClient, json: Json): RefreshApi = retrofit(dasar, json).create(RefreshApi::class.java)

    @Provides
    @Singleton
    fun pytApi(dasar: OkHttpClient, sesi: SesiDataStore, refreshApi: RefreshApi, json: Json): PytApi {
        val klien = dasar.newBuilder()
            .addInterceptor(AuthInterceptor(sesi))
            .authenticator(TokenAuthenticator(sesi, refreshApi, json))
            .build()
        return retrofit(klien, json).create(PytApi::class.java)
    }

    private fun retrofit(klien: OkHttpClient, json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_URL)
        .client(klien)
        .addConverterFactory(json.asConverterFactory("application/json; charset=utf-8".toMediaType()))
        .build()

    private const val BATAS_SAMBUNG_DETIK = 8L
    private const val BATAS_BACA_DETIK = 20L
    private const val BATAS_PANGGILAN_DETIK = 30L
}
