package com.pyt.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val skemaWarna = lightColorScheme(
    primary = PytWarna.primer,
    onPrimary = PytWarna.permukaan,
    secondary = PytWarna.kuning,
    onSecondary = PytWarna.teks,
    background = PytWarna.latarLangit,
    onBackground = PytWarna.teks,
    surface = PytWarna.permukaan,
    onSurface = PytWarna.teks,
    onSurfaceVariant = PytWarna.teksSekunder,
    error = PytWarna.galat,
    onError = PytWarna.permukaan,
)

private val tipografi = Typography(
    headlineLarge = PytTeks.judulBesar,
    headlineMedium = PytTeks.judulLayar,
    titleLarge = PytTeks.judulLembar,
    bodyLarge = PytTeks.narasi,
    bodyMedium = PytTeks.isiLembar,
    labelLarge = PytTeks.label,
    labelMedium = PytTeks.labelKecil,
)

/**
 * Tema Pyt. Hanya tema terang: mode gelap dimatikan sampai diputuskan di M6 (docs/07).
 * Komponen Pyt memakai [PytWarna], [PytTeks], [PytBentuk], dan [PytBayangan] secara langsung.
 * Skema Material diisi agar komponen Material bawaan tetap serasi.
 */
@Composable
fun PytTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = skemaWarna, typography = tipografi, content = content)
}
