package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.HasilJalan
import com.pyt.app.domain.model.Jejak
import com.pyt.app.domain.model.JejakSoal
import com.pyt.app.domain.model.JenisPeristiwa
import com.pyt.app.domain.model.Langkah
import com.pyt.app.domain.model.Peristiwa
import com.pyt.app.domain.model.Puzzle
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.domain.model.TandaBaris
import javax.inject.Inject

/** Mengubah peristiwa jejak menjadi langkah peragaan (docs/05 §Dari jejak ke langkah peragaan). */
class SusunLangkahPeragaan @Inject constructor() {

    operator fun invoke(jejak: Jejak, puzzle: Puzzle): List<Langkah> {
        val langkah = langkahPeristiwa(jejak.peristiwa, jejak.hasil == Hasil.BATAS_LANGKAH)
        val aturan = puzzle.umpanBalik.getOrNull(jejak.umpanBalik)
            ?: error("${puzzle.id}: jejak ${jejak.id} merujuk umpan balik ${jejak.umpanBalik} yang tidak ada")
        langkah += Langkah.Akhir(aturan.ekspresi, aturan.ucapan, tandaPenyebab(jejak))
        return langkah
    }

    /**
     * Langkah peragaan soal latihan (tombol "Lihat Pyt menjalankannya").
     *
     * Soal latihan tidak punya aturan umpan balik per jejak: [ekspresi] akhir ditentukan pemanggil
     * dari benar-salahnya jawaban, tanpa ucapan. Baris galat ditandai BERHENTI.
     */
    fun untukSoal(jejak: JejakSoal, ekspresi: String): List<Langkah> {
        val tidakBerhenti = jejak.hasil == HasilJalan.BATAS_LANGKAH
        val langkah = langkahPeristiwa(jejak.peristiwa, tidakBerhenti)
        val tanda = jejak.barisGalat?.takeIf { jejak.hasil == HasilJalan.GALAT || jejak.hasil == HasilJalan.GALAT_AWAL }
            ?.let { TandaBaris(it, StatusBaris.BERHENTI) }
        langkah += Langkah.Akhir(ekspresi, null, tanda)
        return langkah
    }

    private fun langkahPeristiwa(peristiwa: List<Peristiwa>, tidakBerhenti: Boolean): MutableList<Langkah> {
        val langkah = mutableListOf<Langkah>()
        var barisSebelumnya: Int? = null
        var putaranSelesai = 0

        for (p in peristiwa) {
            val baris = p.baris ?: BARIS_CADANGAN
            when (p.jenis) {
                JenisPeristiwa.BARIS -> {
                    // Lompat mundur ke baris yang sama atau lebih atas = putaran perulangan baru.
                    if (tidakBerhenti && barisSebelumnya != null && baris <= barisSebelumnya) {
                        putaranSelesai++
                        if (putaranSelesai >= PUTARAN_TIDAK_BERHENTI) break
                    }
                    barisSebelumnya = baris
                    langkah += Langkah.Sorot(baris)
                }
                JenisPeristiwa.VARIABEL_BARU, JenisPeristiwa.VARIABEL_BERUBAH -> {
                    val (nama, repr) = pisahPenugasan(p.nilai.orEmpty())
                    langkah += Langkah.Nilai(baris, nama, reprKeTeks(repr))
                }
                JenisPeristiwa.KELUARAN -> langkah += Langkah.Bicara(baris, p.nilai.orEmpty())
                JenisPeristiwa.PERINTAH -> langkah += Langkah.Aksi(baris, p.nilai.orEmpty())
                JenisPeristiwa.GALAT_JALAN -> langkah += Langkah.Berhenti(baris, p.nilai.orEmpty())
                JenisPeristiwa.GALAT_AWAL -> langkah += Langkah.DitolakSebelumJalan(baris, p.nilai.orEmpty())
                JenisPeristiwa.BATAS_LANGKAH -> Unit // ditambahkan sekali di bawah
            }
        }
        if (tidakBerhenti) langkah += Langkah.TidakBerhenti
        return langkah
    }

    private fun tandaPenyebab(jejak: Jejak): TandaBaris? {
        val baris = jejak.barisPenyebab ?: return null
        val status = when (jejak.hasil) {
            Hasil.SALAH -> StatusBaris.PENYEBAB
            Hasil.GALAT, Hasil.GALAT_AWAL -> StatusBaris.BERHENTI
            Hasil.BENAR, Hasil.BATAS_LANGKAH -> return null
        }
        return TandaBaris(baris, status)
    }

    private fun pisahPenugasan(nilai: String): Pair<String, String> {
        val i = nilai.indexOf('=')
        return if (i < 0) nilai to "" else nilai.substring(0, i) to nilai.substring(i + 1)
    }

    companion object {
        /** Jumlah putaran yang diperagakan untuk perulangan tanpa akhir. [tentukan] docs/05, sementara 3. */
        const val PUTARAN_TIDAK_BERHENTI = 3

        /** PE-10 bisa tanpa nomor baris. */
        private const val BARIS_CADANGAN = 1
    }
}

/**
 * Mengubah repr Python menjadi teks tampilan: `'Pyt'` -> `Pyt`.
 * Nilai selain string (angka, True, list) ditampilkan apa adanya.
 */
fun reprKeTeks(repr: String): String {
    if (repr.length < 2) return repr
    val kutip = repr.first()
    if ((kutip != '\'' && kutip != '"') || repr.last() != kutip) return repr
    val isi = repr.substring(1, repr.length - 1)
    val hasil = StringBuilder()
    var i = 0
    while (i < isi.length) {
        val c = isi[i]
        if (c == '\\' && i + 1 < isi.length) {
            when (val n = isi[i + 1]) {
                'n' -> hasil.append('\n')
                't' -> hasil.append('\t')
                '\\', '\'', '"' -> hasil.append(n)
                else -> hasil.append(c).append(n)
            }
            i += 2
        } else {
            hasil.append(c)
            i++
        }
    }
    return hasil.toString()
}
