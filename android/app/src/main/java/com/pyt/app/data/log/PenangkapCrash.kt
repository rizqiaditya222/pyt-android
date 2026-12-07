package com.pyt.app.data.log

import com.pyt.app.domain.log.LogKonstanta

/**
 * Memasang penangkap exception yang tidak tertangani. Hanya menulis penanda ke [CatatanProses] (sinkron, tanpa
 * jaringan atau basis data), lalu meneruskan ke penangkap bawaan. `crash_terdeteksi` dicatat saat aplikasi dibuka lagi.
 * Pesan singkat memuat nama kelas galat saja (isi pesan bisa memuat data pengguna).
 */
class PenangkapCrash(
    private val catatan: CatatanProses,
    private val layarTerakhir: () -> String,
    private val idSesi: () -> String?,
) {
    fun pasang() {
        val lama = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, galat ->
            runCatching {
                catatan.simpanCrash(CrashTersimpan(layarTerakhir(), pesanSingkat(galat), idSesi()))
            }
            lama?.uncaughtException(thread, galat)
        }
    }

    companion object {
        fun pesanSingkat(galat: Throwable): String = (galat.javaClass.simpleName.ifEmpty { "Galat" }).take(LogKonstanta.PANJANG_PESAN_MAKS)
    }
}
