package com.pyt.app.presentation.gamifikasi

import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rive.runtime.kotlin.core.Fit
import com.pyt.app.R
import com.pyt.app.domain.model.FotoProfil
import com.pyt.app.domain.model.PilihanTarget
import com.pyt.app.presentation.component.IkonGaris
import com.pyt.app.presentation.component.PytIkon
import com.pyt.app.presentation.component.TombolBulat
import com.pyt.app.presentation.peragaan.RiveArtboard
import com.pyt.app.presentation.peragaan.RiveKontrak
import com.pyt.app.ui.theme.PytBayangan
import com.pyt.app.ui.theme.PytBentuk
import com.pyt.app.ui.theme.PytTeks
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.bayanganTebal

/** Pengaturan tampilan yang berlaku di seluruh aplikasi (Pengaturan.dc.html). */
data class Tampilan(val animasiPyt: Boolean = true, val getaran: Boolean = true, val efekSuara: Boolean = true)

val LocalTampilan = compositionLocalOf { Tampilan() }

/** Gaya teks Nunito ukuran bebas (mockup M11 memakai banyak ukuran). */
fun teks(ukuran: TextUnit, berat: FontWeight = FontWeight.ExtraBold): TextStyle =
    PytTeks.label.copy(fontSize = ukuran, fontWeight = berat)

/** Latar langit layar M11: `linear-gradient(#A9D8F8, #D3ECFC 55%, #EEF8FE)`. */
val latarLangitM11: Brush
    get() = Brush.verticalGradient(
        0f to PytWarna.ulangLangit[0], 0.55f to PytWarna.ulangLangit[1], 1f to PytWarna.ulangLangit[2],
    )

/** Kartu putih dengan bayangan padat biru muda. */
fun Modifier.kartuPutih(radius: Dp = 22.dp, bayangan: Dp = PytBayangan.y6): Modifier {
    val bentuk = androidx.compose.foundation.shape.RoundedCornerShape(radius)
    return this.bayanganTebal(PytWarna.balonBayangan, bayangan, bentuk).background(PytWarna.permukaan, bentuk)
}

/**
 * Bidikan Pyt senang di kepala Beranda, Profil, dan Sesi Selesai (mockup: "Animasi senang Pyt, pakai ulang").
 * Artboard `finish` dipotong cover. Bila Animasi Pyt dimatikan, gambar diam.
 */
@Composable
fun PytSenangLatar(modifier: Modifier = Modifier) {
    val animasi = LocalTampilan.current.animasiPyt
    val cadangan: @Composable () -> Unit = {
        Box(Modifier.fillMaxWidth().fillMaxHeight().background(latarLangitM11), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.pyt_senang), null, Modifier.size(150.dp), contentScale = ContentScale.Fit)
        }
    }
    if (!animasi) {
        Box(modifier) { cadangan() }
        return
    }
    RiveArtboard(
        RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.SELESAI, modifier,
        fit = Fit.COVER,
        properti = RiveKontrak.PYT_DIAM,
        deskripsi = stringResource(R.string.cd_pyt),
        cadangan = cadangan,
    )
}

/**
 * Pyt dan keluarganya di kepala Beranda (artboard `achievement family`, berlatar langit dan rumput).
 * [terkumpul] naga tampil (1–4). Setiap naga melompat bila diketuk; tanpa balon (keputusan pemilik proyek 2026-12-05).
 * Bila animasi dimatikan, tampil gambar Pyt senang.
 */
@Composable
fun KeluargaPyt(terkumpul: Int, modifier: Modifier = Modifier, datang: Boolean = false) {
    if (!LocalTampilan.current.animasiPyt) {
        PytSenangLatar(modifier)
        return
    }
    val putar = LocalSuara.current
    RiveArtboard(
        RiveKontrak.Berkas.PYT, RiveKontrak.Artboard.KELUARGA, modifier,
        fit = Fit.COVER, alignment = app.rive.runtime.kotlin.core.Alignment.BOTTOM_CENTER,
        angka = mapOf(RiveKontrak.ViewModel.TERKUMPUL to terkumpul.coerceIn(1, RiveKontrak.ViewModel.TERKUMPUL_MAKS).toFloat()),
        // false hanya saat saudara baru datang; selain itu langsung ke pose akhir tanpa animasi datang.
        boolean = mapOf(RiveKontrak.ViewModel.LANGSUNG to !datang),
        deskripsi = stringResource(R.string.cd_keluarga_pyt),
        // Suara lompat saat naga diketuk (2026-12-06). Ketukan ditangani listener Rive, aplikasi mendengar trigger-nya.
        dengar = RiveKontrak.ViewModel.KETUK_NAGA,
        onPemicuRive = { putar(Efek.LOMPAT) },
        cadangan = { PytSenangLatar(Modifier.fillMaxSize()) },
    )
}

/** Kepala putih membulat di bawah dengan tombol kembali (Lencana.dc.html, Pengaturan.dc.html). */
@Composable
fun KepalaPutih(judul: String, onKembali: () -> Unit, subjudul: String? = null) {
    Row(
        Modifier.fillMaxWidth()
            .bayanganTebal(PytWarna.balonBayangan, PytBayangan.y6, PytBentuk.lembarBawahTerbalik)
            .background(PytWarna.permukaan, PytBentuk.lembarBawahTerbalik)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 18.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TombolBulat(stringResource(R.string.cd_kembali), onKembali, latar = PytWarna.tabelKepala) {
            IkonGaris(PytIkon.kembali, stringResource(R.string.cd_kembali), PytWarna.teks, ukuran = 22.dp)
        }
        Column {
            Text(judul, style = teks(22.sp, FontWeight.Black), color = PytWarna.teks)
            if (subjudul != null) Text(subjudul, style = teks(13.sp, FontWeight.Bold), color = PytWarna.teksAbu)
        }
    }
}

/** Sakelar 50 x 30 (Pengaturan.dc.html). Area sentuh dari baris induknya. */
@Composable
fun Sakelar(aktif: Boolean, modifier: Modifier = Modifier, lebar: Dp = 50.dp) {
    val cd = stringResource(if (aktif) R.string.cd_aktif else R.string.cd_nonaktif)
    Box(
        modifier.semantics { contentDescription = cd }
            .size(lebar, 30.dp)
            .background(if (aktif) PytWarna.primer else PytWarna.pilihanPakaiGaris, PytBentuk.pill)
            .padding(3.dp),
        contentAlignment = if (aktif) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(24.dp).background(PytWarna.permukaan, PytBentuk.bulat))
    }
}

/** Bilah persen bulat dengan bayangan dalam di bawah isi (`inset 0 -3px 0`). */
@Composable
fun BilahPersen(
    nilai: Float,
    warna: Color,
    modifier: Modifier = Modifier,
    bayangan: Color? = null,
    trek: Color = PytWarna.pilihanGaris,
    tinggi: Dp = 12.dp,
) {
    Box(modifier.height(tinggi).background(trek, PytBentuk.pill)) {
        if (nilai > 0f) {
            Box(
                Modifier.fillMaxWidth(nilai.coerceIn(0f, 1f)).fillMaxHeight()
                    .background(warna, PytBentuk.pill)
                    .then(if (bayangan != null) Modifier.bayanganDalam(bayangan, 3.dp) else Modifier),
            )
        }
    }
}

/** `box-shadow: inset 0 -Ypx 0 warna`: pita di tepi bawah, dipotong mengikuti radius. */
fun Modifier.bayanganDalam(warna: Color, y: Dp, radius: Dp? = null): Modifier = drawBehind {
    val r = radius?.toPx() ?: (size.height / 2)
    val tinggi = y.toPx()
    clipRectBawah(tinggi) {
        drawRoundRect(warna, Offset.Zero, size, CornerRadius(r, r))
    }
}

private inline fun androidx.compose.ui.graphics.drawscope.DrawScope.clipRectBawah(
    tinggi: Float,
    aksi: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit,
) {
    drawContext.canvas.save()
    drawContext.canvas.clipRect(0f, size.height - tinggi, size.width, size.height)
    aksi()
    drawContext.canvas.restore()
}

/** Lingkaran inisial akun (Main.dc.html 34 dp, Statistik.dc.html 84 dp). */
@Composable
fun AvatarInisial(nama: String, ukuran: Dp, ukuranHuruf: TextUnit, modifier: Modifier = Modifier) {
    Box(modifier.size(ukuran).background(PytWarna.primer, PytBentuk.bulat), contentAlignment = Alignment.Center) {
        Text(nama.take(1).uppercase(), style = teks(ukuranHuruf, FontWeight.Black), color = PytWarna.permukaan)
    }
}

/** Avatar akun: [foto] pilihan pengguna bila ada, selain itu lingkaran inisial [nama]. */
@Composable
fun AvatarProfil(nama: String, foto: FotoProfil?, ukuran: Dp, ukuranHuruf: TextUnit, modifier: Modifier = Modifier) {
    if (foto == null) {
        AvatarInisial(nama, ukuran, ukuranHuruf, modifier)
    } else {
        Image(
            painterResource(gambarFotoProfil(foto)), null,
            modifier.size(ukuran).clip(PytBentuk.bulat).background(PytWarna.permukaan, PytBentuk.bulat),
            contentScale = ContentScale.Crop,
        )
    }
}

/** Gambar foto profil di `drawable-nodpi`. */
@DrawableRes
fun gambarFotoProfil(foto: FotoProfil): Int = when (foto) {
    FotoProfil.PYT -> R.drawable.profile_pyt
    FotoProfil.KHAI -> R.drawable.profile_khai
    FotoProfil.MIRA -> R.drawable.profile_mira
    FotoProfil.RIN -> R.drawable.profile_rin
}

/** Gambar lencana P1 (Aset_Visual.md §6). Kode tak dikenal memakai bentuk Baru Menetas. */
@DrawableRes
fun gambarLencana(kode: String, terbuka: Boolean): Int = when (kode) {
    "bab1" -> if (terbuka) R.drawable.badge_bab1 else R.drawable.badge_bab1_terkunci
    "bab2" -> if (terbuka) R.drawable.badge_bab2 else R.drawable.badge_bab2_terkunci
    "bab3" -> if (terbuka) R.drawable.badge_bab3 else R.drawable.badge_bab3_terkunci
    "bab4" -> if (terbuka) R.drawable.badge_bab4 else R.drawable.badge_bab4_terkunci
    "reuni" -> if (terbuka) R.drawable.badge_reuni else R.drawable.badge_reuni_terkunci
    "streak3" -> if (terbuka) R.drawable.badge_streak3 else R.drawable.badge_streak3_terkunci
    "streak7" -> if (terbuka) R.drawable.badge_streak7 else R.drawable.badge_streak7_terkunci
    "tanpa_cela" -> if (terbuka) R.drawable.badge_tanpa_cela else R.drawable.badge_tanpa_cela_terkunci
    else -> if (terbuka) R.drawable.badge_baru_menetas else R.drawable.badge_baru_menetas_terkunci
}

/**
 * Medali lencana dari artboard Rive medali. Terbuka: berwarna dengan animasi `kedip`. Terkunci (uji perangkat
 * 2026-12-06: gambar PNG lama terlihat seperti versi lama): medali Rive yang sama, abu-abu, dijeda, dan diberi
 * gembok. Gambar diam dipakai bila animasi dimatikan, artboard tidak ada, atau Android < 12 (tanpa RenderEffect).
 */
@Composable
fun MedaliLencana(kode: String, terbuka: Boolean, modifier: Modifier = Modifier) {
    val diam: @Composable () -> Unit = {
        Box(modifier, contentAlignment = Alignment.Center) {
            Image(painterResource(gambarLencana(kode, terbuka)), null, Modifier.fillMaxSize(UKURAN_GAMBAR_MEDALI))
        }
    }
    val artboard = RiveKontrak.Artboard.MEDALI[kode]
    val bisaAbu = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    if (artboard == null || !LocalTampilan.current.animasiPyt || (!terbuka && !bisaAbu)) {
        diam()
        return
    }
    if (terbuka) {
        RiveArtboard(RiveKontrak.Berkas.PYT, artboard, modifier, cadangan = diam)
        return
    }
    Box(modifier) {
        RiveArtboard(
            RiveKontrak.Berkas.PYT, artboard,
            Modifier.fillMaxSize().graphicsLayer {
                renderEffect = efekAbu
                alpha = ALFA_MEDALI_TERKUNCI
            },
            jeda = true, cadangan = diam,
        )
        Box(
            Modifier.align(BiasAlignment(0.62f, 0.22f)).fillMaxSize(0.3f)
                .background(PytWarna.permukaan, PytBentuk.bulat).padding(3.dp)
                .background(PytWarna.nodeTerkunciTeks, PytBentuk.bulat),
            contentAlignment = Alignment.Center,
        ) { IkonGaris(PytIkon.kunci, null, PytWarna.permukaan, Modifier.fillMaxSize(0.55f)) }
    }
}

/** Saturasi 0 untuk medali terkunci (API 31+). */
private val efekAbu by lazy {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        android.graphics.RenderEffect.createColorFilterEffect(
            android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix().apply { setSaturation(0f) }),
        ).asComposeRenderEffect()
    } else null
}

private const val ALFA_MEDALI_TERKUNCI = 0.75f

/** Gambar diam lencana mengisi kotak penuh agar ukurannya setara medali Rive (uji perangkat 2026-12-06). */
private const val UKURAN_GAMBAR_MEDALI = 1f

/** Nama pilihan target (Onboarding.dc.html). */
@Composable
fun namaTarget(p: PilihanTarget): String = stringResource(
    when (p) {
        PilihanTarget.SANTAI -> R.string.target_santai
        PilihanTarget.BIASA -> R.string.target_biasa
        PilihanTarget.SERIUS -> R.string.target_serius
        PilihanTarget.INTENS -> R.string.target_intens
    },
)

/** Jam pengingat `19.00` (format Indonesia). */
fun formatJam(menit: Int): String = "%02d.%02d".format(menit / 60, menit % 60)

/** Baris yang bisa diketuk, tinggi minimal 48 dp. */
fun Modifier.barisKetuk(onClick: () -> Unit, role: Role = Role.Button): Modifier = this.ketukBersuara(role = role, onClick = onClick)
