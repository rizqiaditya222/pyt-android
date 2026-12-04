package com.pyt.app.presentation.peragaan

/**
 * Satu gerak di panggung ber-View Model `Scene` (level 9–12, docs/04 §Kontrak panggung level 9–12).
 * [posisi] diisi bila properti `posisi` berubah, [pemicu] bila trigger ditembak, [aktivitas] = `activity` Pyt
 * selama gerak, [setelah] = `activity` Pyt setelah gerak selesai, [durasiMs] = lama gerak di berkas Rive.
 */
data class GerakScene(
    val posisi: Int? = null,
    val pemicu: String? = null,
    val aktivitas: String,
    val setelah: String,
    val durasiMs: Long,
)

/**
 * Menerjemahkan perintah Pyt (PE-01) menjadi gerak panggung `Scene`, dengan mengingat posisi Pyt.
 * Murni Kotlin agar bisa diuji tanpa Rive. Satu instance untuk satu percobaan, buat ulang saat Coba lagi.
 */
class AdeganScene(private val jenis: Jenis) {

    enum class Jenis {
        /** L09: posisi 0 awal, 1–3 pohon (pohon 3 = Kai). */
        POHON,

        /** L10, L11: tinggi 0–4, langkan di tinggi 3. */
        LANGKAH,

        /** L12: seperti [LANGKAH], puncak di tinggi 3 dan Rin di tinggi 2. */
        TEBING,
    }

    var posisi = 0
        private set

    /** Sudah hinggap di langkan atau puncak. */
    var mendarat = false
        private set

    /** Gerak untuk [perintah], atau `null` bila panggung ini tidak punya animasinya. */
    fun gerak(perintah: String): GerakScene? = when (jenis) {
        Jenis.POHON -> gerakPohon(perintah)
        Jenis.LANGKAH, Jenis.TEBING -> gerakTerbang(perintah)
    }

    private fun gerakPohon(perintah: String): GerakScene? = when (perintah) {
        "jalan" -> if (posisi < POHON_TERAKHIR) {
            val durasi = if (posisi == 0) Durasi.JALAN_PERTAMA else Durasi.JALAN
            posisi += 1
            GerakScene(posisi = posisi, aktivitas = RiveKontrak.Aktivitas.JALAN, setelah = DIAM, durasiMs = durasi)
        } else {
            GerakScene(pemicu = Pemicu.MENTOK, aktivitas = RiveKontrak.Aktivitas.JALAN, setelah = DIAM, durasiMs = Durasi.MENTOK)
        }
        "sapa" -> GerakScene(
            pemicu = Pemicu.SAPA,
            aktivitas = DIAM,
            setelah = DIAM,
            durasiMs = if (posisi == POHON_TERAKHIR) Durasi.SAPA_KAI else Durasi.SAPA_KOSONG,
        )
        else -> null
    }

    private fun gerakTerbang(perintah: String): GerakScene? {
        val terbang = RiveKontrak.Aktivitas.TERBANG
        return when (perintah) {
            "kepak" -> if (mendarat || posisi >= TINGGI_MAKS) {
                GerakScene(pemicu = Pemicu.KEPAK_DI_TEMPAT, aktivitas = terbang, setelah = aktivitasDiam(), durasiMs = Durasi.KEPAK_DI_TEMPAT)
            } else {
                posisi += 1
                GerakScene(posisi = posisi, aktivitas = terbang, setelah = terbang, durasiMs = Durasi.NAIK)
            }
            "hinggap" -> {
                val durasi = when {
                    mendarat || posisi == 0 -> Durasi.HINGGAP_DI_TEMPAT
                    posisi == TINGGI_LANGKAN -> Durasi.HINGGAP.also { mendarat = true }
                    posisi == TINGGI_MAKS -> Durasi.KELEWATAN
                    else -> Durasi.TERPENTAL
                }
                GerakScene(pemicu = Pemicu.HINGGAP, aktivitas = aktivitasDiam(), setelah = aktivitasDiam(), durasiMs = durasi)
            }
            "sapa" -> if (jenis == Jenis.TEBING) {
                val rin = mendarat || posisi == TINGGI_RIN
                GerakScene(
                    pemicu = Pemicu.SAPA,
                    aktivitas = aktivitasDiam(),
                    setelah = aktivitasDiam(),
                    durasiMs = if (rin) Durasi.SAPA_RIN else Durasi.SAPA_KOSONG,
                )
            } else null
            else -> null
        }
    }

    /** Di udara Pyt tetap terbang, di tanah atau di langkan Pyt diam. */
    private fun aktivitasDiam() = if (posisi > 0 && !mendarat) RiveKontrak.Aktivitas.TERBANG else DIAM

    private object Pemicu {
        const val SAPA = RiveKontrak.Scene.SAPA
        const val MENTOK = RiveKontrak.Scene.MENTOK
        const val HINGGAP = RiveKontrak.Scene.HINGGAP
        const val KEPAK_DI_TEMPAT = RiveKontrak.Scene.KEPAK_DI_TEMPAT
    }

    /** Lama gerak di berkas Rive (docs/04 §Kontrak panggung level 9–12), ditambah jeda 200 ms. */
    object Durasi {
        const val JALAN_PERTAMA = 1_200L
        const val JALAN = 1_400L
        const val NAIK = 1_200L
        const val SAPA_KAI = 1_400L
        const val SAPA_RIN = 1_200L
        const val SAPA_KOSONG = 1_600L
        const val MENTOK = 1_100L
        const val TERPENTAL = 1_050L
        const val KELEWATAN = 1_450L
        const val HINGGAP = 1_150L
        const val HINGGAP_DI_TEMPAT = 800L
        const val KEPAK_DI_TEMPAT = 1_050L
    }

    private companion object {
        const val DIAM = RiveKontrak.Aktivitas.DIAM
        const val POHON_TERAKHIR = 3
        const val TINGGI_LANGKAN = 3
        const val TINGGI_RIN = 2
        const val TINGGI_MAKS = 4
    }
}
