package com.pyt.app.data.log

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

/** Isi `konteks_perangkat` (sekali per sesi): model, versi Android, ukuran layar, bahasa, jenis jaringan. Tanpa pengenal perangkat. */
class KonteksPerangkat @Inject constructor(@param:ApplicationContext private val context: Context) {

    fun baca(): Map<String, Any?> {
        val metrik = context.resources.displayMetrics
        return mapOf(
            "model" to Build.MODEL,
            "versi_android" to Build.VERSION.SDK_INT,
            "ukuran_layar_dp" to listOf((metrik.widthPixels / metrik.density).toInt(), (metrik.heightPixels / metrik.density).toInt()),
            "bahasa" to Locale.getDefault().language,
            "jenis_jaringan" to jenisJaringan(),
        )
    }

    private fun jenisJaringan(): String = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val kemampuan = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "tidak_ada"
        when {
            kemampuan.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            kemampuan.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "seluler"
            kemampuan.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            else -> "lain"
        }
    }.getOrDefault("tidak_diketahui")
}
