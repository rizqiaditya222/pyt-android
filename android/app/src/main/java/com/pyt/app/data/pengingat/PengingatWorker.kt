package com.pyt.app.data.pengingat

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.pyt.app.MainActivity
import com.pyt.app.R
import com.pyt.app.domain.model.AturanGamifikasi
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.PengaturanRepository
import com.pyt.app.domain.repository.PenjadwalPengingat
import com.pyt.app.domain.repository.SesiRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pengingat harian (docs/08 M11). Berjalan sekali sehari pada jam pilihan pemain; notifikasi hanya
 * muncul bila pemain masuk dan target hari ini belum tercapai menurut profil terbaru.
 */
@HiltWorker
class PengingatWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val pengaturan: PengaturanRepository,
    private val gamifikasi: GamifikasiRepository,
    private val sesi: SesiRepository,
    private val jam: Clock,
    private val pencatat: com.pyt.app.domain.log.PencatatLog,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (!sesi.sudahMasuk.first()) return Result.success()
        gamifikasi.segarkan() // Gagal (luring) tidak apa-apa: profil cache yang dipakai.
        val perlu = AturanGamifikasi.perluPengingat(pengaturan.pengaturan.first(), gamifikasi.profil.first(), LocalDate.now(jam))
        if (perlu && tampilkan(applicationContext)) {
            pencatat.catat(com.pyt.app.domain.log.JenisLog.NOTIFIKASI_DITERIMA, mapOf("jenis" to "pengingat_harian"))
        }
        return Result.success()
    }

    companion object {
        const val KANAL = "pengingat_harian"
        private const val ID_NOTIFIKASI = 19

        fun buatKanal(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val kanal = NotificationChannel(KANAL, context.getString(R.string.pengingat_kanal), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = context.getString(R.string.pengingat_kanal_isi) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(kanal)
        }

        /** True bila notifikasi benar-benar ditampilkan (izin ada). */
        private fun tampilkan(context: Context): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return false
            buatKanal(context)
            val buka = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(com.pyt.app.PytApp.EXTRA_DARI_NOTIFIKASI, true),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val notifikasi = NotificationCompat.Builder(context, KANAL)
                .setSmallIcon(R.drawable.ic_notifikasi)
                .setContentTitle(context.getString(R.string.pengingat_judul))
                .setContentText(context.getString(R.string.pengingat_isi))
                .setContentIntent(buka)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(ID_NOTIFIKASI, notifikasi)
            return true
        }
    }
}

@Singleton
class PenjadwalPengingatWorkManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val jam: Clock,
) : PenjadwalPengingat {

    override fun atur(aktif: Boolean, menit: Int) {
        val wm = WorkManager.getInstance(context)
        if (!aktif) {
            wm.cancelUniqueWork(NAMA)
            return
        }
        val jeda = AturanGamifikasi.jedaPengingat(LocalDateTime.now(jam), menit)
        val kerja = PeriodicWorkRequestBuilder<PengingatWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(jeda.toMillis(), TimeUnit.MILLISECONDS)
            .build()
        // CANCEL_AND_REENQUEUE: jeda awal dihitung ulang dari jam baru. UPDATE mempertahankan periode lama
        // sehingga jam baru baru berlaku ~24 jam kemudian (uji perangkat 2026-12-04).
        wm.enqueueUniquePeriodicWork(NAMA, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, kerja)
    }

    private companion object {
        const val NAMA = "pengingat-harian"
    }
}
