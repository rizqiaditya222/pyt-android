package com.pyt.app.presentation.component

import androidx.compose.runtime.staticCompositionLocalOf
import com.pyt.app.domain.log.PencatatLog

/** Pencatat log untuk komponen bersama (mis. tombol nonaktif). Diisi NavGraph; bawaan tidak mencatat (Preview, test). */
val LocalPencatatLog = staticCompositionLocalOf<PencatatLog> { PencatatLog.Kosong }
