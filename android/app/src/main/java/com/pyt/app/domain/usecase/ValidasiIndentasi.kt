package com.pyt.app.domain.usecase

import com.pyt.app.domain.model.Susunan

/**
 * Aturan struktural indentasi, sama persis dengan `indentasi_sah` di tools/precompute/precompute.py (docs/05):
 * - baris 1 rata kiri,
 * - baris sesudah baris berakhiran `:` bergeser tepat satu langkah,
 * - baris lain tidak boleh bergeser lebih jauh dari baris sebelumnya,
 * - baris terakhir tidak boleh berakhiran `:`.
 * Susunan yang melanggar tidak ada di tabel jejak. Aplikasi menolaknya sendiri sebagai IndentationError.
 */
object ValidasiIndentasi {

    /** Nomor baris (1-based) pertama yang melanggar, atau `null` bila sah. */
    fun barisSalah(susunan: Susunan): Int? {
        var sebelum = 0
        var titikDua = false
        susunan.baris.forEachIndexed { i, b ->
            val nomor = i + 1
            val ind = b.indent
            if (nomor == 1 && ind != 0) return 1
            if (titikDua && ind != sebelum + 1) return nomor
            if (!titikDua && ind > sebelum) return nomor
            sebelum = ind
            titikDua = b.blok.kode.trimEnd().endsWith(":")
        }
        return if (titikDua) susunan.baris.size else null
    }
}
