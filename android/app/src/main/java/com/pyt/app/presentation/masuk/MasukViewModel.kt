package com.pyt.app.presentation.masuk

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.repository.AuthRepository
import com.pyt.app.domain.repository.GalatMasuk
import com.pyt.app.domain.repository.HasilMasuk
import com.pyt.app.domain.repository.SesiRepository
import com.pyt.app.domain.usecase.GalatEmail
import com.pyt.app.domain.usecase.GalatKode
import com.pyt.app.domain.usecase.GalatNama
import com.pyt.app.domain.usecase.GalatSandi
import com.pyt.app.domain.usecase.GalatUlangiSandi
import com.pyt.app.domain.usecase.HasilValidasiMasuk
import com.pyt.app.domain.usecase.SinkronkanData
import com.pyt.app.domain.usecase.ValidasiMasuk
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TujuanMasuk { CERITA, PETA }

/** Kartu yang tampil di layar masuk. Lupa sandi dua langkah: minta kode, lalu isi kode dan sandi baru. */
enum class ModeMasuk { MASUK, DAFTAR, LUPA_EMAIL, LUPA_KODE }

/** Reaksi Pyt di artboard `login screen` setelah tombol utama ditekan. */
enum class ReaksiPyt { NETRAL, SUKSES, GAGAL }

data class MasukUiState(
    val mode: ModeMasuk = ModeMasuk.MASUK,
    val nama: String = "",
    val email: String = "",
    val sandi: String = "",
    val ulangiSandi: String = "",
    val kode: String = "",
    val galatNama: GalatNama? = null,
    val galatEmail: GalatEmail? = null,
    val galatSandi: GalatSandi? = null,
    val galatUlangiSandi: GalatUlangiSandi? = null,
    val galatKode: GalatKode? = null,
    /** Galat dari server atau Credential Manager, tampil di bawah tombol. */
    val galatMasuk: GalatMasuk? = null,
    /** Kode lupa sandi sudah diminta untuk [email] (pesan info di langkah kode). */
    val kodeTerkirim: Boolean = false,
    val sedangMasuk: Boolean = false,
    val tujuan: TujuanMasuk? = null,
    val reaksi: ReaksiPyt = ReaksiPyt.NETRAL,
    /** Naik setiap reaksi baru, agar reaksi yang sama berturut-turut tetap dimainkan ulang. */
    val nomorReaksi: Int = 0,
)

/**
 * Masuk (`POST /auth/masuk`), Daftar (`/auth/daftar`), Lupa sandi (`/auth/lupa-sandi`, `/auth/atur-ulang-sandi`),
 * dan Google (`/auth/google`, ID token dari Credential Manager).
 */
@HiltViewModel
class MasukViewModel @Inject constructor(
    private val auth: AuthRepository,
    private val sesi: SesiRepository,
    private val validasi: ValidasiMasuk,
    private val sinkronkan: SinkronkanData,
) : ViewModel() {

    private val _state = MutableStateFlow(MasukUiState())
    val state: StateFlow<MasukUiState> = _state.asStateFlow()

    /** Email dan sandi tetap terisi saat berpindah kartu; galat dihapus. */
    fun pilihMode(mode: ModeMasuk) = _state.update {
        it.copy(
            mode = mode, ulangiSandi = "", kode = "", kodeTerkirim = false,
            galatNama = null, galatEmail = null, galatSandi = null, galatUlangiSandi = null, galatKode = null,
            galatMasuk = null,
        )
    }

    fun ubahNama(nilai: String) = _state.update { it.copy(nama = nilai, galatNama = null, galatMasuk = null) }
    fun ubahEmail(nilai: String) = _state.update { it.copy(email = nilai, galatEmail = null, galatMasuk = null) }
    fun ubahSandi(nilai: String) = _state.update { it.copy(sandi = nilai, galatSandi = null, galatUlangiSandi = null, galatMasuk = null) }
    fun ubahUlangiSandi(nilai: String) = _state.update { it.copy(ulangiSandi = nilai, galatUlangiSandi = null, galatMasuk = null) }

    /** Hanya angka, paling banyak 6. */
    fun ubahKode(nilai: String) = _state.update {
        it.copy(kode = nilai.filter(Char::isDigit).take(ValidasiMasuk.PANJANG_KODE), galatKode = null, galatMasuk = null)
    }

    /** Tombol utama kartu yang sedang tampil. */
    fun kirim() {
        val s = _state.value
        when (s.mode) {
            ModeMasuk.MASUK -> lanjutBila(validasi(s.email, s.sandi)) { auth.masukEmail(s.email.trim(), s.sandi) }
            ModeMasuk.DAFTAR -> lanjutBila(validasi.daftar(s.nama, s.email, s.sandi, s.ulangiSandi)) {
                auth.daftar(s.nama.trim(), s.email.trim(), s.sandi)
            }
            ModeMasuk.LUPA_EMAIL -> mintaKode()
            ModeMasuk.LUPA_KODE -> lanjutBila(validasi.aturUlang(s.kode, s.sandi, s.ulangiSandi)) {
                auth.aturUlangSandi(s.email.trim(), s.kode.trim(), s.sandi)
            }
        }
    }

    /** Langkah 1 lupa sandi, juga dipakai untuk "Kirim ulang kode". */
    fun mintaKode() {
        val s = _state.value
        val hasil = validasi.mintaKode(s.email)
        terapkanValidasi(hasil)
        if (!hasil.sah || s.sedangMasuk) return
        _state.update { it.copy(sedangMasuk = true, galatMasuk = null) }
        viewModelScope.launch {
            val galat = auth.lupaSandi(s.email.trim())
            _state.update {
                if (galat == null) {
                    it.copy(sedangMasuk = false, mode = ModeMasuk.LUPA_KODE, kodeTerkirim = true, kode = "")
                } else {
                    it.copy(sedangMasuk = false, galatMasuk = galat).bereaksi(ReaksiPyt.GAGAL)
                }
            }
        }
    }

    /** Dipanggil layar setelah Credential Manager memberi ID token. */
    fun masukGoogle(idToken: String) = jalankan { auth.masukGoogle(idToken) }

    /** Credential Manager gagal atau belum diatur. Dibatalkan pemain tidak dianggap galat. */
    fun googleGagal(galat: GalatMasuk) = _state.update { it.copy(galatMasuk = galat).bereaksi(ReaksiPyt.GAGAL) }

    fun navigasiSelesai() = _state.update { it.copy(tujuan = null) }

    /** Reaksi gagal kembali netral setelah dimainkan. Reaksi yang sudah diganti nomornya dibiarkan. */
    fun reaksiSelesai(nomor: Int) = _state.update {
        if (it.nomorReaksi == nomor && it.reaksi == ReaksiPyt.GAGAL) it.copy(reaksi = ReaksiPyt.NETRAL) else it
    }

    private fun lanjutBila(hasil: HasilValidasiMasuk, panggil: suspend () -> HasilMasuk) {
        terapkanValidasi(hasil)
        if (hasil.sah) jalankan(panggil)
    }

    private fun terapkanValidasi(h: HasilValidasiMasuk) = _state.update {
        val s = it.copy(
            galatNama = h.nama, galatEmail = h.email, galatSandi = h.sandi,
            galatUlangiSandi = h.ulangiSandi, galatKode = h.kode,
        )
        if (h.sah) s else s.bereaksi(ReaksiPyt.GAGAL)
    }

    private fun jalankan(panggil: suspend () -> HasilMasuk) {
        if (_state.value.sedangMasuk) return
        _state.update { it.copy(sedangMasuk = true, galatMasuk = null) }
        viewModelScope.launch {
            when (val hasil = panggil()) {
                is HasilMasuk.Berhasil -> {
                    // Peta dan level akun ini diambil dulu, agar Peta langsung menampilkan progres server.
                    sinkronkan()
                    val tujuan = if (sesi.ceritaDilihat.first()) TujuanMasuk.PETA else TujuanMasuk.CERITA
                    _state.update {
                        it.copy(sedangMasuk = false, tujuan = tujuan, sandi = "", ulangiSandi = "", kode = "")
                            .bereaksi(ReaksiPyt.SUKSES)
                    }
                }
                is HasilMasuk.Gagal -> _state.update { s ->
                    val t = s.copy(sedangMasuk = false)
                    when (hasil.galat) {
                        // Validasi lokal seharusnya sudah menangkap ini. Tampilkan di isiannya.
                        GalatMasuk.EMAIL_TIDAK_VALID -> t.copy(galatEmail = GalatEmail.TIDAK_VALID)
                        GalatMasuk.SANDI_TIDAK_VALID -> t.copy(galatSandi = GalatSandi.TERLALU_PENDEK)
                        GalatMasuk.NAMA_TIDAK_VALID -> t.copy(galatNama = GalatNama.KOSONG)
                        else -> t.copy(galatMasuk = hasil.galat)
                    }.bereaksi(ReaksiPyt.GAGAL)
                }
            }
        }
    }

    private fun MasukUiState.bereaksi(r: ReaksiPyt) = copy(reaksi = r, nomorReaksi = nomorReaksi + 1)
}
