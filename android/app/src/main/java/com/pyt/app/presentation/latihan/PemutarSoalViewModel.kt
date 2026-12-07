package com.pyt.app.presentation.latihan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.HasilJalan
import com.pyt.app.domain.model.JejakLatihan
import com.pyt.app.domain.model.JejakSoal
import com.pyt.app.domain.model.KeadaanPeragaan
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.domain.model.PeragaanSoal
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.SesiLatihan
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalPilihan
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.domain.model.StatusSoal
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.domain.peragaan.DurasiPeragaan
import com.pyt.app.domain.peragaan.PemutarPeragaan
import com.pyt.app.domain.usecase.AcakPilihan
import com.pyt.app.domain.usecase.Jawaban
import com.pyt.app.domain.usecase.NilaiJawaban
import com.pyt.app.domain.usecase.SusunLangkahPeragaan
import com.pyt.app.presentation.component.AksiSusun
import com.pyt.app.presentation.component.LogSusun
import com.pyt.app.presentation.component.WaktuAksiPertama
import com.pyt.app.presentation.component.StatusSegmen
import com.pyt.app.presentation.component.SumberSeret
import com.pyt.app.presentation.peragaan.KendaliScene
import com.pyt.app.presentation.peragaan.PanggungRive
import com.pyt.app.presentation.peragaan.RiveKontrak
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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
    /** Soal yang baru diperiksa punya jejak peragaan (tombol "Lihat Pyt menjalankannya"). */
    val bisaDiperagakan: Boolean = false,
    /** Cari bug: ada jejak kode yang sudah diperbaiki (tombol kedua). */
    val adaPerbaikan: Boolean = false,
    /** Peragaan sedang berjalan: lembar hasil disembunyikan. */
    val memeragakan: Boolean = false,
    /** Baris kode yang diperagakan dan keadaannya; null bila belum diperagakan. */
    val kodePeragaan: List<String> = emptyList(),
    val peragaan: KeadaanPeragaan? = null,
    val ekspresiPeragaan: String? = null,
    val inputPanggung: Map<String, Boolean> = emptyMap(),
    val scenePanggung: KendaliScene = KendaliScene(),
    /** Naik setiap panggung perlu dimuat ulang (input Rive hanya maju). */
    val versiPanggung: Int = 0,
) {
    val bisaPeriksa: Boolean
        get() = hasil == null && when (soal) {
            is SoalPilihan, is SoalCariBug -> dipilih != null
            is SoalBenarSalah -> benarSalah != null
            is SoalSusunBlok -> papan?.lengkap == true
            null -> false
        }

    /** Ekspresi dari peragaan bila sudah diperagakan, selain itu dari benar-salahnya jawaban (docs/08 M8). */
    val ekspresi: String
        get() = ekspresiPeragaan ?: when (hasil?.benar) {
            true -> RiveKontrak.Ekspresi.GEMBIRA
            false -> RiveKontrak.Ekspresi.KAGET
            null -> RiveKontrak.Ekspresi.NETRAL
        }

    val balon: String?
        get() = if (peragaan != null) peragaan.balon else (soal as? SoalSusunBlok)?.petunjuk?.firstOrNull()?.takeIf { petunjukTerbuka } ?: soal?.bingkai
}

/**
 * Pemutar soal latihan: antrean [SesiLatihan] (soal salah diulang sampai benar, K20), pilihan acak,
 * papan susun, penilaian, dan layar soal ulang. Dipakai soal latihan level, Review, dan Tantangan Harian.
 */
abstract class PemutarSoalViewModel(
    private val nilai: NilaiJawaban,
    awal: LatihanUiState,
    protected val pencatat: PencatatLog = PencatatLog.Kosong,
) : ViewModel(), AksiSusun {

    /** Bisa diganti test agar urutan pilihan dan waktu tetap. */
    internal var acak: Random = Random.Default
    internal var jam: () -> Long = System::currentTimeMillis

    internal var durasiPeragaan: DurasiPeragaan = DurasiPeragaan()

    protected var sesi: SesiLatihan? = null
        private set
    private var jejak: Map<String, JejakLatihan> = emptyMap()
    private var peragaanSoal: Map<String, PeragaanSoal> = emptyMap()
    private var varianSoal: Map<String, Int> = emptyMap()
    private val susunLangkah = SusunLangkahPeragaan()
    private var jobPeragaan: Job? = null
    private var mulaiSoalMs = 0L
    private var ulangSudahTampil = false

    // Log aktivitas: percobaan per soal, petunjuk dan penggantian jawaban pada soal yang sedang tampil.
    private val percobaanPerSoal = mutableMapOf<String, Int>()
    private var petunjukSoal = 0
    private var gantiJawaban = 0
    private val logSusun = LogSusun(pencatat, { _state.value.soal?.let(::levelAsal).orEmpty() }, { _state.value.papan })
    private val aksiPertama = WaktuAksiPertama(pencatat) { jam() }

    protected val _state = MutableStateFlow(awal)
    val state: StateFlow<LatihanUiState> = _state.asStateFlow()

    /**
     * Mulai antrean dengan [soal] (sudah dalam variannya); [jejak] = jejak susun blok latihan per id soal,
     * [peragaan] = jejak peragaan soal berkode per id soal (untuk varian yang sama), [varian] = nomor varian
     * per id soal yang ikut dicatat di [PercobaanSoal] (tanpa entri = soal asli).
     */
    protected fun mulai(
        soal: List<SoalLatihan>,
        jejak: Map<String, JejakLatihan>,
        peragaan: Map<String, PeragaanSoal> = emptyMap(),
        varian: Map<String, Int> = emptyMap(),
    ) {
        this.jejak = jejak
        this.peragaanSoal = peragaan
        this.varianSoal = varian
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
        petunjukSoal = 0
        gantiJawaban = 0
        aksiPertama.soalTampil(soal.id)
        hentikanPeragaan()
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
    fun pilih(indeks: Int) {
        aksiPertama.aksi()
        val sebelum = _state.value.dipilih
        ubah {
            val chip = it.soal is SoalIsiRumpang || it.soal is SoalLacakVariabel
            it.copy(dipilih = if (chip && it.dipilih == indeks) null else indeks)
        }
        if (sebelum != null && _state.value.dipilih != sebelum && _state.value.hasil == null) gantiJawaban++
    }

    fun pilihBenarSalah(nilai: Boolean) {
        aksiPertama.aksi()
        val sebelum = _state.value.benarSalah
        ubah { it.copy(benarSalah = nilai) }
        if (sebelum != null && sebelum != nilai && _state.value.hasil == null) gantiJawaban++
    }

    /** Cari bug: ketuk baris kode (mulai dari 1). */
    fun ketukBarisKode(nomor: Int) {
        aksiPertama.aksi()
        val sebelum = _state.value.dipilih
        ubah { it.copy(dipilih = nomor) }
        if (sebelum != null && sebelum != nomor && _state.value.hasil == null) gantiJawaban++
    }

    open fun bukaPetunjuk() {
        aksiPertama.aksi()
        val st = _state.value
        if (!st.petunjukTerbuka && st.hasil == null) {
            petunjukSoal++
            pencatat.catat(
                JenisLog.BUKA_PETUNJUK,
                mapOf("id_level" to st.soal?.let(::levelAsal).orEmpty(), "id_soal" to st.soal?.id, "tingkat" to 1),
            )
        }
        ubah { it.copy(petunjukTerbuka = !it.petunjukTerbuka) }
    }

    private inline fun ubah(f: (LatihanUiState) -> LatihanUiState) {
        if (_state.value.hasil != null) return
        _state.update(f)
    }

    private fun ubahPapan(f: (PapanSusun) -> PapanSusun) = ubah { s -> s.papan?.let { s.copy(papan = f(it)) } ?: s }

    override fun ketukTersedia(blokId: String) {
        aksiPertama.aksi()
        val sebelum = _state.value.papan
        ubahPapan { it.taruh(blokId) }
        if (_state.value.hasil == null) logSusun.diketuk(blokId, sebelum)
    }

    override fun ketukBaris(indeks: Int) {
        aksiPertama.aksi()
        val sebelum = _state.value.papan
        ubahPapan { it.keluarkan(indeks) }
        if (_state.value.hasil == null) logSusun.dihapus(indeks, sebelum)
    }

    override fun geser(indeks: Int, arah: Int) {
        aksiPertama.aksi()
        ubahPapan { it.geser(indeks, arah) }
    }

    override fun pilihToken(blokId: String, nilai: String) {
        aksiPertama.aksi()
        ubahPapan { it.pilihToken(blokId, nilai) }
    }

    override fun lepasDiBaris(sumber: SumberSeret, indeks: Int) {
        val sebelum = _state.value.papan
        ubahPapan { papan ->
            when (sumber) {
                is SumberSeret.Tersedia -> papan.taruhDi(sumber.blokId, indeks)
                is SumberSeret.Baris -> papan.tukar(sumber.indeks, indeks)
            }
        }
        if (_state.value.hasil == null) logSusun.dijatuhkan(sumber, indeks, sebelum)
    }

    override fun lepasDiTersedia(sumber: SumberSeret) {
        if (sumber !is SumberSeret.Baris) return
        val sebelum = _state.value.papan
        ubahPapan { it.keluarkan(sumber.indeks) }
        if (_state.value.hasil == null) logSusun.dihapus(sumber.indeks, sebelum)
    }

    override fun seretMulai(sumber: SumberSeret) {
        aksiPertama.aksi()
        if (_state.value.hasil == null) logSusun.seretMulai(sumber)
    }

    override fun lepasMeleset(sumber: SumberSeret) {
        if (_state.value.hasil == null) logSusun.meleset(sumber)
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
            val baru = it.copy(
                hasil = HasilSoal(p.benar, p.keluaran, galat = p.galat != null),
                segmen = segmen(s, aktif = null),
                soalSelesai = selesaiDari(s),
                petunjukTerbuka = false,
            )
            baru.copy(
                bisaDiperagakan = programPeragaan(baru, perbaikan = false) != null,
                adaPerbaikan = programPeragaan(baru, perbaikan = true) != null,
            )
        }
        catat(soal, PercobaanSoal(soal.id, p.teksJawaban, p.benar, sekarang, sekarang - mulaiSoalMs, varianSoal[soal.id] ?: 0))
        val ke = (percobaanPerSoal[soal.id] ?: 0) + 1
        percobaanPerSoal[soal.id] = ke
        pencatat.catat(
            JenisLog.JAWAB_SOAL,
            mapOf(
                "id_level" to levelAsal(soal),
                "id_soal" to soal.id,
                "jenis_soal" to jenisSoal(soal),
                "percobaan_ke" to ke,
                "benar" to p.benar,
                "durasi_ms" to sekarang - mulaiSoalMs,
                "jumlah_petunjuk" to petunjukSoal,
                "mode" to if (ke > 1 && modeLog == MODE_NORMAL) MODE_ANTREAN_ULANG else modeLog,
            ),
        )
        if (gantiJawaban > 0) pencatat.catat(JenisLog.JAWAB_DIGANTI, mapOf("id_soal" to soal.id, "jumlah_ganti" to gantiJawaban))
    }

    /** Lanjut dari lembar umpan balik. Saat masuk putaran ulang pertama kali, tampilkan layar soal ulang. */
    fun lanjut() {
        val s = sesi ?: return
        if (_state.value.hasil == null) return
        hentikanPeragaan()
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

    /** "Lihat Pyt menjalankannya": peragakan kode soal (isi rumpang: dengan pilihan pemain). */
    fun lihatPeragaan() = putarPeragaan(perbaikan = false)

    /** Cari bug: peragakan kode yang sudah diperbaiki. */
    fun lihatPerbaikan() = putarPeragaan(perbaikan = true)

    private fun putarPeragaan(perbaikan: Boolean) {
        val st = _state.value
        val soal = st.soal ?: return
        val hasil = st.hasil ?: return
        if (st.memeragakan) return
        val (jejakSoal, kode) = programPeragaan(st, perbaikan) ?: return
        val ekspresi = when {
            jejakSoal.hasil != HasilJalan.SELESAI -> RiveKontrak.Ekspresi.BINGUNG
            perbaikan -> RiveKontrak.Ekspresi.GEMBIRA
            soal is SoalCariBug -> RiveKontrak.Ekspresi.KAGET // kode berbug tidak berjalan seperti yang diharapkan
            hasil.benar -> RiveKontrak.Ekspresi.GEMBIRA
            else -> RiveKontrak.Ekspresi.KAGET
        }
        val langkah = susunLangkah.untukSoal(jejakSoal, ekspresi)
        val panggung = PanggungRive(levelAsal(soal), durasiPeragaan)
        val pemutar = PemutarPeragaan(panggung, durasiPeragaan)
        jobPeragaan = viewModelScope.launch {
            _state.update {
                it.copy(
                    memeragakan = true,
                    kodePeragaan = kode,
                    peragaan = KeadaanPeragaan.awal(kode.size),
                    ekspresiPeragaan = RiveKontrak.Ekspresi.NETRAL,
                    inputPanggung = emptyMap(),
                    scenePanggung = KendaliScene(),
                    versiPanggung = it.versiPanggungBaru(),
                )
            }
            val pengamat = listOf(
                launch { panggung.ekspresi.collect { e -> _state.update { it.copy(ekspresiPeragaan = e) } } },
                launch { panggung.input.collect { i -> _state.update { it.copy(inputPanggung = i) } } },
                launch { panggung.scene.collect { k -> _state.update { it.copy(scenePanggung = k) } } },
            )
            val mulaiMs = jam()
            var langkahKe = 0
            var tuntas = false
            try {
                pemutar.putar(langkah, kode.size) { k ->
                    langkahKe++
                    _state.update { it.copy(peragaan = k) }
                }
                tuntas = true
            } finally {
                pengamat.forEach { it.cancel() }
                pencatat.catat(
                    JenisLog.PERAGAAN_SELESAI,
                    mapOf("id_level" to levelAsal(soal), "ditonton_penuh" to tuntas, "durasi_ms" to jam() - mulaiMs),
                )
                if (!tuntas) {
                    pencatat.catat(
                        JenisLog.PERAGAAN_DILEWATI,
                        mapOf("id_level" to levelAsal(soal), "langkah_ke" to langkahKe, "dari_total" to langkah.size),
                    )
                }
            }
            _state.update { it.copy(memeragakan = false) }
        }
    }

    /**
     * Jejak dan baris kode yang diperagakan untuk soal yang baru diperiksa, atau null bila soal tidak bisa
     * diperagakan (benar-salah, data lama tanpa peragaanSoal, susunan yang ditolak indentasinya).
     */
    private fun programPeragaan(st: LatihanUiState, perbaikan: Boolean): Pair<JejakSoal, List<String>>? {
        val soal = st.soal ?: return null
        if (soal is SoalSusunBlok) {
            if (perbaikan) return null
            val papan = st.papan ?: return null
            val kunci = papan.susunan()?.kunci() ?: return null
            val jl = jejak[soal.id] ?: return null
            val j = jl.susunan[kunci]?.let(jl.jejak::get)?.takeIf { it.peristiwa.isNotEmpty() } ?: return null
            return j.keJejakSoal() to papan.baris.indices.map(papan::kodeTampil)
        }
        val p = peragaanSoal[soal.id] ?: return null
        return when (soal) {
            is SoalCariBug ->
                if (perbaikan) p.perbaikan?.let { it to baris(soal.perbaikan) } else p.utama to baris(soal.kode)
            is SoalIsiRumpang -> {
                if (perbaikan) return null
                val i = st.dipilih ?: soal.jawaban
                p.perPilihan.getOrNull(i)?.let { it to baris(soal.kode.replace(PapanSusun.RUMPANG, soal.pilihan[i])) }
            }
            is SoalTebakOutput -> if (perbaikan) null else p.utama to baris(soal.kode)
            is SoalLacakVariabel -> if (perbaikan) null else p.utama to baris(soal.kode)
            is SoalBenarSalah -> null
        }
    }

    private fun baris(kode: String) = kode.trimEnd('\n').lines()

    /** Batalkan peragaan yang berjalan dan kembalikan panggung ke soal (Lanjut, soal berikutnya). */
    private fun hentikanPeragaan() {
        jobPeragaan?.cancel()
        jobPeragaan = null
        _state.update {
            it.copy(
                memeragakan = false,
                kodePeragaan = emptyList(),
                peragaan = null,
                ekspresiPeragaan = null,
                inputPanggung = emptyMap(),
                scenePanggung = KendaliScene(),
                versiPanggung = it.versiPanggungBaru(),
                bisaDiperagakan = false,
                adaPerbaikan = false,
            )
        }
    }

    /** Artboard dimuat ulang hanya bila ada input Rive yang sudah menyala. */
    private fun LatihanUiState.versiPanggungBaru() =
        if (inputPanggung.isNotEmpty() || !scenePanggung.kosong) versiPanggung + 1 else versiPanggung

    /** Level asal soal, untuk gerak panggung. Review dan Tantangan memakai level asal masing-masing soal. */
    protected open fun levelAsal(soal: SoalLatihan): String = _state.value.levelId


    /** Mode soal untuk log `jawab_soal` (normal, review, latih, tantangan); `antrean_ulang` ditentukan dari percobaan. */
    protected open val modeLog: String get() = MODE_NORMAL

    private fun jenisSoal(soal: SoalLatihan): String = when (soal) {
        is SoalTebakOutput -> "tebak_output"
        is SoalIsiRumpang -> "isi_rumpang"
        is SoalLacakVariabel -> "lacak_variabel"
        is SoalPilihan -> "pilihan"
        is SoalBenarSalah -> "benar_salah"
        is SoalCariBug -> "cari_bug"
        is SoalSusunBlok -> "susun_blok"
    }

    /** Layar ditutup saat soal belum dijawab: soal ditinggalkan. */
    override fun onCleared() {
        val st = _state.value
        val soal = st.soal
        if (soal != null && st.hasil == null) {
            pencatat.catat(
                JenisLog.SOAL_DITINGGALKAN,
                mapOf("id_soal" to soal.id, "tahap" to if (st.bisaPeriksa) "siap_periksa" else "menjawab"),
            )
        }
        super.onCleared()
    }

    /** Jawaban yang baru diperiksa, untuk dicatat (antrean level atau kiriman sesi). */
    protected abstract fun catat(soal: SoalLatihan, percobaan: PercobaanSoal)

    /** Antrean soal kosong: semua soal sudah dijawab benar. */
    protected abstract fun selesai()

    /** Panggung untuk soal ini; Review dan Tantangan memakai panggung level asal soal. */
    protected open fun artboard(soal: SoalLatihan): String = _state.value.artboard

    /** Tampilkan layar "Satu lagi sebelum misi!" saat putaran ulang pertama (hanya soal level). */
    protected open val layarUlang: Boolean = true

    protected companion object {
        const val MODE_NORMAL = "normal"
        const val MODE_ANTREAN_ULANG = "antrean_ulang"
    }
}
