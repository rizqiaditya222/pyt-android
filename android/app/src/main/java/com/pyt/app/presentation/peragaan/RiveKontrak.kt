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

        /** Panggung level 1 dan 2 (dulu `level1`). */
        const val PANGGUNG_LEVEL1 = "level1&2"

        /** Panggung per level (id level -> artboard). Level 9–12 memakai View Model `Scene` ([Scene]). */
        val PANGGUNG = mapOf(
            "L01" to PANGGUNG_LEVEL1,
            "L02" to PANGGUNG_LEVEL1,
            "L03" to "level3",
            "L04" to "level4",
            "L05" to "level 5",
            "L06" to "level 6",
            "L07" to "level 7",
            "L08" to "level 8",
            "L09" to "level 9",
            "L10" to "level 10 & 11",
            "L11" to "level 10 & 11",
            "L12" to "level 12",
        )

        /**
         * Misi menampilkan panggung level dengan Fit COVER (diperbesar sampai penuh, keputusan pemilik proyek
         * 2026-12-02), jadi sisi kiri/kanan adegan terpotong. Rata kiri bila Pyt berdiri di kiri adegan,
         * tengah bila Pyt di tengah (diukur dari tangkapan perangkat L01–L08).
         */
        fun rataMisi(levelId: String): app.rive.runtime.kotlin.core.Alignment = when (levelId) {
            "L05", "L07" -> app.rive.runtime.kotlin.core.Alignment.CENTER
            else -> app.rive.runtime.kotlin.core.Alignment.CENTER_LEFT
        }

        /**
         * Artboard yang tepi atasnya gelap: ikon status bar di atasnya dibuat terang
         * (diukur dari tangkapan perangkat 2026-12-04).
         */
        val PANGGUNG_GELAP = setOf("level4")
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
     * (docs/04 §Perilaku panggung level 3–12, docs/Alur 12 Level.md). `null` bila tidak ada animasi untuknya:
     * peragaan tetap berjalan dengan durasi cadangan.
     */
    fun inputAksi(levelId: String, perintah: String, ke: Int): String? = when (levelId) {
        "L03" -> if (perintah == "jalan" && ke == 1) Input.Level3.MAJU else null
        "L04" -> if (perintah == "jalan" && ke == 1) Input.Level4.BERJALAN else null
        "L05" -> when (perintah) {
            "ke_kiri" -> Input.Level5.KIRI.takeIf { ke == 1 }
            // Belok kanan berhenti di depan semak (Alur 12 Level).
            "ke_kanan" -> Input.Level5.SETENGAH_KANAN.takeIf { ke == 1 }
            else -> null
        }
        "L06" -> when (perintah) {
            "ke_kiri" -> Input.Level6.KIRI
            "jalan" -> Input.Level6.TENGAH
            "ke_kanan" -> Input.Level6.KANAN
            else -> null
        }
        "L07", "L08" -> if (perintah == "lompat") Input.Langkah.LANGKAH.getOrNull(ke - 1) else null
        else -> null
    }

    /**
     * Input Rive yang dinyalakan berurutan setelah peragaan susunan benar selesai (kosong bila level tidak punya
     * adegan penutup). L03: Pyt meraung, lalu tiga balon telur muncul, penutup Bab 1. `isFinish` hanya berjalan
     * setelah `isRoar` (keputusan pemilik proyek dan uji inspector 2026-12-02).
     */
    fun inputBenar(levelId: String): List<String> = when (levelId) {
        "L03" -> listOf(Input.Level3.MERAUNG, Input.Level3.SELESAI)
        else -> emptyList()
    }

    /** View Model `Dragon` (head, full, hatch, finish, level1&2, level3–5, 7, 8, 10 & 11) dan `Scene` (level 6, 9, 12). */
    object ViewModel {
        const val DRAGON = "Dragon"
        const val SCENE = "Scene"
        const val PROPERTI_EKSPRESI = "expression"
        const val PROPERTI_KARAKTER = "char"
        const val PROPERTI_AKTIVITAS = "activity"
        /** View Model `Efek` milik `anim_fx_confetti` dan `anim_fx_peti`. */
        const val EFEK = "Efek"
        const val TRIGGER_MULAI = "mulai"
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
        fun adegan(levelId: String): AdeganScene.Jenis? = when (levelId) {
            "L09" -> AdeganScene.Jenis.POHON
            "L10", "L11" -> AdeganScene.Jenis.LANGKAH
            "L12" -> AdeganScene.Jenis.TEBING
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
        const val LEVEL1_LEBAR = 390f
        const val LEVEL1_TINGGI = 280f
        const val BAB_LEBAR = 390f
        const val BAB_TINGGI = 419f
        const val AWAN_LEBAR = 441f
        const val AWAN_TINGGI = 283f
        const val SELESAI_LEBAR = 390f
        const val SELESAI_TINGGI = 387f
        const val KEPALA_LEBAR = 500f
        const val KEPALA_TINGGI = 443f
        const val UTUH_LEBAR = 464f
        const val UTUH_TINGGI = 786f
        const val RAYAKAN_LEBAR = 300f
        const val RAYAKAN_TINGGI = 400f
        const val KONFETI_SISI = 390f
        const val PETI_SISI = 256f
    }
}
