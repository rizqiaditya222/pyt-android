package com.pyt.app.data.repository

import com.pyt.app.data.local.PetaDao
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.data.mapper.keDomain
import com.pyt.app.data.mapper.keInfo
import com.pyt.app.data.network.dto.PetaDto
import com.pyt.app.domain.model.Bab
import com.pyt.app.domain.model.InfoLevel
import com.pyt.app.domain.repository.KatalogRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/** Bab dan level dari `GET /peta` yang tersimpan untuk pengguna ini, atau [KatalogLokal] bila belum ada. */
@Singleton
class KatalogRepositoryImpl @Inject constructor(
    private val peta: PetaTersimpan,
    private val lokal: KatalogLokal,
) : KatalogRepository {

    override suspend fun bab(): List<Bab> =
        peta.ambil()?.bab?.map { it.keDomain() }?.ifEmpty { null } ?: lokal.bab()

    /** `tersedia` mengikuti server, karena hasil level yang datanya belum ada di server akan ditolak. */
    override suspend fun level(): List<InfoLevel> =
        peta.ambil()?.level?.map { it.keInfo() }?.ifEmpty { null } ?: lokal.level()
}

/** Membaca cache peta milik pengguna yang sedang masuk. */
@Singleton
class PetaTersimpan @Inject constructor(
    private val dao: PetaDao,
    private val sesi: SesiDataStore,
    private val json: Json,
) {
    suspend fun ambil(): PetaDto? {
        val cache = dao.ambil() ?: return null
        if (cache.penggunaId != sesi.sesiSekarang()?.penggunaId) return null
        return baca(cache.isi)
    }

    fun baca(isi: String): PetaDto? = runCatching { json.decodeFromString<PetaDto>(isi) }.getOrNull()

    fun tulis(peta: PetaDto): String = json.encodeToString(PetaDto.serializer(), peta)
}

/** Peta dengan status beberapa level diganti (dari respons `POST /level/:id/hasil`). */
fun PetaDto.denganStatus(perubahan: Map<String, String>): PetaDto =
    copy(level = level.map { l -> perubahan[l.id]?.let { l.copy(status = it) } ?: l })
