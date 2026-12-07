package com.pyt.app.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.pyt.app.presentation.component.LocalPencatatLog
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.pyt.app.R
import com.pyt.app.presentation.beranda.BeriMakanScreen
import com.pyt.app.presentation.beranda.BerandaScreen
import com.pyt.app.presentation.cerita.CeritaScreen
import com.pyt.app.presentation.gamifikasi.LocalTampilan
import com.pyt.app.presentation.gamifikasi.PenyediaSuara
import com.pyt.app.presentation.latihan.LatihanScreen
import com.pyt.app.presentation.lencana.LencanaScreen
import com.pyt.app.presentation.loading.LoadingScreen
import com.pyt.app.presentation.loading.TujuanLoading
import com.pyt.app.presentation.masuk.MasukScreen
import com.pyt.app.presentation.masuk.TujuanMasuk
import com.pyt.app.presentation.misi.MisiScreen
import com.pyt.app.presentation.onboarding.OnboardingScreen
import com.pyt.app.presentation.pembuka.PembukaScreen
import com.pyt.app.presentation.pembuka.TujuanPembuka
import com.pyt.app.presentation.materi.MateriScreen
import com.pyt.app.presentation.pengaturan.PengaturanScreen
import com.pyt.app.presentation.peta.PetaScreen
import com.pyt.app.presentation.profil.ProfilScreen
import com.pyt.app.presentation.puzzle.NavigasiPuzzle
import com.pyt.app.presentation.puzzle.PuzzleScreen
import com.pyt.app.presentation.ringkasan.RingkasanScreen
import com.pyt.app.presentation.kamus.KamusScreen
import com.pyt.app.presentation.kamus.KartuKamusScreen
import com.pyt.app.presentation.peringkat.PeringkatScreen
import com.pyt.app.presentation.review.ReviewScreen
import com.pyt.app.presentation.sesisoal.JenisSesi
import com.pyt.app.presentation.sesisoal.SesiSoalScreen
import com.pyt.app.presentation.tantangan.TantanganScreen

/** Alur docs/02 §Navigasi, ditambah tab bilah bawah (M11, K15). */
@Composable
fun NavGraph(sesi: SesiViewModel = hiltViewModel(), tampilanVm: TampilanViewModel = hiltViewModel()) {
    val nav = rememberNavController()
    val tampilan by tampilanVm.tampilan.collectAsStateWithLifecycle()
    val pengaturan by tampilanVm.pengaturan.collectAsStateWithLifecycle()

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

    val entri by nav.currentBackStackEntryAsState()
    val tab = Tab.dari(entri?.destination)

    // Log aktivitas: satu titik untuk semua perubahan layar.
    val pelacak = remember(sesi.pencatat) { PelacakLayar(sesi.pencatat) }
    val sentuhan = remember(sesi.pencatat) { DeteksiSentuhan(sesi.pencatat) }
    LaunchedEffect(entri) {
        val e = entri ?: return@LaunchedEffect
        pelacak.tujuanBerubah(e.id, e.destination.route, nav.currentBackStack.value.map { it.id }.toSet(), tab != null)
        sentuhan.mulaiUlang()
    }
    val pemilikSiklus = LocalLifecycleOwner.current
    DisposableEffect(pemilikSiklus, sentuhan) {
        val pengamat = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_STOP -> sentuhan.keLatar()
                Lifecycle.Event.ON_START -> sentuhan.kembaliKeDepan()
                else -> Unit
            }
        }
        pemilikSiklus.lifecycle.addObserver(pengamat)
        onDispose { pemilikSiklus.lifecycle.removeObserver(pengamat) }
    }

    CompositionLocalProvider(LocalTampilan provides tampilan, LocalPencatatLog provides sesi.pencatat) { PenyediaSuara(tampilan.efekSuara) {
        Column(Modifier.fillMaxSize().deteksiSentuhan(sentuhan)) {
            // Saat bilah bawah tampil, bilah itu yang memakai inset navigasi; layar di atasnya tidak.
            Box(Modifier.weight(1f).then(if (tab != null) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier)) {
                NavHost(navController = nav, startDestination = Rute.Loading) {
                    composable<Rute.Loading> {
                        LoadingScreen(keTujuan = { tujuan ->
                            val ke: Rute = if (tujuan == TujuanLoading.PETA) Rute.Beranda else Rute.PilihMasuk
                            nav.navigate(ke) { popUpTo<Rute.Loading> { inclusive = true } }
                        })
                    }
                    composable<Rute.PilihMasuk> {
                        MasukScreen(keTujuan = { nav.setelahMasuk(it) })
                    }
                    composable<Rute.Cerita> {
                        CeritaScreen(keMisiPertama = {
                            if (pengaturan?.onboardingSelesai == true) {
                                nav.keLevelPertama()
                            } else {
                                nav.navigate(Rute.Onboarding(keLevelPertama = true)) { popUpTo<Rute.Cerita> { inclusive = true } }
                            }
                        })
                    }
                    composable<Rute.Onboarding> { e ->
                        val keLevel = e.toRoute<Rute.Onboarding>().keLevelPertama
                        OnboardingScreen(selesai = { if (keLevel) nav.keLevelPertama() else nav.popBackStack() })
                    }

                    // Tab
                    composable<Rute.Beranda> {
                        BerandaScreen(
                            keLevel = { nav.navigate(Rute.Pembuka(it)) },
                            keProfil = { nav.keTab(Tab.PROFIL) },
                            keLencana = { nav.navigate(Rute.Lencana) },
                            keOnboarding = { nav.navigate(Rute.Onboarding()) { launchSingleTop = true } },
                            keReview = { nav.keTab(Tab.LATIHAN) },
                            keTantangan = { nav.navigate(Rute.Tantangan) },
                            keKamus = { nav.navigate(Rute.Kamus) },
                            keBeriMakan = { nav.navigate(Rute.BeriMakan) },
                        )
                    }
                    composable<Rute.Peta> {
                        PetaScreen(keMisi = { nav.navigate(Rute.Pembuka(it)) })
                    }
                    composable<Rute.LatihanTab> {
                        ReviewScreen(mulai = { bab -> nav.navigate(Rute.SesiSoal(JenisSesi.REVIEW.name, bab = bab)) })
                    }
                    composable<Rute.Peringkat> { PeringkatScreen() }
                    composable<Rute.Profil> {
                        ProfilScreen(
                            kePengaturan = { nav.navigate(Rute.Pengaturan) },
                            keMain = { nav.keTab(Tab.PETA) },
                            keBeriMakan = { nav.navigate(Rute.BeriMakan) },
                        )
                    }
                    composable<Rute.Lencana> { LencanaScreen(kembali = { nav.popBackStack() }) }
                    composable<Rute.Pengaturan> { PengaturanScreen(kembali = { nav.popBackStack() }) }
                    composable<Rute.BeriMakan> { BeriMakanScreen(kembali = { nav.popBackStack() }, keLevel = { nav.keTab(Tab.PETA) }) }

                    // M12: Tantangan Harian, Kamus, dan sesi soal Review/Tantangan.
                    composable<Rute.Tantangan> {
                        TantanganScreen(
                            kembali = { nav.popBackStack() },
                            mulai = { nav.navigate(Rute.SesiSoal(JenisSesi.TANTANGAN.name)) },
                        )
                    }
                    composable<Rute.Kamus> {
                        KamusScreen(kembali = { nav.popBackStack() }, buka = { nav.navigate(Rute.KartuKamus(it)) })
                    }
                    composable<Rute.KartuKamus> {
                        KartuKamusScreen(
                            kembali = { nav.popBackStack() },
                            latih = { nav.navigate(Rute.SesiSoal(JenisSesi.REVIEW.name, konsep = it)) },
                        )
                    }
                    composable<Rute.SesiSoal> { SesiSoalScreen(tutup = { nav.popBackStack() }) }

                    // Satu level: Pembuka → Materi → Latihan → Misi → Puzzle → Sesi Selesai
                    composable<Rute.Pembuka> {
                        PembukaScreen(
                            keTujuan = { levelId, tujuan ->
                                nav.navigate(Rute.Materi(levelId, keMisi = tujuan == TujuanPembuka.MISI)) {
                                    popUpTo<Rute.Pembuka> { inclusive = true }
                                }
                            },
                            tutup = { nav.keAkar() },
                        )
                    }
                    composable<Rute.Materi> {
                        MateriScreen(
                            keSoal = { levelId, keMisi ->
                                val ke: Rute = if (keMisi) Rute.Misi(levelId) else Rute.Latihan(levelId)
                                nav.navigate(ke) { popUpTo<Rute.Materi> { inclusive = true } }
                            },
                            tutup = { nav.keAkar() },
                        )
                    }
                    composable<Rute.Latihan> {
                        LatihanScreen(
                            keMisi = { levelId -> nav.navigate(Rute.Misi(levelId)) { popUpTo<Rute.Latihan> { inclusive = true } } },
                            tutup = { nav.keAkar() },
                        )
                    }
                    composable<Rute.Misi> {
                        MisiScreen(
                            keSusun = { levelId, soal ->
                                nav.navigate(Rute.Puzzle(levelId, soal)) { popUpTo<Rute.Misi> { inclusive = true } }
                            },
                            tutup = { nav.keAkar() },
                        )
                    }
                    composable<Rute.Puzzle> {
                        PuzzleScreen(keNavigasi = { n ->
                            when (n) {
                                NavigasiPuzzle.KePeta -> nav.keAkar()
                                is NavigasiPuzzle.KeMisi -> nav.navigate(Rute.Misi(n.levelId, n.soal)) { popUpTo<Rute.Puzzle> { inclusive = true } }
                                is NavigasiPuzzle.KeRingkasan -> {
                                    val akar = nav.akar()
                                    nav.navigate(Rute.Ringkasan(n.levelId)) {
                                        if (akar != null) popUpTo(akar) else popUpTo<Rute.Puzzle> { inclusive = true }
                                    }
                                }
                            }
                        })
                    }
                    composable<Rute.Ringkasan> {
                        RingkasanScreen(kePeta = { nav.keAkar() })
                    }
                }
            }
            if (tab != null) BilahNav(tab) { nav.keTab(it) }
        }
    } }
}

/** Pindah tab: tumpukan tiap tab disimpan, Beranda selalu di dasar (pola bottom nav Compose). */
private fun NavController.keTab(tab: Tab) {
    navigate(tab.rute) {
        popUpTo<Rute.Beranda> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Id tujuan tab tempat level dimulai. [keTab] selalu memotong tumpukan sampai Beranda, jadi di atas
 * Beranda paling banyak ada satu tab lain; tab itu yang dipilih bila ada. Null bila tidak ada tab.
 */
private fun NavController.akar(): Int? {
    val lain = Tab.entries.filter { it != Tab.BERANDA }
        .firstNotNullOfOrNull { tab -> runCatching { getBackStackEntry(tab.rute) }.getOrNull() }
    val entri = lain ?: runCatching { getBackStackEntry(Rute.Beranda) }.getOrNull()
    return entri?.destination?.id
}

/** Kembali ke tab tempat level dibuka (Beranda atau Peta). Tanpa tab di tumpukan: ke Beranda. */
private fun NavController.keAkar() {
    val id = akar()
    if (id == null || !popBackStack(id, inclusive = false)) {
        navigate(Rute.Beranda) { popUpTo(graph.id) { inclusive = true } }
    }
}

/** Setelah Cerita (dan Onboarding): Beranda di dasar, lalu Pembuka L01, agar tutup level kembali ke Beranda. */
private fun NavController.keLevelPertama() {
    navigate(Rute.Beranda) { popUpTo(graph.id) { inclusive = true } }
    navigate(Rute.Pembuka(Rute.LEVEL_PERTAMA))
}

private fun NavController.setelahMasuk(tujuan: TujuanMasuk) {
    val ke: Rute = if (tujuan == TujuanMasuk.PETA) Rute.Beranda else Rute.Cerita
    navigate(ke) { popUpTo(graph.id) { inclusive = true } }
}
