package com.pyt.app.domain.model

import java.time.LocalDate

/** Satu soal latihan dari level mana pun (Review dan Tantangan Harian, docs/08 M12). */
/** Soal sesi Review/Tantangan. [varian] dipilih server (docs/06), 0 = soal asli. */
data class RefSoal(val levelId: String, val soalId: String, val varian: Int = 0)

/** Kekuatan per bab di layar Review (mockup 08): label dan 1–4 segmen. */
enum class Kekuatan { KUAT, SEDANG, PERLU_LATIHAN }

data class KekuatanBab(val bab: Int, val akurasi: Int, val kekuatan: Kekuatan, val segmen: Int)

data class SeringKeliru(val soal: RefSoal, val salah: Int)

/** Isi `GET /review`: soal sesi berikutnya dan ringkasan layar Review. */
data class Review(
    val soal: List<RefSoal>,
    /** Soal yang pernah salah dan belum dijawab benar di Review atau Tantangan. */
    val menunggu: Int,
    /** Soal berbeda yang pernah dikerjakan. 0 = keadaan kosong. */
    val dikerjakan: Int,
    val perBab: List<KekuatanBab>,
    val seringKeliru: SeringKeliru?,
    val xp: Int,
)

/** Saringan sesi Review: satu bab (latih per konsep) atau satu konsep (kartu Kamus). */
data class SaringReview(val bab: Int? = null, val konsep: String? = null)

data class HariTantangan(val tanggal: LocalDate, val selesai: Boolean)

/** Isi `GET /tantangan`. Terkunci sampai L01 selesai. */
data class Tantangan(
    val terkunci: Boolean,
    val tanggal: LocalDate,
    val soal: List<RefSoal>,
    val selesai: Boolean,
    /** Senin–Minggu pekan ini. */
    val pekan: List<HariTantangan>,
    val xpSelesai: Int,
    val xpTanpaPetunjuk: Int,
)

/** Hasil kiriman sesi Review atau Tantangan. [xp] null bila server belum mengirim bagian gamifikasi. */
data class HasilSesi(val xp: HasilXp?, val tantanganSelesai: Boolean = false)

/** Kartu Kamus (data/kamus, docs/08 M12). Terbuka saat [level] selesai. */
data class KartuKamus(
    val konsep: String,
    val level: String,
    val bab: Int,
    val judul: String,
    val ringkas: String,
    val penjelasan: String,
    val contoh: String,
    val keluaran: List<String>,
    val ingat: String,
    val terbuka: Boolean,
)

data class PesertaPeringkat(
    val peringkat: Int,
    val nama: String,
    val xp: Int,
    val kamu: Boolean,
    /** Foto profil pilihan peserta (2026-12-06); null = lingkaran inisial. */
    val fotoProfil: FotoProfil? = null,
)

/** Peringkat pekan ini (M13, K23). [sisaHari] 0 = berakhir hari ini. */
data class Peringkat(val mulai: LocalDate, val akhir: LocalDate, val sisaHari: Int, val peserta: List<PesertaPeringkat>)
