package com.pyt.app.data.network.dto

import kotlinx.serialization.Serializable

// Bentuk JSON mengikuti docs/06. Nama field sama dengan JSON.

@Serializable
data class MasukEmailDto(val email: String, val kataSandi: String, val zonaWaktu: String? = null)

@Serializable
data class MasukGoogleDto(val idToken: String, val zonaWaktu: String? = null)

@Serializable
data class TokenRefreshDto(val tokenRefresh: String)

@Serializable
data class PenggunaDto(val id: String, val email: String, val baru: Boolean = false)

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
)

@Serializable
data class RincianXpDto(val sumber: String, val jumlah: Int)

@Serializable
data class StreakDto(val sekarang: Int, val terbaik: Int)

@Serializable
data class TargetHarianDto(val target: Int, val xpHariIni: Int, val tercapai: Boolean)

@Serializable
data class LencanaBaruDto(val kode: String, val nama: String)

/** `GET /profil` (docs/06 §Gamifikasi M10). */
@Serializable
data class ProfilDto(
    val email: String = "",
    val bergabung: String? = null,
    val totalXp: Int,
    val streak: StreakDto,
    val targetHarian: TargetHarianDto,
    val zonaWaktu: String? = null,
    val levelSelesai: Int,
    val akurasi: Int? = null,
    val xp7Hari: List<XpHariDto> = emptyList(),
    val penguasaan: List<PenguasaanDto> = emptyList(),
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

@Serializable
data class GalatDto(val galat: IsiGalatDto)

@Serializable
data class IsiGalatDto(val kode: String, val pesan: String = "")
