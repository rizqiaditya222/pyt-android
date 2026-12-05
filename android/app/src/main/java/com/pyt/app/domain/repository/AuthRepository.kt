package com.pyt.app.domain.repository

/** Masuk dan keluar lewat server (docs/06 §auth). */
interface AuthRepository {
    suspend fun masukEmail(email: String, kataSandi: String): HasilMasuk
    suspend fun masukGoogle(idToken: String): HasilMasuk

    /** Membuat akun email baru lalu langsung masuk. */
    suspend fun daftar(nama: String, email: String, kataSandi: String): HasilMasuk

    /** Meminta kode 6 digit ke email. [GalatMasuk] null = permintaan diterima. */
    suspend fun lupaSandi(email: String): GalatMasuk?

    /** Kode benar: sandi diganti, sesi lain dicabut, lalu langsung masuk. */
    suspend fun aturUlangSandi(email: String, kode: String, kataSandiBaru: String): HasilMasuk

    /** Mengirim antrean hasil dulu. Gagal bila masih ada hasil yang belum terkirim. */
    suspend fun keluar(): HasilKeluar
}

sealed interface HasilMasuk {
    /** [baru] = akun baru dibuat (cerita pembuka ditampilkan). */
    data class Berhasil(val baru: Boolean) : HasilMasuk
    data class Gagal(val galat: GalatMasuk) : HasilMasuk
}

/** Penyebab gagal masuk. Teks untuk pengguna ada di strings.xml (presentation). */
enum class GalatMasuk {
    EMAIL_TIDAK_VALID,
    SANDI_TIDAK_VALID,
    SANDI_SALAH,
    /** Email belum terdaftar saat masuk: arahkan ke Daftar. */
    AKUN_TIDAK_ADA,
    /** Email sudah terdaftar saat daftar: arahkan ke Masuk. */
    EMAIL_TERDAFTAR,
    NAMA_TIDAK_VALID,
    KODE_SALAH,
    KODE_KEDALUWARSA,
    /** SMTP server belum diatur. */
    LUPA_SANDI_BELUM_SIAP,
    EMAIL_GAGAL,
    MASUK_DENGAN_GOOGLE,
    AKUN_BENTROK,
    TOKEN_GOOGLE_TIDAK_VALID,
    GOOGLE_BELUM_SIAP,
    /** Tidak ada akun Google di perangkat (Credential Manager). */
    GOOGLE_TANPA_AKUN,
    TERLALU_SERING,
    TANPA_KONEKSI,
    LAINNYA,
}

enum class HasilKeluar { BERHASIL, HASIL_BELUM_TERKIRIM }
