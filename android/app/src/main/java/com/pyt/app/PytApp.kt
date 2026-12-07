package com.pyt.app

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import app.rive.runtime.kotlin.core.Rive
import android.app.Activity
import android.os.Bundle
import com.pyt.app.data.log.CatatanProses
import com.pyt.app.data.log.LogAktivitasRepository
import com.pyt.app.data.log.PenangkapCrash
import com.pyt.app.data.pengingat.PengingatWorker
import com.pyt.app.domain.log.JenisLog
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class PytApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var logAktivitas: LogAktivitasRepository

    @Inject
    lateinit var catatanProses: CatatanProses

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // Memuat pustaka native Rive sebelum berkas .riv dibuka (inisialisasi otomatis tidak berjalan).
        // Bila gagal (mis. test JVM), aplikasi tetap jalan dan RiveArtboard menampilkan cadangan.
        runCatching { Rive.init(this) }.onFailure { Log.w("PytApp", "Rive tidak tersedia", it) }
        PengingatWorker.buatKanal(this)
        pasangLog()
    }

    /** Log aktivitas: penangkap crash dan penanda aplikasi di depan atau di latar (satu titik, bukan tiap layar). */
    private fun pasangLog() {
        PenangkapCrash(catatanProses, { logAktivitas.layarSaatIni }, { logAktivitas.idSesiSaatIni }).pasang()
        val crash = catatanProses.ambilCrash()
        val pertamaKali = catatanProses.pertamaKaliDibuka()
        var dingin = true
        var aktif = 0
        var sedangMemutar = false
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                val dariPutar = sedangMemutar
                sedangMemutar = false
                if (aktif++ > 0 || dariPutar) return
                val sumber = if (dingin) sumberDibuka(activity) else SUMBER_KEMBALI
                logAktivitas.aplikasiDepan(dingin, sumber, pertamaKali && dingin, if (dingin) crash else null)
                if (dingin && sumber == "notifikasi") logAktivitas.catat(JenisLog.NOTIFIKASI_DIBUKA, mapOf("jenis" to "pengingat_harian"))
                dingin = false
            }

            override fun onActivityStopped(activity: Activity) {
                // Putar layar menghentikan lalu memulai activity lagi: bukan ke latar.
                if (--aktif > 0) return
                if (activity.isChangingConfigurations) sedangMemutar = true else logAktivitas.aplikasiLatar()
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    private fun sumberDibuka(activity: Activity): String = when {
        activity.intent?.getBooleanExtra(EXTRA_DARI_NOTIFIKASI, false) == true -> "notifikasi"
        activity.intent?.data != null -> "tautan"
        else -> "ikon"
    }

    companion object {
        /** Diisi PendingIntent notifikasi pengingat; dibaca untuk `app_dibuka.sumber`. */
        const val EXTRA_DARI_NOTIFIKASI = "dari_notifikasi"
        private const val SUMBER_KEMBALI = "kembali"
    }
}
