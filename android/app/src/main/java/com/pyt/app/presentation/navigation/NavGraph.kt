package com.pyt.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pyt.app.presentation.kosong.KosongScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Rute.Kosong) {
        composable<Rute.Kosong> { KosongScreen() }
    }
}
