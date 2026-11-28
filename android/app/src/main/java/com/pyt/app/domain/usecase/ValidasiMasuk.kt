package com.pyt.app.domain.usecase

import javax.inject.Inject

enum class GalatEmail { KOSONG, TIDAK_VALID }
enum class GalatSandi { KOSONG, TERLALU_PENDEK }

data class HasilValidasiMasuk(val email: GalatEmail?, val sandi: GalatSandi?) {
    val sah: Boolean get() = email == null && sandi == null
}

/** Validasi isian MasukEmail sebelum dikirim (docs/03: email sah, sandi minimal 8 karakter). */
class ValidasiMasuk @Inject constructor() {

    operator fun invoke(email: String, sandi: String): HasilValidasiMasuk {
        val e = email.trim()
        return HasilValidasiMasuk(
            email = when {
                e.isEmpty() -> GalatEmail.KOSONG
                !POLA_EMAIL.matches(e) -> GalatEmail.TIDAK_VALID
                else -> null
            },
            sandi = when {
                sandi.isEmpty() -> GalatSandi.KOSONG
                sandi.length < PANJANG_SANDI_MINIMAL -> GalatSandi.TERLALU_PENDEK
                else -> null
            },
        )
    }

    companion object {
        const val PANJANG_SANDI_MINIMAL = 8

        /** Bagian lokal, @, domain dengan setidaknya satu titik. Tanpa spasi. */
        private val POLA_EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    }
}
