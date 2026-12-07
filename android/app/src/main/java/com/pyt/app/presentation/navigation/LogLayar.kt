package com.pyt.app.presentation.navigation

import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog

/** Nama layar untuk log dari rute type-safe: `...Rute.SesiSoal/{jenis}?bab={bab}` menjadi `sesi_soal`. */
fun namaLayarLog(route: String?): String? {
    val nama = route?.substringBefore('/')?.substringBefore('?')?.substringAfterLast('.')?.takeIf { it.isNotEmpty() } ?: return null
    return nama.replace(Regex("(?<=[a-z0-9])(?=[A-Z])"), "_").lowercase()
}

/** Layar yang dihitung sebagai "fitur" untuk `buka_fitur` (nama layar log -> nama fitur di kamus). */
private val FITUR = mapOf(
    "beranda" to "beranda",
    "peta" to "peta",
    "latihan_tab" to "review",
    "tantangan" to "tantangan",
    "kamus" to "kamus",
    "peringkat" to "peringkat",
    "profil" to "profil",
    "lencana" to "lencana",
    "pengaturan" to "pengaturan",
)

/**
 * Pelacak layar tunggal untuk NavGraph: setiap perubahan tujuan dicatat dari satu tempat, bukan di tiap layar.
 * "Kembali" = tujuan baru sudah ada di tumpukan sebelumnya dan layar lama terlepas, bukan pindah tab.
 */
class PelacakLayar(private val pencatat: PencatatLog) {
    private var idSebelumnya: Set<String> = emptySet()
    private var idAtas: String? = null
    private var tabAtas = false
    private var namaSebelumnya: String? = null

    fun tujuanBerubah(idEntri: String, route: String?, idTumpukan: Set<String>, tab: Boolean) {
        val nama = namaLayarLog(route) ?: return
        val kembali = idEntri in idSebelumnya && idAtas != null && idAtas !in idTumpukan && !tabAtas
        pencatat.layarBerubah(nama, kembali)
        if (nama != namaSebelumnya) FITUR[nama]?.let { pencatat.catat(JenisLog.BUKA_FITUR, mapOf("nama_fitur" to it)) }
        namaSebelumnya = nama
        idSebelumnya = idTumpukan
        idAtas = idEntri
        tabAtas = tab
    }
}
