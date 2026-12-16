package com.ute.movilstore.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.movilstore.ui.ajustes.PantallaAjustes
import com.ute.movilstore.ui.hardware.DashboardHardware
import com.ute.movilstore.ui.hardware.gps.PantallaGPS
import com.ute.movilstore.ui.hardware.sensores.PantallaSensores
import com.ute.movilstore.ui.multimedia.PantallaMultimedia
import com.ute.movilstore.ui.registro.PantallaRegistroEquipo

@Composable
fun MovilStoreNavGraph() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "dashboard") {
        composable("dashboard") { PantallaDashboard(navController) }
        composable("gps")       { PantallaGPS() }
        composable("sensores")  { PantallaSensores() }
        composable("hardware")  { DashboardHardware() }
        composable("ajustes")   { PantallaAjustes() }    // ← nuevo (p19)
        composable("multimedia") { PantallaMultimedia() }
        composable("registro")   { PantallaRegistroEquipo() }
    }
}

