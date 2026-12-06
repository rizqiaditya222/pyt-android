package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.KartuKamus
import javax.inject.Inject

/**
 * Materi pengantar sebelum level (permintaan pemilik proyek 2026-12-06, masukan dosen pembimbing): kartu Kamus
 * yang konsepnya diperkenalkan di [levelId], urut daftar Kamus. Level yang tidak memperkenalkan konsep baru
 * (mis. L17) memakai kartu konsep yang dipakai soal latihannya ([konsepSoal]), dalam urutan kemunculan.
 */
class PilihMateri @Inject constructor() {
    operator fun invoke(kamus: List<KartuKamus>, levelId: String, konsepSoal: List<String>): List<KartuKamus> {
        val baru = kamus.filter { it.level == levelId }
        if (baru.isNotEmpty()) return baru
        val perKonsep = kamus.associateBy { it.konsep }
        return konsepSoal.distinct().mapNotNull { perKonsep[it] }
    }
}
