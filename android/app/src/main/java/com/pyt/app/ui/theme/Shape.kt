package com.pyt.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Radius dari docs/03 §Bentuk: 10, 12, 14, 16, 18, 22, 26, 28 dp dan pill penuh. */
object PytBentuk {
    val r4 = RoundedCornerShape(4.dp)
    val r6 = RoundedCornerShape(6.dp)
    val r8 = RoundedCornerShape(8.dp)
    val r10 = RoundedCornerShape(10.dp)
    val r12 = RoundedCornerShape(12.dp)
    val r14 = RoundedCornerShape(14.dp)
    val r16 = RoundedCornerShape(16.dp)
    val r18 = RoundedCornerShape(18.dp)
    val r20 = RoundedCornerShape(20.dp)
    val r22 = RoundedCornerShape(22.dp)
    val r24 = RoundedCornerShape(24.dp)
    val r26 = RoundedCornerShape(26.dp)
    val r28 = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(percent = 50)
    val bulat = CircleShape

    /** Lembar bawah: 28 dp hanya di sudut atas. */
    val lembarBawah = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    /** Kepala putih layar M11 (Lencana, Pengaturan): bawah membulat 28. */
    val lembarBawahTerbalik = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
    /** Bilah navigasi bawah (Main.dc.html). */
    val bilahNav = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    /** Balon ucapan: sudut kiri bawah 4 dp. */
    /** Balon Beranda yang menunjuk ke kanan bawah (Main.dc.html `20px 20px 4px 20px`). */
    val balonKanan = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp)
    val balonUcapan = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp)

    /** Balon ucapan dengan ekor di kanan bawah, saat Pyt di sisi kanan panggung (2026-12-07). */
    val balonUcapanKanan = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp)
}
