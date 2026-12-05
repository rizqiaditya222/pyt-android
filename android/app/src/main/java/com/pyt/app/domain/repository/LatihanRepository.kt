package com.pyt.app.domain.repository

import com.pyt.app.domain.model.HasilSesi
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.Peringkat
import com.pyt.app.domain.model.Review
import com.pyt.app.domain.model.SaringReview
import com.pyt.app.domain.model.Tantangan
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Review, Tantangan Harian, Kamus (M12), dan Peringkat (M13). Review, Tantangan, dan Peringkat butuh
 * jaringan (server memilih soal dan menghitung XP); fungsi suspend melempar galat bila gagal.
 * Kamus dibundel di aplikasi dan terbuka menurut progres lokal, jadi tetap tampil saat luring.
 */
interface LatihanRepository {
    suspend fun review(saring: SaringReview = SaringReview()): Review
    suspend fun kirimReview(idKlien: String, jawaban: List<PercobaanSoal>): HasilSesi

    suspend fun tantangan(): Tantangan
    suspend fun kirimTantangan(idKlien: String, tanggal: LocalDate, jawaban: List<PercobaanSoal>, petunjukDipakai: Int): HasilSesi

    val kamus: Flow<List<KartuKamus>>

    suspend fun peringkat(): Peringkat
}
