package com.pyt.app.fixture

import com.pyt.app.domain.repository.AuthRepository
import com.pyt.app.domain.repository.GalatMasuk
import com.pyt.app.domain.repository.HasilKeluar
import com.pyt.app.domain.repository.HasilMasuk
import com.pyt.app.domain.repository.SesiRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** Sesi palsu di memori untuk test ViewModel. */
class SesiPalsu(masuk: Boolean = true, email: String = "pyt@contoh.id") : SesiRepository {
    override val sudahMasuk = MutableStateFlow(masuk)
    override val email = MutableStateFlow<String?>(email)
    override val ceritaDilihat = MutableStateFlow(false)
    override suspend fun tandaiCeritaDilihat() {
        ceritaDilihat.value = true
    }
}

class AuthPalsu(
    var hasilMasuk: HasilMasuk = HasilMasuk.Berhasil(baru = true),
    var hasilKeluar: HasilKeluar = HasilKeluar.BERHASIL,
) : AuthRepository {
    var jumlahKeluar = 0
    override suspend fun masukEmail(email: String, kataSandi: String) = hasilMasuk
    override suspend fun masukGoogle(idToken: String) = hasilMasuk
    var galatLupaSandi: GalatMasuk? = null
    val panggilan = mutableListOf<String>()
    override suspend fun daftar(nama: String, email: String, kataSandi: String): HasilMasuk {
        panggilan += "daftar:$nama:$email"
        return hasilMasuk
    }
    override suspend fun lupaSandi(email: String): GalatMasuk? {
        panggilan += "lupa:$email"
        return galatLupaSandi
    }
    override suspend fun aturUlangSandi(email: String, kode: String, kataSandiBaru: String): HasilMasuk {
        panggilan += "atur:$email:$kode"
        return hasilMasuk
    }
    override suspend fun keluar(): HasilKeluar {
        jumlahKeluar++
        return hasilKeluar
    }
}
