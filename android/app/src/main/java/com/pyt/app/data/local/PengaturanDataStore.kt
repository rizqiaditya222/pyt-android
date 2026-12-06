package com.pyt.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pyt.app.domain.model.FotoProfil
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
            keluargaDilihat = p[KELUARGA_DILIHAT] ?: bawaan.keluargaDilihat,
        )
    }

    override suspend fun aturPengingat(aktif: Boolean) = ubah { it[PENGINGAT] = aktif }
    override suspend fun aturJamPengingat(menit: Int) = ubah { it[JAM_PENGINGAT] = menit }
    override suspend fun aturAnimasiPyt(aktif: Boolean) = ubah { it[ANIMASI] = aktif }
    override suspend fun aturGetaran(aktif: Boolean) = ubah { it[GETARAN] = aktif }
    override suspend fun aturEfekSuara(aktif: Boolean) = ubah { it[EFEK_SUARA] = aktif }
    override suspend fun tandaiOnboardingSelesai() = ubah { it[ONBOARDING] = true }
    override suspend fun tandaiKeluargaDilihat(jumlah: Int) = ubah { it[KELUARGA_DILIHAT] = jumlah }

    val targetTertundaFlow: Flow<Int?> = store.data.map { it[TARGET_TERTUNDA] }
    suspend fun targetTertunda(): Int? = store.data.first()[TARGET_TERTUNDA]
    suspend fun aturTargetTertunda(xp: Int?) = ubah { if (xp == null) it.remove(TARGET_TERTUNDA) else it[TARGET_TERTUNDA] = xp }

    /** Foto profil yang belum berhasil dikirim ke server (2026-12-06). */
    val fotoTertundaFlow: Flow<FotoProfil?> = store.data.map { FotoProfil.dariKode(it[FOTO_TERTUNDA]) }
    suspend fun fotoTertunda(): FotoProfil? = FotoProfil.dariKode(store.data.first()[FOTO_TERTUNDA])
    suspend fun aturFotoTertunda(foto: FotoProfil?) = ubah { if (foto == null) it.remove(FOTO_TERTUNDA) else it[FOTO_TERTUNDA] = foto.kode }

    /** Tur tutorial yang sudah ditutup tetapi belum sampai ke server (2026-12-06). */
    val tutorialTertundaFlow: Flow<Set<String>> = store.data.map { it[TUTORIAL_TERTUNDA].orEmpty() }
    suspend fun tutorialTertunda(): Set<String> = store.data.first()[TUTORIAL_TERTUNDA].orEmpty()
    suspend fun tambahTutorialTertunda(kode: String) = ubah {
        it[TUTORIAL_TERTUNDA] = it[TUTORIAL_TERTUNDA].orEmpty() + kode
        it[TUTORIAL_ULANG] = it[TUTORIAL_ULANG].orEmpty() - kode
    }
    suspend fun hapusTutorialTertunda(kode: Set<String>) = ubah { it[TUTORIAL_TERTUNDA] = it[TUTORIAL_TERTUNDA].orEmpty() - kode }

    /** Tur yang diminta tampil lagi di perangkat ini lewat Pengaturan, walau server sudah mencatatnya. */
    val tutorialUlangFlow: Flow<Set<String>> = store.data.map { it[TUTORIAL_ULANG].orEmpty() }
    suspend fun aturTutorialUlang(kode: Set<String>) = ubah {
        it[TUTORIAL_ULANG] = kode
        it[TUTORIAL_TERTUNDA] = it[TUTORIAL_TERTUNDA].orEmpty() - kode
    }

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
        private val KELUARGA_DILIHAT = intPreferencesKey("keluarga_dilihat")
        private val TARGET_TERTUNDA = intPreferencesKey("target_tertunda")
        private val FOTO_TERTUNDA = stringPreferencesKey("foto_tertunda")
        private val TUTORIAL_TERTUNDA = stringSetPreferencesKey("tutorial_tertunda")
        private val TUTORIAL_ULANG = stringSetPreferencesKey("tutorial_ulang")

        val Context.dataStorePengaturan: DataStore<Preferences> by preferencesDataStore(name = "pengaturan")
    }
}
