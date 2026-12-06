package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.LevelPeta
import com.pyt.app.domain.model.Peta
import com.pyt.app.domain.model.StatusLevel
import javax.inject.Inject

/**
 * Menggabungkan katalog level dan progres pemain menjadi isi Peta.
 * Level tanpa status dianggap terkunci, kecuali level pertama yang selalu terbuka (docs/06).
 */
class SusunPeta @Inject constructor() {

    private companion object {
        /** Bab 1 adalah Pyt sendiri; tuntas bab 2, 3, 4 membawa pulang Mira, Kai, Rin (docs/01 §Cerita). */
        const val BAB_SAUDARA_PERTAMA = 2
        const val BAB_SAUDARA_TERAKHIR = 4
    }

    operator fun invoke(
        bab: List<Bab>,
        level: List<InfoLevel>,
        status: Map<String, StatusLevel>,
        jumlahSoal: Map<String, Int> = emptyMap(),
    ): Peta {
        require(bab.isNotEmpty() && level.isNotEmpty()) { "Katalog peta kosong" }
        val urut = level.sortedBy { it.nomor }
        val pertama = urut.first().id
        val levelPeta = urut.map { info ->
            val s = status[info.id] ?: if (info.id == pertama) StatusLevel.TERBUKA else StatusLevel.TERKUNCI
            LevelPeta(info, s, jumlahSoal[info.id])
        }
        val aktif = levelPeta.firstOrNull { it.status == StatusLevel.TERBUKA && it.info.tersedia }
            ?: levelPeta.lastOrNull { it.status == StatusLevel.SELESAI }
            ?: levelPeta.first()
        val babAktif = bab.firstOrNull { it.urutan == aktif.info.bab } ?: bab.first()
        val levelBabAktif = levelPeta.filter { it.info.bab == babAktif.urutan }
        return Peta(
            bab = bab.sortedBy { it.urutan },
            level = levelPeta,
            levelAktif = aktif,
            babAktif = babAktif,
            telurDitemukan = levelBabAktif.count { it.status == StatusLevel.SELESAI },
            telurTotal = levelBabAktif.size,
            levelSelesai = levelPeta.count { it.status == StatusLevel.SELESAI },
            levelTotal = levelPeta.size,
            keluarga = 1 + (BAB_SAUDARA_PERTAMA..BAB_SAUDARA_TERAKHIR).count { b ->
                val isi = levelPeta.filter { it.info.bab == b }
                isi.isNotEmpty() && isi.all { it.status == StatusLevel.SELESAI }
            },
        )
    }
}
