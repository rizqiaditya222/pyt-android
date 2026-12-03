package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.JejakLatihan
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.Susunan
import javax.inject.Inject

/** Jawaban pemain untuk satu soal latihan. */
sealed interface Jawaban {
    /** Indeks di `pilihan` data (bukan posisi tampil yang sudah diacak). */
    data class Pilihan(val indeks: Int) : Jawaban
    data class BenarSalah(val nilai: Boolean) : Jawaban

    /** Nomor baris yang diketuk, mulai dari 1. */
    data class Baris(val nomor: Int) : Jawaban
    data class Susun(val susunan: Susunan) : Jawaban
}

data class Penilaian(
    val benar: Boolean,
    /** Bentuk jawaban yang dikirim ke server (lihat [com.pyt.app.domain.model.PercobaanSoal.jawaban]). */
    val teksJawaban: String,
    /** Susun blok: keluaran susunan pemain, null bila galat. */
    val keluaran: List<String>? = null,
    /** Susun blok: nama galat bila susunan galat. */
    val galat: String? = null,
)

/**
 * Menilai jawaban soal latihan dengan kunci statis, atau jejak precompute untuk susun blok.
 * Aplikasi tidak menjalankan Python (docs/08 K18).
 */
class NilaiJawaban @Inject constructor() {

    operator fun invoke(soal: SoalLatihan, jawaban: Jawaban, jejak: JejakLatihan? = null): Penilaian = when {
        soal is SoalPilihan && jawaban is Jawaban.Pilihan ->
            Penilaian(soal.benar(jawaban.indeks), soal.pilihan[jawaban.indeks])
        soal is SoalBenarSalah && jawaban is Jawaban.BenarSalah ->
            Penilaian(jawaban.nilai == soal.jawaban, jawaban.nilai.toString())
        soal is SoalCariBug && jawaban is Jawaban.Baris ->
            Penilaian(soal.benar(jawaban.nomor), jawaban.nomor.toString())
        soal is SoalSusunBlok && jawaban is Jawaban.Susun -> nilaiSusun(jawaban.susunan, requireNotNull(jejak) { "${soal.id}: jejak latihan tidak ada" })
        else -> throw IllegalArgumentException("${soal.id}: jawaban ${jawaban::class.simpleName} tidak cocok dengan jenis soal")
    }

    private fun nilaiSusun(susunan: Susunan, jejak: JejakLatihan): Penilaian {
        val kunci = susunan.kunci()
        val j = jejak.susunan[kunci]?.let(jejak.jejak::get)
        return when {
            j != null -> Penilaian(j.hasil == Hasil.BENAR, kunci, j.keluaran.takeIf { j.galat == null }, j.galat)
            // Indentasi tidak sah tidak disimpan di tabel (docs/05 §Kunci susunan).
            ValidasiIndentasi.barisSalah(susunan) != null -> Penilaian(false, kunci, galat = CariJejak.GALAT_INDENTASI)
            // Bug data: kunci tidak dikenal. Dianggap salah agar pemain tetap bisa mencoba lagi.
            else -> Penilaian(false, kunci)
        }
    }
}
