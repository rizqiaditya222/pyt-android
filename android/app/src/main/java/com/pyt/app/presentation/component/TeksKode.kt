package com.pyt.app.presentation.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.pyt.app.domain.model.pecahTeksBerkode
import com.pyt.app.ui.theme.JetBrainsMono
import com.pyt.app.ui.theme.PytWarna
import com.pyt.app.ui.theme.TANPA_LIGATUR

/**
 * Teks data level dengan kode bertanda backtick: kode ditampilkan JetBrains Mono (docs/05).
 */
fun teksBerkode(teks: String, warnaKode: Color = Color.Unspecified): AnnotatedString = buildAnnotatedString {
    pecahTeksBerkode(teks).forEach { p ->
        if (p.kode) withStyle(SpanStyle(fontFamily = JetBrainsMono, fontFeatureSettings = TANPA_LIGATUR, color = warnaKode)) { append(p.teks) }
        else append(p.teks)
    }
}

/** Kata kunci yang diwarnai. Bertambah saat level baru memakai perintah baru. */
private val KATA_KUNCI = setOf("print", "if", "else", "elif", "for", "in", "range", "while", "True", "False")

private val polaToken = Regex("\"[^\"]*\"|'[^']*'|[A-Za-z_][A-Za-z0-9_]*|.", RegexOption.DOT_MATCHES_ALL)

/**
 * Pewarnaan sintaks sederhana untuk satu baris kode: kata kunci biru, string jingga.
 * Bila [sorot] diisi, token yang sama persis diberi latar merah (token penyebab, Salah/Galat).
 */
fun kodeBerwarna(kode: String, warnaDasar: Color = PytWarna.teks, sorot: String? = null): AnnotatedString =
    buildAnnotatedString {
        var sudahSorot = false
        polaToken.findAll(kode).forEach { m ->
            val t = m.value
            when {
                !sudahSorot && sorot != null && t == sorot -> {
                    sudahSorot = true
                    withStyle(SpanStyle(background = PytWarna.galat, color = PytWarna.permukaan)) { append(" $t ") }
                }
                t.length >= 2 && (t.first() == '"' || t.first() == '\'') ->
                    withStyle(SpanStyle(color = PytWarna.kodeString)) { append(t) }
                t in KATA_KUNCI -> withStyle(SpanStyle(color = PytWarna.kodeKeyword)) { append(t) }
                else -> withStyle(SpanStyle(color = warnaDasar)) { append(t) }
            }
        }
    }

/** Kode tanpa warna sintaks (baris redup). */
fun kodePolos(kode: String, warna: Color): AnnotatedString =
    buildAnnotatedString { withStyle(SpanStyle(color = warna)) { append(kode) } }
