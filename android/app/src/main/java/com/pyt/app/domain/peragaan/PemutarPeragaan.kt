package com.pyt.app.domain.peragaan

import com.pyt.app.domain.model.Chip
import com.pyt.app.domain.model.KeadaanPeragaan
import com.pyt.app.domain.model.Langkah
import com.pyt.app.domain.model.StatusBaris
import kotlinx.coroutines.delay

/**
 * Memutar daftar [Langkah] satu per satu.
 * Bagian Compose (status baris, chip, balon) dilaporkan lewat `onKeadaan`.
 * Bagian Rive (ekspresi, mulut bicara, aksi) lewat [PanggungPeragaan].
 */
class PemutarPeragaan(
    private val panggung: PanggungPeragaan,
    private val durasi: DurasiPeragaan = DurasiPeragaan(),
) {

    suspend fun putar(langkah: List<Langkah>, jumlahBaris: Int, onKeadaan: (KeadaanPeragaan) -> Unit) {
        var k = KeadaanPeragaan.awal(jumlahBaris)
        fun ubah(baru: KeadaanPeragaan) {
            k = baru
            onKeadaan(k)
        }

        for (l in langkah) {
            when (l) {
                is Langkah.Sorot -> {
                    ubah(k.copy(statusBaris = k.statusBaris.berjalanDi(l.baris)))
                    delay(durasi.sorotMs)
                }
                is Langkah.Nilai -> ubah(
                    k.copy(chip = k.chip + (l.baris to Chip.Variabel(l.nama, l.teks)), variabel = k.variabel + (l.nama to l.teks)),
                )
                is Langkah.Bicara -> {
                    ubah(k.copy(chip = k.chip + (l.baris to Chip.Keluaran(l.teks)), balon = l.teks))
                    panggung.bicara(true)
                    delay(durasi.balonMs)
                    panggung.bicara(false)
                }
                is Langkah.Aksi -> panggung.aksi(l.perintah)
                is Langkah.Berhenti -> {
                    ubah(k.copy(statusBaris = berhentiDi(l.baris, jumlahBaris)))
                    delay(durasi.sorotMs)
                }
                is Langkah.DitolakSebelumJalan ->
                    ubah(k.copy(statusBaris = k.statusBaris.ganti(l.baris, StatusBaris.BERHENTI)))
                Langkah.TidakBerhenti -> ubah(k.copy(tidakBerhenti = true))
                is Langkah.Akhir -> {
                    var status = k.statusBaris.map { if (it == StatusBaris.BERJALAN) StatusBaris.BIASA else it }
                    l.tanda?.let { status = status.ganti(it.baris, it.status) }
                    panggung.setEkspresi(l.ekspresi)
                    ubah(k.copy(statusBaris = status, balon = l.ucapan ?: k.balon))
                    delay(durasi.jedaHasilMs)
                    ubah(k.copy(selesai = true))
                }
            }
        }
    }

    private fun List<StatusBaris>.berjalanDi(baris: Int) = mapIndexed { i, s ->
        when {
            i == baris - 1 -> StatusBaris.BERJALAN
            s == StatusBaris.BERJALAN -> StatusBaris.BIASA
            else -> s
        }
    }

    private fun berhentiDi(baris: Int, jumlahBaris: Int) = List(jumlahBaris) { i ->
        when {
            i == baris - 1 -> StatusBaris.BERHENTI
            i > baris - 1 -> StatusBaris.REDUP
            else -> StatusBaris.BIASA
        }
    }

    private fun List<StatusBaris>.ganti(baris: Int, status: StatusBaris) =
        mapIndexed { i, s -> if (i == baris - 1) status else s }
}
