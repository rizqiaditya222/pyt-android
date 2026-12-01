package com.pyt.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Token warna Pyt. Sumber: docs/03 §Token warna, ditambah nilai dari design/html.
 * Layar tidak boleh menulis hex sendiri, selalu lewat objek ini.
 */
object PytWarna {
    // docs/03
    val teks = Color(0xFF10233A)
    val teksNarasi = Color(0xFF1B3550)
    val teksSekunder = Color(0xFF3E5A78)
    val teksRedup = Color(0xFF5E7389)
    val primer = Color(0xFF2F6DB8)
    val primerBayangan = Color(0xFF1F4F8A)
    val latarLangit = Color(0xFFDCEFFA)
    val langitAtas = Color(0xFFB9E1FA)
    val langitBawah = Color(0xFFDDF1FD)
    val permukaan = Color(0xFFFFFFFF)
    val permukaanKode = Color(0xFFF2F7FC)
    val kepalaJendela = Color(0xFFA9CDEF)
    val garisLembut = Color(0xFFC9DCEA)
    val kuning = Color(0xFFF2B530)
    val kuningBayangan = Color(0xFFC48A12)
    val kuningLembut = Color(0xFFFFF1C9)
    val kuningLembutBayangan = Color(0xFFE8C66B)
    val biruBlok = Color(0xFFE3F1FB)
    val biruBlokBayangan = Color(0xFFBCD8EC)
    val kodeKeyword = Color(0xFF2F78C8)
    val kodeString = Color(0xFFB85A0C)
    val sukses = Color(0xFF2E7D4F)
    val suksesTua = Color(0xFF1E5C38)
    val galat = Color(0xFFC0392B)
    val galatLatar = Color(0xFFFDECE9)
    val galatJudul = Color(0xFF8C3413)
    val galatTeks = Color(0xFF8E1F14)

    // Tambahan dari design/html
    /** Latar area di bawah panggung level (Main, Peragaan, Benar, Salah, Galat). */
    val latarBawahLevel = Color(0xFFE3F2FD)
    /** Latar kartu lembut: area baris susunan, "Perintah baru", petunjuk 1. */
    val permukaanLembut = Color(0xFFF2F7FB)
    /** Latar kartu statistik dan bab di Ringkasan dan Peta. */
    val permukaanBiruMuda = Color(0xFFEAF4FB)
    /** Garis putus-putus slot "baris kosong". */
    val garisSlot = Color(0xFF9DBBD3)
    /** Latar isian teks di MasukEmail. */
    val isianLatar = Color(0xFFF2F8FD)
    /** Garis isian teks di MasukEmail. */
    val isianGaris = Color(0xFF9CC6E3)
    /** Latar layar masuk (PilihMasuk, MasukEmail) dan awan dekorasinya. */
    val latarMasuk = Color(0xFFDCEBF4)
    val awanMasuk = Color(0xFFEEF5FA)
    /** Sorotan kuning: garis baris "berjalan", progres petunjuk, garis tombol buka petunjuk. */
    val kuningSorot = Color(0xFFE0A82E)
    /** Teks pada latar kuning: label "berjalan", label petunjuk 2, teks bab Ringkasan. */
    val kuningTeks = Color(0xFF7A4F00)
    /** Latar kartu kuning pucat: petunjuk terbuka, kartu bab Ringkasan, pil telur. */
    val kuningPucat = Color(0xFFFFF6DE)
    /** Chip nilai variabel dan keluaran. Teksnya [suksesTua]. */
    val chipNilai = Color(0xFFDDF3E4)
    /** Latar ikon tanda seru di lembar Salah/Galat. */
    val galatIkonLatar = Color(0xFFF9E2D9)
    /** Dua titik berwarna di strip kepala jendela kode (titik ketiga putih). */
    val titikJendela1 = Color(0xFFF8B98B)
    val titikJendela2 = Color(0xFFF6D77E)
    /** Node level aktif di peta (gradien atas ke bawah) dan angkanya. */
    val nodeAktifAtas = Color(0xFFFFE27E)
    val nodeAktifBawah = Color(0xFFF5B52E)
    val nodeAktifBayangan = Color(0xFFD0861A)
    val nodeAktifTeks = Color(0xFFC4561A)
    /** Node level terkunci di peta. */
    val nodeTerkunciAtas = Color(0xFFF6F8FB)
    val nodeTerkunciBawah = Color(0xFFD6DDE7)
    val nodeTerkunciBayangan = Color(0xFFA8B4C4)
    val nodeTerkunciTeks = Color(0xFF4A5B73)
    /** Telur bab (pil telur di Peta dan Ringkasan). */
    val telurLatar = Color(0xFFF9D2E2)
    val telurBintik = Color(0xFFF08DB2)
    val telurBayangan = Color(0xFFEBCB7A)

    // M2: dari design/html per layar
    /** Loading. */
    val loadingLatar = Color(0xFFEAF6FD)
    val loadingProgres = Color(0xFF9CD0F5)
    val loadingTeks = Color(0xFF4A6580)
    /** Teks tombol lembut "Petunjuk" di lembar Salah/Galat. */
    val kuningTeksTua = Color(0xFF5C3D00)
    /** Kartu petunjuk terbaru (bayangan) dan trek progres bab di Ringkasan. */
    val kuningPucatBayangan = Color(0xFFF0D58C)
    val kuningTrek = Color(0xFFF0E0B4)
    /** Trek progres netral (pil petunjuk belum dibuka, progres peta). */
    val trekNetral = Color(0xFFDCE7EF)
    /** Ikon tanda seru di lembar Salah/Galat. */
    val galatIkon = Color(0xFFB5451B)
    /** Teks baris redup (belum dijalankan) di jendela kode. */
    val teksBarisRedup = Color(0xFF8DA1B4)
    /** Isi lembar Benar (teks di atas hijau). */
    val suksesTeksLembut = Color(0xFFE6F6EC)
    /** Chip perintah print di kartu Misi. */
    val misiPrintLatar = Color(0xFFE2F5E6)
    val misiPrintBayangan = Color(0xFFB5DDBF)
    /** Chip konsep di Ringkasan. */
    val konsepLatar = Color(0xFFF1E6FA)
    val konsepTeks = Color(0xFF8A3FB5)
    /** Bayangan kartu Ringkasan. */
    val ringkasanBayangan = Color(0xFFB9D7EC)
    /** Lapisan gelap di belakang lembar petunjuk (#10233A 50%). */
    val tirai = Color(0x8010233A)
    /** Latar panggung saat petunjuk terbuka (tanpa Pyt). */
    val langitRedup = Color(0xFFC9E8FA)
    /** Bayangan lembut kartu mengambang (rgba 31,79,138). */
    val bayanganLembut = Color(0x1F1F4F8A)

    /** Latar adegan cerita bila gambar belum termuat. */
    val ceritaMalam = Color(0xFF22407A)
    val ceritaBadai = Color(0xFF1A2A5C)
    val ceritaPagi = Color(0xFF7BC0F2)

    /** Panggung level (SVG di Main.dc.html), pengganti sementara artboard Rive `level1`. */
    val panggungBukit = Color(0xFFA8D3A2)
    val panggungBukitMuda = Color(0xFFB6DBAE)
    val panggungTanah = Color(0xFFCDE79F)
    val panggungTanahTepi = Color(0xFFBCDF8C)
    val panggungRumput = Color(0xFFA9CF7A)
    val sarangLuar = Color(0xFFB98552)
    val sarangDalam = Color(0xFFD7AE84)
    val sarangRanting = Color(0xFFA9764A)
    val awan = Color(0xEBFFFFFF)

    /** Warna langit di tepi atas artboard Rive `level1&2` (diukur di perangkat 2026-12-02), pengisi ruang di atasnya. */
    val langitLevel1 = Color(0xFFA2D8FF)

    /** Peta: latar, zona bab (gradien atas ke bawah), dan warna lencana bab. */
    val latarPeta = Color(0xFFBDE5FB)
    val zonaBab1 = listOf(Color(0xFFBDE5FB), Color(0xFFE4F5FD))
    val zonaBab2 = listOf(Color(0xFFE2F4E6), Color(0xFFCBEBC6))
    val zonaBab3 = listOf(Color(0xFFBFE7F8), Color(0xFF9DD6F2))
    val zonaBab4 = listOf(Color(0xFFDDEFFC), Color(0xFFEEF6FD))
    val lencanaBab = listOf(Color(0xFF2F6DB8), Color(0xFFC4487A), Color(0xFF1F7A80), Color(0xFF6A55B0))
    val nodeTerkunciIkon = Color(0xFF5E7389)
}
