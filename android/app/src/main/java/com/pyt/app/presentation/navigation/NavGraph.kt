package com.pyt.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pyt.app.presentation.cerita.CeritaScreen
import com.pyt.app.presentation.loading.LoadingScreen
import com.pyt.app.presentation.loading.TujuanLoading
import com.pyt.app.presentation.masuk.MasukEmailScreen
import com.pyt.app.presentation.masuk.PilihMasukScreen
import com.pyt.app.presentation.masuk.TujuanMasuk
import com.pyt.app.presentation.misi.MisiScreen
import com.pyt.app.presentation.peta.PetaScreen
import com.pyt.app.presentation.pembuka.PembukaScreen
import com.pyt.app.presentation.pembuka.TujuanPembuka
import com.pyt.app.presentation.latihan.LatihanScreen
import com.pyt.app.presentation.puzzle.NavigasiPuzzle
import com.pyt.app.presentation.puzzle.PuzzleScreen
import com.pyt.app.presentation.ringkasan.RingkasanScreen

/** Alur docs/02 §Navigasi. */
@Composable
fun NavGraph(sesi: SesiViewModel = hiltViewModel()) {
    val nav = rememberNavController()

    // Keluar, atau token refresh ditolak server: kembali ke PilihMasuk dari layar mana pun.
    val sudahMasuk by sesi.sudahMasuk.collectAsStateWithLifecycle()
    var pernahMasuk by remember { mutableStateOf(false) }
    LaunchedEffect(sudahMasuk) {
        when (sudahMasuk) {
            true -> pernahMasuk = true
            false -> if (pernahMasuk) {
                pernahMasuk = false
                nav.navigate(Rute.PilihMasuk) { popUpTo(nav.graph.id) { inclusive = true } }
            }
            null -> Unit
        }
    }

    NavHost(navController = nav, startDestination = Rute.Loading) {
        composable<Rute.Loading> {
            LoadingScreen(keTujuan = { tujuan ->
                val ke: Rute = if (tujuan == TujuanLoading.PETA) Rute.Peta else Rute.PilihMasuk
                nav.navigate(ke) { popUpTo<Rute.Loading> { inclusive = true } }
            })
        }
        composable<Rute.PilihMasuk> {
            PilihMasukScreen(
                keEmail = { nav.navigate(Rute.MasukEmail) },
                keTujuan = { nav.setelahMasuk(it) },
            )
        }
        composable<Rute.MasukEmail> {
            MasukEmailScreen(kembali = { nav.popBackStack() }, keTujuan = { nav.setelahMasuk(it) })
        }
        composable<Rute.Cerita> {
            CeritaScreen(keMisiPertama = {
                // Peta di bawah Misi agar tombol tutup Misi kembali ke Peta.
                nav.navigate(Rute.Peta) { popUpTo<Rute.Cerita> { inclusive = true } }
                nav.navigate(Rute.Pembuka(Rute.LEVEL_PERTAMA))
            })
        }
        composable<Rute.Peta> {
            PetaScreen(keMisi = { levelId -> nav.navigate(Rute.Pembuka(levelId)) })
        }
        composable<Rute.Pembuka> {
            PembukaScreen(
                keTujuan = { levelId, tujuan ->
                    val ke: Rute = if (tujuan == TujuanPembuka.LATIHAN) Rute.Latihan(levelId) else Rute.Misi(levelId)
                    nav.navigate(ke) { popUpTo<Rute.Pembuka> { inclusive = true } }
                },
                tutup = { nav.kePeta() },
            )
        }
        composable<Rute.Latihan> {
            LatihanScreen(
                keMisi = { levelId -> nav.navigate(Rute.Misi(levelId)) { popUpTo<Rute.Latihan> { inclusive = true } } },
                tutup = { nav.kePeta() },
            )
        }
        composable<Rute.Misi> {
            MisiScreen(
                keSusun = { levelId, soal ->
                    nav.navigate(Rute.Puzzle(levelId, soal)) { popUpTo<Rute.Misi> { inclusive = true } }
                },
                tutup = { nav.kePeta() },
            )
        }
        composable<Rute.Puzzle> {
            PuzzleScreen(keNavigasi = { n ->
                when (n) {
                    NavigasiPuzzle.KePeta -> nav.kePeta()
                    is NavigasiPuzzle.KeMisi -> nav.navigate(Rute.Misi(n.levelId, n.soal)) { popUpTo<Rute.Puzzle> { inclusive = true } }
                    is NavigasiPuzzle.KeRingkasan -> nav.navigate(Rute.Ringkasan(n.levelId)) { popUpTo<Rute.Peta>() }
                }
            })
        }
        composable<Rute.Ringkasan> {
            RingkasanScreen(kePeta = { nav.kePeta() })
        }
    }
}

private fun NavController.kePeta() {
    if (!popBackStack<Rute.Peta>(inclusive = false)) {
        navigate(Rute.Peta) { popUpTo(graph.id) { inclusive = true } }
    }
}

private fun NavController.setelahMasuk(tujuan: TujuanMasuk) {
    val ke: Rute = if (tujuan == TujuanMasuk.PETA) Rute.Peta else Rute.Cerita
    navigate(ke) { popUpTo(graph.id) { inclusive = true } }
}
