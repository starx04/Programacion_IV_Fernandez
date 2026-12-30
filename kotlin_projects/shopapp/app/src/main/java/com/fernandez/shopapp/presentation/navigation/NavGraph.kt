package com.fernandez.shopapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.ui.auth.LoginScreen
import com.fernandez.shopapp.presentation.ui.auth.RegisterScreen
import com.fernandez.shopapp.presentation.ui.home.SessionHomeScreen
import com.fernandez.shopapp.presentation.viewmodel.AuthViewModel
import com.fernandez.shopapp.presentation.viewmodel.SessionState

/**
 * Raíz de la navegación. La sesión decide la pantalla:
 *  - Checking  -> carga mientras se lee el DataStore (evita mostrar el login un instante)
 *  - LoggedOut -> login / registro
 *  - LoggedIn  -> home
 * Si la sesión cambia (login, logout o refresh vencido) se navega limpiando el back stack,
 * para que "atrás" no regrese a una pantalla de la otra sección.
 */
@Composable
fun ShopNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel(),
) {
    val session by authViewModel.session.collectAsStateWithLifecycle()
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (session == SessionState.Checking) {
        LoadingScreen("Verificando sesión…")
        return
    }
    val loggedIn = session is SessionState.LoggedIn

    // Se calcula una sola vez: los cambios posteriores los maneja el LaunchedEffect.
    val startDestination = remember { if (loggedIn) Screen.Home.route else Screen.Login.route }

    LaunchedEffect(loggedIn) {
        val target = if (loggedIn) Screen.Home.route else Screen.Login.route
        val current = navController.currentDestination?.route
        val inAuthSection = current == Screen.Login.route || current == Screen.Register.route
        if (current != null && inAuthSection == !loggedIn) return@LaunchedEffect
        authViewModel.clearError()
        navController.navigate(target) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = uiState,
                onLogin = authViewModel::login,
                onGoToRegister = {
                    authViewModel.clearError()
                    navController.navigate(Screen.Register.route)
                },
                onFieldChanged = authViewModel::clearError,
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = uiState,
                onRegister = authViewModel::register,
                onGoToLogin = {
                    authViewModel.clearError()
                    // Vuelve al login existente en vez de apilar otro.
                    if (!navController.popBackStack(Screen.Login.route, inclusive = false)) {
                        navController.navigate(Screen.Login.route) { popUpTo(0) }
                    }
                },
                onFieldChanged = authViewModel::clearError,
            )
        }
        composable(Screen.Home.route) {
            val user = (session as? SessionState.LoggedIn)?.user
            if (user != null) SessionHomeScreen(user = user, onLogout = authViewModel::logout)
        }
    }
}
