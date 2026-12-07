package com.pyt.app.domain.log

/**
 * Pencatat log aktivitas untuk uji pengguna (Prompt-Log-Aktivitas-Pyt.md). Semua panggilan tidak memblokir dan
 * tidak pernah melempar galat: kegagalan mencatat tidak boleh mengganggu alur belajar.
 *
 * [data] hanya boleh berisi nilai String, angka, Boolean, null, List, atau Map, dan tidak boleh memuat data pribadi.
 */
interface PencatatLog {
    fun catat(jenis: String, data: Map<String, Any?> = emptyMap())

    /** Layar yang sedang tampil, dari satu titik navigasi. [kembali] = tombol kembali, bukan maju atau pindah tab. */
    fun layarBerubah(layar: String, kembali: Boolean = false)

    /** Nama layar yang sedang tampil (untuk kejadian yang perlu menyebut layar). */
    val layarSaatIni: String get() = "belum_ada"

    /** Akhiri sesi log sekarang (mis. keluar akun). Sesi baru dimulai otomatis oleh kejadian berikutnya. */
    fun akhiriSesi(alasan: String) = Unit

    /** Pencatat kosong untuk test dan nilai bawaan. */
    object Kosong : PencatatLog {
        override fun catat(jenis: String, data: Map<String, Any?>) = Unit
        override fun layarBerubah(layar: String, kembali: Boolean) = Unit
    }
}

/** Nama kejadian (kamus §1.3). Skema dibekukan: menambah nama berarti menaikkan [LogKonstanta.VERSI_SKEMA] dan kamus server. */
object JenisLog {
    // Kelompok A
    const val APP_DIBUKA = "app_dibuka"
    const val APP_KE_LATAR = "app_ke_latar"
    const val APP_KEMBALI = "app_kembali"
    const val CRASH_TERDETEKSI = "crash_terdeteksi"
    const val SESI_MULAI = "sesi_mulai"
    const val SESI_SELESAI = "sesi_selesai"
    const val HEARTBEAT = "heartbeat"
    const val LAYAR_DIBUKA = "layar_dibuka"
    const val LAYAR_DITUTUP = "layar_ditutup"
    const val NOTIFIKASI_DITERIMA = "notifikasi_diterima"
    const val NOTIFIKASI_DIBUKA = "notifikasi_dibuka"
    const val LEVEL_MULAI = "level_mulai"
    const val LEVEL_SELESAI = "level_selesai"
    const val JAWAB_SOAL = "jawab_soal"
    const val JALANKAN_MISI = "jalankan_misi"
    const val PERAGAAN_SELESAI = "peragaan_selesai"
    const val BUKA_PETUNJUK = "buka_petunjuk"
    const val BLOK_DISERET_MULAI = "blok_diseret_mulai"
    const val BLOK_DIJATUHKAN = "blok_dijatuhkan"
    const val BLOK_DIHAPUS = "blok_dihapus"
    const val SUSUNAN_DIRESET = "susunan_direset"
    const val GALAT_APLIKASI = "galat_aplikasi"
    const val ANTREAN_STATUS = "antrean_status"

    // Kelompok B
    const val KETUK_SIA_SIA = "ketuk_sia_sia"
    const val KETUK_BERUNTUN = "ketuk_beruntun"
    const val KEMBALI_CEPAT = "kembali_cepat"
    const val DROP_MELESET = "drop_meleset"
    const val JAWAB_DIGANTI = "jawab_diganti"
    const val TOMBOL_NONAKTIF_DIKETUK = "tombol_nonaktif_diketuk"
    const val WAKTU_KE_AKSI_PERTAMA = "waktu_ke_aksi_pertama"
    const val TIDAK_AKTIF = "tidak_aktif"
    const val SOAL_DITINGGALKAN = "soal_ditinggalkan"
    const val PERAGAAN_DILEWATI = "peragaan_dilewati"
    const val BUKA_FITUR = "buka_fitur"
    const val PENGATURAN_DIUBAH = "pengaturan_diubah"
    const val LENCANA_DIPEROLEH = "lencana_diperoleh"

    // Kelompok C
    const val KONTEKS_PERANGKAT = "konteks_perangkat"
    const val XP_DITERIMA = "xp_diterima"
    const val STREAK_BERUBAH = "streak_berubah"
    const val PERINGKAT_DILIHAT = "peringkat_dilihat"
    const val KARTU_KAMUS_DIBUKA = "kartu_kamus_dibuka"
    const val EKSPRESI_PYT_DITAMPILKAN = "ekspresi_pyt_ditampilkan"
    const val UMPAN_BALIK_PENGGUNA = "umpan_balik_pengguna"
}

/**
 * Semua ambang dan konstanta log di satu tempat (Prompt-Log §1.3: ambang hanyalah usulan awal, sesuaikan setelah
 * uji coba kering). Mengubah [VERSI_SKEMA] hanya bila bentuk kejadian berubah.
 */
object LogKonstanta {
    /** Versi skema log. Harus sama dengan `VERSI_SKEMA` di backend (src/aturan/logAktivitas.js). */
    const val VERSI_SKEMA = 1

    /** Tertunda sebanyak ini memicu pengiriman; batas tiap permintaan sama dengan `MAKS_BATCH` backend. */
    const val PICU_KIRIM = 20
    const val MAKS_BATCH = 100

    /** Batas antrean luring di perangkat. Lewat batas, kejadian terlama dibuang (hanya bila luring berhari-hari). */
    const val MAKS_ANTREAN = 20_000
    const val JUMLAH_DIBUANG = 2_000

    /** Detak tiap sekian ms selama aplikasi di depan, untuk memulihkan durasi sesi yang berakhir tanpa `sesi_selesai`. */
    const val INTERVAL_HEARTBEAT_MS = 30_000L

    /** Di latar lebih lama dari ini: sesi berakhir (`tidak_aktif`) dan kembali ke aplikasi memulai sesi baru. */
    const val BATAS_IDLE_SESI_MS = 5 * 60_000L

    /** `ketuk_beruntun`: sekian ketukan atau lebih di area yang sama dalam jendela waktu ini. */
    const val KETUK_BERUNTUN_JUMLAH = 3
    const val KETUK_BERUNTUN_JENDELA_MS = 1_000L

    /** Dua ketukan dianggap di area yang sama bila jaraknya (dp) tidak lebih dari ini. */
    const val KETUK_BERUNTUN_RADIUS_DP = 48f

    /** Ketukan menjauh lebih dari ini (dp) dari titik sentuh = gulir atau seret, bukan ketukan. */
    const val KETUK_BATAS_GESER_DP = 10f

    /** `kembali_cepat`: tombol kembali ditekan kurang dari ini setelah masuk layar. */
    const val KEMBALI_CEPAT_MS = 2_000L

    /** `tidak_aktif`: layar terbuka lebih lama dari ini tanpa interaksi. */
    const val TIDAK_AKTIF_MS = 30_000L

    /** Batas panjang pesan galat pendek yang dicatat. */
    const val PANJANG_PESAN_MAKS = 80
}

/**
 * Mencatat perolehan dari hasil resmi server: `xp_diterima`, `streak_berubah` (nilai terbaru, bandingkan antarkejadian),
 * dan satu `lencana_diperoleh` per lencana baru. [sumber] = level, review, tantangan.
 */
fun PencatatLog.catatPerolehan(sumber: String, xp: Int?, streak: Int?, kodeLencana: List<String>) {
    if (xp != null && xp > 0) catat(JenisLog.XP_DITERIMA, mapOf("jumlah" to xp, "sumber" to sumber))
    if (streak != null) catat(JenisLog.STREAK_BERUBAH, mapOf("jumlah" to streak, "nilai_baru" to streak))
    kodeLencana.forEach { catat(JenisLog.LENCANA_DIPEROLEH, mapOf("id_lencana" to it)) }
}
