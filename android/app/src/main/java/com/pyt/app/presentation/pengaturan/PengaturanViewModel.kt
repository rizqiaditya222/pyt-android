package com.pyt.app.presentation.pengaturan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.model.PilihanTarget
import com.pyt.app.domain.repository.AuthRepository
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.HasilKeluar
import com.pyt.app.domain.repository.PengaturanRepository
import com.pyt.app.domain.repository.PenjadwalPengingat
import com.pyt.app.domain.repository.SesiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PengaturanUiState(
    val pengaturan: Pengaturan = Pengaturan(),
    val target: PilihanTarget = PilihanTarget.BAWAAN,
    val email: String = "",
    val pilihTarget: Boolean = false,
    /** Target tersimpan lokal tetapi belum sampai ke server (dikirim lagi saat profil disegarkan). */
    val targetTertunda: Boolean = false,
    val sedangKeluar: Boolean = false,
    val belumTerkirim: Boolean = false,
    /** "Lihat tutorial lagi" sudah diketuk: tur tampil lagi di Beranda dan misi berikutnya. */
    val tutorialDiulang: Boolean = false,
    /** Dialog masukan singkat untuk peneliti terbuka, atau masukan baru saja terkirim. */
    val masukanTampil: Boolean = false,
    val masukanTerkirim: Boolean = false,
)

@HiltViewModel
class PengaturanViewModel @Inject constructor(
    private val atur: PengaturanRepository,
    private val gamifikasi: GamifikasiRepository,
    private val penjadwal: PenjadwalPengingat,
    private val auth: AuthRepository,
    sesi: SesiRepository,
    private val pencatat: PencatatLog = PencatatLog.Kosong,
) : ViewModel() {

    private val _state = MutableStateFlow(PengaturanUiState())
    val state: StateFlow<PengaturanUiState> = _state.asStateFlow()

    /** Pilihan pemain di layar ini, menang atas profil sampai server mengonfirmasi. */
    private var targetDipilih: PilihanTarget? = null

    init {
        viewModelScope.launch {
            combine(atur.pengaturan, gamifikasi.profil, gamifikasi.targetTertunda, sesi.email) { a, p, tunda, e ->
                val dariServer = p?.targetHarian?.target
                val target = targetDipilih ?: (tunda ?: dariServer)?.let(PilihanTarget::dariXp) ?: PilihanTarget.BAWAAN
                PengaturanUiState(pengaturan = a, email = e.orEmpty(), target = target, targetTertunda = tunda != null)
            }.collect { baru ->
                _state.update {
                    it.copy(pengaturan = baru.pengaturan, email = baru.email, target = baru.target, targetTertunda = baru.targetTertunda)
                }
            }
        }
    }

    fun bukaMasukan() = _state.update { it.copy(masukanTampil = true) }
    fun tutupMasukan() = _state.update { it.copy(masukanTampil = false) }

    /** Masukan singkat sebagai `umpan_balik_pengguna` (satu-satunya teks bebas yang memang sengaja dicatat). */
    fun kirimMasukan(teks: String) {
        val singkat = teks.trim().take(PANJANG_MASUKAN_MAKS)
        if (singkat.isNotEmpty()) {
            pencatat.catat(JenisLog.UMPAN_BALIK_PENGGUNA, mapOf("teks_singkat" to singkat, "layar" to "pengaturan"))
        }
        _state.update { it.copy(masukanTampil = false, masukanTerkirim = singkat.isNotEmpty()) }
    }

    fun bukaPilihTarget() = _state.update { it.copy(pilihTarget = true) }
    fun tutupPilihTarget() = _state.update { it.copy(pilihTarget = false) }

    private fun catatUbah(kunci: String, lama: Any?, baru: Any?) {
        pencatat.catat(JenisLog.PENGATURAN_DIUBAH, mapOf("kunci" to kunci, "nilai_lama" to lama, "nilai_baru" to baru))
    }

    fun pilihTarget(p: PilihanTarget) {
        catatUbah("target_harian_xp", _state.value.target.xp, p.xp)
        targetDipilih = p
        _state.update { it.copy(target = p, pilihTarget = false) }
        // Gagal terkirim: target disimpan tertunda dan state mengikutinya lewat `targetTertunda`.
        viewModelScope.launch { gamifikasi.aturTarget(p.xp) }
    }

    /** Pengingat dinyalakan setelah izin notifikasi diberikan (atau tidak perlu, API < 33). */
    fun aturPengingat(aktif: Boolean) {
        catatUbah("pengingat_aktif", _state.value.pengaturan.pengingatAktif, aktif)
        viewModelScope.launch {
            atur.aturPengingat(aktif)
            penjadwal.atur(aktif, atur.pengaturan.first().jamPengingat)
        }
    }

    fun aturJam(menit: Int) {
        catatUbah("jam_pengingat_menit", _state.value.pengaturan.jamPengingat, menit)
        viewModelScope.launch {
            atur.aturJamPengingat(menit)
            val a = atur.pengaturan.first()
            penjadwal.atur(a.pengingatAktif, menit)
        }
    }

    fun aturAnimasi(aktif: Boolean) {
        catatUbah("animasi_pyt", _state.value.pengaturan.animasiPyt, aktif)
        viewModelScope.launch { atur.aturAnimasiPyt(aktif) }
    }

    fun aturEfekSuara(aktif: Boolean) {
        catatUbah("efek_suara", _state.value.pengaturan.efekSuara, aktif)
        viewModelScope.launch { atur.aturEfekSuara(aktif) }
    }

    fun aturGetaran(aktif: Boolean) {
        catatUbah("getaran", _state.value.pengaturan.getaran, aktif)
        viewModelScope.launch { atur.aturGetaran(aktif) }
    }

    fun ulangiTutorial() {
        viewModelScope.launch {
            gamifikasi.ulangiTutorial()
            _state.update { it.copy(tutorialDiulang = true) }
        }
    }

    /** Berhasil: sesi terhapus, lalu NavGraph membawa pemain ke PilihMasuk. */
    fun keluar() {
        if (_state.value.sedangKeluar) return
        _state.update { it.copy(sedangKeluar = true, belumTerkirim = false) }
        viewModelScope.launch {
            val hasil = auth.keluar()
            _state.update {
                when (hasil) {
                    HasilKeluar.BERHASIL -> it
                    HasilKeluar.HASIL_BELUM_TERKIRIM -> it.copy(sedangKeluar = false, belumTerkirim = true)
                }
            }
        }
    }

    private companion object {
        const val PANJANG_MASUKAN_MAKS = 200
    }
}
