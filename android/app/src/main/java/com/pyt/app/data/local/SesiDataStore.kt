package com.pyt.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

/** Sesi tersimpan: token, pengguna, dan flag cerita pembuka (docs/02). */
data class Sesi(
    val tokenAkses: String,
    val tokenRefresh: String,
    val penggunaId: String,
    val email: String,
)

/**
 * Penyimpan sesi di DataStore. Token hanya ada di sini (tidak pernah di-log).
 * Bisa dibuat dengan DataStore apa pun agar mudah diuji.
 */
class SesiDataStore(private val store: DataStore<Preferences>) {

    val sesi: Flow<Sesi?> = store.data.map { it.keSesi() }

    val ceritaDilihat: Flow<Boolean> = store.data.map { it[CERITA_DILIHAT] ?: false }

    suspend fun sesiSekarang(): Sesi? = sesi.first()

    /** Untuk OkHttp (interceptor dan authenticator) yang berjalan di thread jaringan, bukan coroutine. */
    fun sesiBlocking(): Sesi? = runBlocking { sesiSekarang() }

    suspend fun simpan(sesi: Sesi) {
        store.edit {
            it[TOKEN_AKSES] = sesi.tokenAkses
            it[TOKEN_REFRESH] = sesi.tokenRefresh
            it[PENGGUNA_ID] = sesi.penggunaId
            it[EMAIL] = sesi.email
        }
    }

    /** Ganti token setelah refresh, hanya bila sesi masih milik [penggunaId]. */
    suspend fun gantiToken(penggunaId: String, tokenAkses: String, tokenRefresh: String) {
        store.edit {
            if (it[PENGGUNA_ID] == penggunaId) {
                it[TOKEN_AKSES] = tokenAkses
                it[TOKEN_REFRESH] = tokenRefresh
            }
        }
    }

    suspend fun hapusSesi() {
        store.edit {
            it.remove(TOKEN_AKSES)
            it.remove(TOKEN_REFRESH)
            it.remove(PENGGUNA_ID)
            it.remove(EMAIL)
        }
    }

    suspend fun aturCeritaDilihat(nilai: Boolean) {
        store.edit { it[CERITA_DILIHAT] = nilai }
    }

    private fun Preferences.keSesi(): Sesi? {
        val akses = this[TOKEN_AKSES] ?: return null
        val refresh = this[TOKEN_REFRESH] ?: return null
        val id = this[PENGGUNA_ID] ?: return null
        return Sesi(akses, refresh, id, this[EMAIL].orEmpty())
    }

    companion object {
        private val TOKEN_AKSES = stringPreferencesKey("token_akses")
        private val TOKEN_REFRESH = stringPreferencesKey("token_refresh")
        private val PENGGUNA_ID = stringPreferencesKey("pengguna_id")
        private val EMAIL = stringPreferencesKey("email")
        private val CERITA_DILIHAT = booleanPreferencesKey("cerita_dilihat")

        val Context.dataStoreSesi: DataStore<Preferences> by preferencesDataStore(name = "sesi")
    }
}
