package com.pyt.app.fixture

import com.pyt.app.domain.repository.AuthRepository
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
    override suspend fun keluar(): HasilKeluar {
        jumlahKeluar++
        return hasilKeluar
    }
}
