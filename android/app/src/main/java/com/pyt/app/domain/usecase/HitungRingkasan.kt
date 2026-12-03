package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.AturanXp
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.SoalDiulang
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.StatistikSesi
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.Ringkasan
import javax.inject.Inject

/** Menghitung isi layar Ringkasan dari percobaan pemain di satu level (docs/05 §Ringkasan level). */
class HitungRingkasan @Inject constructor() {

    /**
     * [percobaan] (Jalankan misi) dan [percobaanSoal] (jawaban latihan) berurutan dari yang pertama.
     * [mulaiMs] dan [selesaiMs] membatasi waktu sesi; bila null, waktu dihitung dari percobaan.
     */
    operator fun invoke(
        level: Level,
        percobaan: List<Percobaan>,
        percobaanSoal: List<PercobaanSoal> = emptyList(),
        mulaiMs: Long? = null,
        selesaiMs: Long? = null,
    ): Ringkasan {
        val puzzlePerId = level.puzzle.associateBy { it.id }

        // Kesalahan diatasi: label unik dari umpan balik yang muncul sebelum puzzle itu pertama kali benar.
        // Puzzle yang belum pernah benar tidak dihitung.
        val benarPertama = percobaan.withIndex()
            .filter { it.value.hasil == Hasil.BENAR }
            .groupBy({ it.value.puzzleId }, { it.index })
            .mapValues { it.value.min() }
        val kesalahanDiatasi = percobaan.withIndex()
            .filter { (i, p) -> benarPertama[p.puzzleId]?.let { i < it } == true }
            .mapNotNull { (_, p) -> puzzlePerId[p.puzzleId]?.umpanBalik?.getOrNull(p.umpanBalik)?.kesalahan }
            .distinct()

        return Ringkasan(
            levelUrutan = level.urutan,
            subjudul = level.adeganPenutup.firstOrNull()?.teks,
            jumlahSoal = level.puzzle.size,
            jumlahPercobaan = percobaan.size,
            kesalahanDiatasi = kesalahanDiatasi,
            perintahDipelajari = level.puzzle.flatMap { it.misi.perintahBaru }.distinctBy { it.kode },
            konsep = level.konsep,
            sesi = statistikSesi(level, percobaan, percobaanSoal, mulaiMs, selesaiMs),
        )
    }

    private fun statistikSesi(
        level: Level,
        percobaan: List<Percobaan>,
        percobaanSoal: List<PercobaanSoal>,
        mulaiMs: Long?,
        selesaiMs: Long?,
    ): StatistikSesi? {
        val latihan = level.soal.filterIsInstance<SoalLatihan>()
        if (latihan.isEmpty()) return null
        val total = percobaanSoal.size + percobaan.size
        val benar = percobaanSoal.count { it.benar } + percobaan.count { it.hasil == Hasil.BENAR }
        val pertama = percobaanSoal.groupBy { it.soalId }.mapValues { it.value.first().benar }
        val latihanTanpaSalah = latihan.count { pertama[it.id] == true }
        val misiBerhasil = percobaan.any { it.hasil == Hasil.BENAR }
        val tanpaSalah = latihanTanpaSalah == latihan.size && percobaan.firstOrNull()?.hasil == Hasil.BENAR
        val xp = latihanTanpaSalah * AturanXp.LATIHAN_BENAR +
            (if (misiBerhasil) AturanXp.MISI else 0) +
            (if (tanpaSalah) AturanXp.TANPA_SALAH else 0)
        val waktu = percobaanSoal.map { it.waktuMs } + percobaan.map { it.waktuMs }
        val awal = mulaiMs ?: percobaanSoal.firstOrNull()?.let { it.waktuMs - it.durasiMs } ?: waktu.minOrNull()
        val akhir = selesaiMs ?: waktu.maxOrNull()
        val diulang = percobaanSoal.filterNot { it.benar }.map { it.soalId }.toSet()
        return StatistikSesi(
            akurasiPersen = if (total == 0) 0 else (benar * 100 + total / 2) / total,
            durasiMs = if (awal != null && akhir != null) maxOf(0L, akhir - awal) else 0L,
            xpPerkiraan = xp,
            soalDiulang = latihan.withIndex().filter { it.value.id in diulang }.map { SoalDiulang(it.index + 1, it.value) },
        )
    }
}
