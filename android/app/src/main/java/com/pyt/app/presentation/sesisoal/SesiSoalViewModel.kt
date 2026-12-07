package com.pyt.app.presentation.sesisoal

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.catatPerolehan
import com.pyt.app.domain.model.HasilSesi
import com.pyt.app.domain.model.JejakLatihan
import com.pyt.app.domain.model.PeragaanSoal
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.SaringReview
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.repository.LatihanRepository
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.presentation.latihan.LatihanUiState
import com.pyt.app.presentation.latihan.PemutarSoalViewModel
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.RiveKontrak
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

enum class JenisSesi { REVIEW, TANTANGAN }

enum class TahapSesi {
    MEMUAT,

    /** Gagal memuat soal (biasanya luring). */
    GAGAL_MUAT,

    /** Review tanpa soal (belum ada soal yang dikerjakan untuk saringan ini). */
    KOSONG,
    MAIN,
    MENGIRIM,

    /** Semua soal selesai tetapi hasil belum terkirim; bisa dicoba lagi. */
    GAGAL_KIRIM,
    SELESAI,
}

data class SesiSoalUiState(
    val jenis: JenisSesi = JenisSesi.REVIEW,
    val tahap: TahapSesi = TahapSesi.MEMUAT,
    val latihan: LatihanUiState = LatihanUiState(adaMisi = false),
    val jumlahSoal: Int = 0,
    val hasil: HasilSesi? = null,
)

/**
 * Sesi Review atau Tantangan Harian (docs/08 M12): lima soal dari level mana pun, dimainkan dengan pemutar
 * soal latihan (soal salah diulang sampai benar, K20). Setelah semua benar, jawaban dikirim sekali ke server
 * yang menilai ulang dan memberi XP. `idKlien` tetap untuk satu sesi, jadi mengirim ulang aman.
 */
@HiltViewModel
class SesiSoalViewModel @Inject constructor(
    simpan: SavedStateHandle,
    private val latihanRepo: LatihanRepository,
    private val levelRepo: LevelRepository,
    nilai: NilaiJawaban,
    pencatat: com.pyt.app.domain.log.PencatatLog = com.pyt.app.domain.log.PencatatLog.Kosong,
) : PemutarSoalViewModel(nilai, LatihanUiState(adaMisi = false), pencatat) {

    private val jenis = JenisSesi.valueOf(checkNotNull(simpan[Rute.ARG_JENIS]))
    private val saring = SaringReview(
        bab = simpan.get<Int>(Rute.ARG_BAB)?.takeIf { it > 0 },
        konsep = simpan.get<String>(Rute.ARG_KONSEP)?.takeIf { it.isNotEmpty() },
    )
    private val idKlien = UUID.randomUUID().toString()
    private val jawaban = mutableListOf<PercobaanSoal>()
    private val levelSoal = mutableMapOf<String, String>()
    private var tanggalTantangan: LocalDate? = null
    private var petunjukDipakai = 0

    private val _sesi = MutableStateFlow(SesiSoalUiState(jenis = jenis))

    val ui: StateFlow<SesiSoalUiState> = combine(_sesi, state) { s, l -> s.copy(latihan = l) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _sesi.value)

    init {
        muat()
    }

    fun muatUlang() = muat()

    private fun muat() {
        _sesi.update { it.copy(tahap = TahapSesi.MEMUAT) }
        viewModelScope.launch {
            try {
                val ref = when (jenis) {
                    JenisSesi.REVIEW -> latihanRepo.review(saring).soal
                    JenisSesi.TANTANGAN -> latihanRepo.tantangan().also { tanggalTantangan = it.tanggal }.soal
                }
                val soal = mutableListOf<SoalLatihan>()
                val jejak = mutableMapOf<String, JejakLatihan>()
                val peragaan = mutableMapOf<String, PeragaanSoal>()
                val varian = mutableMapOf<String, Int>()
                for (r in ref) {
                    val level = levelRepo.level(r.levelId)
                    // Varian pilihan server; bila belum ada di data perangkat (cache lama), pakai soal asli.
                    val v = r.varian.takeIf { level.soalVarian(r.soalId, it) != null } ?: 0
                    val s = level.soalVarian(r.soalId, v) ?: continue
                    val jl = levelRepo.jejak(r.levelId)
                    if (s is SoalSusunBlok) jl.latihan[s.id]?.let { jejak[s.id] = it }
                    jl.peragaanSoal[s.id]?.getOrNull(v)?.let { peragaan[s.id] = it }
                    if (v > 0) varian[s.id] = v
                    levelSoal[s.id] = r.levelId
                    soal += s
                }
                if (soal.isEmpty()) {
                    _sesi.update { it.copy(tahap = TahapSesi.KOSONG) }
                    return@launch
                }
                _state.update { it.copy(jumlahSoal = soal.size) }
                _sesi.update { it.copy(tahap = TahapSesi.MAIN, jumlahSoal = soal.size) }
                mulai(soal, jejak, peragaan, varian)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Sesi $jenis tidak bisa dimuat: ${e.javaClass.simpleName}")
                pencatat.catat(JenisLog.GALAT_APLIKASI, mapOf("kode" to "gagal_muat_sesi", "layar" to "sesi_soal", "pesan_singkat" to e.javaClass.simpleName))
                _sesi.update { it.copy(tahap = TahapSesi.GAGAL_MUAT) }
            }
        }
    }

    override fun artboard(soal: SoalLatihan): String =
        levelSoal[soal.id]?.let { RiveKontrak.Artboard.PANGGUNG[it] } ?: RiveKontrak.Artboard.PANGGUNG_LEVEL1

    override fun levelAsal(soal: SoalLatihan): String = levelSoal[soal.id].orEmpty()

    override val layarUlang: Boolean = false

    /** `review`, `latih` (dari kartu Kamus, ada saringan konsep), atau `tantangan`. */
    override val modeLog: String
        get() = when {
            jenis == JenisSesi.TANTANGAN -> "tantangan"
            saring.konsep != null -> "latih"
            else -> "review"
        }

    override fun bukaPetunjuk() {
        if (!state.value.petunjukTerbuka && state.value.hasil == null) petunjukDipakai += 1
        super.bukaPetunjuk()
    }

    override fun catat(soal: SoalLatihan, percobaan: PercobaanSoal) {
        jawaban += percobaan
    }

    override fun selesai() = kirim()

    /** Kirim (ulang) hasil sesi. */
    fun kirim() {
        _sesi.update { it.copy(tahap = TahapSesi.MENGIRIM) }
        viewModelScope.launch {
            try {
                val hasil = when (jenis) {
                    JenisSesi.REVIEW -> latihanRepo.kirimReview(idKlien, jawaban.toList())
                    JenisSesi.TANTANGAN -> latihanRepo.kirimTantangan(idKlien, checkNotNull(tanggalTantangan), jawaban.toList(), petunjukDipakai)
                }
                hasil.xp?.let { x ->
                    pencatat.catatPerolehan(jenis.name.lowercase(), x.xpDidapat, x.streak.sekarang, x.lencanaBaru.map { it.kode })
                }
                _sesi.update { it.copy(tahap = TahapSesi.SELESAI, hasil = hasil) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Hasil $jenis tidak terkirim: ${e.javaClass.simpleName}")
                pencatat.catat(JenisLog.GALAT_APLIKASI, mapOf("kode" to "gagal_kirim_sesi", "layar" to "sesi_soal", "pesan_singkat" to e.javaClass.simpleName))
                _sesi.update { it.copy(tahap = TahapSesi.GAGAL_KIRIM) }
            }
        }
    }

    private companion object {
        const val TAG = "SesiSoal"
    }
}
