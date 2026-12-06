package com.pyt.app.data.repository

import android.content.Context
import android.util.Log
import com.pyt.app.data.mapper.keDomain
import com.pyt.app.data.mapper.keDto
import com.pyt.app.data.network.PytApi
import com.pyt.app.data.network.dto.HasilSesiDto
import com.pyt.app.data.network.dto.KartuKamusDto
import com.pyt.app.data.network.dto.KirimReviewDto
import com.pyt.app.data.network.dto.KirimTantanganDto
import com.pyt.app.data.network.dto.RefSoalDto
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.HariTantangan
import com.pyt.app.domain.model.HasilSesi
import com.pyt.app.domain.model.HasilXp
import com.pyt.app.domain.model.KartuKamus
import com.pyt.app.domain.model.Kekuatan
import com.pyt.app.domain.model.KekuatanBab
import com.pyt.app.domain.model.PercobaanSoal
import com.pyt.app.domain.model.Peringkat
import com.pyt.app.domain.model.PesertaPeringkat
import com.pyt.app.domain.model.RefSoal
import com.pyt.app.domain.model.Review
import com.pyt.app.domain.model.SaringReview
import com.pyt.app.domain.model.SeringKeliru
import com.pyt.app.domain.model.StatusLevel
import com.pyt.app.domain.model.Tantangan
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.KatalogRepository
import com.pyt.app.domain.repository.LatihanRepository
import com.pyt.app.domain.repository.ProgresRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LatihanRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val api: PytApi,
    private val progres: ProgresRepository,
    private val katalog: KatalogRepository,
    private val gamifikasi: GamifikasiRepository,
    private val json: Json,
) : LatihanRepository {

    override suspend fun review(saring: SaringReview): Review {
        val d = api.review(saring.bab, saring.konsep)
        return Review(
            soal = d.soal.map { it.keDomain() },
            menunggu = d.menunggu,
            dikerjakan = d.dikerjakan,
            perBab = d.perBab.map {
                KekuatanBab(it.bab, it.akurasi, runCatching { Kekuatan.valueOf(it.kekuatan) }.getOrDefault(Kekuatan.SEDANG), it.segmen)
            },
            seringKeliru = d.seringKeliru?.let { SeringKeliru(RefSoal(it.levelId, it.soalId), it.salah) },
            xp = d.xp,
        )
    }

    override suspend fun kirimReview(idKlien: String, jawaban: List<PercobaanSoal>): HasilSesi =
        api.kirimReview(KirimReviewDto(idKlien, zona(), jawaban.map { it.keDto() })).keDomain().also { segarkanProfil() }

    override suspend fun tantangan(): Tantangan {
        val d = api.tantangan()
        return Tantangan(
            terkunci = d.terkunci,
            tanggal = LocalDate.parse(d.tanggal),
            soal = d.soal.map { it.keDomain() },
            selesai = d.selesai,
            pekan = d.pekan.map { HariTantangan(LocalDate.parse(it.tanggal), it.selesai) },
            xpSelesai = d.xp.selesai,
            xpTanpaPetunjuk = d.xp.tanpaPetunjuk,
        )
    }

    override suspend fun kirimTantangan(
        idKlien: String,
        tanggal: LocalDate,
        jawaban: List<PercobaanSoal>,
        petunjukDipakai: Int,
    ): HasilSesi = api.kirimTantangan(
        KirimTantanganDto(idKlien, zona(), tanggal.toString(), jawaban.map { it.keDto() }, petunjukDipakai),
    ).keDomain().also { segarkanProfil() }

    /** Kartu dari assets/kamus (data/kamus), terbuka saat level pengenalnya selesai menurut progres lokal. */
    override val kamus: Flow<List<KartuKamus>> = progres.status.map { status ->
        val bab = katalog.level().associate { it.id to it.bab }
        kartuKamus().map { k ->
            KartuKamus(
                konsep = k.konsep, level = k.level, bab = bab[k.level] ?: 0, judul = k.judul, ringkas = k.ringkas,
                penjelasan = k.penjelasan, contoh = k.contoh, keluaran = k.keluaran, ingat = k.ingat,
                terbuka = status[k.level] == StatusLevel.SELESAI,
            )
        }
    }

    override suspend fun peringkat(): Peringkat {
        val d = api.peringkat()
        return Peringkat(
            mulai = LocalDate.parse(d.mulai),
            akhir = LocalDate.parse(d.akhir),
            sisaHari = d.sisaHari,
            peserta = d.peserta.map { PesertaPeringkat(it.peringkat, it.nama, it.xp, it.kamu, FotoProfil.dariKode(it.fotoProfil)) },
        )
    }

    private var cacheKamus: List<KartuKamusDto>? = null

    /** Urutan = urutan daftar konsep (docs/05 §Konsep), sama dengan server. */
    private suspend fun kartuKamus(): List<KartuKamusDto> = cacheKamus ?: withContext(Dispatchers.IO) {
        val berkas = context.assets.list(FOLDER_KAMUS).orEmpty().filter { it.endsWith(".json") }
        berkas.mapNotNull { nama ->
            runCatching {
                json.decodeFromString(KartuKamusDto.serializer(), context.assets.open("$FOLDER_KAMUS/$nama").bufferedReader().use { it.readText() })
            }.onFailure { Log.w(TAG, "Kartu $nama tidak terbaca", it) }.getOrNull()
        }.sortedBy { KONSEP.indexOf(it.konsep).let { i -> if (i < 0) Int.MAX_VALUE else i } }
    }.also { cacheKamus = it }

    /** XP resmi berubah: perbarui profil (Beranda, Profil) tanpa menunggu. */
    private suspend fun segarkanProfil() {
        runCatching { gamifikasi.segarkan() }
    }

    private fun zona() = TimeZone.getDefault().id

    private companion object {
        const val TAG = "LatihanRepository"
        const val FOLDER_KAMUS = "kamus"

        /** Daftar konsep tetap (docs/05 §Konsep), sama dengan KONSEP di tools/verifikasi_soal. */
        val KONSEP = listOf(
            "print", "teks", "variabel", "urutan", "ganti-nilai", "gabung-teks", "huruf-besar-kecil",
            "perintah-pyt", "boolean", "if", "indentasi", "perbandingan", "else", "elif", "for-range",
            "variabel-perulangan", "range-awal-akhir", "akumulator", "while", "if-dalam-perulangan",
        )
    }
}

private fun RefSoalDto.keDomain() = RefSoal(levelId, soalId, varian)

internal fun HasilSesiDto.keDomain(): HasilSesi {
    val xp = xpDidapat?.let { total ->
        val s = streak ?: return@let null
        val t = targetHarian ?: return@let null
        HasilXp(
            total, rincianXp.map { it.keDomain() }, s.keDomain(), t.keDomain(), targetTercapai, lencanaBaru.map { it.keDomain() },
            apelDidapat, apel, poinApel,
        )
    }
    return HasilSesi(xp, tantanganSelesai = selesai)
}
