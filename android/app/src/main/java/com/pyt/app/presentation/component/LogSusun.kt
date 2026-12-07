package com.pyt.app.presentation.component

import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.domain.model.PapanSusun

/**
 * Mencatat cara pemain menyusun blok (kelompok A dan `drop_meleset`), dipakai layar Puzzle dan soal latihan susun
 * blok. Ketukan pada blok yang berfungsi tidak dicatat sebagai salah ketuk; hanya diseret, dijatuhkan, dan dihapus.
 */
class LogSusun(
    private val pencatat: PencatatLog,
    private val idLevel: () -> String,
    private val papan: () -> PapanSusun?,
) {
    fun seretMulai(sumber: SumberSeret) {
        val p = papan() ?: return
        pencatat.catat(
            JenisLog.BLOK_DISERET_MULAI,
            mapOf("id_level" to idLevel(), "id_blok" to idBlok(p, sumber), "slot_asal" to slotAsal(sumber)),
        )
    }

    /** [sebelum] = papan sebelum jatuh; sah bila papan berubah. */
    fun dijatuhkan(sumber: SumberSeret, slotTujuan: Int, sebelum: PapanSusun?) {
        val sesudah = papan()
        pencatat.catat(
            JenisLog.BLOK_DIJATUHKAN,
            mapOf(
                "id_level" to idLevel(),
                "id_blok" to (sebelum?.let { idBlok(it, sumber) }),
                "slot_tujuan" to slotTujuan,
                "valid" to (sebelum != null && sesudah != sebelum),
                "cara" to "seret",
            ),
        )
    }

    /** Blok tersedia yang diketuk masuk ke baris kosong pertama. */
    fun diketuk(blokId: String, sebelum: PapanSusun?) {
        val sesudah = papan() ?: return
        pencatat.catat(
            JenisLog.BLOK_DIJATUHKAN,
            mapOf(
                "id_level" to idLevel(),
                "id_blok" to blokId,
                "slot_tujuan" to sesudah.baris.indexOf(blokId).takeIf { it >= 0 },
                "valid" to (sebelum != null && sesudah != sebelum),
                "cara" to "ketuk",
            ),
        )
    }

    /** Blok di baris dikeluarkan (ketuk baris atau diseret ke area tersedia). */
    fun dihapus(indeks: Int, sebelum: PapanSusun?) {
        val id = sebelum?.baris?.getOrNull(indeks) ?: return
        pencatat.catat(JenisLog.BLOK_DIHAPUS, mapOf("id_level" to idLevel(), "id_blok" to id))
    }

    fun meleset(sumber: SumberSeret) {
        val p = papan() ?: return
        pencatat.catat(JenisLog.DROP_MELESET, mapOf("id_level" to idLevel(), "id_blok" to idBlok(p, sumber)))
    }

    private fun idBlok(p: PapanSusun, sumber: SumberSeret): String? = when (sumber) {
        is SumberSeret.Tersedia -> sumber.blokId
        is SumberSeret.Baris -> p.baris.getOrNull(sumber.indeks)
    }

    private fun slotAsal(sumber: SumberSeret): String = when (sumber) {
        is SumberSeret.Tersedia -> "tersedia"
        is SumberSeret.Baris -> "baris_${sumber.indeks}"
    }
}
