package com.pyt.app.data.log

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Crash yang tercatat sebelum proses mati, dibaca saat aplikasi dibuka lagi. */
data class CrashTersimpan(val layarTerakhir: String, val pesanSingkat: String, val idSesi: String?)

/**
 * Catatan kecil di SharedPreferences yang harus bisa ditulis sinkron (saat crash) dan dibaca sebelum
 * pencatat siap: penanda crash dan "pernah dibuka".
 */
@Singleton
class CatatanProses @Inject constructor(@param:ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences(NAMA, Context.MODE_PRIVATE)

    /** Sinkron (commit), karena proses sedang mati. */
    fun simpanCrash(crash: CrashTersimpan) {
        prefs.edit(commit = true) {
            putString(K_LAYAR, crash.layarTerakhir)
            putString(K_PESAN, crash.pesanSingkat)
            putString(K_SESI, crash.idSesi)
        }
    }

    /** Mengambil dan menghapus penanda crash. Null bila proses sebelumnya tidak crash. */
    fun ambilCrash(): CrashTersimpan? {
        val layar = prefs.getString(K_LAYAR, null) ?: return null
        val crash = CrashTersimpan(layar, prefs.getString(K_PESAN, "").orEmpty(), prefs.getString(K_SESI, null))
        prefs.edit { remove(K_LAYAR); remove(K_PESAN); remove(K_SESI) }
        return crash
    }

    /** True hanya pada pemanggilan pertama sepanjang umur instalasi. */
    fun pertamaKaliDibuka(): Boolean {
        if (prefs.getBoolean(K_PERNAH, false)) return false
        prefs.edit { putBoolean(K_PERNAH, true) }
        return true
    }

    private companion object {
        const val NAMA = "log_aktivitas"
        const val K_LAYAR = "crash_layar"
        const val K_PESAN = "crash_pesan"
        const val K_SESI = "crash_sesi"
        const val K_PERNAH = "pernah_dibuka"
    }
}
