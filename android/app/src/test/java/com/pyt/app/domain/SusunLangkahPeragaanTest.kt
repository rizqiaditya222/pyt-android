package com.pyt.app.domain

import com.pyt.app.domain.model.Hasil
import com.pyt.app.domain.model.Jejak
import com.pyt.app.domain.model.JenisPeristiwa
import com.pyt.app.domain.model.Langkah
import com.pyt.app.domain.model.Peristiwa
import com.pyt.app.domain.model.StatusBaris
import com.pyt.app.domain.usecase.SusunLangkahPeragaan
import com.pyt.app.domain.usecase.reprKeTeks
import com.pyt.app.fixture.DataUji
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Langkah peragaan untuk ke-18 susunan, ditulis tangan dari docs/05 §Contoh lengkap L01
 * dan isi L02.jejak.json. Notasi:
 * S n = Sorot, N n nama=teks = Nilai, B n teks = Bicara, X n galat = Berhenti,
 * A ekspresi|ucapan|tanda = Akhir.
 */
class SusunLangkahPeragaanTest {

    private val susun = SusunLangkahPeragaan()

    private val l01 = mapOf(
        "b1:0|b2:0" to "S1, N1 nama=Pyt, S2, B2 Pyt, A excited|Namaku Pyt!|-",
        "b1:0|d1:0" to "S1, N1 nama=Pyt, S2, B2 nama, A surprised|nama? Itu bukan namaku!|2 PENYEBAB",
        "b2:0|b1:0" to "S1, X1 NameError, A confused|Hmm… nama itu apa?|1 BERHENTI",
        "b2:0|d1:0" to "S1, X1 NameError, A confused|Hmm… nama itu apa?|1 BERHENTI",
        "d1:0|b1:0" to "S1, B1 nama, S2, N2 nama=Pyt, A surprised|nama? Itu bukan namaku!|1 PENYEBAB",
        "d1:0|b2:0" to "S1, B1 nama, S2, X2 NameError, A confused|Hmm… nama itu apa?|2 BERHENTI",
    )

    private val l02Jejak = mapOf(
        "j1" to "S1, N1 suara=cicit, S2, B2 cicit, S3, N3 suara=raung, S4, B4 raung, A roar|RAUNG!|-",
        "j2" to "S1, N1 suara=cicit, S2, B2 cicit, S3, B3 cicit, S4, N4 suara=raung, A surprised|Cicit… cicit?|3 PENYEBAB",
        "j3" to "S1, N1 suara=cicit, S2, N2 suara=raung, S3, B3 raung, S4, B4 raung, A surprised|Raung… raung?|3 PENYEBAB",
        "j4" to "S1, X1 NameError, A confused|Suara apa?|1 BERHENTI",
        "j5" to "S1, N1 suara=raung, S2, N2 suara=cicit, S3, B3 cicit, S4, B4 cicit, A surprised|Cicit… cicit?|4 PENYEBAB",
        "j6" to "S1, N1 suara=raung, S2, B2 raung, S3, N3 suara=cicit, S4, B4 cicit, A surprised|Raung… lalu cicit?|2 PENYEBAB",
        "j7" to "S1, N1 suara=raung, S2, B2 raung, S3, B3 raung, S4, N4 suara=cicit, A surprised|Raung… raung?|2 PENYEBAB",
    )

    private val l02 = mapOf(
        "b1:0|b2:0|b3:0|b2:0" to "j1",
        "b1:0|b2:0|b2:0|b3:0" to "j2",
        "b1:0|b3:0|b2:0|b2:0" to "j3",
        "b2:0|b1:0|b3:0|b2:0" to "j4",
        "b2:0|b1:0|b2:0|b3:0" to "j4",
        "b2:0|b3:0|b1:0|b2:0" to "j4",
        "b2:0|b3:0|b2:0|b1:0" to "j4",
        "b2:0|b2:0|b1:0|b3:0" to "j4",
        "b2:0|b2:0|b3:0|b1:0" to "j4",
        "b3:0|b1:0|b2:0|b2:0" to "j5",
        "b3:0|b2:0|b1:0|b2:0" to "j6",
        "b3:0|b2:0|b2:0|b1:0" to "j7",
    ).mapValues { l02Jejak.getValue(it.value) }

    @Test
    fun langkah_ke_18_susunan_sesuai_harapan() {
        val harapan = l01 + l02
        val kasus = DataUji.semuaSusunan()
        assertEquals(harapan.keys, kasus.map { it.kunci }.toSet())
        kasus.forEach { k ->
            assertEquals("$k", harapan.getValue(k.kunci), tulis(susun(k.jejak, k.puzzle)))
        }
    }

    @Test
    fun repr_python_diubah_menjadi_teks_tampilan() {
        assertEquals("Pyt", reprKeTeks("'Pyt'"))
        assertEquals("Pyt", reprKeTeks("\"Pyt\""))
        assertEquals("it's", reprKeTeks("\"it's\""))
        assertEquals("a'b", reprKeTeks("'a\\'b'"))
        assertEquals("a\\b", reprKeTeks("'a\\\\b'"))
        assertEquals("3", reprKeTeks("3"))
        assertEquals("True", reprKeTeks("True"))
    }

    @Test
    fun galat_sebelum_berjalan_tidak_memutar_baris() {
        val jejak = jejakSintetis(
            Hasil.GALAT_AWAL,
            listOf(Peristiwa(JenisPeristiwa.GALAT_AWAL, 2, "SyntaxError")),
            barisPenyebab = 2,
        )
        val langkah = susun(jejak, DataUji.level("L01").puzzle.single())
        assertEquals("T2 SyntaxError, A confused|Hmm… nama itu apa?|2 BERHENTI", tulis(langkah))
    }

    @Test
    fun tidak_berhenti_hanya_memutar_putaran_awal() {
        // while True: (baris 1) / pyt.jalan() (baris 2), berulang sampai batas langkah.
        val putaran = (1..50).flatMap {
            listOf(
                Peristiwa(JenisPeristiwa.BARIS, 1, null),
                Peristiwa(JenisPeristiwa.BARIS, 2, null),
                Peristiwa(JenisPeristiwa.PERINTAH, 2, "jalan"),
            )
        }
        val jejak = jejakSintetis(Hasil.BATAS_LANGKAH, putaran + Peristiwa(JenisPeristiwa.BATAS_LANGKAH, 2, null))
        val langkah = susun(jejak, DataUji.level("L01").puzzle.single())
        val putaranAwal = "S1, S2, P2 jalan"
        assertEquals(
            List(SusunLangkahPeragaan.PUTARAN_TIDAK_BERHENTI) { putaranAwal }.joinToString(", ") +
                ", TidakBerhenti, A confused|Hmm… nama itu apa?|-",
            tulis(langkah),
        )
    }

    private fun jejakSintetis(hasil: Hasil, peristiwa: List<Peristiwa>, barisPenyebab: Int? = null) = Jejak(
        id = "x",
        hasil = hasil,
        peristiwa = peristiwa,
        keluaran = emptyList(),
        galat = null,
        barisGalat = barisPenyebab,
        barisPenyebab = barisPenyebab,
        umpanBalik = 2, // L01: ekspresi confused
    )

    private fun tulis(langkah: List<Langkah>) = langkah.joinToString(", ") {
        when (it) {
            is Langkah.Sorot -> "S${it.baris}"
            is Langkah.Nilai -> "N${it.baris} ${it.nama}=${it.teks}"
            is Langkah.Bicara -> "B${it.baris} ${it.teks}"
            is Langkah.Aksi -> "P${it.baris} ${it.perintah}"
            is Langkah.Berhenti -> "X${it.baris} ${it.galat}"
            is Langkah.DitolakSebelumJalan -> "T${it.baris} ${it.galat}"
            Langkah.TidakBerhenti -> "TidakBerhenti"
            is Langkah.Akhir -> "A ${it.ekspresi}|${it.ucapan}|" +
                (it.tanda?.let { t -> "${t.baris} ${t.status.name}" } ?: "-")
        }
    }

    @Suppress("unused")
    private val statusDipakai = listOf(StatusBaris.PENYEBAB, StatusBaris.BERHENTI)
}
