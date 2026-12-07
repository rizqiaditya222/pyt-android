package com.pyt.app.data.repository

import android.util.Log
import com.pyt.app.data.kirim.PengirimAntrean
import com.pyt.app.data.kirim.PenjadwalKirim
import com.pyt.app.data.local.AntreanHasilDao
import com.pyt.app.data.local.CacheJsonDao
import com.pyt.app.data.local.PetaDao
import com.pyt.app.data.local.Sesi
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.network.PytApi
import com.pyt.app.data.network.dto.AturUlangSandiDto
import com.pyt.app.data.network.dto.DaftarDto
import com.pyt.app.data.network.dto.LupaSandiDto
import com.pyt.app.data.network.dto.MasukDto
import com.pyt.app.data.network.dto.MasukEmailDto
import com.pyt.app.data.network.dto.MasukGoogleDto
import com.pyt.app.data.network.dto.TokenRefreshDto
import com.pyt.app.data.network.kodeGalat
import com.pyt.app.domain.repository.AuthRepository
import com.pyt.app.domain.repository.GalatMasuk
import com.pyt.app.domain.repository.HasilKeluar
import com.pyt.app.domain.repository.HasilMasuk
import com.pyt.app.domain.repository.SesiRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: PytApi,
    private val sesi: SesiDataStore,
    private val petaDao: PetaDao,
    private val antreanDao: AntreanHasilDao,
    private val cacheJson: CacheJsonDao,
    private val pengirim: PengirimAntrean,
    private val progres: ProgresRepositoryImpl,
    private val penjadwal: PenjadwalKirim,
    private val json: Json,
    private val pencatat: com.pyt.app.domain.log.PencatatLog = com.pyt.app.domain.log.PencatatLog.Kosong,
) : AuthRepository {

    override suspend fun masukEmail(email: String, kataSandi: String): HasilMasuk =
        masuk { api.masuk(MasukEmailDto(email.trim(), kataSandi, TimeZone.getDefault().id)) }

    override suspend fun masukGoogle(idToken: String): HasilMasuk =
        masuk { api.masukGoogle(MasukGoogleDto(idToken, TimeZone.getDefault().id)) }

    override suspend fun daftar(nama: String, email: String, kataSandi: String): HasilMasuk =
        masuk { api.daftar(DaftarDto(nama.trim(), email.trim(), kataSandi, TimeZone.getDefault().id)) }

    override suspend fun lupaSandi(email: String): GalatMasuk? = try {
        val r = api.lupaSandi(LupaSandiDto(email.trim()))
        if (r.isSuccessful) null else galatDari(HttpException(r))
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        GalatMasuk.TANPA_KONEKSI
    } catch (e: HttpException) {
        galatDari(e)
    }

    override suspend fun aturUlangSandi(email: String, kode: String, kataSandiBaru: String): HasilMasuk =
        masuk { api.aturUlangSandi(AturUlangSandiDto(email.trim(), kode, kataSandiBaru, TimeZone.getDefault().id)) }

    private fun galatDari(e: HttpException): GalatMasuk {
        val kode = e.kodeGalat(json)
        Log.i(TAG, "Auth ditolak: ${e.code()} $kode")
        return GalatMasuk.entries.firstOrNull { it.name == kode } ?: GalatMasuk.LAINNYA
    }

    private suspend fun masuk(panggil: suspend () -> MasukDto): HasilMasuk = try {
        val r = panggil()
        if (sesi.sesiSekarang()?.penggunaId != r.pengguna.id) {
            petaDao.hapus()
            cacheJson.hapusSemua()
            progres.bersihkanMemori()
        }
        sesi.simpan(Sesi(r.tokenAkses, r.tokenRefresh, r.pengguna.id, r.pengguna.email))
        // Cerita pembuka hanya untuk akun baru (keputusan M5). Akun lama langsung ke Peta.
        sesi.aturCeritaDilihat(!r.pengguna.baru)
        // Hasil yang tertinggal saat sesi sebelumnya berakhir dikirim lagi.
        if (antreanDao.milik(r.pengguna.id).isNotEmpty()) penjadwal.jadwalkan()
        HasilMasuk.Berhasil(r.pengguna.baru)
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        HasilMasuk.Gagal(GalatMasuk.TANPA_KONEKSI)
    } catch (e: HttpException) {
        HasilMasuk.Gagal(galatDari(e))
    }

    override suspend fun keluar(): HasilKeluar {
        val s = sesi.sesiSekarang() ?: return HasilKeluar.BERHASIL
        if (antreanDao.milik(s.penggunaId).isNotEmpty()) {
            pengirim.kirimSemua()
            if (antreanDao.milik(s.penggunaId).isNotEmpty()) return HasilKeluar.HASIL_BELUM_TERKIRIM
        }
        // Mencabut token di server sebaiknya berhasil, tapi keluar tetap jalan walau luring.
        try {
            api.keluar(TokenRefreshDto(sesi.sesiSekarang()?.tokenRefresh ?: s.tokenRefresh))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Token tidak dicabut di server: ${e.javaClass.simpleName}")
        }
        pencatat.akhiriSesi("normal")
        sesi.hapusSesi()
        petaDao.hapus()
        antreanDao.hapusSemua()
        cacheJson.hapusSemua()
        progres.bersihkanMemori()
        return HasilKeluar.BERHASIL
    }

    private companion object {
        const val TAG = "Auth"
    }
}

@Singleton
class SesiRepositoryImpl @Inject constructor(private val sesi: SesiDataStore) : SesiRepository {
    override val sudahMasuk: Flow<Boolean> = sesi.sesi.map { it != null }
    override val email: Flow<String?> = sesi.sesi.map { it?.email }
    override val ceritaDilihat: Flow<Boolean> = sesi.ceritaDilihat
    override suspend fun tandaiCeritaDilihat() = sesi.aturCeritaDilihat(true)
}
