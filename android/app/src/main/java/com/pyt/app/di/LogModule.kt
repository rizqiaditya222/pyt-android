package com.pyt.app.di

import com.pyt.app.BuildConfig
import com.pyt.app.data.local.LogAktivitasDao
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.log.KonteksPerangkat
import com.pyt.app.data.log.LogAktivitasRepository
import com.pyt.app.data.log.PenjadwalKirimLog
import com.pyt.app.data.log.PenjadwalKirimLogWorkManager
import com.pyt.app.domain.log.PencatatLog
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

/** Log aktivitas uji pengguna: satu pencatat untuk seluruh aplikasi. */
@Module
@InstallIn(SingletonComponent::class)
object LogModule {

    @Provides
    @Singleton
    fun logAktivitas(
        dao: LogAktivitasDao,
        sesi: SesiDataStore,
        penjadwal: PenjadwalKirimLog,
        konteks: KonteksPerangkat,
    ): LogAktivitasRepository = LogAktivitasRepository(
        dao = dao,
        sesi = sesi,
        penjadwal = penjadwal,
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
        versiApp = BuildConfig.VERSION_NAME,
        konteks = konteks::baca,
    )

    @Provides
    fun pencatatLog(impl: LogAktivitasRepository): PencatatLog = impl
}

@Module
@InstallIn(SingletonComponent::class)
abstract class LogBindModule {
    @Binds
    abstract fun penjadwalKirimLog(impl: PenjadwalKirimLogWorkManager): PenjadwalKirimLog
}
