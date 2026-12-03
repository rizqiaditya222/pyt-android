package com.pyt.app.presentation.gamifikasi

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.core.content.ContextCompat

/**
 * Meminta POST_NOTIFICATIONS di API 33+ sebelum pengingat dinyalakan (docs/08 M11).
 * Fungsi yang dikembalikan memanggil [onHasil] dengan true bila notifikasi boleh tampil.
 */
@Composable
fun rememberMintaIzinNotifikasi(onHasil: (Boolean) -> Unit): () -> Unit {
    val hasil = rememberUpdatedState(onHasil)
    if (LocalInspectionMode.current || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return { hasil.value(true) }
    }
    val context = LocalContext.current
    val peluncur = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasil.value(it) }
    return {
        val sudah = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (sudah) hasil.value(true) else peluncur.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
