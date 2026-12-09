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
 * "Kembali" = tujuan baru sudah pernah ada di tumpukan yang dicatat pelacak ini, dan layar lama bukan tab (pindah tab bukan kembali).
 * Tumpukan dicatat sendiri dari urutan entri yang masuk, tanpa API tumpukan internal Navigation.
 */
class PelacakLayar(private val pencatat: PencatatLog) {
    private val tumpukan = mutableListOf<String>()
    private var tabAtas = false
    private var namaSebelumnya: String? = null

    fun tujuanBerubah(idEntri: String, route: String?, tab: Boolean) {
        val nama = namaLayarLog(route) ?: return
        val posisi = tumpukan.indexOf(idEntri)
        val kembali = posisi >= 0 && tumpukan.isNotEmpty() && !tabAtas
        pencatat.layarBerubah(nama, kembali)
        if (nama != namaSebelumnya) FITUR[nama]?.let { pencatat.catat(JenisLog.BUKA_FITUR, mapOf("nama_fitur" to it)) }
        namaSebelumnya = nama
        if (posisi >= 0) tumpukan.subList(posisi + 1, tumpukan.size).clear() else tumpukan.add(idEntri)
        tabAtas = tab
    }
}
