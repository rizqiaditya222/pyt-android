package com.pyt.app.data.network

import android.util.Log
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.network.dto.GalatDto
import com.pyt.app.data.network.dto.TokenRefreshDto
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException
import java.io.IOException

/** Memasang `Authorization: Bearer <token akses>` pada endpoint yang butuh masuk. */
class AuthInterceptor(private val sesi: SesiDataStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        if (req.header(HEADER) != null || JALUR_TANPA_TOKEN.any { req.url.encodedPath.endsWith(it) }) {
            return chain.proceed(req)
        }
        val token = sesi.sesiBlocking()?.tokenAkses ?: return chain.proceed(req)
        return chain.proceed(req.denganToken(token))
    }
}

/**
 * Saat server menjawab 401 karena token akses habis atau tidak sah, tukar token refresh
 * (`POST /auth/refresh`, dengan rotasi) lalu ulangi permintaan sekali.
 * Bila token refresh ditolak, sesi dihapus sehingga aplikasi kembali ke layar masuk.
 */
class TokenAuthenticator(
    private val sesi: SesiDataStore,
    private val refreshApi: RefreshApi,
    private val json: Json,
) : Authenticator {

    private val kunci = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val tokenDipakai = response.request.header(HEADER)?.removePrefix(AWALAN) ?: return null
        if (response.priorResponse != null) return null
        val kode = kodeGalat(response.peekBody(BATAS_BACA).string(), json)
        if (kode != KODE_KEDALUWARSA && kode != KODE_TIDAK_VALID) return null

        synchronized(kunci) {
            val s = sesi.sesiBlocking() ?: return null
            // Thread lain sudah memperbarui token selagi kita menunggu.
            if (s.tokenAkses != tokenDipakai) return response.request.denganToken(s.tokenAkses)

            val hasil = try {
                refreshApi.refresh(TokenRefreshDto(s.tokenRefresh)).execute()
            } catch (e: IOException) {
                Log.w(TAG, "Refresh gagal: tidak ada koneksi")
                return null
            }
            val baru = hasil.body()
            if (hasil.isSuccessful && baru != null) {
                runBlocking { sesi.gantiToken(s.penggunaId, baru.tokenAkses, baru.tokenRefresh) }
                return response.request.denganToken(baru.tokenAkses)
            }
            if (hasil.code() == 401) {
                Log.i(TAG, "Token refresh ditolak, sesi berakhir")
                runBlocking { sesi.hapusSesi() }
            }
            return null
        }
    }

    private companion object {
        const val TAG = "TokenAuthenticator"
        const val BATAS_BACA = 4096L
    }
}

const val KODE_KEDALUWARSA = "TOKEN_KEDALUWARSA"
const val KODE_TIDAK_VALID = "TOKEN_TIDAK_VALID"
private const val HEADER = "Authorization"
private const val AWALAN = "Bearer "

private fun Request.denganToken(token: String): Request = newBuilder().header(HEADER, AWALAN + token).build()

/** Kode galat seragam `{"galat":{"kode":...}}` (docs/06), atau null bila bentuknya lain. */
fun kodeGalat(body: String?, json: Json): String? =
    body?.let { runCatching { json.decodeFromString<GalatDto>(it).galat.kode }.getOrNull() }

fun HttpException.kodeGalat(json: Json): String? = kodeGalat(response()?.errorBody()?.string(), json)
