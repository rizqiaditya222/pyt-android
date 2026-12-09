package com.pyt.app.presentation.navigation

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.LogKonstanta
import com.pyt.app.domain.log.PencatatLog
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Logika salah ketuk dan titik ragu di tingkat akar layar (definisi operasional di LogKonstanta):
 * - `ketuk_sia_sia`: ketukan yang tidak dikonsumsi elemen mana pun;
 * - `ketuk_beruntun`: [LogKonstanta.KETUK_BERUNTUN_JUMLAH] ketukan atau lebih di area yang sama dalam jendela waktu
 *   (semua ketukan dihitung, tetapi hanya rangkumannya yang dicatat, bukan tiap ketukan). Dicatat sekali saat
 *   rentetan berakhir (ketukan berikutnya di luar area/jendela, layar berubah, atau aplikasi ke latar), dengan
 *   `jumlah` = total ketukan rentetan itu;
 * - `tidak_aktif`: layar terbuka lebih dari [LogKonstanta.TIDAK_AKTIF_MS] tanpa sentuhan (dicatat bila sentuhan
 *   berikutnya datang, layar berubah, atau aplikasi ke latar, dengan durasi sebenarnya).
 *
 * Kelas ini murni (tanpa Compose) agar mudah diuji. Posisi dalam persen layar, tanpa data pribadi.
 */
class DeteksiSentuhan(
    private val pencatat: PencatatLog,
    private val jam: () -> Long = System::currentTimeMillis,
) {
    private class Ketukan(val waktuMs: Long, val x: Float, val y: Float)

    private var sentuhanTerakhirMs = jam()
    private val terbaru = ArrayDeque<Ketukan>()

    /** Rentetan yang sedang berlangsung (sudah melewati ambang), dicatat saat berakhir. */
    private class Rentetan(val layar: String, val x: Float, val y: Float, val xPersen: Int, val yPersen: Int, var jumlah: Int, var terakhirMs: Long)
    private var rentetan: Rentetan? = null

    /** Jari menyentuh layar (apa pun yang terjadi sesudahnya). */
    fun sentuh() {
        laporkanTidakAktif()
        sentuhanTerakhirMs = jam()
    }

    /** Layar berubah atau aplikasi kembali ke depan: hitungan diam dimulai ulang. */
    fun mulaiUlang() {
        tutupRentetan()
        laporkanTidakAktif()
        sentuhanTerakhirMs = jam()
    }

    /** Aplikasi ke latar: diam sebelum ini dilaporkan, waktu di latar tidak dihitung. */
    fun keLatar() {
        tutupRentetan()
        laporkanTidakAktif()
        sentuhanTerakhirMs = Long.MAX_VALUE
    }

    fun kembaliKeDepan() {
        sentuhanTerakhirMs = jam()
    }

    /** [x], [y] dalam piksel; [lebar], [tinggi] ukuran akar; [kepadatan] piksel per dp. */
    fun ketuk(x: Float, y: Float, lebar: Int, tinggi: Int, kepadatan: Float, dikonsumsi: Boolean) {
        val sekarang = jam()
        val xPersen = persen(x, lebar)
        val yPersen = persen(y, tinggi)
        if (!dikonsumsi) {
            pencatat.catat(
                JenisLog.KETUK_SIA_SIA,
                mapOf("layar" to pencatat.layarSaatIni, "x_persen" to xPersen, "y_persen" to yPersen),
            )
        }
        beruntun(Ketukan(sekarang, x, y), kepadatan, xPersen, yPersen)
    }

    private fun beruntun(baru: Ketukan, kepadatan: Float, xPersen: Int, yPersen: Int) {
        val radiusPx = LogKonstanta.KETUK_BERUNTUN_RADIUS_DP * kepadatan
        val r = rentetan
        if (r != null) {
            val lanjut = baru.waktuMs - r.terakhirMs <= LogKonstanta.KETUK_BERUNTUN_JENDELA_MS &&
                hypot(r.x - baru.x, r.y - baru.y) <= radiusPx
            if (lanjut) {
                r.jumlah++
                r.terakhirMs = baru.waktuMs
                terbaru.addLast(baru)
                return
            }
            tutupRentetan()
        }
        while (terbaru.isNotEmpty() && baru.waktuMs - terbaru.first().waktuMs > LogKonstanta.KETUK_BERUNTUN_JENDELA_MS) {
            terbaru.removeFirst()
        }
        val sekitar = terbaru.filter { hypot(it.x - baru.x, it.y - baru.y) <= radiusPx }
        terbaru.addLast(baru)
        val jumlah = sekitar.size + 1
        if (jumlah >= LogKonstanta.KETUK_BERUNTUN_JUMLAH) {
            rentetan = Rentetan(pencatat.layarSaatIni, baru.x, baru.y, xPersen, yPersen, jumlah, baru.waktuMs)
        }
    }

    /** Catat rentetan yang sedang berjalan (bila ada) dengan jumlah akhirnya. */
    private fun tutupRentetan() {
        val r = rentetan ?: return
        rentetan = null
        terbaru.clear()
        pencatat.catat(
            JenisLog.KETUK_BERUNTUN,
            mapOf("layar" to r.layar, "jumlah" to r.jumlah, "x_persen" to r.xPersen, "y_persen" to r.yPersen),
        )
    }

    private fun laporkanTidakAktif() {
        if (sentuhanTerakhirMs == Long.MAX_VALUE) return
        val diam = jam() - sentuhanTerakhirMs
        if (diam > LogKonstanta.TIDAK_AKTIF_MS) {
            pencatat.catat(JenisLog.TIDAK_AKTIF, mapOf("layar" to pencatat.layarSaatIni, "durasi_ms" to diam))
        }
    }

    private fun persen(nilai: Float, ukuran: Int): Int =
        if (ukuran <= 0) 0 else (nilai / ukuran * 100f).roundToInt().coerceIn(0, 100)
}

/** Memasang [DeteksiSentuhan] di akar layar. Pass Final: hanya melihat, tidak mengonsumsi apa pun. */
fun Modifier.deteksiSentuhan(deteksi: DeteksiSentuhan): Modifier = pointerInput(deteksi) {
    val batasGeser = LogKonstanta.KETUK_BATAS_GESER_DP * density
    val batasKetukMs = BATAS_LAMA_KETUK_MS
    val awal = mutableMapOf<PointerId, Triple<Float, Float, Long>>()
    awaitPointerEventScope {
        while (true) {
            val kejadian = awaitPointerEvent(PointerEventPass.Final)
            val tunggal = kejadian.changes.size == 1
            for (c in kejadian.changes) {
                // IgnoreConsumed: ketukan yang sudah diambil tombol tetap harus terlihat (untuk beruntun dan tidak_aktif).
                if (c.changedToDownIgnoreConsumed()) {
                    deteksi.sentuh()
                    awal[c.id] = Triple(c.position.x, c.position.y, c.uptimeMillis)
                } else if (c.changedToUpIgnoreConsumed()) {
                    val a = awal.remove(c.id) ?: continue
                    val bergeser = abs(c.position.x - a.first) > batasGeser || abs(c.position.y - a.second) > batasGeser
                    if (tunggal && !bergeser && c.uptimeMillis - a.third < batasKetukMs) {
                        deteksi.ketuk(c.position.x, c.position.y, size.width, size.height, density, c.isConsumed)
                    }
                }
            }
        }
    }
}

private const val BATAS_LAMA_KETUK_MS = 400L
