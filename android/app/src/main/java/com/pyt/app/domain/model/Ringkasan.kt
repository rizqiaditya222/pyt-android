package com.pyt.app.domain.model

/** Satu kali pemain menekan Jalankan. Bentuknya mengikuti `percobaan` di docs/06. */
data class Percobaan(
    val puzzleId: String,
    val kunciSusunan: String,
    val hasil: Hasil,
    /** Indeks aturan umpan balik yang tampil. */
    val umpanBalik: Int,
    /** Jumlah tingkat petunjuk yang sudah dibuka saat Jalankan. */
    val petunjukDipakai: Int,
    /** Epoch milidetik (java.time tidak tersedia di API 24 tanpa desugaring). */
    val waktuMs: Long,
)

/** Isi layar Ringkasan (docs/05 §Ringkasan level). */
data class Ringkasan(
    val levelUrutan: Int,
    /** Dari `adeganPenutup[0].teks`. */
    val subjudul: String?,
    val jumlahSoal: Int,
    val jumlahPercobaan: Int,
    /** Label unik, urut kemunculan. Boleh memuat backtick. */
    val kesalahanDiatasi: List<String>,
    val perintahDipelajari: List<PerintahBaru>,
    val konsep: String,
    /** Statistik sesi 7 soal (Sesi Selesai, docs/08 M8). Null untuk level tanpa soal latihan. */
    val sesi: StatistikSesi? = null,
)

data class StatistikSesi(
    /** Jawaban benar dibagi semua jawaban (latihan, termasuk ulangan, dan setiap Jalankan misi), 0–100. */
    val akurasiPersen: Int,
    /** Dari mulai level sampai misi selesai. */
    val durasiMs: Long,
    /** Perkiraan lokal, ditandai di layar. Nilai resmi dari server di M10. */
    val xpPerkiraan: Int,
    /** Soal latihan yang pernah salah lalu diulang, urut nomor soal. */
    val soalDiulang: List<SoalDiulang>,
)

data class SoalDiulang(val nomor: Int, val soal: SoalLatihan)
