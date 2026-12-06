package com.pyt.app.domain.repository

import com.pyt.app.domain.model.BagianTutorial
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.HasilBukaPeti
import com.pyt.app.domain.model.HasilBeriMakan
import com.pyt.app.domain.model.HasilXp
import com.pyt.app.domain.model.Lencana
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.model.Profil
import kotlinx.coroutines.flow.Flow

/**
 * Profil, lencana, dan XP resmi dari server (M10/M11). Profil dan lencana di-cache di Room
 * agar tetap tampil saat luring.
 */
interface GamifikasiRepository {
    val profil: Flow<Profil?>
    val lencana: Flow<List<Lencana>>

    /** Target harian yang dipilih tetapi belum sampai ke server; null bila tidak ada. */
    val targetTertunda: Flow<Int?>

    /** Ambil profil dan lencana terbaru. False bila gagal (cache tetap dipakai). */
    suspend fun segarkan(): Boolean

    /** XP resmi untuk kiriman hasil [idKlien], null sampai server menjawab. */
    fun hasilXp(idKlien: String): Flow<HasilXp?>

    /** Ubah target harian di server. False bila gagal; dicoba lagi saat [segarkan] berikutnya. */
    suspend fun aturTarget(xp: Int): Boolean

    /** Foto profil yang belum berhasil dikirim ke server; sudah berlaku di layar. */
    val fotoTertunda: Flow<FotoProfil?>

    /** Ubah foto profil di server (`PUT /profil/foto`). False bila gagal; dicoba lagi saat [segarkan] berikutnya. */
    suspend fun aturFoto(foto: FotoProfil): Boolean

    /**
     * Tur tutorial yang sudah dilihat akun ini: dari server, ditambah yang ditutup tetapi belum terkirim,
     * dikurangi yang diminta tampil lagi. Null selama profil belum pernah termuat (tur ditunda).
     */
    val tutorialDilihat: Flow<Set<BagianTutorial>?>

    /** Tandai tur selesai atau dilewati (`PUT /profil/tutorial`). Langsung berlaku; dikirim ulang saat [segarkan]. */
    suspend fun tandaiTutorial(bagian: BagianTutorial): Boolean

    /** Tampilkan semua tur lagi di perangkat ini (Pengaturan). Server tidak diubah. */
    suspend fun ulangiTutorial()

    /** Simpan target untuk dikirim pada [segarkan] berikutnya, tanpa menunggu jaringan (Onboarding). */
    suspend fun aturTargetNanti(xp: Int)

    /** Buka peti target harian hari ini (`POST /profil/peti`). Butuh jaringan; profil disegarkan setelahnya. */
    suspend fun bukaPeti(): HasilBukaPeti

    /** Beri Pyt satu apel (`POST /profil/makan`). [idKlien] sama bila dikirim ulang. Butuh jaringan. */
    suspend fun beriMakan(idKlien: String): HasilBeriMakan
}

/** Pengaturan lokal (DataStore). */
interface PengaturanRepository {
    val pengaturan: Flow<Pengaturan>
    suspend fun aturPengingat(aktif: Boolean)
    suspend fun aturJamPengingat(menit: Int)
    suspend fun aturAnimasiPyt(aktif: Boolean)
    suspend fun aturGetaran(aktif: Boolean)
    suspend fun aturEfekSuara(aktif: Boolean)
    suspend fun tandaiOnboardingSelesai()
    suspend fun tandaiKeluargaDilihat(jumlah: Int)
}

/** Pengingat harian lokal (WorkManager). Antarmuka agar ViewModel diuji tanpa Android. */
fun interface PenjadwalPengingat {
    /** Jadwalkan ulang pukul [menit] setiap hari, atau batalkan bila [aktif] false. */
    fun atur(aktif: Boolean, menit: Int)
}
