package com.pyt.app.fixture

import com.pyt.app.domain.model.BagianTutorial
import com.pyt.app.domain.model.GalatMakan
import com.pyt.app.domain.model.HasilBeriMakan
import com.pyt.app.domain.model.HasilMakan
import com.pyt.app.domain.model.HasilXp
import com.pyt.app.domain.model.Lencana
import com.pyt.app.domain.model.Pengaturan
import com.pyt.app.domain.model.Profil
import com.pyt.app.domain.repository.GamifikasiRepository
import com.pyt.app.domain.repository.PengaturanRepository
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.repository.PenjadwalPengingat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Gamifikasi di memori: profil, lencana, dan XP resmi diatur langsung oleh test. */
class GamifikasiPalsu(profil: Profil? = null) : GamifikasiRepository {
    override val profil = MutableStateFlow(profil)
    override val lencana = MutableStateFlow<List<Lencana>>(emptyList())
    override val targetTertunda = MutableStateFlow<Int?>(null)
    override val fotoTertunda = MutableStateFlow<FotoProfil?>(null)
    val fotoDikirim = mutableListOf<FotoProfil>()
    val hasil = MutableStateFlow<Map<String, HasilXp>>(emptyMap())
    var berhasil = true
    var jumlahSegarkan = 0
    val targetDikirim = mutableListOf<Int>()
    var targetNanti: Int? = null

    override suspend fun segarkan(): Boolean {
        jumlahSegarkan++
        return berhasil
    }

    override fun hasilXp(idKlien: String): Flow<HasilXp?> = hasil.map { it[idKlien] }

    override suspend fun aturTarget(xp: Int): Boolean {
        targetDikirim += xp
        targetTertunda.value = if (berhasil) null else xp
        return berhasil
    }

    override suspend fun aturFoto(foto: FotoProfil): Boolean {
        fotoDikirim += foto
        if (berhasil) profil.update { it?.copy(fotoProfil = foto) }
        fotoTertunda.value = if (berhasil) null else foto
        return berhasil
    }

    /** Null = profil belum termuat. Bawaan: semua tur sudah dilihat, agar test lama tidak melihat tur. */
    override val tutorialDilihat = MutableStateFlow<Set<BagianTutorial>?>(BagianTutorial.entries.toSet())
    val tutorialDitandai = mutableListOf<BagianTutorial>()
    var jumlahUlangiTutorial = 0

    override suspend fun tandaiTutorial(bagian: BagianTutorial): Boolean {
        tutorialDitandai += bagian
        tutorialDilihat.update { (it ?: emptySet()) + bagian }
        return berhasil
    }

    override suspend fun ulangiTutorial() {
        jumlahUlangiTutorial++
        tutorialDilihat.value = emptySet()
    }

    override suspend fun aturTargetNanti(xp: Int) {
        targetNanti = xp
        targetTertunda.value = xp
    }

    var galatMakan: GalatMakan? = null
    val makanDikirim = mutableListOf<String>()

    /** Seperti server: satu apel = 10 XP, ditolak bila apel habis. */
    override suspend fun beriMakan(idKlien: String): HasilBeriMakan {
        makanDikirim += idKlien
        galatMakan?.let { return HasilBeriMakan.Gagal(it) }
        val p = profil.value ?: return HasilBeriMakan.Gagal(GalatMakan.LAINNYA)
        if (p.apel < 1) return HasilBeriMakan.Gagal(GalatMakan.APEL_KURANG)
        val baru = p.copy(apel = p.apel - 1, apelDimakan = p.apelDimakan + 1, totalXp = p.totalXp + 10)
        profil.value = baru
        return HasilBeriMakan.Berhasil(HasilMakan(10, baru.totalXp, baru.apel, baru.apelDimakan, baru.poinApel))
    }
}

class PengaturanPalsu(awal: Pengaturan = Pengaturan()) : PengaturanRepository {
    override val pengaturan = MutableStateFlow(awal)
    override suspend fun aturPengingat(aktif: Boolean) = pengaturan.update { it.copy(pengingatAktif = aktif) }
    override suspend fun aturJamPengingat(menit: Int) = pengaturan.update { it.copy(jamPengingat = menit) }
    override suspend fun aturAnimasiPyt(aktif: Boolean) = pengaturan.update { it.copy(animasiPyt = aktif) }
    override suspend fun aturGetaran(aktif: Boolean) = pengaturan.update { it.copy(getaran = aktif) }
    override suspend fun aturEfekSuara(aktif: Boolean) = pengaturan.update { it.copy(efekSuara = aktif) }
    override suspend fun tandaiOnboardingSelesai() = pengaturan.update { it.copy(onboardingSelesai = true) }
    override suspend fun tandaiKeluargaDilihat(jumlah: Int) = pengaturan.update { it.copy(keluargaDilihat = jumlah) }
}

/** Mencatat setiap panggilan [atur] sebagai (aktif, menit). */
class PenjadwalPalsu : PenjadwalPengingat {
    val panggilan = mutableListOf<Pair<Boolean, Int>>()
    override fun atur(aktif: Boolean, menit: Int) {
        panggilan += aktif to menit
    }
}
