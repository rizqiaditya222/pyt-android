package com.pyt.app.presentation.navigation

import kotlinx.serialization.Serializable

/** Rute navigasi. Bertambah per milestone sesuai docs/02 §Navigasi. */
sealed interface Rute {
    /** Layar kosong bertema (M0). Diganti Loading di M2. */
    @Serializable
    data object Kosong : Rute
}
