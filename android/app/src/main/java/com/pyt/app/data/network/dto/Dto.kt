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
)

@Serializable
data class GalatDto(val galat: IsiGalatDto)

@Serializable
data class IsiGalatDto(val kode: String, val pesan: String = "")
