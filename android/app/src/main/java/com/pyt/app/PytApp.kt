package com.pyt.app

import android.app.Application
import android.util.Log
import app.rive.runtime.kotlin.core.Rive
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PytApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Memuat pustaka native Rive sebelum berkas .riv dibuka (inisialisasi otomatis tidak berjalan).
        // Bila gagal (mis. test JVM), aplikasi tetap jalan dan RiveArtboard menampilkan cadangan.
        runCatching { Rive.init(this) }.onFailure { Log.w("PytApp", "Rive tidak tersedia", it) }
    }
}
