package com.pyt.app.domain.model

/** Potongan teks data level: teks biasa atau kode (ditampilkan dengan font mono). */
data class PotonganTeks(val teks: String, val kode: Boolean)

private const val BACKTICK = '`'

/**
 * Memecah teks yang menandai kode dengan backtick, mis. "`nama` dipakai sebelum diisi".
 * Backtick tanpa pasangan dibiarkan sebagai teks biasa.
 */
fun pecahTeksBerkode(teks: String): List<PotonganTeks> {
    val hasil = mutableListOf<PotonganTeks>()
    var i = 0
    val biasa = StringBuilder()
    while (i < teks.length) {
        val tutup = if (teks[i] == BACKTICK) teks.indexOf(BACKTICK, i + 1) else -1
        if (tutup > i) {
            if (biasa.isNotEmpty()) hasil += PotonganTeks(biasa.toString(), kode = false).also { biasa.clear() }
            hasil += PotonganTeks(teks.substring(i + 1, tutup), kode = true)
            i = tutup + 1
        } else {
            biasa.append(teks[i])
            i++
        }
    }
    if (biasa.isNotEmpty()) hasil += PotonganTeks(biasa.toString(), kode = false)
    return hasil
}
