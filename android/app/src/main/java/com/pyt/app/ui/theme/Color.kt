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
}
