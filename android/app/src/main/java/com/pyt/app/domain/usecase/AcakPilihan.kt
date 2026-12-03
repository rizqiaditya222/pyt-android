package com.pyt.app.domain.usecase

import kotlin.random.Random

/**
 * Urutan tampil pilihan jawaban. Data selalu menaruh kunci di depan (Susunan Soal), jadi pilihan
 * diacak setiap kali soal tampil, termasuk saat diulang (docs/08 K20). Kunci tidak dibiarkan di
 * posisi yang sama dengan data.
 */
object AcakPilihan {
    /** Indeks pilihan data dalam urutan tampil. */
    fun urutan(jumlah: Int, kunci: Int, acak: Random): List<Int> {
        if (jumlah < 2) return List(jumlah) { it }
        val hasil = (0 until jumlah).shuffled(acak).toMutableList()
        if (hasil.indexOf(kunci) == kunci) {
            // Tukar kunci dengan tetangganya agar tidak di posisi aslinya.
            val i = hasil.indexOf(kunci)
            val j = (i + 1) % jumlah
            hasil[i] = hasil[j].also { hasil[j] = hasil[i] }
        }
        return hasil
    }
}
