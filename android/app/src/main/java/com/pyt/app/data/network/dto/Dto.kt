package com.pyt.app.data.network.dto

import kotlinx.serialization.Serializable

// Bentuk JSON mengikuti docs/06. Nama field sama dengan JSON.

@Serializable
data class MasukEmailDto(val email: String, val kataSandi: String, val zonaWaktu: String? = null)

@Serializable
data class DaftarDto(val nama: String, val email: String, val kataSandi: String, val zonaWaktu: String? = null)

@Serializable
data class LupaSandiDto(val email: String)

@Serializable
data class AturUlangSandiDto(val email: String, val kode: String, val kataSandiBaru: String, val zonaWaktu: String? = null)

@Serializable
data class MasukGoogleDto(val idToken: String, val zonaWaktu: String? = null)

@Serializable
data class TokenRefreshDto(val tokenRefresh: String)

@Serializable
data class PenggunaDto(val id: String, val email: String, val nama: String? = null, val baru: Boolean = false)

@Serializable
data class MasukDto(val tokenAkses: String, val tokenRefresh: String, val pengguna: PenggunaDto)

@Serializable
data class TokenDto(val tokenAkses: String, val tokenRefresh: String)

@Serializable
data class PetaDto(val bab: List<BabDto>, val level: List<LevelPetaDto>)

@Serializable
data class BabDto(
    val urutan: Int,
    val judul: String,
    val konsep: String,
    val levelSelesai: Int = 0,
    val jumlahLevel: Int = 0,
)

/** [urutan] = nomor level global 1..12 (docs/06 §Penerapan M4). */
@Serializable
data class LevelPetaDto(
    val id: String,
    val bab: Int,
    val urutan: Int,
    val judul: String? = null,
    val status: String,
    val tersedia: Boolean,
)

@Serializable
data class KirimHasilDto(
    val idKlien: String,
    val selesai: Boolean,
    val percobaan: List<PercobaanDto>,
    /** Jawaban soal latihan sesi ini (docs/06 §Hasil level). Kosong untuk antrean lama. */
    val jawabanSoal: List<JawabanSoalDto> = emptyList(),
    /** Zona waktu perangkat (IANA) untuk hari streak dan target harian (K16). */
    val zonaWaktu: String? = null,
)

@Serializable
data class JawabanSoalDto(
    val soalId: String,
    val jawaban: String,
    val benar: Boolean,
    /** ISO 8601 UTC. */
    val waktu: String,
    val durasiMs: Long,
    /** Varian soal (docs/06); 0 = soal asli. */
    val varian: Int = 0,
)

@Serializable
data class PercobaanDto(
    val puzzleId: String,
    val kunciSusunan: String,
    val hasil: String,
    val petunjukDipakai: Int,
    /** ISO 8601 UTC, mis. 2026-11-28T06:00:00.000Z. */
    val waktu: String,
)

@Serializable
data class StatusLevelDto(val id: String, val status: String)

@Serializable
data class HasilDiterimaDto(
    val levelId: String,
    val status: String,
    val levelBerikutnya: StatusLevelDto? = null,
    val duplikat: Boolean = false,
    // Gamifikasi (M10). Kosong bila server belum diperbarui.
    val xpDidapat: Int? = null,
    val rincianXp: List<RincianXpDto> = emptyList(),
    val streak: StreakDto? = null,
    val targetHarian: TargetHarianDto? = null,
    val targetTercapai: Boolean = false,
    val lencanaBaru: List<LencanaBaruDto> = emptyList(),
    // Apel (2026-12-05): poin kiriman ini menjadi apel. Null bila server belum diperbarui.
    val apelDidapat: Int? = null,
    val apel: Int? = null,
    val poinApel: Int? = null,
)

@Serializable
data class RincianXpDto(val sumber: String, val jumlah: Int)

@Serializable
data class StreakDto(val sekarang: Int, val terbaik: Int)

@Serializable
data class TargetHarianDto(val target: Int, val xpHariIni: Int, val tercapai: Boolean, val petiDibuka: Boolean = false)

/** Jawaban `POST /profil/peti` (2026-12-07). */
@Serializable
data class HasilPetiDto(
    val baru: Boolean,
    val bonus: Int,
    val apelDidapat: Int,
    val apel: Int,
    val poinApel: Int,
    val targetHarian: TargetHarianDto? = null,
)

@Serializable
data class LencanaBaruDto(val kode: String, val nama: String)

/** `GET /profil` (docs/06 §Gamifikasi M10). */
@Serializable
data class ProfilDto(
    val email: String = "",
    /** Nama tampilan (migrasi 005). Null untuk akun lama yang belum punya nama. */
    val nama: String? = null,
    val bergabung: String? = null,
    val totalXp: Int,
    val streak: StreakDto,
    val targetHarian: TargetHarianDto,
    val zonaWaktu: String? = null,
    val levelSelesai: Int,
    val akurasi: Int? = null,
    val xp7Hari: List<XpHariDto> = emptyList(),
    val penguasaan: List<PenguasaanDto> = emptyList(),
    /** Apel (2026-12-05): [totalXp] = apel dimakan x 10, [poin] = poin belajar dari xp_log. */
    val poin: Int = 0,
    val apel: Int = 0,
    val apelDimakan: Int = 0,
    val poinApel: Int = 0,
    /** Foto profil (2026-12-06): pyt, khai, mira, rin, atau null. */
    val fotoProfil: String? = null,
    /** Tur tutorial yang sudah dilihat (migrasi 010). Null bila server belum mengenalnya: dianggap semua sudah dilihat. */
    val tutorialDilihat: List<String>? = null,
)

/** `PUT /profil/tutorial`. */
@Serializable
data class TutorialDto(val bagian: String)

/** Jawaban `PUT /profil/tutorial`. */
@Serializable
data class TutorialDilihatDto(val tutorialDilihat: List<String>)

/** `POST /profil/makan`. */
@Serializable
data class MakanApelDto(val idKlien: String, val jumlah: Int = 1)

@Serializable
data class HasilMakanDto(
    val xpDidapat: Int,
    val duplikat: Boolean = false,
    val totalXp: Int,
    val apel: Int,
    val apelDimakan: Int,
    val poinApel: Int,
)

@Serializable
data class XpHariDto(val tanggal: String, val xp: Int)

@Serializable
data class PenguasaanDto(val bab: Int, val konsep: String, val persen: Int? = null)

@Serializable
data class DaftarLencanaDto(val lencana: List<LencanaDto>)

@Serializable
data class LencanaDto(
    val kode: String,
    val nama: String,
    val syarat: String,
    val terbuka: Boolean,
    val progres: ProgresLencanaDto,
)

@Serializable
data class ProgresLencanaDto(val nilai: Int, val target: Int)

@Serializable
data class TargetDto(val targetHarian: Int)

/** `PUT /profil/foto` (2026-12-06). */
@Serializable
data class FotoProfilDto(val fotoProfil: String?)

@Serializable
data class GalatDto(val galat: IsiGalatDto)

@Serializable
data class IsiGalatDto(val kode: String, val pesan: String = "")

// Review, Tantangan Harian (M12), Peringkat (M13).

@Serializable
data class RefSoalDto(val levelId: String, val soalId: String, val varian: Int = 0)

@Serializable
data class KekuatanBabDto(val bab: Int, val akurasi: Int, val kekuatan: String, val segmen: Int)

@Serializable
data class SeringKeliruDto(val levelId: String, val soalId: String, val salah: Int)

@Serializable
data class ReviewDto(
    val soal: List<RefSoalDto>,
    val menunggu: Int,
    val dikerjakan: Int,
    val perBab: List<KekuatanBabDto> = emptyList(),
    val seringKeliru: SeringKeliruDto? = null,
    val xp: Int = 0,
)

@Serializable
data class HariTantanganDto(val tanggal: String, val selesai: Boolean)

@Serializable
data class XpTantanganDto(val selesai: Int, val tanpaPetunjuk: Int)

@Serializable
data class TantanganDto(
    val terkunci: Boolean,
    val tanggal: String,
    val soal: List<RefSoalDto>,
    val selesai: Boolean,
    val pekan: List<HariTantanganDto> = emptyList(),
    val xp: XpTantanganDto,
)

@Serializable
data class KirimReviewDto(val idKlien: String, val zonaWaktu: String, val jawabanSoal: List<JawabanSoalDto>)

@Serializable
data class KirimTantanganDto(
    val idKlien: String,
    val zonaWaktu: String,
    val tanggal: String,
    val jawabanSoal: List<JawabanSoalDto>,
    val petunjukDipakai: Int,
)

/** Jawaban `POST /review/hasil` dan `POST /tantangan/hasil`. */
@Serializable
data class HasilSesiDto(
    val duplikat: Boolean = false,
    val selesai: Boolean = false,
    val xpDidapat: Int? = null,
    val rincianXp: List<RincianXpDto> = emptyList(),
    val streak: StreakDto? = null,
    val targetHarian: TargetHarianDto? = null,
    val targetTercapai: Boolean = false,
    val lencanaBaru: List<LencanaBaruDto> = emptyList(),
    // Apel (2026-12-05): poin kiriman ini menjadi apel. Null bila server belum diperbarui.
    val apelDidapat: Int? = null,
    val apel: Int? = null,
    val poinApel: Int? = null,
)

@Serializable
data class PesertaPeringkatDto(
    val peringkat: Int,
    val nama: String,
    val xp: Int,
    val kamu: Boolean = false,
    val fotoProfil: String? = null,
)

@Serializable
data class PeringkatDto(val mulai: String, val akhir: String, val sisaHari: Int, val peserta: List<PesertaPeringkatDto>)

/** Berkas assets/kamus/<konsep>.json (data/kamus). */
@Serializable
data class KartuKamusDto(
    val konsep: String,
    val level: String,
    val judul: String,
    val ringkas: String,
    val penjelasan: String,
    val contoh: String,
    val keluaran: List<String> = emptyList(),
    val ingat: String,
)

/** Respons `POST /log`. */
@Serializable
data class LogDiterimaDto(val diterima: Int, val duplikat: Int)
