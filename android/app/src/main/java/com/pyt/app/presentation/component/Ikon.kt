package com.pyt.app.presentation.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Ikon garis dari design/html (viewBox 24). Warna diatur lewat `tint` di Icon,
 * jadi path digambar hitam di sini.
 */
object PytIkon {
    private fun garis(nama: String, tebal: Float, vararg path: String) =
        ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f).apply {
            path.forEach {
                addPath(
                    pathData = PathParser().parsePathString(it).toNodes(),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = tebal,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()

    private fun isi(nama: String, path: String) =
        ImageVector.Builder(nama, 24.dp, 24.dp, 24f, 24f).apply {
            addPath(pathData = PathParser().parsePathString(path).toNodes(), fill = SolidColor(Color.Black))
        }.build()

    val tutup = garis("tutup", 2.6f, "M6 6l12 12M18 6L6 18")
    val kembali = garis("kembali", 2.4f, "M15 18l-6-6 6-6")
    val lanjut = garis("lanjut", 3f, "M9 5l7 7-7 7")
    val jalankan = isi("jalankan", "M7 4.5v15l13-7.5z")
    val email = garis("email", 2.4f, "M5 5h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z", "M3 7l9 6 9-6")
    val kunci = garis("kunci", 2.8f, "M7 11h10a2 2 0 0 1 2 2v6a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2v-6a2 2 0 0 1 2-2z", "M8 11V8a4 4 0 0 1 8 0v3")
    val akun = garis("akun", 2.2f, "M8 8a4 4 0 1 0 8 0a4 4 0 1 0-8 0", "M4 21c1.5-4 4.5-6 8-6s6.5 2 8 6")
    val centang = garis("centang", 3.2f, "M5 12.5l4.5 4.5L19 7.5")
    /** Kaca pembesar (Kamus.dc.html). */
    val cari = garis("cari", 2.6f, "M11 4a7 7 0 1 1 0 14a7 7 0 1 1 0-14z", "M20 20l-4.2-4.2")
    /** Mahkota juara 1 di podium (Peringkat.dc.html). */
    val mahkota = isi("mahkota", "M3 19V8l5 4.5L12 5l4 7.5L21 8v11z")
    val seru = garis("seru", 2.6f, "M12 7v6M12 16.5v.5")
    val target = garis("target", 2.6f, "M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0", "M8 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0")
    val mata = garis("mata", 2.2f, "M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z", "M9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0")
    val mataTutup = garis("mataTutup", 2.2f, "M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z", "M4 4l16 16")
    val bintang = isi("bintang", "M12 2l3 6.3 6.9.8-5.1 4.7 1.4 6.8L12 17.3l-6.2 3.3 1.4-6.8L2.1 9.1 9 8.3z")
    val jam = garis("jam", 2.4f, "M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0", "M12 7v5l3 2")
    val petir = isi("petir", "M13 2L4 14h7l-1 8 9-12h-7z")
    val pengaturan = garis(
        "pengaturan", 2.4f, "M9 12a3 3 0 1 0 6 0a3 3 0 1 0-6 0",
        "M12 2v3M12 19v3M4.2 4.2l2.1 2.1M17.7 17.7l2.1 2.1M2 12h3M19 12h3M4.2 19.8l2.1-2.1M17.7 6.3l2.1-2.1",
    )
    val lonceng = garis("lonceng", 2.4f, "M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9", "M10.3 21a1.9 1.9 0 0 0 3.4 0")
    val pensil = garis("pensil", 2.4f, "M4 20h4L19 9l-4-4L4 16z", "M13.5 6.5l4 4")
    val ulang = garis("ulang", 2.6f, "M4 12a8 8 0 1 0 2.4-5.7", "M4 4v4h4")
}
