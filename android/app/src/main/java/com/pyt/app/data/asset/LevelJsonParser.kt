package com.pyt.app.data.asset

import kotlinx.serialization.json.jsonPrimitive
import com.pyt.app.domain.model.Adegan
import com.pyt.app.domain.model.Blok
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.HasilJalan
import com.pyt.app.domain.model.Jejak
import com.pyt.app.domain.model.JejakLatihan
import com.pyt.app.domain.model.JejakLevel
import com.pyt.app.domain.model.JejakPuzzle
import com.pyt.app.domain.model.JejakSoal
import com.pyt.app.domain.model.JejakSusunLatihan
import com.pyt.app.domain.model.JenisPeristiwa
import com.pyt.app.domain.model.Level
import com.pyt.app.domain.model.Misi
import com.pyt.app.domain.model.PeragaanSoal
import com.pyt.app.domain.model.PerintahBaru
import com.pyt.app.domain.model.Peristiwa
import com.pyt.app.domain.model.Puzzle
import com.pyt.app.domain.model.Rumpang
import com.pyt.app.domain.model.Soal
import com.pyt.app.domain.model.SoalBenarSalah
import com.pyt.app.domain.model.SoalCariBug
import com.pyt.app.domain.model.SoalIsiRumpang
import com.pyt.app.domain.model.SoalLatihan
import com.pyt.app.domain.model.SoalLacakVariabel
import com.pyt.app.domain.model.SoalMisi
import com.pyt.app.domain.model.SoalSusunBlok
import com.pyt.app.domain.model.SoalTebakOutput
import com.pyt.app.domain.model.StatistikPuzzle
import com.pyt.app.domain.model.TabelLacak
import com.pyt.app.domain.model.Target
import com.pyt.app.domain.model.UmpanBalik
import javax.inject.Inject
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.intOrNull

/**
 * Membaca data/spec/<id>.json dan data/generated/<id>.jejak.json menjadi model domain.
 * Dipakai untuk assets (M1) dan respons server (M5), karena bentuk JSON-nya sama (docs/06).
 */
class LevelJsonParser @Inject constructor() {

    private val json = Json {
        ignoreUnknownKeys = true
        // Soal latihan dibedakan lewat field "jenis" (docs/05 §Soal latihan).
        classDiscriminator = "jenis"
    }

    fun level(teks: String): Level = json.decodeFromString<LevelDto>(teks).keDomain()

    fun jejakLevel(teks: String): JejakLevel = json.decodeFromString<JejakLevelDto>(teks).keDomain()

    /** Isi <level>.varian.json: id soal -> varian 1..n. */
    fun varian(teks: String): Map<String, List<SoalLatihan>> = json.decodeFromString<VarianLevelDto>(teks).soal.keDomain()
}

// ---- DTO: nama field mengikuti JSON ----

@Serializable
private data class LevelDto(
    val id: String,
    val bab: Int,
    val urutan: Int,
    val judul: String,
    val konsep: String,
    val adeganPembuka: List<AdeganDto> = emptyList(),
    val adeganPenutup: List<AdeganDto> = emptyList(),
    val puzzle: List<PuzzleDto>,
    val soal: List<SoalDto> = emptyList(),
    /** Dari server: varian digabung ke spesifikasi oleh seed (docs/05 §Varian soal). */
    val varianSoal: Map<String, List<SoalDto>> = emptyMap(),
)

/** data/generated/<level>.varian.json (keluaran tools/varian_soal), dibundel di assets. */
@Serializable
private data class VarianLevelDto(val level: String, val soal: Map<String, List<SoalDto>>)

// Field `harapan`, `verifikasi`, dan `kalimat` hanya untuk tools/verifikasi_soal dan varian_soal, jadi diabaikan di sini.
@Serializable
private sealed interface SoalDto {
    val id: String
}

@Serializable
@SerialName("misi")
private data class SoalMisiDto(override val id: String, val puzzle: String) : SoalDto

@Serializable
@SerialName("tebak_output")
private data class SoalTebakOutputDto(
    override val id: String,
    val konsep: String,
    val bingkai: String? = null,
    val pertanyaan: String? = null,
    val kode: String,
    val pilihan: List<String>,
    val jawaban: Int,
    val umpanBalik: String,
    val papan: List<String> = emptyList(),
) : SoalDto

@Serializable
@SerialName("benar_salah")
private data class SoalBenarSalahDto(
    override val id: String,
    val konsep: String,
    val bingkai: String? = null,
    val pernyataan: String,
    val jawaban: Boolean,
    val umpanBalik: String,
) : SoalDto

@Serializable
@SerialName("isi_rumpang")
private data class SoalIsiRumpangDto(
    override val id: String,
    val konsep: String,
    val bingkai: String? = null,
    val pertanyaan: String,
    val kode: String,
    val pilihan: List<String>,
    val jawaban: Int,
    val umpanBalik: String,
    val papan: List<String> = emptyList(),
) : SoalDto

@Serializable
@SerialName("lacak_variabel")
private data class SoalLacakVariabelDto(
    override val id: String,
    val konsep: String,
    val bingkai: String? = null,
    val pertanyaan: String? = null,
    val kode: String,
    val tabel: TabelLacakDto? = null,
    val pilihan: List<String>,
    val jawaban: Int,
    val umpanBalik: String,
    val papan: List<String> = emptyList(),
) : SoalDto

@Serializable
private data class TabelLacakDto(val kolom: List<String>, val baris: List<List<String?>>)

@Serializable
@SerialName("cari_bug")
private data class SoalCariBugDto(
    override val id: String,
    val konsep: String,
    val bingkai: String? = null,
    val pertanyaan: String? = null,
    val kode: String,
    /** Satu nomor baris, atau daftar nomor untuk baris yang tertukar (semuanya jawaban benar). */
    val barisSalah: JsonElement,
    val perbaikan: String,
    val umpanBalik: String,
    val papan: List<String> = emptyList(),
) : SoalDto

@Serializable
@SerialName("susun_blok")
private data class SoalSusunBlokDto(
    override val id: String,
    val konsep: String,
    val bingkai: String? = null,
    val jumlahBaris: Int,
    val indentMaksimal: Int = 0,
    val blok: List<BlokDto>,
    val pengecoh: List<BlokDto> = emptyList(),
    val target: TargetDto,
    val petunjuk: List<String> = emptyList(),
    val umpanBalik: String,
) : SoalDto

@Serializable
private data class AdeganDto(val pembicara: String, val teks: String)

@Serializable
private data class PuzzleDto(
    val id: String,
    val misi: MisiDto,
    val instruksi: String,
    val kodeAwal: List<String> = emptyList(),
    val jumlahBaris: Int,
    val indentMaksimal: Int = 0,
    val blok: List<BlokDto>,
    val pengecoh: List<BlokDto> = emptyList(),
    val target: TargetDto,
    val petunjuk: List<String>,
    val umpanBalik: List<UmpanBalikDto>,
)

@Serializable
private data class MisiDto(val judul: String, val teks: String, val perintahBaru: List<PerintahBaruDto> = emptyList())

@Serializable
private data class PerintahBaruDto(val kode: String, val arti: String)

@Serializable
private data class BlokDto(
    val id: String,
    val kode: String,
    val indent: Int = 0,
    val kunci: String? = null,
    val rumpang: RumpangDto? = null,
    val miskonsepsi: String? = null,
    val sintaksSalah: Boolean = false,
)

@Serializable
private data class RumpangDto(val pilihan: List<String>, val jawaban: String)

@Serializable
private data class TargetDto(val keluaran: List<String>? = null, val aksi: List<String>? = null)

@Serializable
private data class CocokDto(val hasil: String? = null, val galat: String? = null)

@Serializable
private data class UmpanBalikDto(
    val cocok: CocokDto = CocokDto(),
    val ekspresi: String,
    val ucapan: String,
    val judul: String,
    val isi: String,
    val kesalahan: String? = null,
)

@Serializable
private data class JejakLevelDto(
    val level: String,
    val puzzle: Map<String, JejakPuzzleDto>,
    val latihan: Map<String, JejakLatihanDto> = emptyMap(),
    val peragaanSoal: Map<String, List<PeragaanSoalDto>> = emptyMap(),
)

@Serializable
private data class PeragaanSoalDto(
    val utama: JejakSoalDto,
    val perPilihan: List<JejakSoalDto> = emptyList(),
    val perbaikan: JejakSoalDto? = null,
)

@Serializable
private data class JejakSoalDto(
    val hasil: String,
    val peristiwa: List<JsonElement> = emptyList(),
    val keluaran: List<String> = emptyList(),
    val galat: String? = null,
    val barisGalat: Int? = null,
)

@Serializable
private data class JejakLatihanDto(
    val susunan: Map<String, String>,
    val jejak: Map<String, JejakSusunLatihanDto>,
    val statistik: StatistikDto,
)

@Serializable
private data class JejakSusunLatihanDto(
    val hasil: String,
    val keluaran: List<String> = emptyList(),
    val galat: String? = null,
    val barisGalat: Int? = null,
    val barisPenyebab: Int? = null,
    val peristiwa: List<JsonElement> = emptyList(),
)

@Serializable
private data class JejakPuzzleDto(
    val susunan: Map<String, String>,
    val jejak: Map<String, JejakDto>,
    val statistik: StatistikDto,
)

@Serializable
private data class StatistikDto(
    val susunan: Int,
    val jejakBerbeda: Int,
    val susunanBenar: Int,
    val indentasiTidakSah: Int,
    val sintaksSalah: Int = 0,
)

@Serializable
private data class JejakDto(
    val hasil: String,
    /** Bentuk ringkas (docs/05 §Peristiwa): BARIS = nomor baris, lainnya = [kode, baris, nilai?]. */
    val peristiwa: List<JsonElement>,
    val keluaran: List<String> = emptyList(),
    val galat: String? = null,
    val barisGalat: Int? = null,
    val barisPenyebab: Int? = null,
    val umpanBalik: Int,
)

private fun peristiwaRingkas(e: JsonElement): Peristiwa = when (e) {
    is JsonPrimitive -> Peristiwa(JenisPeristiwa.BARIS, e.int, null)
    is JsonArray -> Peristiwa(
        jenis = JenisPeristiwa.dariKode((e[0] as JsonPrimitive).content),
        baris = (e.getOrNull(1) as? JsonPrimitive)?.intOrNull,
        nilai = (e.getOrNull(2) as? JsonPrimitive)?.takeUnless { it is JsonNull }?.content,
    )
    else -> throw IllegalArgumentException("Peristiwa tidak dikenal: $e")
}

// ---- Pemetaan ke domain ----

private fun LevelDto.keDomain() = Level(
    id = id,
    bab = bab,
    urutan = urutan,
    judul = judul,
    konsep = konsep,
    adeganPembuka = adeganPembuka.map { Adegan(it.pembicara, it.teks) },
    adeganPenutup = adeganPenutup.map { Adegan(it.pembicara, it.teks) },
    puzzle = puzzle.map { it.keDomain() },
    soal = soal.map { it.keDomain() },
    varianSoal = varianSoal.keDomain(),
)

private fun Map<String, List<SoalDto>>.keDomain(): Map<String, List<SoalLatihan>> =
    mapValues { (_, daftar) -> daftar.map { it.keDomain() as SoalLatihan } }

private fun SoalDto.keDomain(): Soal = when (this) {
    is SoalMisiDto -> SoalMisi(id, puzzle)
    is SoalTebakOutputDto -> SoalTebakOutput(id, konsep, bingkai, pertanyaan, kode, pilihan, jawaban, umpanBalik, papan)
    is SoalBenarSalahDto -> SoalBenarSalah(id, konsep, bingkai, pernyataan, jawaban, umpanBalik)
    is SoalIsiRumpangDto -> SoalIsiRumpang(id, konsep, bingkai, pertanyaan, kode, pilihan, jawaban, umpanBalik, papan)
    is SoalLacakVariabelDto -> SoalLacakVariabel(
        id, konsep, bingkai, pertanyaan, kode, tabel?.let { TabelLacak(it.kolom, it.baris) }, pilihan, jawaban, umpanBalik, papan,
    )
    is SoalCariBugDto -> SoalCariBug(id, konsep, bingkai, pertanyaan, kode, nomorBaris(barisSalah), perbaikan, umpanBalik, papan)
    is SoalSusunBlokDto -> SoalSusunBlok(
        id = id,
        konsep = konsep,
        bingkai = bingkai,
        jumlahBaris = jumlahBaris,
        indentMaksimal = indentMaksimal,
        blok = blok.map { it.keDomain() },
        pengecoh = pengecoh.map { it.keDomain() },
        target = Target(target.keluaran, target.aksi),
        petunjuk = petunjuk,
        umpanBalik = umpanBalik,
    )
}

private fun PuzzleDto.keDomain() = Puzzle(
    id = id,
    misi = Misi(misi.judul, misi.teks, misi.perintahBaru.map { PerintahBaru(it.kode, it.arti) }),
    instruksi = instruksi,
    kodeAwal = kodeAwal,
    jumlahBaris = jumlahBaris,
    indentMaksimal = indentMaksimal,
    blok = blok.map { it.keDomain() },
    pengecoh = pengecoh.map { it.keDomain() },
    target = Target(target.keluaran, target.aksi),
    petunjuk = petunjuk,
    umpanBalik = umpanBalik.map { UmpanBalik(it.ekspresi, it.ucapan, it.judul, it.isi, it.kesalahan, it.cocok.hasil, it.cocok.galat) },
)

private fun BlokDto.keDomain() = Blok(
    id = id,
    kode = kode,
    indent = indent,
    kunci = kunci,
    rumpang = rumpang?.let { Rumpang(it.pilihan, it.jawaban) },
    miskonsepsi = miskonsepsi,
    sintaksSalah = sintaksSalah,
)

private fun JejakLevelDto.keDomain() = JejakLevel(
    levelId = level,
    puzzle = puzzle.mapValues { (puzzleId, p) ->
        JejakPuzzle(
            puzzleId = puzzleId,
            susunan = p.susunan,
            jejak = p.jejak.mapValues { (id, j) -> j.keDomain(id) },
            statistik = p.statistik.keDomain(),
        )
    },
    latihan = latihan.mapValues { (soalId, l) ->
        JejakLatihan(
            soalId = soalId,
            susunan = l.susunan,
            jejak = l.jejak.mapValues { (id, j) ->
                JejakSusunLatihan(
                    id, Hasil.valueOf(j.hasil), j.keluaran, j.galat, j.barisGalat, j.barisPenyebab,
                    j.peristiwa.map(::peristiwaRingkas),
                )
            },
            statistik = l.statistik.keDomain(),
        )
    },
    peragaanSoal = peragaanSoal.mapValues { (_, daftar) ->
        daftar.map { PeragaanSoal(it.utama.keDomain(), it.perPilihan.map { j -> j.keDomain() }, it.perbaikan?.keDomain()) }
    },
)

private fun JejakSoalDto.keDomain() = JejakSoal(
    hasil = HasilJalan.valueOf(hasil),
    peristiwa = peristiwa.map(::peristiwaRingkas),
    keluaran = keluaran,
    galat = galat,
    barisGalat = barisGalat,
)

private fun StatistikDto.keDomain() = StatistikPuzzle(susunan, jejakBerbeda, susunanBenar, indentasiTidakSah, sintaksSalah)

private fun JejakDto.keDomain(id: String) = Jejak(
    id = id,
    hasil = Hasil.valueOf(hasil),
    peristiwa = peristiwa.map(::peristiwaRingkas),
    keluaran = keluaran,
    galat = galat,
    barisGalat = barisGalat,
    barisPenyebab = barisPenyebab,
    umpanBalik = umpanBalik,
)

/** `barisSalah` berupa angka atau array angka (docs/05 §Soal latihan). */
private fun nomorBaris(e: JsonElement): Set<Int> = when (e) {
    is JsonArray -> e.map { it.jsonPrimitive.int }.toSet()
    else -> setOf(e.jsonPrimitive.int)
}
