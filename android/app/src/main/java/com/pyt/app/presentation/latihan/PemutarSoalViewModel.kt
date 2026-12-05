package com.pyt.app.presentation.latihan

import androidx.lifecycle.ViewModel
import com.pyt.app.domain.model.JejakLatihan
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.SesiLatihan
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.StatusSoal
import com.pyt.app.domain.usecase.AcakPilihan
import com.pyt.app.domain.usecase.Jawaban
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.presentation.component.AksiSusun
import com.pyt.app.presentation.component.StatusSegmen
import com.pyt.app.presentation.component.SumberSeret
import com.pyt.app.presentation.peragaan.RiveKontrak
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

/** Hasil pemeriksaan soal yang sedang tampil. */
data class HasilSoal(
    val benar: Boolean,
    /** Susun blok: keluaran susunan pemain (null bila galat atau bukan susun blok). */
    val keluaran: List<String>? = null,
    val galat: Boolean = false,
)

/** Satu baris di layar soal ulang (SoalUlang.dc.html). */
data class SoalUlang(val nomor: Int, val soal: SoalLatihan)

data class LatihanUiState(
    val levelId: String = "",
    val artboard: String = RiveKontrak.Artboard.PANGGUNG_LEVEL1,
    /** Jumlah soal level, termasuk misi (7). */
    val jumlahSoal: Int = 0,
    val segmen: List<StatusSegmen> = emptyList(),
    val soalSelesai: Int = 0,
    val soal: SoalLatihan? = null,
    val nomor: Int = 0,
    val mengulang: Boolean = false,
    /** Indeks pilihan data dalam urutan tampil (diacak setiap soal tampil, K20). */
    val urutanPilihan: List<Int> = emptyList(),
    /** Indeks pilihan data yang dipilih, atau nomor baris untuk cari bug. */
    val dipilih: Int? = null,
    val benarSalah: Boolean? = null,
    val papan: PapanSusun? = null,
    val petunjukTerbuka: Boolean = false,
    val hasil: HasilSoal? = null,
    /** Diisi saat layar "Satu lagi sebelum misi!" tampil. */
    val ulang: List<SoalUlang>? = null,
    val keMisi: Boolean = false,
    val gagal: Boolean = false,
    /** Bilah progres diakhiri bintang misi (soal level). Review dan Tantangan tanpa misi. */
    val adaMisi: Boolean = true,
) {
    val bisaPeriksa: Boolean
        get() = hasil == null && when (soal) {
            is SoalPilihan, is SoalCariBug -> dipilih != null
            is SoalBenarSalah -> benarSalah != null
            is SoalSusunBlok -> papan?.lengkap == true
            null -> false
        }

    /** Pyt hanya berganti ekspresi, tanpa input aksi (docs/08 M8). */
    val ekspresi: String
        get() = when (hasil?.benar) {
            true -> RiveKontrak.Ekspresi.GEMBIRA
            false -> RiveKontrak.Ekspresi.KAGET
            null -> RiveKontrak.Ekspresi.NETRAL
        }

    val balon: String?
        get() = (soal as? SoalSusunBlok)?.petunjuk?.firstOrNull()?.takeIf { petunjukTerbuka } ?: soal?.bingkai
}

/**
 * Pemutar soal latihan: antrean [SesiLatihan] (soal salah diulang sampai benar, K20), pilihan acak,
 * papan susun, penilaian, dan layar soal ulang. Dipakai soal latihan level, Review, dan Tantangan Harian.
 */
abstract class PemutarSoalViewModel(
    private val nilai: NilaiJawaban,
    awal: LatihanUiState,
) : ViewModel(), AksiSusun {

    /** Bisa diganti test agar urutan pilihan dan waktu tetap. */
    internal var acak: Random = Random.Default
    internal var jam: () -> Long = System::currentTimeMillis

    protected var sesi: SesiLatihan? = null
        private set
    private var jejak: Map<String, JejakLatihan> = emptyMap()
    private var mulaiSoalMs = 0L
    private var ulangSudahTampil = false

    protected val _state = MutableStateFlow(awal)
    val state: StateFlow<LatihanUiState> = _state.asStateFlow()

    /** Mulai antrean dengan [soal]; [jejak] = jejak susun blok latihan per id soal. */
    protected fun mulai(soal: List<SoalLatihan>, jejak: Map<String, JejakLatihan>) {
        this.jejak = jejak
        sesi = SesiLatihan(soal)
        tampilkanSoal()
    }

    private fun segmen(s: SesiLatihan, aktif: String?): List<StatusSegmen> = s.soal.map { q ->
        when {
            q.id == aktif -> StatusSegmen.AKTIF
            s.status[q.id] == StatusSoal.SALAH -> StatusSegmen.SALAH
            s.status[q.id] == StatusSoal.BELUM -> StatusSegmen.BELUM
            else -> StatusSegmen.SELESAI
        }
    }

    private fun selesaiDari(s: SesiLatihan) = s.status.values.count { it == StatusSoal.BENAR || it == StatusSoal.DIPERBAIKI }

    private fun tampilkanSoal() {
        val s = sesi ?: return
        val soal = s.sekarang ?: run {
            selesai()
            return
        }
        mulaiSoalMs = jam()
        _state.update {
            it.copy(
                artboard = artboard(soal),
                segmen = segmen(s, soal.id),
                soalSelesai = selesaiDari(s),
                soal = soal,
                nomor = s.nomor(soal),
                mengulang = s.mengulang,
                urutanPilihan = (soal as? SoalPilihan)?.let { p -> AcakPilihan.urutan(p.pilihan.size, p.jawaban, acak) }.orEmpty(),
                dipilih = null,
                benarSalah = null,
                papan = (soal as? SoalSusunBlok)?.let(PapanSusun::kosong),
                petunjukTerbuka = false,
                hasil = null,
                ulang = null,
            )
        }
    }

    /** Pilih kartu atau chip (indeks data). Chip yang sedang dipakai dikembalikan bila diketuk lagi. */
    fun pilih(indeks: Int) = ubah {
        val chip = it.soal is SoalIsiRumpang || it.soal is SoalLacakVariabel
        it.copy(dipilih = if (chip && it.dipilih == indeks) null else indeks)
    }

    fun pilihBenarSalah(nilai: Boolean) = ubah { it.copy(benarSalah = nilai) }

    /** Cari bug: ketuk baris kode (mulai dari 1). */
    fun ketukBarisKode(nomor: Int) = ubah { it.copy(dipilih = nomor) }

    open fun bukaPetunjuk() = ubah { it.copy(petunjukTerbuka = !it.petunjukTerbuka) }

    private inline fun ubah(f: (LatihanUiState) -> LatihanUiState) {
        if (_state.value.hasil != null) return
        _state.update(f)
    }

    private fun ubahPapan(f: (PapanSusun) -> PapanSusun) = ubah { s -> s.papan?.let { s.copy(papan = f(it)) } ?: s }

    override fun ketukTersedia(blokId: String) = ubahPapan { it.taruh(blokId) }
    override fun ketukBaris(indeks: Int) = ubahPapan { it.keluarkan(indeks) }
    override fun geser(indeks: Int, arah: Int) = ubahPapan { it.geser(indeks, arah) }
    override fun pilihToken(blokId: String, nilai: String) = ubahPapan { it.pilihToken(blokId, nilai) }
    override fun lepasDiBaris(sumber: SumberSeret, indeks: Int) = ubahPapan { papan ->
        when (sumber) {
            is SumberSeret.Tersedia -> papan.taruhDi(sumber.blokId, indeks)
            is SumberSeret.Baris -> papan.tukar(sumber.indeks, indeks)
        }
    }
    override fun lepasDiTersedia(sumber: SumberSeret) {
        if (sumber is SumberSeret.Baris) ubahPapan { it.keluarkan(sumber.indeks) }
    }

    fun periksa() {
        val st = _state.value
        val soal = st.soal ?: return
        if (!st.bisaPeriksa) return
        val jawaban = when (soal) {
            is SoalPilihan -> Jawaban.Pilihan(st.dipilih!!)
            is SoalBenarSalah -> Jawaban.BenarSalah(st.benarSalah!!)
            is SoalCariBug -> Jawaban.Baris(st.dipilih!!)
            is SoalSusunBlok -> Jawaban.Susun(st.papan!!.susunan()!!)
        }
        val p = nilai(soal, jawaban, jejak[soal.id])
        val sekarang = jam()
        val s = sesi!!.jawab(p.benar)
        sesi = s
        _state.update {
            it.copy(
                hasil = HasilSoal(p.benar, p.keluaran, galat = p.galat != null),
                segmen = segmen(s, aktif = null),
                soalSelesai = selesaiDari(s),
                petunjukTerbuka = false,
            )
        }
        catat(soal, PercobaanSoal(soal.id, p.teksJawaban, p.benar, sekarang, sekarang - mulaiSoalMs))
    }

    /** Lanjut dari lembar umpan balik. Saat masuk putaran ulang pertama kali, tampilkan layar soal ulang. */
    fun lanjut() {
        val s = sesi ?: return
        if (_state.value.hasil == null) return
        if (layarUlang && !s.selesai && s.mengulang && !ulangSudahTampil) {
            ulangSudahTampil = true
            _state.update {
                it.copy(
                    hasil = null,
                    segmen = segmen(s, aktif = null),
                    ulang = s.menungguUlang.map { q -> SoalUlang(s.nomor(q), q) },
                )
            }
            return
        }
        tampilkanSoal()
    }

    /** "Coba lagi" di layar soal ulang. */
    fun cobaLagi() = tampilkanSoal()


    /** Jawaban yang baru diperiksa, untuk dicatat (antrean level atau kiriman sesi). */
    protected abstract fun catat(soal: SoalLatihan, percobaan: PercobaanSoal)

    /** Antrean soal kosong: semua soal sudah dijawab benar. */
    protected abstract fun selesai()

    /** Panggung untuk soal ini; Review dan Tantangan memakai panggung level asal soal. */
    protected open fun artboard(soal: SoalLatihan): String = _state.value.artboard

    /** Tampilkan layar "Satu lagi sebelum misi!" saat putaran ulang pertama (hanya soal level). */
    protected open val layarUlang: Boolean = true
}
