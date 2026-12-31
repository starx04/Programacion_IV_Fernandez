package com.fernandez.shopapp.presentation.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fernandez.shopapp.domain.model.LoggedUser
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.PlaceholderScreen
import com.fernandez.shopapp.presentation.ui.auth.LoginScreen
import com.fernandez.shopapp.presentation.ui.auth.RegisterScreen
import com.fernandez.shopapp.presentation.ui.uipublic.catalog.CatalogScreen
import com.fernandez.shopapp.presentation.ui.uipublic.home.HomeScreen
import com.fernandez.shopapp.presentation.viewmodel.AuthViewModel
import com.fernandez.shopapp.presentation.viewmodel.CartViewModel
import com.fernandez.shopapp.presentation.viewmodel.SessionState
import com.fernandez.shopapp.theme.Background

/** Raíz de la navegación: espera a leer la sesión guardada antes de crear el grafo. */
@Composable
fun ShopNavGraph(
    authViewModel: AuthViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
) {
    val session by authViewModel.session.collectAsStateWithLifecycle()
    if (session == SessionState.Checking) {
        LoadingScreen("Verificando sesión…")
        return
    }
    ShopNavContent((session as? SessionState.LoggedIn)?.user, authViewModel, cartViewModel)
}

/**
 * Zonas de la app: autenticación, tienda (cliente) y administración (staff).
 * La sesión decide la zona: si cambia (login, logout o refresh vencido) se navega limpiando el
 * back stack, para que "atrás" no regrese a una pantalla de otra zona.
 */
@Composable
private fun ShopNavContent(
    user: LoggedUser?,
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
    navController: NavHostController = rememberNavController(),
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val cart by cartViewModel.cart.collectAsStateWithLifecycle()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    val start = Screen.startFor(loggedIn = user != null, isStaff = user?.isStaff == true)
    // El destino inicial se fija una sola vez: si cambiara, NavHost recrearía todo el grafo.
    val initialStart = remember { start.route }

    LaunchedEffect(user?.id) {
        val current = navController.currentDestination?.route ?: return@LaunchedEffect
        // Al girar la pantalla el efecto se repite: si ya está en la zona correcta no se navega.
        if ((current in Screen.auth) == (user == null)) return@LaunchedEffect
        authViewModel.clearError()
        // El carrito es de quien cerró sesión, no del siguiente usuario.
        if (user == null) cartViewModel.clearCart()
        navController.navigate(start.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    // Cambia de pestaña conservando el estado de cada una (scroll, filtros...).
    val openTab: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(Screen.Home.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val openProduct: (Int) -> Unit = { id -> navController.navigate(Screen.Product.createRoute(id)) }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            if (currentRoute in Screen.withBottomBar) {
                BottomNavBar(currentRoute, cartCount = cart.totalItems, onSelect = openTab)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = initialStart,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {
            // ── Autenticación ──
            composable(Screen.Login.route) {
                LoginScreen(
                    uiState = uiState,
                    onLogin = authViewModel::login,
                    onGoToRegister = {
                        authViewModel.clearError()
                        navController.navigate(Screen.Register.route) { launchSingleTop = true }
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
                        navController.popBackStack(Screen.Login.route, inclusive = false)
                    },
                    onFieldChanged = authViewModel::clearError,
                )
            }

            // ── Tienda ──
            composable(Screen.Home.route) {
                HomeScreen(
                    username = user?.username.orEmpty(),
                    onProductClick = openProduct,
                    onCatalogClick = { openTab(Screen.Catalog) },
                )
            }
            composable(Screen.Catalog.route) { CatalogScreen(onProductClick = openProduct) }
            composable(
                Screen.Product.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { PlaceholderScreen("Detalle de producto", "Disponible en el checkpoint 05") }
            composable(Screen.Cart.route) {
                PlaceholderScreen("Carrito", "Disponible en el checkpoint 05")
            }

            // ── Cliente ──
            composable(Screen.Orders.route) {
                PlaceholderScreen("Mis pedidos", "Disponible en el checkpoint 06")
            }
            composable(Screen.Profile.route) {
                PlaceholderScreen("Mi perfil", user?.email.orEmpty(), "Cerrar sesión", authViewModel::logout)
            }

            // ── Administración ──
            composable(Screen.AdminDashboard.route) {
                PlaceholderScreen("Panel de administración", "Disponible en el checkpoint 07", "Cerrar sesión", authViewModel::logout)
            }
        }
    }
}
