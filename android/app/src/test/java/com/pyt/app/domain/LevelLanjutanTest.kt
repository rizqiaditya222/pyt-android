package com.pyt.app.domain

import com.pyt.app.domain.model.BarisSusunan
import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.JenisPeristiwa
import com.pyt.app.domain.model.KeadaanPeragaan
import com.pyt.app.domain.model.PapanSusun
import com.pyt.app.domain.model.Puzzle
import com.pyt.app.domain.model.Susunan
import com.pyt.app.domain.peragaan.DurasiPeragaan
import com.pyt.app.domain.peragaan.PanggungPeragaan
import com.pyt.app.domain.peragaan.PemutarPeragaan
import com.pyt.app.domain.usecase.CariJejak
import com.pyt.app.domain.usecase.HasilCari
import com.pyt.app.domain.usecase.PilihUmpanBalik
import com.pyt.app.domain.usecase.SusunLangkahPeragaan
import com.pyt.app.domain.usecase.ValidasiIndentasi
import com.pyt.app.fixture.DataUji
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Seluruh susunan level yang tersedia dari data/generated, plus aturan indentasi dan sintaks yang dinilai di aplikasi. */
class LevelLanjutanTest {

    private val semua by lazy { DataUji.semuaSusunan(DataUji.levelTersedia) }
    private val cari = CariJejak()
    private val pilih = PilihUmpanBalik()

    @Test
    fun setiap_susunan_menemukan_jejaknya() {
        assertTrue(semua.size > 4000)
        semua.forEach { k ->
            val h = cari(DataUji.susunanDariKunci(k.puzzle, k.kunci), k.jejakPuzzle, k.puzzle)
            assertTrue("$k", h is HasilCari.Ditemukan && h.jejak.id == k.jejakId)
        }
    }

    @Test
    fun jawaban_dari_data_spec_bernilai_benar() {
        DataUji.levelTersedia.map(DataUji::level).flatMap { it.puzzle }.forEach { p ->
            val jawaban = Susunan(p.blok.take(p.jumlahBaris).map { BarisSusunan(it, it.indent, it.rumpang?.jawaban) })
            val h = cari(jawaban, DataUji.jejak(p.id.substringBefore("-")).puzzle.getValue(p.id), p)
            assertTrue(p.id, h is HasilCari.Ditemukan && h.jejak.hasil == Hasil.BENAR)
        }
    }

    /**
     * Aturan indentasi Kotlin harus sama dengan precompute: semua susunan yang sah ada di tabel,
     * dan jumlah yang ditolak sama dengan statistik `indentasiTidakSah`.
     */
    @Test
    fun validasi_indentasi_identik_dengan_precompute() {
        // L20 punya 165 juta kombinasi indentasi, diperiksa lewat sampel di test berikutnya.
        DataUji.levelTersedia.filter { it !in LEVEL_SAMPEL }.forEach { levelId ->
            DataUji.level(levelId).puzzle.forEach { p ->
                val jp = DataUji.jejak(levelId).puzzle.getValue(p.id)
                var tidakSah = 0
                val sah = mutableSetOf<String>()
                semuaSusunan(p) { s ->
                    if (ValidasiIndentasi.barisSalah(s) == null) sah += s.kunci() else tidakSah++
                }
                assertEquals(p.id, jp.susunan.keys, sah)
                assertEquals(p.id, jp.statistik.indentasiTidakSah, tidakSah)
            }
        }
    }

    /**
     * L20 (K22): untuk sampel kelompok urutan blok + isian, semua 3^7 indentasi dinilai seperti precompute.
     * Indentasi tidak sah → IndentationError lokal, sah dengan blok `sintaksSalah` → SyntaxError lokal di baris
     * blok itu, selain itu harus ada di tabel. Jumlah totalnya sama dengan statistik.
     */
    @Test
    fun indentasi_dan_sintaks_salah_l12_dinilai_lokal_seperti_precompute() {
        LEVEL_SAMPEL.filter { it in DataUji.levelTersedia }.forEach { levelId ->
            val p = DataUji.level(levelId).puzzle.single()
            val jp = DataUji.jejak(levelId).puzzle.getValue(p.id)
            val kombinasiIndentasi = Math.pow((p.indentMaksimal + 1).toDouble(), p.jumlahBaris.toDouble()).toLong()
            var kelompok = 0L
            var sampel = 0
            kelompokSusunan(p) { urut ->
                kelompok++
                if (kelompok % 101 != 0L) return@kelompokSusunan
                sampel++
                semuaIndentasi(p, urut) { s ->
                    val h = cari(s, jp, p)
                    assertTrue("${s.kunci()}", h is HasilCari.Ditemukan)
                    val j = (h as HasilCari.Ditemukan).jejak
                    val barisIndentasi = ValidasiIndentasi.barisSalah(s)
                    val barisSintaks = s.baris.indexOfFirst { it.blok.sintaksSalah } + 1
                    when {
                        barisIndentasi != null -> assertEquals(s.kunci(), CariJejak.ID_INDENTASI, j.id)
                        barisSintaks > 0 -> {
                            assertEquals(s.kunci(), CariJejak.ID_SINTAKS, j.id)
                            assertEquals(s.kunci(), barisSintaks, j.barisPenyebab)
                            assertEquals("SyntaxError", p.umpanBalik[j.umpanBalik].cocokGalat)
                            assertFalse(jp.susunan.containsKey(s.kunci()))
                        }
                        else -> assertEquals(s.kunci(), jp.susunan[s.kunci()], j.id)
                    }
                }
            }
            assertTrue(sampel > 300)
            val st = jp.statistik
            assertEquals(levelId, kelompok * kombinasiIndentasi, (st.susunan + st.sintaksSalah + st.indentasiTidakSah).toLong())
            assertTrue(levelId, st.sintaksSalah > 0)
            jp.susunan.keys.forEach { k ->
                val s = DataUji.susunanDariKunci(p, k)
                assertEquals(k, null, ValidasiIndentasi.barisSalah(s))
                assertFalse(k, s.baris.any { it.blok.sintaksSalah })
            }
        }
    }

    @Test
    fun indentasi_tidak_sah_ditolak_lokal_dengan_umpan_balik_indentasi() {
        val p = DataUji.level("L06").puzzle.single()
        val jp = DataUji.jejak("L06").puzzle.getValue(p.id)
        // Jawaban benar, tetapi baris di dalam if tidak digeser.
        val s = Susunan(p.blok.map { BarisSusunan(it, 0, it.rumpang?.jawaban) })
        val h = cari(s, jp, p)
        assertTrue(h is HasilCari.Ditemukan)
        val jejak = (h as HasilCari.Ditemukan).jejak
        assertEquals(Hasil.GALAT_AWAL, jejak.hasil)
        assertEquals(p.blok.indexOfFirst { it.indent > 0 } + 1, jejak.barisPenyebab)
        val ub = pilih(p, jejak)
        assertEquals("IndentationError", p.umpanBalik[jejak.umpanBalik].cocokGalat)
        assertEquals("confused", ub.ekspresi)
        assertFalse(ub.judul.contains("{baris}"))
    }

    @Test
    fun umpan_balik_dan_ekspresi_semua_susunan() {
        semua.forEach { k ->
            val ub = pilih(k.puzzle, k.jejak)
            assertFalse("$k", ub.judul.contains("{baris}") || ub.isi.contains("{baris}"))
            when (k.jejak.hasil) {
                Hasil.SALAH -> assertEquals("$k", "surprised", ub.ekspresi)
                Hasil.GALAT, Hasil.GALAT_AWAL, Hasil.BATAS_LANGKAH -> assertEquals("$k", "confused", ub.ekspresi)
                Hasil.BENAR -> assertNotNull(ub.ekspresi)
            }
            if (k.jejak.hasil != Hasil.BENAR) assertNotNull("$k kesalahan", ub.kesalahan)
        }
    }

    @Test
    fun peragaan_semua_susunan_selesai_dan_aksi_sesuai_jejak() = runTest {
        semua.forEach { k ->
            val aksi = mutableListOf<String>()
            val panggung = object : PanggungPeragaan {
                override suspend fun setEkspresi(ekspresi: String) = Unit
                override suspend fun bicara(aktif: Boolean) = Unit
                override suspend fun aksi(perintah: String) { aksi += perintah }
            }
            var akhir: KeadaanPeragaan? = null
            val langkah = SusunLangkahPeragaan()(k.jejak, k.puzzle)
            PemutarPeragaan(panggung, DurasiPeragaan()).putar(langkah, k.puzzle.jumlahBaris) { akhir = it }
            assertTrue("$k", akhir!!.selesai)
            assertEquals("$k", k.puzzle.jumlahBaris, akhir!!.statusBaris.size)
            val diharapkan = k.jejak.peristiwa.filter { it.jenis == JenisPeristiwa.PERINTAH }.map { it.nilai }
            if (k.jejak.hasil == Hasil.BATAS_LANGKAH) {
                // Jejak menyimpan 5 putaran, aplikasi memeragakan PUTARAN_TIDAK_BERHENTI (docs/05).
                assertTrue("$k", akhir!!.tidakBerhenti)
                assertEquals("$k", diharapkan.take(aksi.size), aksi)
            } else {
                assertEquals("$k", diharapkan, aksi)
            }
        }
    }

    @Test
    fun papan_lengkap_menunggu_isian_rumpang() {
        val p = DataUji.level("L07").puzzle.single()
        var papan = PapanSusun.kosong(p)
        p.blok.forEach { papan = papan.taruh(it.id) }
        assertFalse(papan.lengkap)
        val rumpang = p.blok.first { it.rumpang != null }
        papan = papan.pilihToken(rumpang.id, rumpang.rumpang!!.jawaban)
        p.blok.forEachIndexed { i, b -> repeat(b.indent) { papan = papan.geser(i, +1) } }
        assertTrue(papan.lengkap)
        val h = cari(papan.susunan()!!, DataUji.jejak("L07").puzzle.getValue(p.id), p)
        assertTrue(h is HasilCari.Ditemukan && h.jejak.hasil == Hasil.BENAR)
        // Geser dibatasi indentMaksimal dan tidak berlaku untuk baris kosong.
        assertTrue(papan.geser(1, +1).geser(1, +1).indent[1] <= p.indentMaksimal)
        assertEquals(0, papan.keluarkan(1).indent[1])
    }

    /** Kelompok urutan blok + isian unik (tanpa indentasi), seperti `kelompok` di precompute.py. */
    private fun kelompokSusunan(p: Puzzle, terima: (List<BarisSusunan>) -> Unit) {
        val lihat = HashSet<String>()
        fun pilihBlok(urut: List<BarisSusunan>, dipakai: Set<String>) {
            if (urut.size == p.jumlahBaris) {
                if (lihat.add(Susunan(urut).kunci())) terima(urut)
                return
            }
            for (b in p.semuaBlok) {
                if (b.id in dipakai) continue
                val token = b.rumpang?.takeIf { PapanSusun.RUMPANG in b.kode }?.pilihan ?: listOf(null)
                for (t in token) pilihBlok(urut + BarisSusunan(b, 0, t), dipakai + b.id)
            }
        }
        pilihBlok(emptyList(), emptySet())
    }

    private fun semuaIndentasi(p: Puzzle, urut: List<BarisSusunan>, terima: (Susunan) -> Unit) {
        fun indent(baris: List<BarisSusunan>, i: Int) {
            if (i == p.jumlahBaris) { terima(Susunan(baris)); return }
            for (ind in 0..p.indentMaksimal) indent(baris.toMutableList().also { it[i] = it[i].copy(indent = ind) }, i + 1)
        }
        indent(urut, 0)
    }

    private companion object {
        val LEVEL_SAMPEL = setOf("L20")
    }

    /** Menelusuri semua susunan seperti `susunan_semua` di precompute.py (kunci unik). */
    private fun semuaSusunan(p: Puzzle, terima: (Susunan) -> Unit) {
        val blok = p.semuaBlok
        val n = p.jumlahBaris
        val lihat = HashSet<String>()
        fun indent(urut: List<BarisSusunan>, i: Int) {
            if (i == n) {
                val s = Susunan(urut)
                if (lihat.add(s.kunci())) terima(s)
                return
            }
            for (ind in 0..p.indentMaksimal) {
                indent(urut.toMutableList().also { it[i] = it[i].copy(indent = ind) }, i + 1)
            }
        }
        fun pilihBlok(urut: List<BarisSusunan>, dipakai: Set<String>) {
            if (urut.size == n) { indent(urut, 0); return }
            for (b in blok) {
                if (b.id in dipakai) continue
                val token = b.rumpang?.takeIf { PapanSusun.RUMPANG in b.kode }?.pilihan ?: listOf(null)
                for (t in token) pilihBlok(urut + BarisSusunan(b, 0, t), dipakai + b.id)
            }
        }
        pilihBlok(emptyList(), emptySet())
    }
}
