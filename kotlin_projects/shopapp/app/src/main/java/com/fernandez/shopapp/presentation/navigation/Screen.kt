package com.fernandez.shopapp.presentation.navigation

/** Rutas de la app. Las demás pantallas se agregan en los siguientes checkpoints. */
sealed class Screen(val route: String) {
    // Autenticación
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Con sesión iniciada
    data object Home : Screen("home")
}
