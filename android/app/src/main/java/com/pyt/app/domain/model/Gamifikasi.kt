package com.pyt.app.domain.model

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Streak hari berurutan dengan XP (docs/06 §Gamifikasi M10). */
data class Streak(val sekarang: Int, val terbaik: Int)

/** [petiDibuka]: bonus peti hari ini sudah diklaim (2026-12-07; bonus tidak lagi otomatis saat target tercapai). */
data class TargetHarian(val target: Int, val xpHariIni: Int, val tercapai: Boolean, val petiDibuka: Boolean = false)

data class XpHari(val tanggal: LocalDate, val xp: Int)

/** Penguasaan satu bab: persen soal latihan yang pernah dijawab benar, null bila data bab belum ada. */
data class Penguasaan(val bab: Int, val konsep: String, val persen: Int?)

/** `GET /profil`. [diperbarui] = tanggal lokal saat diambil, untuk menilai apakah XP hari ini masih berlaku. */
data class Profil(
    val email: String,
    val bergabung: LocalDate?,
    val totalXp: Int,
    val streak: Streak,
    val targetHarian: TargetHarian,
    val levelSelesai: Int,
    val akurasi: Int?,
    val xp7Hari: List<XpHari>,
    val penguasaan: List<Penguasaan>,
    val diperbarui: LocalDate,
    /** Nama tampilan dari server, null untuk akun lama tanpa nama. */
    val nama: String? = null,
    /** Apel yang bisa diberikan ke Pyt (2026-12-05). [totalXp] = apel dimakan x [AturanGamifikasi.XP_PER_APEL]. */
    val apel: Int = 0,
    val apelDimakan: Int = 0,
    /** Poin menuju apel berikutnya (0..9). */
    val poinApel: Int = 0,
    /** Foto profil pilihan (2026-12-06); null = lingkaran inisial. */
    val fotoProfil: FotoProfil? = null,
    /** Tur tutorial sorotan yang sudah dilihat akun ini (2026-12-06). Bawaan: semua, agar tur tidak muncul tanpa data server. */
    val tutorialDilihat: Set<BagianTutorial> = BagianTutorial.entries.toSet(),
)

/** Jawaban `POST /profil/makan`. */
data class HasilMakan(val xpDidapat: Int, val totalXp: Int, val apel: Int, val apelDimakan: Int, val poinApel: Int)

enum class GalatMakan { APEL_KURANG, TANPA_KONEKSI, LAINNYA }

/** `POST /profil/peti`: [bonus] poin masuk, [apelDidapat] apel baru dari bonus itu. [baru] false bila sudah dibuka sebelumnya. */
data class HasilPeti(val baru: Boolean, val bonus: Int, val apelDidapat: Int, val apel: Int, val poinApel: Int)

enum class GalatPeti { BELUM_PENUH, TANPA_KONEKSI, LAINNYA }

sealed interface HasilBukaPeti {
    data class Berhasil(val hasil: HasilPeti) : HasilBukaPeti
    data class Gagal(val galat: GalatPeti) : HasilBukaPeti
}

sealed interface HasilBeriMakan {
    data class Berhasil(val hasil: HasilMakan) : HasilBeriMakan
    data class Gagal(val galat: GalatMakan) : HasilBeriMakan
}

data class ProgresLencana(val nilai: Int, val target: Int)

/** Satu lencana P1 (Aset_Visual.md §6). [kode] = nama berkas tanpa `badge_`. */
data class Lencana(
    val kode: String,
    val nama: String,
    val syarat: String,
    val terbuka: Boolean,
    val progres: ProgresLencana,
)

data class RincianXp(val sumber: String, val jumlah: Int)

/** Bagian gamifikasi dari respons `POST /level/:id/hasil` (XP resmi, K17). */
data class HasilXp(
    val xpDidapat: Int,
    val rincian: List<RincianXp>,
    val streak: Streak,
    val targetHarian: TargetHarian,
    val targetTercapai: Boolean,
    val lencanaBaru: List<LencanaBaru>,
    /** Apel dari poin kiriman ini, null bila server belum mengirim (2026-12-05). */
    val apelDidapat: Int? = null,
    val apel: Int? = null,
    val poinApel: Int? = null,
)

data class LencanaBaru(val kode: String, val nama: String)

/** Pilihan target harian (Onboarding.dc.html). Menit hanya label; XP yang dikirim ke server. */
enum class PilihanTarget(val xp: Int, val menit: Int) {
    SANTAI(10, 5),
    BIASA(20, 10),
    SERIUS(30, 15),
    INTENS(50, 20),
    ;

    companion object {
        val BAWAAN = BIASA
        fun dariXp(xp: Int): PilihanTarget = entries.firstOrNull { it.xp == xp } ?: BAWAAN
    }
}

/** Pengaturan lokal (Pengaturan.dc.html, hanya yang berfungsi). */
data class Pengaturan(
    val pengingatAktif: Boolean = true,
    /** Menit sejak tengah malam. Bawaan 19.00 (mockup Onboarding). */
    val jamPengingat: Int = 19 * 60,
    val animasiPyt: Boolean = true,
    val getaran: Boolean = true,
    /** Efek suara benar, salah, ketuk blok, dan level selesai (M13). */
    val efekSuara: Boolean = true,
    /** Onboarding target harian sudah dilewati (K24). */
    val onboardingSelesai: Boolean = false,
    /** Naga keluarga Pyt yang animasi datangnya sudah pernah tampil di Beranda (1..4). */
    val keluargaDilihat: Int = 1,
)

/** Empat pilihan foto profil (permintaan pemilik proyek 2026-12-06). [kode] = nilai `fotoProfil` di server. */
enum class FotoProfil(val kode: String) {
    PYT("pyt"), KHAI("khai"), MIRA("mira"), RIN("rin");

    companion object {
        fun dariKode(kode: String?): FotoProfil? = entries.firstOrNull { it.kode == kode }
    }
}

/** Tur tutorial sorotan (keputusan pemilik proyek 2026-12-06). [kode] = nilai di `tutorialDilihat` server. */
enum class BagianTutorial(val kode: String) {
    BERANDA("beranda"), PUZZLE("puzzle");

    companion object {
        fun dariKode(kode: String?): BagianTutorial? = entries.firstOrNull { it.kode == kode }
    }
}

/** Aturan tampilan gamifikasi yang murni (diuji tanpa Android). */
object AturanGamifikasi {
    const val HARI_STREAK = 7

    /**
     * Lencana terkunci dengan progres relatif terbesar yang sudah dimulai (Lencana.dc.html "Hampir terbuka").
     * Null bila tidak ada.
     */
    fun hampirTerbuka(lencana: List<Lencana>): Lencana? = lencana
        .filter { !it.terbuka && it.progres.nilai > 0 && it.progres.target > 0 }
        .maxByOrNull { it.progres.nilai.toDouble() / it.progres.target }

    /**
     * Tujuh hari terakhir berakhir [hariIni] untuk baris streak Sesi Selesai: true bila hari itu termasuk
     * streak yang sedang berjalan.
     */
    fun hariStreak(streak: Int, hariIni: LocalDate): List<Pair<LocalDate, Boolean>> =
        (HARI_STREAK - 1 downTo 0).map { mundur -> hariIni.minusDays(mundur.toLong()) to (mundur < streak) }

    /** Pengingat dikirim bila aktif dan target hari ini belum tercapai menurut profil terakhir. */
    fun perluPengingat(pengaturan: Pengaturan, profil: Profil?, hariIni: LocalDate): Boolean {
        if (!pengaturan.pengingatAktif) return false
        if (profil == null || profil.diperbarui != hariIni) return true
        return !profil.targetHarian.tercapai
    }

    /** Segmen terisi pada bilah misi harian (Main.dc.html: 5 segmen). */
    fun segmenTarget(target: TargetHarian, jumlah: Int = 5): Int =
        if (target.target <= 0) 0 else minOf(jumlah, target.xpHariIni * jumlah / target.target)

    /** Indeks hari 0 = Senin … 6 = Minggu, untuk nama hari pendek. */
    fun indeksHari(tanggal: LocalDate): Int = tanggal.dayOfWeek.value - DayOfWeek.MONDAY.value

    /** Jeda dari [sekarang] ke pengingat berikutnya pukul [menit] (hari ini bila belum lewat, selain itu besok). */
    fun jedaPengingat(sekarang: LocalDateTime, menit: Int): Duration {
        val jam = LocalTime.of(menit / 60, menit % 60)
        var tujuan = sekarang.toLocalDate().atTime(jam)
        if (!tujuan.isAfter(sekarang)) tujuan = tujuan.plusDays(1)
        return Duration.between(sekarang, tujuan)
    }

    /** Poin belajar per apel, juga XP per apel yang dimakan Pyt (server: `XP.PER_APEL`). */
    const val XP_PER_APEL = 10

    /** Bonus peti saat target harian tercapai (server: `TARGET_HARIAN`, docs/06 §Gamifikasi). */
    const val BONUS_TARGET = 10

    /**
     * Nama sapaan dari email (belum ada nama tampilan di akun): huruf di depan bagian lokal,
     * huruf pertama kapital. `rizqi.a22@x` → `Rizqi`.
     */
    fun namaTampilan(email: String): String {
        val lokal = email.substringBefore('@')
        val huruf = lokal.takeWhile { it.isLetter() }.ifEmpty { lokal }
        return huruf.replaceFirstChar { it.uppercaseChar() }
    }

    /**
     * Nama depan untuk tempat sempit (pil profil di Beranda): kata pertama dari [nama]. Uji perangkat 2026-12-06:
     * nama akun yang panjang mendorong chip streak, XP, dan apel keluar layar.
     */
    fun namaDepan(nama: String): String = nama.trim().takeWhile { !it.isWhitespace() }

    /** Target harian yang berlaku [hariIni]: profil dari hari lain berarti XP hari ini belum ada. */
    fun targetHariIni(profil: Profil, hariIni: LocalDate): TargetHarian =
        if (profil.diperbarui == hariIni) profil.targetHarian
        else TargetHarian(profil.targetHarian.target, 0, false, false)

    /**
     * Streak yang masih berlaku [hariIni] dari profil yang mungkin lama (luring). Server menghitung streak
     * sampai hari ini, atau sampai kemarin bila hari ini belum ada XP (docs/06).
     */
    fun streakHariIni(profil: Profil, hariIni: LocalDate): Int {
        val s = profil.streak.sekarang
        return when (profil.diperbarui) {
            hariIni -> s
            hariIni.minusDays(1) -> if (profil.targetHarian.xpHariIni > 0) s else 0
            else -> 0
        }
    }

    /**
     * Grafik "XP minggu ini" (Statistik.dc.html): Senin–Minggu pekan [hariIni].
     * Hari setelah [hariIni] bernilai null (batang abu-abu).
     */
    fun xpMingguIni(xp7Hari: List<XpHari>, hariIni: LocalDate): List<Pair<LocalDate, Int?>> {
        val senin = hariIni.minusDays(indeksHari(hariIni).toLong())
        val per = xp7Hari.associate { it.tanggal to it.xp }
        return (0L until 7L).map { i ->
            val t = senin.plusDays(i)
            t to (if (t.isAfter(hariIni)) null else per[t] ?: 0)
        }
    }
}
