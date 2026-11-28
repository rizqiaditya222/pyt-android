package com.pyt.app.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Radius dari docs/03 §Bentuk: 10, 12, 14, 16, 18, 22, 26, 28 dp dan pill penuh. */
object PytBentuk {
    val r10 = RoundedCornerShape(10.dp)
    val r12 = RoundedCornerShape(12.dp)
    val r14 = RoundedCornerShape(14.dp)
    val r16 = RoundedCornerShape(16.dp)
    val r18 = RoundedCornerShape(18.dp)
    val r22 = RoundedCornerShape(22.dp)
    val r26 = RoundedCornerShape(26.dp)
    val r28 = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(percent = 50)
    val bulat = CircleShape

    /** Lembar bawah: 28 dp hanya di sudut atas. */
    val lembarBawah = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    /** Balon ucapan: sudut kiri bawah 4 dp. */
    val balonUcapan = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
}
