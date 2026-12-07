package com.pyt.app.presentation.component

import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog

/**
 * Jeda dari soal tampil sampai interaksi pertama (`waktu_ke_aksi_pertama`), sebagai penanda titik ragu.
 * Satu kejadian per soal tampil.
 */
class WaktuAksiPertama(private val pencatat: PencatatLog, private val jam: () -> Long = System::currentTimeMillis) {
    private var idSoal: String? = null
    private var mulaiMs = 0L

    fun soalTampil(id: String) {
        idSoal = id
        mulaiMs = jam()
    }

    /** Panggil di setiap interaksi pemain pada soal; hanya yang pertama dicatat. */
    fun aksi() {
        val id = idSoal ?: return
        idSoal = null
        pencatat.catat(JenisLog.WAKTU_KE_AKSI_PERTAMA, mapOf("id_soal" to id, "ms" to (jam() - mulaiMs)))
    }
}
