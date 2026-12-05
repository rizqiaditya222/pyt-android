package com.pyt.app.domain.usecase

import javax.inject.Inject

enum class GalatEmail { KOSONG, TIDAK_VALID }
enum class GalatSandi { KOSONG, TERLALU_PENDEK, TERLALU_PANJANG }
enum class GalatNama { KOSONG, TERLALU_PANJANG }
enum class GalatUlangiSandi { TIDAK_SAMA }
enum class GalatKode { TIDAK_VALID }

data class HasilValidasiMasuk(
    val email: GalatEmail? = null,
    val sandi: GalatSandi? = null,
    val nama: GalatNama? = null,
    val ulangiSandi: GalatUlangiSandi? = null,
    val kode: GalatKode? = null,
) {
    val sah: Boolean get() = email == null && sandi == null && nama == null && ulangiSandi == null && kode == null
}

/**
 * Validasi isian Masuk, Daftar, dan Lupa sandi sebelum dikirim. Batas sama dengan server (`backend/src/skema.js`):
 * email sah, sandi 8 karakter sampai 72 byte, nama 1–40 karakter, kode 6 angka.
 */
class ValidasiMasuk @Inject constructor() {

    operator fun invoke(email: String, sandi: String): HasilValidasiMasuk =
        HasilValidasiMasuk(email = email(email), sandi = sandi(sandi))

    fun daftar(nama: String, email: String, sandi: String, ulangiSandi: String) = HasilValidasiMasuk(
        nama = nama(nama),
        email = email(email),
        sandi = sandi(sandi),
        ulangiSandi = ulangi(sandi, ulangiSandi),
    )

    fun mintaKode(email: String) = HasilValidasiMasuk(email = email(email))

    fun aturUlang(kode: String, sandi: String, ulangiSandi: String) = HasilValidasiMasuk(
        kode = if (POLA_KODE.matches(kode.trim())) null else GalatKode.TIDAK_VALID,
        sandi = sandi(sandi),
        ulangiSandi = ulangi(sandi, ulangiSandi),
    )

    private fun email(email: String): GalatEmail? {
        val e = email.trim()
        return when {
            e.isEmpty() -> GalatEmail.KOSONG
            !POLA_EMAIL.matches(e) -> GalatEmail.TIDAK_VALID
            else -> null
        }
    }

    private fun sandi(sandi: String): GalatSandi? = when {
        sandi.isEmpty() -> GalatSandi.KOSONG
        sandi.length < PANJANG_SANDI_MINIMAL -> GalatSandi.TERLALU_PENDEK
        sandi.toByteArray(Charsets.UTF_8).size > BYTE_SANDI_MAKSIMAL -> GalatSandi.TERLALU_PANJANG
        else -> null
    }

    private fun nama(nama: String): GalatNama? {
        val n = nama.trim()
        return when {
            n.isEmpty() -> GalatNama.KOSONG
            n.length > PANJANG_NAMA_MAKSIMAL -> GalatNama.TERLALU_PANJANG
            else -> null
        }
    }

    /** Hanya diperiksa bila sandi sendiri sudah sah, agar tidak dua galat sekaligus. */
    private fun ulangi(sandi: String, ulangi: String): GalatUlangiSandi? =
        if (sandi(sandi) == null && sandi != ulangi) GalatUlangiSandi.TIDAK_SAMA else null

    companion object {
        const val PANJANG_SANDI_MINIMAL = 8

        /** bcrypt di server hanya membaca 72 byte pertama. */
        const val BYTE_SANDI_MAKSIMAL = 72
        const val PANJANG_NAMA_MAKSIMAL = 40
        const val PANJANG_KODE = 6

        /** Bagian lokal, @, domain dengan setidaknya satu titik. Tanpa spasi. */
        private val POLA_EMAIL = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
        private val POLA_KODE = Regex("""^\d{6}$""")
    }
}
