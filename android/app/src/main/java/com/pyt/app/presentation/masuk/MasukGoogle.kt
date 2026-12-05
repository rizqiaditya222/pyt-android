package com.pyt.app.presentation.masuk

import android.content.Context
import android.util.Log
import androidx.annotation.StringRes
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.pyt.app.BuildConfig
import com.pyt.app.R
import com.pyt.app.domain.repository.GalatMasuk

/** Hasil meminta ID token Google lewat Credential Manager. */
sealed interface TokenGoogle {
    data class Ada(val idToken: String) : TokenGoogle
    data object Dibatalkan : TokenGoogle
    data class Gagal(val galat: GalatMasuk) : TokenGoogle
}

/**
 * Meminta ID token Google untuk `POST /auth/google` (docs/06). [context] harus Activity.
 * Selama `pyt.googleWebClientId` belum diisi di local.properties, langsung gagal dengan
 * [GalatMasuk.GOOGLE_BELUM_SIAP] tanpa membuka dialog.
 */
suspend fun ambilTokenGoogle(context: Context): TokenGoogle {
    val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
    if (clientId.isBlank()) return TokenGoogle.Gagal(GalatMasuk.GOOGLE_BELUM_SIAP)

    val permintaan = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
        .build()
    return try {
        val kredensial = CredentialManager.create(context).getCredential(context, permintaan).credential
        if (kredensial is CustomCredential && kredensial.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            TokenGoogle.Ada(GoogleIdTokenCredential.createFrom(kredensial.data).idToken)
        } else {
            Log.w(TAG, "Jenis kredensial tidak dikenal: ${kredensial.type}")
            TokenGoogle.Gagal(GalatMasuk.TOKEN_GOOGLE_TIDAK_VALID)
        }
    } catch (e: GetCredentialCancellationException) {
        TokenGoogle.Dibatalkan
    } catch (e: NoCredentialException) {
        TokenGoogle.Gagal(GalatMasuk.GOOGLE_TANPA_AKUN)
    } catch (e: GetCredentialException) {
        Log.w(TAG, "Credential Manager gagal: ${e.type}")
        TokenGoogle.Gagal(GalatMasuk.TOKEN_GOOGLE_TIDAK_VALID)
    } catch (e: GoogleIdTokenParsingException) {
        Log.w(TAG, "ID token Google tidak bisa dibaca")
        TokenGoogle.Gagal(GalatMasuk.TOKEN_GOOGLE_TIDAK_VALID)
    }
}

@StringRes
fun GalatMasuk.pesan(): Int = when (this) {
    GalatMasuk.EMAIL_TIDAK_VALID -> R.string.masuk_galat_email_tidak_valid
    GalatMasuk.SANDI_TIDAK_VALID -> R.string.masuk_galat_sandi_pendek
    GalatMasuk.SANDI_SALAH -> R.string.masuk_galat_sandi_salah
    GalatMasuk.AKUN_TIDAK_ADA -> R.string.masuk_galat_akun_tidak_ada
    GalatMasuk.EMAIL_TERDAFTAR -> R.string.masuk_galat_email_terdaftar
    GalatMasuk.NAMA_TIDAK_VALID -> R.string.masuk_galat_nama_kosong
    GalatMasuk.KODE_SALAH -> R.string.masuk_galat_kode_salah
    GalatMasuk.KODE_KEDALUWARSA -> R.string.masuk_galat_kode_kedaluwarsa
    GalatMasuk.LUPA_SANDI_BELUM_SIAP -> R.string.masuk_galat_lupa_belum_siap
    GalatMasuk.EMAIL_GAGAL -> R.string.masuk_galat_email_gagal
    GalatMasuk.MASUK_DENGAN_GOOGLE -> R.string.masuk_galat_pakai_google
    GalatMasuk.AKUN_BENTROK -> R.string.masuk_galat_akun_bentrok
    GalatMasuk.TOKEN_GOOGLE_TIDAK_VALID -> R.string.masuk_galat_google
    GalatMasuk.GOOGLE_BELUM_SIAP -> R.string.masuk_galat_google_belum_siap
    GalatMasuk.GOOGLE_TANPA_AKUN -> R.string.masuk_galat_google_tanpa_akun
    GalatMasuk.TERLALU_SERING -> R.string.masuk_galat_terlalu_sering
    GalatMasuk.TANPA_KONEKSI -> R.string.masuk_galat_tanpa_koneksi
    GalatMasuk.LAINNYA -> R.string.masuk_galat_lainnya
}

private const val TAG = "MasukGoogle"
