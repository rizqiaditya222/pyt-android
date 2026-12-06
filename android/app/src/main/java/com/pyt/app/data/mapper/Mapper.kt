package com.pyt.app.data.mapper

import com.pyt.app.data.network.dto.BabDto
import com.pyt.app.data.network.dto.LevelPetaDto
import com.pyt.app.data.network.dto.JawabanSoalDto
import com.pyt.app.data.network.dto.PercobaanDto
import com.pyt.app.data.network.dto.PetaDto
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.model.Percobaan
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.StatusLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun BabDto.keDomain() = Bab(urutan, judul, konsep)

fun LevelPetaDto.keInfo() = InfoLevel(id = id, bab = bab, nomor = urutan, judul = judul, tersedia = tersedia)

/** Status yang tidak dikenal dianggap terkunci, agar versi server yang lebih baru tidak membuat crash. */
fun LevelPetaDto.keStatus(): StatusLevel = when (status) {
    "SELESAI" -> StatusLevel.SELESAI
    "TERBUKA" -> StatusLevel.TERBUKA
    else -> StatusLevel.TERKUNCI
}

fun PetaDto.statusLevel(): Map<String, StatusLevel> = level.associate { it.id to it.keStatus() }

fun PercobaanSoal.keDto() = JawabanSoalDto(
    soalId = soalId,
    jawaban = jawaban,
    benar = benar,
    waktu = waktuIso(waktuMs),
    durasiMs = durasiMs,
    varian = varian,
)

fun Percobaan.keDto() = PercobaanDto(
    puzzleId = puzzleId,
    kunciSusunan = kunciSusunan,
    hasil = hasil.name,
    petunjukDipakai = petunjukDipakai,
    waktu = waktuIso(waktuMs),
)

/** Epoch milidetik ke ISO 8601 UTC. `java.time` butuh desugaring di API 24, jadi pakai SimpleDateFormat. */
fun waktuIso(epochMs: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(epochMs))
