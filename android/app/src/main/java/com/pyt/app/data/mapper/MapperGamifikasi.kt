package com.pyt.app.data.mapper

import com.pyt.app.data.network.dto.LencanaBaruDto
import com.pyt.app.data.network.dto.LencanaDto
import com.pyt.app.data.network.dto.PenguasaanDto
import com.pyt.app.data.network.dto.ProfilDto
import com.pyt.app.data.network.dto.RincianXpDto
import com.pyt.app.data.network.dto.StreakDto
import com.pyt.app.data.network.dto.TargetHarianDto
import com.pyt.app.data.network.dto.XpHariDto
import com.pyt.app.domain.model.BagianTutorial
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.Lencana
import com.pyt.app.domain.model.LencanaBaru
import com.pyt.app.domain.model.Penguasaan
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.model.ProgresLencana
import com.pyt.app.domain.model.RincianXp
import com.pyt.app.domain.model.Streak
import com.pyt.app.domain.model.TargetHarian
import com.pyt.app.domain.model.XpHari
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

fun StreakDto.keDomain() = Streak(sekarang, terbaik)

fun TargetHarianDto.keDomain() = TargetHarian(target, xpHariIni, tercapai, petiDibuka)

fun RincianXpDto.keDomain() = RincianXp(sumber, jumlah)

fun LencanaBaruDto.keDomain() = LencanaBaru(kode, nama)

fun XpHariDto.keDomain() = XpHari(LocalDate.parse(tanggal), xp)

fun PenguasaanDto.keDomain() = Penguasaan(bab, konsep, persen)

fun LencanaDto.keDomain() = Lencana(kode, nama, syarat, terbuka, ProgresLencana(progres.nilai, progres.target))

/** [diperbarui] = tanggal lokal saat profil diambil dari server. */
fun ProfilDto.keDomain(diperbarui: LocalDate) = Profil(
    email = email,
    bergabung = bergabung?.let { runCatching { Instant.parse(it).atZone(ZoneId.systemDefault()).toLocalDate() }.getOrNull() },
    totalXp = totalXp,
    streak = streak.keDomain(),
    targetHarian = targetHarian.keDomain(),
    levelSelesai = levelSelesai,
    akurasi = akurasi,
    xp7Hari = xp7Hari.map { it.keDomain() },
    penguasaan = penguasaan.map { it.keDomain() },
    diperbarui = diperbarui,
    nama = nama?.takeIf { it.isNotBlank() },
    apel = apel,
    apelDimakan = apelDimakan,
    poinApel = poinApel,
    fotoProfil = FotoProfil.dariKode(fotoProfil),
    tutorialDilihat = tutorialDilihat?.mapNotNull { BagianTutorial.dariKode(it) }?.toSet() ?: BagianTutorial.entries.toSet(),
)
