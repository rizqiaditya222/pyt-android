package com.pyt.app.domain.model

/** Satu langkah peragaan, hasil `SusunLangkahPeragaan` (docs/05 §Dari jejak ke langkah peragaan). */
sealed interface Langkah {
    /** Baris [baris] berstatus "berjalan". */
    data class Sorot(val baris: Int) : Langkah

    /** Chip nilai variabel di kanan baris, mis. `nama = Pyt`. */
    data class Nilai(val baris: Int, val nama: String, val teks: String) : Langkah

    /** Balon ucapan berisi keluaran print. */
    data class Bicara(val baris: Int, val teks: String) : Langkah

    /** Aksi karakter (mulai Level 3). */
    data class Aksi(val baris: Int, val perintah: String) : Langkah

    /** Galat saat berjalan: baris berhenti, baris sesudahnya redup. */
    data class Berhenti(val baris: Int, val galat: String) : Langkah

    /** Galat sebelum berjalan: baris berhenti, tanpa peragaan. */
    data class DitolakSebelumJalan(val baris: Int, val galat: String) : Langkah

    /** Perulangan tanpa akhir: hanya putaran awal yang diperagakan. */
    data object TidakBerhenti : Langkah

    /**
     * Penutup: ekspresi dan ucapan dari umpan balik, lalu tanda baris penyebab.
     * [ucapan] null (peragaan soal latihan): balon terakhir dibiarkan.
     */
    data class Akhir(val ekspresi: String, val ucapan: String?, val tanda: TandaBaris?) : Langkah
}

data class TandaBaris(val baris: Int, val status: StatusBaris)

/** Status baris di JendelaKode (docs/03 §Komponen). */
enum class StatusBaris { BIASA, BERJALAN, PENYEBAB, BERHENTI, REDUP }

/** Chip di kanan baris. Format tampilannya diatur lapisan presentation. */
sealed interface Chip {
    data class Variabel(val nama: String, val teks: String) : Chip
    data class Keluaran(val teks: String) : Chip
}

/** Keadaan jendela kode dan balon pada satu saat peragaan. */
data class KeadaanPeragaan(
    /** Indeks 0 = baris 1. */
    val statusBaris: List<StatusBaris>,
    /** Nomor baris -> chip. */
    val chip: Map<Int, Chip> = emptyMap(),
    val balon: String? = null,
    /** Nilai terakhir setiap variabel (teks tampilan), mis. untuk meter tenaga L17. */
    val variabel: Map<String, String> = emptyMap(),
    val tidakBerhenti: Boolean = false,
    val selesai: Boolean = false,
) {
    companion object {
        fun awal(jumlahBaris: Int) = KeadaanPeragaan(statusBaris = List(jumlahBaris) { StatusBaris.BIASA })
    }
}
