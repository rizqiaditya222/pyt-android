package com.pyt.app.data.local

import androidx.room.AutoMigration
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Cache lokal (docs/02): level dan jejak dari server, peta terakhir milik pengguna,
 * dan antrean hasil yang belum terkirim.
 */
@Database(
    entities = [LevelCache::class, JejakCache::class, PetaCache::class, AntreanHasil::class, CacheJson::class, LogLokal::class],
    version = 3,
    // v2 (M11): cache_json untuk profil, lencana, dan XP resmi per kiriman.
    // v3 (2026-12-07): log_lokal, antrean log aktivitas uji pengguna.
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
abstract class PytDatabase : RoomDatabase() {
    abstract fun levelDao(): LevelDao
    abstract fun petaDao(): PetaDao
    abstract fun antreanHasilDao(): AntreanHasilDao
    abstract fun cacheJsonDao(): CacheJsonDao
    abstract fun logAktivitasDao(): LogAktivitasDao

    companion object {
        const val NAMA = "pyt.db"
    }
}

/** Isi `GET /level/:id`, apa adanya (bentuk sama dengan data/spec). */
@Entity(tableName = "level_cache")
data class LevelCache(@PrimaryKey val id: String, val spesifikasi: String)

/**
 * Isi `GET /level/:id/jejak`. [versi] = ETag server. [isi] dikemas gzip + Base64 (`JejakTerkemas`), karena jejak
 * L15 (3,7 MB) dan L20 (3,0 MB) melebihi CursorWindow SQLite Android (2 MB) bila disimpan apa adanya.
 */
@Entity(tableName = "jejak_cache")
data class JejakCache(@PrimaryKey val levelId: String, val isi: String, val versi: String?)

/** Respons `GET /peta` terakhir untuk [penggunaId]. Satu baris saja. */
@Entity(tableName = "peta_cache")
data class PetaCache(@PrimaryKey val slot: Int = 0, val penggunaId: String, val isi: String)

/** Satu kiriman `POST /level/:id/hasil` yang belum diterima server. [isi] = body JSON. */
@Entity(tableName = "antrean_hasil")
data class AntreanHasil(
    @PrimaryKey val idKlien: String,
    val penggunaId: String,
    val levelId: String,
    val selesai: Boolean,
    val isi: String,
    val dibuatMs: Long,
)

@Dao
interface LevelDao {
    @Query("SELECT * FROM level_cache WHERE id = :id")
    suspend fun level(id: String): LevelCache?

    @Query("SELECT * FROM jejak_cache WHERE levelId = :id")
    suspend fun jejak(id: String): JejakCache?

    @Query("SELECT versi FROM jejak_cache WHERE levelId = :id")
    suspend fun versiJejak(id: String): String?

    @Upsert
    suspend fun simpanLevel(level: LevelCache)

    @Upsert
    suspend fun simpanJejak(jejak: JejakCache)

    @Query("DELETE FROM jejak_cache WHERE levelId = :id")
    suspend fun hapusJejak(id: String)
}

@Dao
interface PetaDao {
    @Query("SELECT * FROM peta_cache WHERE slot = 0")
    fun amati(): Flow<PetaCache?>

    @Query("SELECT * FROM peta_cache WHERE slot = 0")
    suspend fun ambil(): PetaCache?

    @Upsert
    suspend fun simpan(peta: PetaCache)

    @Query("DELETE FROM peta_cache")
    suspend fun hapus()
}

@Dao
interface AntreanHasilDao {
    @Query("SELECT * FROM antrean_hasil WHERE penggunaId = :penggunaId ORDER BY dibuatMs, idKlien")
    fun amati(penggunaId: String): Flow<List<AntreanHasil>>

    @Query("SELECT * FROM antrean_hasil WHERE penggunaId = :penggunaId ORDER BY dibuatMs, idKlien")
    suspend fun milik(penggunaId: String): List<AntreanHasil>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun tambah(item: AntreanHasil)

    @Query("DELETE FROM antrean_hasil WHERE idKlien = :idKlien")
    suspend fun hapus(idKlien: String)

    @Query("DELETE FROM antrean_hasil")
    suspend fun hapusSemua()
}

/**
 * Respons server apa adanya per [kunci] milik [penggunaId] (M11): `profil`, `lencana`, `hasil:<idKlien>`.
 * [diperbaruiMs] = waktu diambil, untuk menilai apakah XP hari ini masih berlaku.
 */
@Entity(tableName = "cache_json")
data class CacheJson(@PrimaryKey val kunci: String, val penggunaId: String, val isi: String, val diperbaruiMs: Long)

@Dao
interface CacheJsonDao {
    @Query("SELECT * FROM cache_json WHERE kunci = :kunci")
    fun amati(kunci: String): Flow<CacheJson?>

    @Upsert
    suspend fun simpan(item: CacheJson)

    @Query("DELETE FROM cache_json")
    suspend fun hapusSemua()
}

/**
 * Satu kejadian log aktivitas yang belum terkirim. [isi] = JSON kejadian utuh (bentuk `POST /log`, id_pengguna
 * diisi server dari token), jadi pengiriman ulang membawa `idKlien` yang sama dan server membuang duplikat.
 */
@Entity(tableName = "log_lokal")
data class LogLokal(
    @PrimaryKey val idKlien: String,
    val penggunaId: String,
    val isi: String,
    val dibuatMs: Long,
)

@Dao
interface LogAktivitasDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun tambah(item: LogLokal)

    @Query("SELECT * FROM log_lokal WHERE penggunaId = :penggunaId ORDER BY dibuatMs, idKlien LIMIT :batas")
    suspend fun tertunda(penggunaId: String, batas: Int): List<LogLokal>

    @Query("SELECT COUNT(*) FROM log_lokal WHERE penggunaId = :penggunaId")
    suspend fun jumlah(penggunaId: String): Int

    @Query("SELECT COUNT(*) FROM log_lokal")
    suspend fun jumlahSemua(): Int

    @Query("DELETE FROM log_lokal WHERE idKlien IN (:idKlien)")
    suspend fun hapus(idKlien: List<String>)

    @Query("DELETE FROM log_lokal WHERE idKlien IN (SELECT idKlien FROM log_lokal ORDER BY dibuatMs LIMIT :jumlah)")
    suspend fun hapusTerlama(jumlah: Int)
}
