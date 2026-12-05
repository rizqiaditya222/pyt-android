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

    // ---- Soal latihan (design/screens/v2, M8) ----

    /** Bilah segmen level (K27): segmen soal aktif kuning, soal salah merah, sisanya putih tembus. */
    val segmenAktif = Color(0xFFFFC83D)
    val segmenSalah = Color(0xFFE5484D)
    val segmenKosong = Color(0xCCFFFFFF)
    val segmenPembuka = Color(0xFFB9D6F2)
    val bintangMisi = Color(0xFFE39A12)

    /** Label jenis soal: latar dan teks. */
    val jenisBiruLatar = Color(0xFFE3F0FC)
    val jenisBiruTeks = Color(0xFF1F4F8F)
    val jenisUnguLatar = Color(0xFFECE6FF)
    val jenisUnguTeks = Color(0xFF4E33B8)
    val jenisOranyeLatar = Color(0xFFFFE9D2)
    val jenisOranyeTeks = Color(0xFF8A3A05)
    val jenisHijauLatar = Color(0xFFDDF3D3)
    val jenisHijauTeks = Color(0xFF2E6B1F)

    /** Kartu pilihan: netral, dipilih, benar, salah, dan sudah dipakai (isi rumpang). */
    val pilihanGaris = Color(0xFFE3EBF3)
    val pilihanDipilihLatar = Color(0xFFE3F0FC)
    val pilihanBenarLatar = Color(0xFFEEF9E9)
    val pilihanBenarGaris = Color(0xFF4E9A3A)
    val pilihanBenarTeks = Color(0xFF24521A)
    val pilihanSalahLatar = Color(0xFFFFF1EF)
    val pilihanSalahGaris = Color(0xFFE5484D)
    val pilihanSalahTeks = Color(0xFFB42318)
    val pilihanSalahIkonLatar = Color(0xFFFDDCD8)
    val pilihanPakaiLatar = Color(0xFFF1F5F9)
    val pilihanPakaiGaris = Color(0xFFC5D2DF)
    val pilihanPakaiTeks = Color(0xFF9AA8BA)

    /** Pernyataan benar/salah dan kotak kode soal. */
    val pernyataanGaris = Color(0xFFCFE2F5)
    val nomorBarisSoal = Color(0xFF8494AA)

    /** Tabel lacak variabel. */
    val tabelKepala = Color(0xFFF1F5F9)
    val tabelGaris = Color(0xFFEEF3F8)

    /** Kotak target keluaran susun blok. */
    val targetLatar = Color(0xFF13213A)
    val targetLabel = Color(0xFF8FB3DB)

    /** Lembar umpan balik latihan (SalahLatihan.dc.html, CariBug.dc.html). */
    val lembarBenarLatar = Color(0xFFDDF3D3)
    val lembarBenarJudul = Color(0xFF1E4D14)
    val lembarBenarTombol = Color(0xFF4E9A3A)
    val lembarBenarTombolBayangan = Color(0xFF2F6B22)
    val lembarSalahLatar = Color(0xFFFDE8E5)
    val lembarSalahJudul = Color(0xFF8E1B12)
    val lembarSalahTeks = Color(0xFF7A1A10)
    val lembarSalahTombolBayangan = Color(0xFFA8261C)

    /** Pembuka level dan layar soal ulang. */
    val kotakIsiLevel = Color(0xFFF4F8FC)
    val chipPerintahBaruLatar = Color(0xFFFFF2D6)
    val chipPerintahBaruTeks = Color(0xFF7A3305)
    val balonBayangan = Color(0xFFA3C8E8)
    val ulangLangit = listOf(Color(0xFFA9D8F8), Color(0xFFD3ECFC), Color(0xFFEEF8FE))
    val ulangLencana = Color(0xFFFF9F43)
    val tombolKuning = Color(0xFFF8C846)
    val tombolKuningBayangan = Color(0xFFDE8F1E)

    /** Kotak statistik Sesi Selesai (SesiSelesai.dc.html). */
    val statXp = Color(0xFFF8C846)
    val statXpJudul = Color(0xFF8A3A05)
    val statXpNilai = Color(0xFFB5520B)
    val statAkurasi = Color(0xFF7FC26B)
    val statAkurasiJudul = Color(0xFF173F0E)
    val statAkurasiNilai = Color(0xFF2E6B1F)
    val statWaktu = Color(0xFF7FB8EE)
    val statWaktuJudul = Color(0xFF0F3566)
    val statWaktuNilai = Color(0xFF1F4F8F)

    // M11 gamifikasi (Main, Statistik, Lencana, Pengaturan, Onboarding, SesiSelesai .dc.html)
    val teksAbu = Color(0xFF4F5F78)
    val streakTeks = Color(0xFFC65A00)
    val kartuLevelLingkaran = Color(0xFF3F7CCB)
    val kartuLevelLabel = Color(0xFFCFE2F7)
    val kartuLevelTitikKosong = Color(0xFF5C8FD3)
    val tombolPutihBayangan = Color(0xFFB6D2EE)
    val fiturReviewLatar = Color(0xFFFFE9D2)
    val fiturReviewBayangan = Color(0xFFF2B98A)
    val fiturReviewLencana = Color(0xFFFF7A1A)
    val fiturReviewTeks = Color(0xFF8A4A12)
    val fiturTantanganLatar = Color(0xFFECE6FF)
    val fiturTantanganBayangan = Color(0xFFC1B2F5)
    val fiturTantanganLencana = Color(0xFF7A5CF0)
    val fiturTantanganTeks = Color(0xFF4A3699)
    val fiturKamusLatar = Color(0xFFDDEEFF)
    val fiturKamusBayangan = Color(0xFFA8CBEF)
    val fiturKamusTeks = Color(0xFF124F8C)
    val fiturLencanaLatar = Color(0xFFFFF3CC)
    val fiturLencanaTeks = Color(0xFF7A5600)
    val grafikBayangan = Color(0xFF5B9BDA)
    val penguasaanRendah = Color(0xFFFF9F43)
    val penguasaanRendahBayangan = Color(0xFFE07A1C)
    val lencanaHampir = Color(0xFFF0A21C)
    val keluarGaris = Color(0xFFF3C6C2)
    val pengingatTeks = Color(0xFF7A4A12)
    val streakHariIni = Color(0xFFE8740C)
    val lencanaBaruTeks = Color(0xFF2E6B1F)

    // M12/M13 (Review.dc.html, Tantangan.dc.html, Kamus.dc.html, KartuKamus.dc.html, Peringkat.dc.html).
    val kekuatanKuat = Color(0xFF7FC26B)
    val kekuatanSedang = Color(0xFF2E6AB8)
    val kekuatanLemah = Color(0xFFF0A21C)
    val trekKekuatan = Color(0xFFE3EBF3)
    val tantangan = Color(0xFF5B3FD6)
    val tantanganBayangan = Color(0xFF3B2699)
    val tantanganTrek = Color(0xFF7B63E4)
    val tantanganTeksLembut = Color(0xFFDCD4FF)
    val tantanganBarisAktif = Color(0xFFF4F1FF)
    val tantanganHariKosong = Color(0xFFE7E2FF)
    val kartuTerkunci = Color(0xFFE9EFF5)
    val kartuKamusTeks = Color(0xFF6B3304)
    val kartuKamusJudul = Color(0xFF5A2503)
    val cabangSalahLatar = Color(0xFFFDE4E1)
    val zonaNaik = Color(0xFF0F7A3B)
    val peringkatKamuLatar = Color(0xFFDCEBFA)
    /** Lingkaran avatar peserta peringkat, bergiliran (latar, huruf). */
    val avatarPeringkat = listOf(
        Color(0xFFC9BDFB) to Color(0xFF2C1A80),
        Color(0xFFFFC9A8) to Color(0xFF7A2A07),
        Color(0xFFB6E3A1) to Color(0xFF1E4D14),
        Color(0xFFDCEBFA) to Color(0xFF1F4F8F),
        Color(0xFFFFF2D6) to Color(0xFF8A3A05),
        Color(0xFFE8E3FF) to Color(0xFF2C1A80),
    )
}
