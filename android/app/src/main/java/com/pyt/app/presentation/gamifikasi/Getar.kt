package com.pyt.app.presentation.gamifikasi

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** Getar singkat saat [salah] berubah menjadi true, bila Getaran aktif di Pengaturan. */
@Composable
fun GetarSaatSalah(salah: Boolean) {
    val haptik = LocalHapticFeedback.current
    val boleh = LocalTampilan.current.getaran
    LaunchedEffect(salah) {
        if (salah && boleh) haptik.performHapticFeedback(HapticFeedbackType.Reject)
    }
}
