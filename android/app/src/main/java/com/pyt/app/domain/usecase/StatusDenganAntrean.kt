package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.StatusLevel
import javax.inject.Inject

/**
 * Status level yang dilihat pemain: status server ditambah level yang sudah diselesaikan
 * tapi hasilnya masih di antrean (belum terkirim). Aturannya sama dengan server (docs/06):
 * level selesai menjadi SELESAI dan level dengan nomor berikutnya menjadi TERBUKA,
 * kecuali sudah SELESAI.
 */
class StatusDenganAntrean @Inject constructor() {

    /**
     * @param urutanLevel id level menurut nomor global (L01, L02, ...).
     * @param selesaiDiAntrean id level yang selesai di antrean, urut menurut waktu.
     */
    operator fun invoke(
        statusServer: Map<String, StatusLevel>,
        urutanLevel: List<String>,
        selesaiDiAntrean: List<String>,
    ): Map<String, StatusLevel> {
        val hasil = statusServer.toMutableMap()
        for (id in selesaiDiAntrean) {
            hasil[id] = StatusLevel.SELESAI
            val berikut = urutanLevel.getOrNull(urutanLevel.indexOf(id) + 1).takeIf { urutanLevel.contains(id) }
            if (berikut != null && hasil[berikut] != StatusLevel.SELESAI) hasil[berikut] = StatusLevel.TERBUKA
        }
        return hasil
    }
}
