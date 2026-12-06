package com.pyt.app.domain.model

/**
 * Satu jawaban soal latihan. Dicatat setiap kali pemain memeriksa jawaban, termasuk ulangan,
 * lalu ikut terkirim bersama hasil level (docs/06 §Hasil level, docs/08 M8).
 */
data class PercobaanSoal(
    val soalId: String,
    /** Jawaban dalam bentuk yang bisa diperiksa server: teks pilihan, `true`/`false`, nomor baris, atau kunci susunan. */
    val jawaban: String,
    val benar: Boolean,
    /** Epoch milidetik saat jawaban diperiksa. */
    val waktuMs: Long,
    /** Lama soal tampil sampai diperiksa. */
    val durasiMs: Long,
    /** Varian soal yang dijawab (0 = soal asli, docs/05 §Varian soal). */
    val varian: Int = 0,
)

enum class StatusSoal {
    BELUM,
    BENAR,

    /** Pernah salah dan belum dijawab benar: masih di antrean ulang. */
    SALAH,

    /** Pernah salah, lalu benar saat diulang. */
    DIPERBAIKI,
}

/**
 * Antrean soal latihan satu level (docs/08 K20, diputuskan 2026-12-03): S1–S6 berurutan, lalu soal yang
 * salah diulang di akhir antrean sampai benar. Misi (S7) baru dimulai setelah antrean kosong.
 */
data class SesiLatihan(
    val soal: List<SoalLatihan>,
    val antrean: List<String> = soal.map { it.id },
    val status: Map<String, StatusSoal> = soal.associate { it.id to StatusSoal.BELUM },
) {
    private val perId = soal.associateBy { it.id }

    val sekarang: SoalLatihan? get() = antrean.firstOrNull()?.let(perId::getValue)

    val selesai: Boolean get() = antrean.isEmpty()

    /** Soal sekarang adalah ulangan soal yang pernah salah. */
    val mengulang: Boolean get() = sekarang?.let { status[it.id] == StatusSoal.SALAH } == true

    /** Soal yang masih harus diulang, urut nomor soal. */
    val menungguUlang: List<SoalLatihan> get() = soal.filter { status[it.id] == StatusSoal.SALAH }

    /** Nomor soal di level, mulai dari 1 (S1 = 1). */
    fun nomor(s: SoalLatihan): Int = soal.indexOfFirst { it.id == s.id } + 1

    /** Jawab soal sekarang. Salah: soal masuk lagi ke akhir antrean. */
    fun jawab(benar: Boolean): SesiLatihan {
        val id = antrean.firstOrNull() ?: return this
        val baru = when {
            benar && status[id] == StatusSoal.SALAH -> StatusSoal.DIPERBAIKI
            benar -> StatusSoal.BENAR
            else -> StatusSoal.SALAH
        }
        return copy(antrean = antrean.drop(1) + (if (benar) emptyList() else listOf(id)), status = status + (id to baru))
    }
}
