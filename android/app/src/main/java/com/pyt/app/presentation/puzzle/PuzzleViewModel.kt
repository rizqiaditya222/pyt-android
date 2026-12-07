package com.pyt.app.presentation.puzzle

import com.pyt.app.presentation.peragaan.PapanNilai
import com.pyt.app.domain.model.BagianTutorial
import com.pyt.app.domain.repository.GamifikasiRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.JejakPuzzle
import com.pyt.app.domain.model.KeadaanPeragaan
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.Puzzle
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.peragaan.DurasiPeragaan
import com.pyt.app.domain.peragaan.PemutarPeragaan
import com.pyt.app.domain.repository.LevelRepository
import com.pyt.app.domain.repository.ProgresRepository
import com.pyt.app.domain.usecase.CariJejak
import com.pyt.app.domain.usecase.HasilCari
import com.pyt.app.domain.usecase.PilihUmpanBalik
import com.pyt.app.domain.usecase.SusunLangkahPeragaan
import com.pyt.app.domain.usecase.UmpanBalikTampil
import com.pyt.app.presentation.component.LogSusun
import com.pyt.app.presentation.component.SumberSeret
import com.pyt.app.presentation.component.WaktuAksiPertama
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.PencatatLog
import com.pyt.app.presentation.navigation.Rute
import com.pyt.app.presentation.peragaan.KendaliScene
import com.pyt.app.presentation.peragaan.MeterTenaga
import com.pyt.app.presentation.peragaan.PanggungRive
import com.pyt.app.presentation.peragaan.RiveKontrak
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Satu layar, beberapa mode, agar panggung tidak dimuat ulang (docs/02 §Navigasi). */
enum class ModePuzzle { MEMUAT, MENYUSUN, MEMERAGAKAN, HASIL }

sealed interface NavigasiPuzzle {
    data object KePeta : NavigasiPuzzle
    data class KeMisi(val levelId: String, val soal: Int) : NavigasiPuzzle
    data class KeRingkasan(val levelId: String) : NavigasiPuzzle
}

data class PuzzleUiState(
    val mode: ModePuzzle = ModePuzzle.MEMUAT,
    val levelUrutan: Int = 0,
    /** 1-based. */
    val nomorSoal: Int = 1,
    val jumlahSoal: Int = 1,
    /** Soal latihan sebelum misi ini. Lebih dari 0: bilah atas memakai 6 segmen + bintang misi (K27). */
    val jumlahLatihan: Int = 0,
    val instruksi: String = "",
    /** Teks misi soal ini, tetap tampil di layar susun agar pemain tahu tujuannya (uji pengguna 2026-12-06). */
    val teksMisi: String = "",
    val papan: PapanSusun? = null,
    val keadaan: KeadaanPeragaan? = null,
    val ekspresi: String = RiveKontrak.Ekspresi.NETRAL,
    /** Artboard panggung level dan input Rive yang sedang menyala (docs/04). */
    val artboard: String = RiveKontrak.Artboard.PANGGUNG_LEVEL1,
    val inputPanggung: Map<String, Boolean> = emptyMap(),
    val scenePanggung: KendaliScene = KendaliScene(),
    val versiPanggung: Int = 0,
    /** Variabel yang ditampilkan sebagai meter tenaga di panggung (L17), `null` bila tidak ada. */
    val variabelMeter: String? = null,
    /** Variabel yang ditampilkan di papan panggung (L10 `angka`), `null` bila tidak ada. */
    val variabelPapan: String? = null,
    /** Baris tetap dari lingkungan (mis. `angka = 7`), tampil di atas baris susunan. */
    val kodeAwal: List<String> = emptyList(),
    val umpanBalik: UmpanBalikTampil? = null,
    /** Token merah per nomor baris (1-based) saat hasil Salah/Galat. */
    val tokenSorot: Map<Int, String> = emptyMap(),
    /** Kunci susunan tidak ada di jejak: bug data, tampilkan pesan umum (docs/05). */
    val galatData: Boolean = false,
    val petunjuk: List<String> = emptyList(),
    val petunjukTerbuka: Int = 0,
    val petunjukTampil: Boolean = false,
    val navigasi: NavigasiPuzzle? = null,
    /** Langkah tur tutorial misi (0-based), null bila tidak tampil (2026-12-06). */
    val langkahTutorial: Int? = null,
) {
    val benar: Boolean get() = umpanBalik?.hasil == Hasil.BENAR

    /** Nilai meter tenaga saat ini: tampil sejak variabelnya diisi selama peragaan dan hasil. */
    val nilaiMeter: Int? get() = variabelMeter?.let { MeterTenaga.nilai(keadaan?.variabel?.get(it)) }

    /** Isi papan panggung: nilai awal dari `kodeAwal`, lalu mengikuti peragaan. */
    val papanPanggung: Pair<String, String>? get() = PapanNilai.isi(variabelPapan, kodeAwal, keadaan?.variabel)

    /** Bilah progres: soal selesai / jumlah soal (keputusan K2). */
    val progres: Float get() = (if (benar) nomorSoal else nomorSoal - 1).toFloat() / jumlahSoal
}

/** Jumlah langkah tur misi; isinya disusun di PuzzleScreen (`langkahTutorialPuzzle`). */
const val JUMLAH_LANGKAH_PUZZLE = 4

@HiltViewModel
class PuzzleViewModel @Inject constructor(
    simpan: SavedStateHandle,
    private val levelRepo: LevelRepository,
    private val progres: ProgresRepository,
    private val cariJejak: CariJejak,
    private val susunLangkah: SusunLangkahPeragaan,
    private val pilihUmpanBalik: PilihUmpanBalik,
    private val gamifikasi: GamifikasiRepository,
    private val pencatat: PencatatLog = PencatatLog.Kosong,
) : ViewModel() {

    private val levelId: String = checkNotNull(simpan[Rute.ARG_LEVEL])
    private val soal: Int = simpan[Rute.ARG_SOAL] ?: 0

    private val _state = MutableStateFlow(
        PuzzleUiState(
            nomorSoal = soal + 1,
            artboard = RiveKontrak.Artboard.PANGGUNG[levelId] ?: RiveKontrak.Artboard.PANGGUNG_LEVEL1,
            variabelMeter = MeterTenaga.variabel(levelId),
            variabelPapan = PapanNilai.variabel(levelId),
        ),
    )
    val state: StateFlow<PuzzleUiState> = _state.asStateFlow()

    /** Panggung Rive level (docs/04). */
    val panggung = PanggungRive(levelId)
    private val pemutar = PemutarPeragaan(panggung, DurasiPeragaan())

    private var puzzle: Puzzle? = null
    private var jejakPuzzle: JejakPuzzle? = null
    private var peragaan: Job? = null
    private var percobaanKe = 0
    private val aksiPertama = WaktuAksiPertama(pencatat)
    private val logSusun = LogSusun(pencatat, { levelId }, { _state.value.papan })

    init {
        viewModelScope.launch {
            runCatching {
                val level = levelRepo.level(levelId)
                val p = level.puzzle[soal]
                puzzle = p
                aksiPertama.soalTampil(p.id)
                jejakPuzzle = levelRepo.jejak(levelId).puzzle.getValue(p.id)
                _state.update {
                    it.copy(
                        mode = ModePuzzle.MENYUSUN,
                        levelUrutan = level.urutan,
                        jumlahSoal = level.puzzle.size,
                        jumlahLatihan = level.soal.count { it is SoalLatihan },
                        instruksi = p.instruksi,
                        teksMisi = p.misi.teks,
                        papan = PapanSusun.kosong(p),
                        kodeAwal = p.kodeAwal,
                        petunjuk = p.petunjuk,
                    )
                }
            }.onFailure { e ->
                Log.e(TAG, "Gagal memuat $levelId soal $soal", e)
                pencatat.catat(JenisLog.GALAT_APLIKASI, mapOf("kode" to "gagal_muat_jejak", "layar" to "puzzle", "pesan_singkat" to e.javaClass.simpleName))
                _state.update { it.copy(navigasi = NavigasiPuzzle.KePeta) }
            }
        }
        viewModelScope.launch {
            // Tur misi sekali per akun, di puzzle pertama yang dibuka, sebelum pemain menyusun.
            combine(gamifikasi.tutorialDilihat, _state.map { it.mode == ModePuzzle.MENYUSUN }.distinctUntilChanged(), ::Pair)
                .collect { (dilihat, siap) ->
                    // Sudah tercatat: "Lihat tutorial lagi" di Pengaturan boleh memulainya lagi.
                    if (dilihat != null && BagianTutorial.PUZZLE in dilihat) tutorialDimulai = false
                    if (!tutorialDimulai && siap && dilihat != null && BagianTutorial.PUZZLE !in dilihat) {
                        tutorialDimulai = true
                        _state.update { it.copy(langkahTutorial = 0) }
                    }
                }
        }
        viewModelScope.launch {
            panggung.ekspresi.collect { e ->
                _state.update { it.copy(ekspresi = e) }
                if (e != RiveKontrak.Ekspresi.NETRAL) {
                    pencatat.catat(
                        JenisLog.EKSPRESI_PYT_DITAMPILKAN,
                        mapOf("id_level" to levelId, "ekspresi" to e, "setelah_hasil" to (_state.value.mode == ModePuzzle.HASIL)),
                    )
                }
            }
        }
        viewModelScope.launch { panggung.input.collect { i -> _state.update { it.copy(inputPanggung = i) } } }
        viewModelScope.launch { panggung.scene.collect { k -> _state.update { it.copy(scenePanggung = k) } } }
        viewModelScope.launch { panggung.versi.collect { v -> _state.update { it.copy(versiPanggung = v) } } }
    }

    // ---- Tutorial ----

    private var tutorialDimulai = false

    fun lanjutTutorial() {
        val sekarang = _state.value.langkahTutorial ?: return
        if (sekarang + 1 < JUMLAH_LANGKAH_PUZZLE) _state.update { it.copy(langkahTutorial = sekarang + 1) } else lewatiTutorial()
    }

    fun lewatiTutorial() {
        if (_state.value.langkahTutorial == null) return
        _state.update { it.copy(langkahTutorial = null) }
        viewModelScope.launch { gamifikasi.tandaiTutorial(BagianTutorial.PUZZLE) }
    }

    // ---- Menyusun ----

    fun ketukTersedia(blokId: String) {
        aksiPertama.aksi()
        val sebelum = _state.value.papan
        ubahPapan { it.taruh(blokId) }
        if (_state.value.mode == ModePuzzle.MENYUSUN) logSusun.diketuk(blokId, sebelum)
    }

    fun ketukBaris(indeks: Int) {
        aksiPertama.aksi()
        val sebelum = _state.value.papan
        ubahPapan { it.keluarkan(indeks) }
        if (_state.value.mode == ModePuzzle.MENYUSUN) logSusun.dihapus(indeks, sebelum)
    }

    fun seretMulai(sumber: SumberSeret) {
        aksiPertama.aksi()
        logSusun.seretMulai(sumber)
    }
    fun lepasMeleset(sumber: SumberSeret) = logSusun.meleset(sumber)

    /** Geser baris ke kanan (+1) atau kiri (-1). Tombol tampil hanya bila indentMaksimal > 0 (docs/03). */
    fun geser(indeks: Int, arah: Int) {
        aksiPertama.aksi()
        ubahPapan { it.geser(indeks, arah) }
    }

    fun pilihToken(blokId: String, nilai: String) {
        aksiPertama.aksi()
        ubahPapan { it.pilihToken(blokId, nilai) }
    }

    fun lepasDiBaris(sumber: SumberSeret, indeks: Int) {
        val sebelum = _state.value.papan
        ubahPapan { papan ->
            when (sumber) {
                is SumberSeret.Tersedia -> papan.taruhDi(sumber.blokId, indeks)
                is SumberSeret.Baris -> papan.tukar(sumber.indeks, indeks)
            }
        }
        if (_state.value.mode == ModePuzzle.MENYUSUN) logSusun.dijatuhkan(sumber, indeks, sebelum)
    }

    fun lepasDiTersedia(sumber: SumberSeret) {
        val sebelum = _state.value.papan
        ubahPapan { papan -> if (sumber is SumberSeret.Baris) papan.keluarkan(sumber.indeks) else papan }
        if (sumber is SumberSeret.Baris && _state.value.mode == ModePuzzle.MENYUSUN) logSusun.dihapus(sumber.indeks, sebelum)
    }

    private fun ubahPapan(ubah: (PapanSusun) -> PapanSusun) {
        if (_state.value.mode != ModePuzzle.MENYUSUN) return
        _state.update { s -> s.copy(papan = s.papan?.let(ubah)) }
    }

    // ---- Jalankan dan peragaan ----

    fun jalankan() {
        val mulaiNs = System.nanoTime()
        val s = _state.value
        val p = puzzle ?: return
        val jp = jejakPuzzle ?: return
        if (s.mode != ModePuzzle.MENYUSUN) return
        val susunan = s.papan?.susunan() ?: return

        when (val hasil = cariJejak(susunan, jp, p)) {
            is HasilCari.TidakDitemukan -> {
                Log.e(TAG, "${p.id}: kunci susunan ${hasil.kunci} tidak ada di jejak (bug data)")
                _state.update { it.copy(mode = ModePuzzle.HASIL, galatData = true) }
            }
            is HasilCari.Ditemukan -> {
                val jejak = hasil.jejak
                val ub = pilihUmpanBalik(p, jejak)
                val langkah = susunLangkah(jejak, p)
                pencatat.catat(
                    JenisLog.JALANKAN_MISI,
                    mapOf(
                        "id_level" to levelId,
                        "percobaan_ke" to ++percobaanKe,
                        "kunci_susunan" to hasil.kunci,
                        "jumlah_blok" to susunan.baris.size,
                        "hasil_jejak" to jejak.hasil.name,
                        "jumlah_langkah" to langkah.size,
                    ),
                )
                val sorot = ub.barisPenyebab?.let { b ->
                    susunan.baris.getOrNull(b - 1)?.let { tokenPenyebab(it.blok, jejak.hasil, jejak.galat) }?.let { b to it }
                }
                peragaan = viewModelScope.launch {
                    progres.catatPercobaan(
                        levelId,
                        Percobaan(p.id, hasil.kunci, jejak.hasil, jejak.umpanBalik, s.petunjukTerbuka, System.currentTimeMillis()),
                    )
                    panggung.reset()
                    _state.update {
                        it.copy(mode = ModePuzzle.MEMERAGAKAN, keadaan = KeadaanPeragaan.awal(p.jumlahBaris), petunjukTampil = false)
                    }
                    var terukur = false
                    val mulaiPeragaanMs = System.currentTimeMillis()
                    var langkahKe = 0
                    var tuntas = false
                    try {
                    pemutar.putar(langkah, p.jumlahBaris) { k ->
                        langkahKe++
                        if (!terukur) {
                            terukur = true
                            // KNF-03: Jalankan diketuk sampai langkah peragaan pertama tampil.
                            Log.i(TAG_KNF03, "${p.id} ${(System.nanoTime() - mulaiNs) / 1_000_000} ms")
                        }
                        _state.update { it.copy(keadaan = k) }
                    }
                    tuntas = true
                    } finally {
                        catatPeragaan(tuntas, langkahKe, langkah.size, System.currentTimeMillis() - mulaiPeragaanMs)
                    }
                    if (jejak.hasil == Hasil.BENAR) panggung.benar()
                    _state.update {
                        it.copy(mode = ModePuzzle.HASIL, umpanBalik = ub, tokenSorot = listOfNotNull(sorot).toMap())
                    }
                }
            }
        }
    }

    /** Peragaan selesai atau dipotong (kembali, tutup, atau pindah layar). */
    private fun catatPeragaan(tuntas: Boolean, langkahKe: Int, total: Int, durasiMs: Long) {
        pencatat.catat(JenisLog.PERAGAAN_SELESAI, mapOf("id_level" to levelId, "ditonton_penuh" to tuntas, "durasi_ms" to durasiMs))
        if (!tuntas) {
            pencatat.catat(JenisLog.PERAGAAN_DILEWATI, mapOf("id_level" to levelId, "langkah_ke" to langkahKe, "dari_total" to total))
        }
    }

    /** Kembali menyusun dengan susunan terakhir tetap ada (docs/03). */
    fun cobaLagi() {
        peragaan?.cancel()
        panggung.reset()
        _state.update {
            it.copy(
                mode = ModePuzzle.MENYUSUN, keadaan = null, umpanBalik = null, tokenSorot = emptyMap(), galatData = false,
                ekspresi = RiveKontrak.Ekspresi.NETRAL,
            )
        }
    }

    /** Lanjut dari lembar Benar: soal berikutnya, atau Ringkasan bila ini soal terakhir. */
    fun lanjut() {
        val s = _state.value
        if (!s.benar) return
        viewModelScope.launch {
            val navigasi = if (soal + 1 < s.jumlahSoal) {
                NavigasiPuzzle.KeMisi(levelId, soal + 1)
            } else {
                progres.selesaikanLevel(levelId)
                NavigasiPuzzle.KeRingkasan(levelId)
            }
            _state.update { it.copy(navigasi = navigasi) }
        }
    }

    fun tutup() {
        peragaan?.cancel()
        _state.update { it.copy(navigasi = NavigasiPuzzle.KePeta) }
    }

    fun navigasiSelesai() = _state.update { it.copy(navigasi = null) }

    /** Layar ditutup sebelum misi benar: soal ditinggalkan (tahap = mode terakhir). */
    override fun onCleared() {
        val s = _state.value
        val id = puzzle?.id
        if (id != null && !s.benar && s.mode != ModePuzzle.MEMUAT) {
            pencatat.catat(JenisLog.SOAL_DITINGGALKAN, mapOf("id_soal" to id, "tahap" to s.mode.name.lowercase()))
        }
        super.onCleared()
    }

    // ---- Petunjuk (docs/05 §Petunjuk) ----

    /** Membuka lembar petunjuk. Tingkat 1 langsung terbuka saat pertama kali diminta. */
    fun bukaPetunjuk() {
        aksiPertama.aksi()
        _state.update { it.copy(petunjukTampil = true, petunjukTerbuka = maxOf(it.petunjukTerbuka, minOf(1, it.petunjuk.size))) }
        catatPetunjuk()
    }

    fun bukaTingkatBerikut() {
        val sebelum = _state.value.petunjukTerbuka
        _state.update { it.copy(petunjukTerbuka = minOf(it.petunjukTerbuka + 1, it.petunjuk.size)) }
        if (_state.value.petunjukTerbuka > sebelum) catatPetunjuk()
    }

    private fun catatPetunjuk() {
        val soalId = puzzle?.id
        pencatat.catat(
            JenisLog.BUKA_PETUNJUK,
            mapOf("id_level" to levelId, "id_soal" to soalId, "tingkat" to _state.value.petunjukTerbuka),
        )
    }

    fun tutupPetunjuk() = _state.update { it.copy(petunjukTampil = false) }

    /** Tombol "Kembali menyusun": dari lembar Salah/Galat sekaligus kembali ke mode susun. */
    fun kembaliMenyusun() {
        tutupPetunjuk()
        if (_state.value.mode == ModePuzzle.HASIL && !_state.value.benar) cobaLagi()
    }

    private companion object {
        const val TAG = "Puzzle"
        const val TAG_KNF03 = "KNF03"
    }
}
