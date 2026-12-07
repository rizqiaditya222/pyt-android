package com.pyt.app.data.log

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.pyt.app.data.kirim.HasilPengiriman
import com.pyt.app.data.local.LogAktivitasDao
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.network.PytApi
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.LogKonstanta
import com.pyt.app.domain.log.PencatatLog
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

/** Menjadwalkan pengiriman antrean log. Antarmuka agar pencatat bisa diuji tanpa WorkManager. */
fun interface PenjadwalKirimLog {
    fun jadwalkan()
}

/**
 * Mengirim antrean log per batch (maks. [LogKonstanta.MAKS_BATCH]) dari yang terlama, lalu menghapusnya bila
 * server menerima. Kejadian ikut terkirim ulang bila gagal; `idKlien` yang sama dibuang server (ON CONFLICT).
 * Kegagalan hanya berarti "coba lagi nanti": tidak pernah melempar ke alur belajar.
 */
@Singleton
class PengirimLog @Inject constructor(
    private val api: PytApi,
    private val dao: LogAktivitasDao,
    private val sesi: SesiDataStore,
    private val pencatat: Provider<PencatatLog>,
) {
    /** [percobaanKe] = urutan percobaan worker (0 = pertama), untuk melaporkan `antrean_status` saat gagal berulang. */
    suspend fun kirimSemua(percobaanKe: Int = 0): HasilPengiriman {
        val s = sesi.sesiSekarang() ?: return HasilPengiriman.BERHENTI
        while (true) {
            val batch = dao.tertunda(s.penggunaId, LogKonstanta.MAKS_BATCH)
            if (batch.isEmpty()) return HasilPengiriman.SELESAI
            val body = batch.joinToString(prefix = "{\"kejadian\":[", postfix = "]}", separator = ",") { it.isi }
            try {
                api.kirimLog(body.toRequestBody(JSON))
                dao.hapus(batch.map { it.idKlien })
            } catch (e: IOException) {
                laporkanGagal(s.penggunaId, percobaanKe)
                return HasilPengiriman.ULANGI
            } catch (e: HttpException) {
                val kode = e.code()
                when {
                    kode == HTTP_UNAUTHORIZED ->
                        return if (sesi.sesiSekarang() == null) HasilPengiriman.BERHENTI else HasilPengiriman.ULANGI
                    kode == HTTP_TOO_MANY || kode >= HTTP_SERVER_ERROR -> {
                        laporkanGagal(s.penggunaId, percobaanKe)
                        return HasilPengiriman.ULANGI
                    }
                    else -> {
                        // Ditolak permanen (bentuk tidak sesuai kamus): buang agar tidak menyumbat antrean.
                        Log.w(TAG, "Batch log ditolak server ($kode), ${batch.size} kejadian dibuang")
                        dao.hapus(batch.map { it.idKlien })
                    }
                }
            }
        }
    }

    private suspend fun laporkanGagal(penggunaId: String, percobaanKe: Int) {
        // Dicatat hanya setelah gagal berulang, agar laporan tidak ikut menumpuk antrean.
        if (percobaanKe < GAGAL_BERTURUT_LAPOR || percobaanKe % GAGAL_BERTURUT_LAPOR != 0) return
        pencatat.get().catat(
            JenisLog.ANTREAN_STATUS,
            mapOf("tertunda" to dao.jumlah(penggunaId), "gagal_kirim_berturut" to percobaanKe),
        )
    }

    private companion object {
        const val TAG = "PengirimLog"
        const val HTTP_UNAUTHORIZED = 401
        const val HTTP_TOO_MANY = 429
        const val HTTP_SERVER_ERROR = 500
        const val GAGAL_BERTURUT_LAPOR = 3
        val JSON = "application/json; charset=utf-8".toMediaType()
    }
}

/** Kirim antrean log saat ada koneksi. Bertahan walau aplikasi ditutup. */
@HiltWorker
class KirimLogWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val pengirim: PengirimLog,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        when (pengirim.kirimSemua(runAttemptCount)) {
            HasilPengiriman.SELESAI, HasilPengiriman.BERHENTI -> Result.success()
            HasilPengiriman.ULANGI -> Result.retry()
        }
    } catch (e: Exception) {
        // Log tidak boleh membuat worker gagal permanen.
        Log.w("KirimLogWorker", "Pengiriman log gagal: ${e.javaClass.simpleName}")
        Result.retry()
    }
}

@Singleton
class PenjadwalKirimLogWorkManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PenjadwalKirimLog {

    /** APPEND_OR_REPLACE: kejadian yang masuk selagi worker berjalan tetap terkirim sesudahnya. */
    override fun jadwalkan() {
        runCatching {
            val kerja = OneTimeWorkRequestBuilder<KirimLogWorker>()
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, JEDA_AWAL_DETIK, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(NAMA, ExistingWorkPolicy.APPEND_OR_REPLACE, kerja)
        }.onFailure { Log.w("PenjadwalKirimLog", "Tidak bisa menjadwalkan: ${it.javaClass.simpleName}") }
    }

    private companion object {
        const val NAMA = "kirim-log"
        const val JEDA_AWAL_DETIK = 30L
    }
}
