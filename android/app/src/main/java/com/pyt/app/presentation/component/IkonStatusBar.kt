package com.pyt.app.presentation.component

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Ikon status bar terang selama layar ini tampil, lalu dikembalikan saat layar ditutup.
 * Dipakai di atas panggung level yang gelap (uji perangkat 2026-12-04: ikon gelap tak terbaca di L06).
 */
@Composable
fun IkonStatusBarTerang(aktif: Boolean = true) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val window = LocalContext.current.cariActivity()?.window ?: return
    DisposableEffect(aktif, window) {
        val kontrol = WindowCompat.getInsetsController(window, view)
        val sebelum = kontrol.isAppearanceLightStatusBars
        kontrol.isAppearanceLightStatusBars = if (aktif) false else sebelum
        onDispose { kontrol.isAppearanceLightStatusBars = sebelum }
    }
}

private tailrec fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}
