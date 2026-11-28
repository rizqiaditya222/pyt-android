package com.pyt.app.domain.model

/** Satu baris susunan pemain: blok, indentasi, dan token rumpang bila ada. */
data class BarisSusunan(
    val blok: Blok,
    val indent: Int = 0,
    val token: String? = null,
)

/** Susunan lengkap pemain, berurutan dari baris 1. */
data class Susunan(val baris: List<BarisSusunan>) {

    /**
     * Kunci susunan, harus sama persis dengan `precompute.py`:
     * per baris `<kunci blok>:<indent>` ditambah `:<token>` bila ada, digabung dengan `|`.
     */
    fun kunci(): String = baris.joinToString(PEMISAH_BARIS) { b ->
        buildString {
            append(b.blok.kunciBlok).append(PEMISAH_BAGIAN).append(b.indent)
            if (b.token != null) append(PEMISAH_BAGIAN).append(b.token)
        }
    }

    private companion object {
        const val PEMISAH_BARIS = "|"
        const val PEMISAH_BAGIAN = ":"
    }
}
