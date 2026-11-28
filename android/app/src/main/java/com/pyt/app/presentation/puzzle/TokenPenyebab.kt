package com.pyt.app.presentation.puzzle

import com.pyt.app.domain.model.Blok
import com.pyt.app.domain.model.Hasil

private val polaString = Regex("\"[^\"]*\"|'[^']*'")
private val polaArgumen = Regex("\\(([A-Za-z_][A-Za-z0-9_]*)\\)")

/**
 * Token yang disorot merah di baris penyebab (Salah.png: `"nama"`, Galat.png: `nama`).
 * Jejak tidak menyimpan token ini, jadi untuk sementara ditebak (K13, menunggu keputusan):
 * - SALAH dengan blok pengecoh: literal string pertama di baris itu.
 * - GALAT NameError: argumen nama di dalam kurung, mis. `print(nama)` → `nama`.
 * Selain itu tidak ada token yang disorot. Label baris tetap tampil.
 */
fun tokenPenyebab(blok: Blok, hasil: Hasil, galat: String?): String? = when {
    hasil == Hasil.SALAH && blok.miskonsepsi != null -> polaString.find(blok.kode)?.value
    hasil == Hasil.GALAT && galat == "NameError" -> polaArgumen.find(blok.kode)?.groupValues?.get(1)
    else -> null
}
