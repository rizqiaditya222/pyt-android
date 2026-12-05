package com.pyt.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.repository.PengaturanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Pengaturan lokal (M11) di DataStore terpisah dari sesi, agar tetap ada setelah keluar-masuk.
 * [targetTertunda] = target harian yang belum berhasil dikirim ke server.
 */
class PengaturanDataStore(private val store: DataStore<Preferences>) : PengaturanRepository {

    override val pengaturan: Flow<Pengaturan> = store.data.map { p ->
        val bawaan = Pengaturan()
        Pengaturan(
            pengingatAktif = p[PENGINGAT] ?: bawaan.pengingatAktif,
            jamPengingat = p[JAM_PENGINGAT] ?: bawaan.jamPengingat,
            animasiPyt = p[ANIMASI] ?: bawaan.animasiPyt,
            getaran = p[GETARAN] ?: bawaan.getaran,
            efekSuara = p[EFEK_SUARA] ?: bawaan.efekSuara,
            onboardingSelesai = p[ONBOARDING] ?: bawaan.onboardingSelesai,
        )
    }

    override suspend fun aturPengingat(aktif: Boolean) = ubah { it[PENGINGAT] = aktif }
    override suspend fun aturJamPengingat(menit: Int) = ubah { it[JAM_PENGINGAT] = menit }
    override suspend fun aturAnimasiPyt(aktif: Boolean) = ubah { it[ANIMASI] = aktif }
    override suspend fun aturGetaran(aktif: Boolean) = ubah { it[GETARAN] = aktif }
    override suspend fun aturEfekSuara(aktif: Boolean) = ubah { it[EFEK_SUARA] = aktif }
    override suspend fun tandaiOnboardingSelesai() = ubah { it[ONBOARDING] = true }

    val targetTertundaFlow: Flow<Int?> = store.data.map { it[TARGET_TERTUNDA] }
    suspend fun targetTertunda(): Int? = store.data.first()[TARGET_TERTUNDA]
    suspend fun aturTargetTertunda(xp: Int?) = ubah { if (xp == null) it.remove(TARGET_TERTUNDA) else it[TARGET_TERTUNDA] = xp }

    private suspend fun ubah(aksi: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        store.edit { aksi(it) }
    }

    companion object {
        private val PENGINGAT = booleanPreferencesKey("pengingat_aktif")
        private val JAM_PENGINGAT = intPreferencesKey("jam_pengingat")
        private val ANIMASI = booleanPreferencesKey("animasi_pyt")
        private val GETARAN = booleanPreferencesKey("getaran")
        private val EFEK_SUARA = booleanPreferencesKey("efek_suara")
        private val ONBOARDING = booleanPreferencesKey("onboarding_selesai")
        private val TARGET_TERTUNDA = intPreferencesKey("target_tertunda")

        val Context.dataStorePengaturan: DataStore<Preferences> by preferencesDataStore(name = "pengaturan")
    }
}
