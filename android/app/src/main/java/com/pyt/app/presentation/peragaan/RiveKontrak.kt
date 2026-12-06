package com.pyt.app.presentation.peragaan

import com.pyt.app.R

/**
 * Satu-satunya tempat nama berkas, artboard, state machine, input, View Model, dan properti Rive (CLAUDE.md).
 * Semua nilai dari RiveInspector (docs/04 §Nama final, revisi 2026-12-02). Tidak ada event di kedua berkas.
 * Nama dipakai apa adanya dari berkas, termasuk spasi dan huruf besar yang tidak seragam.
 */
object RiveKontrak {

    object Berkas {
        val STORY = R.raw.story
        val PYT = R.raw.pyt
    }

    /** Semua artboard memakai nama state machine yang sama. */
    const val STATE_MACHINE = "State Machine 1"

    object Artboard {
        // story.riv (juga berisi head, full, cloud; aplikasi memakai versi pyt.riv untuk ketiganya)
        const val PROLOG1 = "prolog1"
        const val PROLOG2 = "prolog2"
        val BAB = listOf("chapter1", "chapter2", "chapter3", "chapter4")

        // pyt.riv
        const val KEPALA = "head"
        const val UTUH = "full"
        /** Dipakai dari story.riv. `hatch` di pyt.riv tampil kosong (docs/04). */
        const val MENETAS = "hatch"
        const val SELESAI = "finish"
        /** Aset animasi P1 (docs/04 §Artboard aset animasi). */
        const val PYT_IDLE = "anim_pyt_idle"
        const val PYT_RAYAKAN = "anim_pyt_rayakan"
        const val FX_KONFETI = "anim_fx_confetti"
        const val FX_PETI = "anim_fx_peti"
        const val AWAN = "cloud"
        /**
         * Layar masuk, daftar, dan lupa sandi: langit, awan, dan Pyt (`full`) besar. View Model `Dragon`, termasuk
         * [ViewModel.LIHAT_X], [ViewModel.LIHAT_Y], dan [ViewModel.PEJAM] (2026-12-05).
         */
        const val MASUK = "login screen"
        /** Layar Beri Makan (2026-12-05): Pyt `full` di padang rumput, apel yang bisa diseret. View Model `Dragon`. */
        const val BERI_MAKAN = "feed pyt"
        /**
         * Pyt dan keluarganya (Mira, Kai, Rin) untuk kepala Beranda, View Model `Achievement`
         * ([ViewModel.TERKUMPUL]). Setiap naga melompat bila diketuk (listener di state machine).
         */
        const val KELUARGA = "achievement family"
        /**
         * Ikon vektor beranimasi (2026-12-06, dibuat ulang dari gambar `icons`): api untuk streak (animasi `nyala`)
         * dan petir untuk XP (animasi `kilat`), 200 x 200, latar transparan, berulang di state machine bawaan.
         */
        const val IKON_API = "ikon api"
        const val IKON_PETIR = "ikon petir"
        /** Apel (2026-12-07, dari acuan `Game Power Icons`), 200 x 200, animasi `goyang` berulang: bergoyang dan berkilau. */
        const val IKON_APEL = "ikon apel"

        /**
         * Medali lencana (235 x 235, latar transparan, animasi `kedip` berulang: kilatan putih sekilas dan tiga
         * bintang berkedip). Gambar medali dibuat pemilik proyek 2026-12-06; urutan artboard tidak sama dengan
         * urutan lencana, jadi pemetaannya per kode lencana backend.
         */
        val MEDALI = mapOf(
            "baru_menetas" to "medal1",
            "bab1" to "medal1 2",
            "bab2" to "medal1 3",
            "tanpa_cela" to "medal1 4",
            "bab3" to "medal1 5",
            "bab4" to "medal1 6",
            "reuni" to "medal1 7",
            "streak3" to "medal1 8",
            "streak7" to "medal1 9",
        )

        /** Panggung level 1 dan 2 (dulu `level1`). */
        const val PANGGUNG_LEVEL1 = "level1&2"

        /**
         * Panggung per level (id level -> artboard). 20 level, 5 per bab (perluasan 2026-12-06): level baru memakai
         * ulang panggung yang sudah ada. Artboard `level 9`–`level 12` memakai View Model `Scene` ([Scene]).
         */
        val PANGGUNG = mapOf(
            "L01" to PANGGUNG_LEVEL1,
            "L02" to PANGGUNG_LEVEL1,
            "L03" to PANGGUNG_LEVEL1,
            "L04" to PANGGUNG_LEVEL1,
            "L05" to "level3",
            "L06" to "level4",
            "L07" to "level 5",
            "L08" to "level4",
            "L09" to "level 5",
            "L10" to "level 6",
            "L11" to "level 7",
            "L12" to "level 8",
            "L13" to "level 7",
            "L14" to "level 8",
            "L15" to "level 9",
            "L16" to "level 10 & 11",
            "L17" to "level 10 & 11",
            "L18" to "level 10 & 11",
            "L19" to "level 10 & 11",
            "L20" to "level 12",
        )

        fun panggung(levelId: String): String = PANGGUNG[levelId] ?: PANGGUNG_LEVEL1

        /**
         * Misi menampilkan panggung level dengan Fit COVER (diperbesar sampai penuh, keputusan pemilik proyek
         * 2026-12-02), jadi sisi kiri/kanan adegan terpotong. Rata kiri bila Pyt berdiri di kiri adegan,
         * tengah bila Pyt di tengah (diukur dari tangkapan perangkat L01–L12).
         */
        fun rataMisi(levelId: String): app.rive.runtime.kotlin.core.Alignment = when (panggung(levelId)) {
            "level 5", "level 7" -> app.rive.runtime.kotlin.core.Alignment.CENTER
            else -> app.rive.runtime.kotlin.core.Alignment.CENTER_LEFT
        }

        /**
         * Artboard yang tepi atasnya gelap: ikon status bar di atasnya dibuat terang
         * (diukur dari tangkapan perangkat 2026-12-04).
         */
        val PANGGUNG_GELAP = setOf("level4")

        /**
         * Tempat balon ucapan agar tidak menutupi tokoh (uji perangkat 2026-12-04). Level 6: Mira di kanan atas.
         * Level 10–12: Pyt terbang di kiri dan tengah, lalu hinggap di langkan kanan, dan Rin di puncak kanan,
         * jadi balon diletakkan di dinding tebing yang selalu kosong.
         */
        fun tempatBalon(artboard: String): TempatBalon = when (artboard) {
            "level 6" -> TempatBalon.KIRI_ATAS
            "level 10 & 11", "level 12" -> TempatBalon.TEBING
            else -> TempatBalon.KANAN_ATAS
        }

        /**
         * Tempat balon saat Pyt diam (Pembuka, Latihan): kalimatnya panjang, jadi balon tebing level 10–12 yang
         * sempit diganti langit kiri atas (uji perangkat 2026-12-04: balon pembuka L20 terpotong lembar).
         */
        fun tempatBalonDiam(artboard: String): TempatBalon =
            tempatBalon(artboard).let { if (it == TempatBalon.TEBING) TempatBalon.KIRI_ATAS else it }
    }

    /** Tempat balon ucapan di panggung level. */
    enum class TempatBalon {
        /** Di langit kanan, tepat di bawah bilah atas. */
        KANAN_ATAS,

        /** Di langit kiri, tepat di bawah bilah atas. */
        KIRI_ATAS,

        /** Rata kanan di dinding tebing, tumbuh ke atas dari [Ukuran.BALON_TEBING_BAWAH]. */
        TEBING,
    }

    /** Input Boolean state machine. Prolog dan hatch hanya maju: kembali ke false tidak membalik adegan. */
    object Input {
        // story/prolog2, pyt/hatch
        const val HUJAN = "isRaining"
        const val HILANG = "isGone"
        const val PAGI = "isMorning"
        const val TERBUKA = "isOpen"

        // Panggung level 3–12 (belum diuji dinamis, docs/04). Ejaan mengikuti berkas.
        object Level3 { const val MAJU = "isForward"; const val MERAUNG = "isRoar"; const val SELESAI = "isFinish" }
        object Level4 { const val BERJALAN = "isWalking"; const val GELAP = "isDark"; const val TENGAH = "idMiddle" }
        object Level5 { const val KIRI = "isLeft"; const val SETENGAH_KIRI = "isHalfLeft"; const val KANAN = "isRIght"; const val SETENGAH_KANAN = "isHalfRight" }
        object Level6 { const val KIRI = "isLeft"; const val KANAN = "isRIght"; const val TENGAH = "isMid"; const val BERHENTI = "isStop"; const val BENAR = "isCorrect" }
        /** Level 7 dan 8. */
        object Langkah { val LANGKAH = listOf("step1", "step2", "step3", "step4"); const val MERAUNG = "isRoar" }
    }

    /**
     * Input Rive yang dinyalakan untuk perintah Pyt (PE-01) ke-[ke] dengan nama [perintah] di level [levelId]
     * (docs/04 §Perilaku panggung level 3–12, docs/Alur 12 Level.md). Ditentukan oleh panggungnya, sehingga level
     * yang memakai ulang panggung (2026-12-06) mendapat gerak yang sama. `null` bila tidak ada animasi untuknya:
     * peragaan tetap berjalan dengan durasi cadangan.
     */
    fun inputAksi(levelId: String, perintah: String, ke: Int): String? = when (Artboard.panggung(levelId)) {
        "level3" -> if (perintah == "jalan" && ke == 1) Input.Level3.MAJU else null
        "level4" -> if (perintah == "jalan" && ke == 1) Input.Level4.BERJALAN else null
        "level 5" -> when (perintah) {
            "ke_kiri" -> Input.Level5.KIRI.takeIf { ke == 1 }
            // Belok kanan berhenti di depan semak (Alur 12 Level).
            "ke_kanan" -> Input.Level5.SETENGAH_KANAN.takeIf { ke == 1 }
            else -> null
        }
        "level 6" -> when (perintah) {
            "ke_kiri" -> Input.Level6.KIRI
            "jalan" -> Input.Level6.TENGAH
            "ke_kanan" -> Input.Level6.KANAN
            else -> null
        }
        "level 7", "level 8" -> if (perintah == "lompat") Input.Langkah.LANGKAH.getOrNull(ke - 1) else null
        else -> null
    }

    /**
     * Input Rive yang dinyalakan berurutan setelah peragaan susunan benar selesai (kosong bila level tidak punya
     * adegan penutup). L05: Pyt meraung, lalu tiga balon telur muncul, penutup Bab 1. `isFinish` hanya berjalan
     * setelah `isRoar` (keputusan pemilik proyek dan uji inspector 2026-12-02).
     */
    fun inputBenar(levelId: String): List<String> = when (levelId) {
        "L05" -> listOf(Input.Level3.MERAUNG, Input.Level3.SELESAI)
        else -> emptyList()
    }

    /** View Model `Dragon` (head, full, hatch, finish, level1&2, level3–5, 7, 8, 10 & 11) dan `Scene` (level 6, 9, 12). */
    object ViewModel {
        const val DRAGON = "Dragon"
        const val SCENE = "Scene"
        const val PROPERTI_EKSPRESI = "expression"
        const val PROPERTI_KARAKTER = "char"
        const val PROPERTI_AKTIVITAS = "activity"
        /**
         * Number −1..1 arah lirikan Pyt (kiri/atas negatif). Menggeser grup `lihat kiri` dan `lihat kanan` (bola
         * mata + kilau) di artboard `head` sejauh ±9 (x) dan ±8 (y) satuan lewat converter formula.
         */
        const val LIHAT_X = "lihatX"
        const val LIHAT_Y = "lihatY"
        /** Boolean: kelopak menutup (layer `pejam` di state machine `head`), dipakai saat sandi diketik. */
        const val PEJAM = "pejam"
        /**
         * Trigger `Dragon`: memainkan timeline `jump` milik `full` sekali (layer `ketuk lompat`), lalu kembali diam.
         * Selama lompatan (1,4 dtk) wajah `head` berganti `excited` dan bintang muncul (layer `lompat gembira` dan
         * `lompat bintang`), menimpa [PROPERTI_EKSPRESI] sementara (2026-12-05).
         */
        const val LOMPAT = "lompat"
        /**
         * Number `Dragon` di artboard `feed pyt`: geser apel dari tempatnya (satuan artboard, converter
         * `191.5+x` dan `183+y`) dan [APEL_MAKAN] 0..1 mengecilkan apel sampai hilang.
         */
        const val APEL_X = "apelX"
        const val APEL_Y = "apelY"
        const val APEL_MAKAN = "apelMakan"
        /** View Model `Efek` milik `anim_fx_confetti` dan `anim_fx_peti`. */
        const val EFEK = "Efek"
        const val TRIGGER_MULAI = "mulai"
        /** Boolean `Efek.terbuka` (`anim_fx_peti`): true → langsung ke loop `terbuka` tanpa memutar `buka`. */
        const val PROPERTI_TERBUKA = "terbuka"

        /** Boolean `Achievement`: true = keluarga langsung di pose akhir (`stage N langsung`), false = animasi datang. */
        const val LANGSUNG = "langsung"
        /** Number di View Model `Achievement`: jumlah naga yang tampil (1 = Pyt saja, 4 = sekeluarga). */
        const val TERKUMPUL = "collected"
        const val TERKUMPUL_MAKS = 4
        /**
         * Trigger yang ditembak listener ketuk tiap naga di `achievement family`: `lompat` milik View Model `Dragon`
         * bersarang (bukan `ketukPyt` dkk. di `Achievement`, yang tidak dipakai listener). Didengar untuk suara lompat.
         */
        val KETUK_NAGA = setOf("Pyt/$LOMPAT", "Mira/$LOMPAT", "Rin/$LOMPAT", "Kai/$LOMPAT")
    }

    /**
     * View Model `Scene` panggung level 9–12 (docs/04 §Kontrak panggung level 9–12). Pyt bersarang di properti
     * [PYT], jadi ekspresi dan aktivitasnya diatur lewat jalur `Pyt/expression` dan `Pyt/activity`.
     */
    object Scene {
        const val POSISI = "posisi"
        const val SAPA = "sapa"
        const val MENTOK = "mentok"
        const val HINGGAP = "hinggap"
        const val KEPAK_DI_TEMPAT = "kepakDiTempat"
        const val PYT = "Pyt"

        /** Artboard yang Pyt-nya bersarang di `Scene.Pyt`. Level 6 juga ber-`Scene`, tetapi belum diuji. */
        val ARTBOARD = setOf("level 9", "level 10 & 11", "level 12")

        /** Jenis adegan untuk level 9–12, `null` untuk level lain. */
        fun adegan(levelId: String): AdeganScene.Jenis? = when (Artboard.panggung(levelId)) {
            "level 9" -> AdeganScene.Jenis.POHON
            "level 10 & 11" -> AdeganScene.Jenis.LANGKAH
            "level 12" -> AdeganScene.Jenis.TEBING
            else -> null
        }

        /** Jalur properti Pyt (`expression` → `Pyt/expression`). Nama yang sudah berjalur dibiarkan. */
        fun jalurPyt(properti: String) = if ('/' in properti) properti else "$PYT/$properti"
    }

    /** Nilai enum `Expression`. Nilai umpan balik di data level memakai nama yang sama. */
    object Ekspresi {
        const val NETRAL = "neutral"
        const val GEMBIRA = "excited"
        const val KAGET = "surprised"
        const val MERAUNG = "roar"
        const val BINGUNG = "confused"
        const val SEDIH = "sad"
        val SEMUA = setOf(NETRAL, GEMBIRA, KAGET, MERAUNG, BINGUNG)
    }

    /** Nilai enum `char` (instance `Dragon`: Pyt, Mira, Kai, Rin). */
    object Karakter {
        const val PYT = "pyt"
        const val MIRA = "mira"
        const val RIN = "rin"
        const val KAI = "kai"
    }

    /** Nilai enum `activity`. */
    object Aktivitas {
        const val DIAM = "idle"
        const val TERBANG = "fly"
        const val LOMPAT = "jump"
        const val JALAN = "walk"
    }

    /** Properti enum yang diatur eksplisit untuk artboard ber-View Model `Dragon` di fase 1: Pyt dalam keadaan diam. */
    val PYT_DIAM = mapOf(
        ViewModel.PROPERTI_KARAKTER to Karakter.PYT,
        ViewModel.PROPERTI_AKTIVITAS to Aktivitas.DIAM,
    )

    /** Ukuran artboard (satuan Rive) untuk menghitung tata letak di Compose. */
    object Ukuran {
        /** Semua panggung level (`level1&2` s.d. `level 12`) berukuran sama. */
        const val LEVEL1_LEBAR = 390f
        const val LEVEL1_TINGGI = 380f

        /**
         * Langit yang ditambahkan di atas adegan panggung (2026-12-04, dulu 390 x 280): tempat bilah atas
         * dan balon ucapan tanpa menutupi tokoh.
         */
        const val LANGIT_ATAS = 100f

        /** Tepi bawah balon [TempatBalon.TEBING], di kaki dinding tebing level 10–12 (satuan artboard). */
        const val BALON_TEBING_BAWAH = 335f

        /** Lebar dinding tebing yang kosong, batas lebar balon [TempatBalon.TEBING]. */
        const val BALON_TEBING_LEBAR = 150f
        const val BAB_LEBAR = 390f
        const val BAB_TINGGI = 419f
        const val AWAN_LEBAR = 441f
        const val AWAN_TINGGI = 283f
        const val SELESAI_LEBAR = 390f
        const val SELESAI_TINGGI = 387f
        const val MASUK_LEBAR = 390f
        const val MASUK_TINGGI = 844f
        /** Titik tengah antara dua mata Pyt di artboard `login screen`, untuk arah lirikan. */
        const val MASUK_MATA_X = 217f
        const val MASUK_MATA_Y = 195f
        /** Artboard `feed pyt` (390 x 844): titik apel diam, mulut, dan tengah mata Pyt. */
        const val MAKAN_LEBAR = 390f
        const val MAKAN_TINGGI = 844f
        const val MAKAN_APEL_X = 191.5f
        const val MAKAN_APEL_Y = 183f
        const val MAKAN_MULUT_X = 236f
        const val MAKAN_MULUT_Y = 528f
        const val MAKAN_MATA_X = 224f
        const val MAKAN_MATA_Y = 460f
        const val KEPALA_LEBAR = 500f
        const val KEPALA_TINGGI = 443f
        const val UTUH_LEBAR = 464f
        const val UTUH_TINGGI = 786f
        const val RAYAKAN_LEBAR = 300f
        const val RAYAKAN_TINGGI = 400f
        const val KONFETI_SISI = 390f
        const val PETI_SISI = 256f
        const val KELUARGA_LEBAR = 429f
        const val KELUARGA_TINGGI = 340f
    }
}
