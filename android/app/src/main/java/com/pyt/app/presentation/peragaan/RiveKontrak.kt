package com.pyt.app.presentation.peragaan

import com.pyt.app.R

/**
 * Satu-satunya tempat nama berkas, artboard, state machine, input, View Model, dan properti Rive (CLAUDE.md).
 * Semua nilai dari RiveInspector M3 (docs/04 §Nama final). Tidak ada event di kedua berkas.
 */
object RiveKontrak {

    object Berkas {
        val STORY = R.raw.story
        val PYT = R.raw.pyt
    }

    /** Semua artboard memakai nama state machine yang sama. */
    const val STATE_MACHINE = "State Machine 1"

    object Artboard {
        // story.riv
        const val PROLOG1 = "prolog1"
        const val PROLOG2 = "prolog2"
        val BAB = listOf("chapter1", "chapter2", "chapter3", "chapter4")

        // pyt.riv
        const val KEPALA = "head"
        const val UTUH = "full"
        const val MENETAS = "hatch"
        const val PANGGUNG_LEVEL1 = "level1"
        const val SELESAI = "finish"
        const val AWAN = "cloud"
    }

    /** Input Boolean state machine. Semuanya hanya maju: kembali ke false tidak membalik adegan. */
    object Input {
        const val HUJAN = "isRaining"
        const val HILANG = "isGone"
        const val PAGI = "isMorning"
        const val TERBUKA = "isOpen"
    }

    /** View Model `Dragon` terikat ke head, full, level1, finish. */
    object ViewModel {
        const val DRAGON = "Dragon"
        const val PROPERTI_EKSPRESI = "expression"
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
    }
}
