package com.pyt.app.presentation.peragaan

/**
 * Tata letak di atas panggung level (2026-12-07): letak kepala Pyt per artboard untuk balon ucapan, dan letak
 * papan nilai. Semua angka dalam satuan artboard (390 x 380), diukur dari `pyt.riv` (tangkapan editor dan
 * keyframe animasi gerak), jadi tetap benar untuk Fit FIT_WIDTH maupun COVER (lihat [keLayar]).
 */
object TataPanggung {

    /** Kepala Pyt: [x] tengah, [y] puncak jambul, [setengahLebar] separuh lebar kepala. */
    data class Kepala(val x: Float, val y: Float, val setengahLebar: Float)

    /** Titik pada artboard. */
    data class Titik(val x: Float, val y: Float)

    private val DIAM = mapOf(
        "level1&2" to Kepala(125f, 165f, 90f),
        "level3" to Kepala(80f, 190f, 45f),
        "level4" to Kepala(90f, 195f, 50f),
        "level 5" to Kepala(160f, 230f, 50f),
        "level 6" to Kepala(75f, 235f, 75f),
        "level 7" to Kepala(50f, 155f, 40f),
        "level 8" to Kepala(50f, 155f, 40f),
        "level 9" to Kepala(55f, 190f, 40f),
        "level 10 & 11" to Kepala(130f, 235f, 40f),
        "level 12" to Kepala(85f, 235f, 40f),
    )

    /** Level 7 dan 8: x kepala di batu ke-n (input `step1`..`step4`), Pyt berdiri lebih rendah di batu. */
    private val X_BATU = listOf(50f, 128f, 203f, 280f, 350f)
    private const val Y_DI_BATU = 170f

    /** Level 9: x kepala di posisi 0 (awal) sampai 3 (pohon Kai), dari animasi `ke pohon n`. */
    private val X_POHON = listOf(55f, 107f, 165f, 227f)

    /** Gerak naik per tinggi (animasi `naik n`) dan geser saat hinggap (`hinggap langkan` / `hinggap puncak`). */
    private class Terbang(val geserX: List<Float>, val naikPerTinggi: Float, val geserHinggap: Float)

    private val TERBANG = mapOf(
        "level 10 & 11" to Terbang(listOf(0f, 12f, 25f, 37f, 45f), 42f, 140f),
        "level 12" to Terbang(listOf(0f, 9f, 18f, 27f, 33f), 45.6f, 105f),
    )

    /** Papan nilai per artboard: titik tengah-bawah papan (`level 6`: di tebing antara jalan tengah dan kanan). */
    private val PAPAN = mapOf("level 6" to Titik(300f, 330f))

    private const val TINGGI_HINGGAP = 3

    fun papan(artboard: String): Titik? = PAPAN[artboard]

    /** Letak kepala Pyt saat ini, mengikuti input langkah (level 7–8) dan posisi adegan Scene (level 9–12). */
    fun kepala(artboard: String, input: Map<String, Boolean>, scene: KendaliScene): Kepala {
        val diam = DIAM[artboard] ?: DIAM.getValue(RiveKontrak.Artboard.PANGGUNG_LEVEL1)
        val posisi = scene.angka[RiveKontrak.Scene.POSISI]?.toInt() ?: 0
        return when (artboard) {
            "level 7", "level 8" -> {
                val batu = RiveKontrak.Input.Langkah.LANGKAH.count { input[it] == true }
                if (batu == 0) diam else diam.copy(x = X_BATU[batu.coerceAtMost(X_BATU.lastIndex)], y = Y_DI_BATU)
            }
            "level 9" -> diam.copy(x = X_POHON[posisi.coerceIn(0, X_POHON.lastIndex)])
            in TERBANG -> {
                val t = TERBANG.getValue(artboard)
                val n = posisi.coerceIn(0, t.geserX.lastIndex)
                // Hinggap hanya berpindah ke langkan/puncak di tinggi 3 (AdeganScene); setelah itu posisi tetap.
                val hinggap = n == TINGGI_HINGGAP && (scene.pemicu[RiveKontrak.Scene.HINGGAP] ?: 0) > 0
                Kepala(
                    x = diam.x + t.geserX[n] + if (hinggap) t.geserHinggap else 0f,
                    y = diam.y - t.naikPerTinggi * n,
                    setengahLebar = diam.setengahLebar,
                )
            }
            else -> diam
        }
    }

    /**
     * Titik artboard ke koordinat panggung (dp, dari kiri atas kotak panggung). Panggung selalu menempel di bawah
     * dengan skala [skala] dan tepi kiri artboard di x = 0 (FIT_WIDTH: lebar pas; COVER rata kiri-bawah: sisi kanan
     * terpotong), jadi kedua Fit memakai rumus yang sama.
     */
    fun keLayar(x: Float, y: Float, skala: Float, tinggiKotak: Float): Pair<Float, Float> =
        x * skala to tinggiKotak - (RiveKontrak.Ukuran.LEVEL1_TINGGI - y) * skala
}
