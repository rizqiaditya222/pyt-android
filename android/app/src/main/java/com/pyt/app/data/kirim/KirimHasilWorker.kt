package com.pyt.app.data.kirim

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/** Menjadwalkan pengiriman antrean hasil. Antarmuka agar repository bisa diuji tanpa WorkManager. */
fun interface PenjadwalKirim {
    fun jadwalkan()
}

/** Kirim antrean hasil saat ada koneksi (docs/02). Bertahan walau aplikasi ditutup. */
@HiltWorker
class KirimHasilWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val pengirim: PengirimAntrean,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = when (pengirim.kirimSemua()) {
        HasilPengiriman.SELESAI, HasilPengiriman.BERHENTI -> Result.success()
        HasilPengiriman.ULANGI -> Result.retry()
    }
}

@Singleton
class PenjadwalKirimWorkManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PenjadwalKirim {

    /** APPEND_OR_REPLACE: hasil baru yang masuk selagi worker berjalan tetap terkirim sesudahnya. */
    override fun jadwalkan() {
        val kerja = OneTimeWorkRequestBuilder<KirimHasilWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, JEDA_AWAL_DETIK, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(NAMA, ExistingWorkPolicy.APPEND_OR_REPLACE, kerja)
    }

    private companion object {
        const val NAMA = "kirim-hasil"
        const val JEDA_AWAL_DETIK = 15L
    }
}
