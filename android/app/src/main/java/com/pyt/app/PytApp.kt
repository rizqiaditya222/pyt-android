package com.pyt.app

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import app.rive.runtime.kotlin.core.Rive
import com.pyt.app.data.pengingat.PengingatWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PytApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // Memuat pustaka native Rive sebelum berkas .riv dibuka (inisialisasi otomatis tidak berjalan).
        // Bila gagal (mis. test JVM), aplikasi tetap jalan dan RiveArtboard menampilkan cadangan.
        runCatching { Rive.init(this) }.onFailure { Log.w("PytApp", "Rive tidak tersedia", it) }
        PengingatWorker.buatKanal(this)
    }
}
