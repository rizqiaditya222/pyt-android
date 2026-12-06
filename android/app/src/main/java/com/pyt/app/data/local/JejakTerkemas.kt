package com.pyt.app.data.local

import android.util.Base64
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

/**
 * Kemasan isi [JejakCache]: gzip lalu Base64, diawali [AWALAN]. Teks jejak termampatkan sekitar 15 kali, jadi
 * baris jejak terbesar (L15) tetap jauh di bawah batas CursorWindow 2 MB. Isi tanpa awalan (cache lama) dibaca apa adanya.
 */
object JejakTerkemas {
    const val AWALAN = "gz64:"

    fun kemas(isi: String): String {
        val keluaran = ByteArrayOutputStream()
        GZIPOutputStream(keluaran).use { it.write(isi.toByteArray(Charsets.UTF_8)) }
        return AWALAN + Base64.encodeToString(keluaran.toByteArray(), Base64.NO_WRAP)
    }

    fun buka(tersimpan: String): String {
        if (!tersimpan.startsWith(AWALAN)) return tersimpan
        val gz = Base64.decode(tersimpan.substring(AWALAN.length), Base64.NO_WRAP)
        return GZIPInputStream(gz.inputStream()).use { it.readBytes().toString(Charsets.UTF_8) }
    }
}
