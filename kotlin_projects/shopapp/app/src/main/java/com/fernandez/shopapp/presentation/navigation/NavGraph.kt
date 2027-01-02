package com.fernandez.shopapp.presentation.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.fernandez.shopapp.presentation.components.StudentBar
import com.fernandez.shopapp.presentation.ui.admin.AdminScaffold
import com.fernandez.shopapp.presentation.ui.admin.categories.CategoriesAdminScreen
import com.fernandez.shopapp.presentation.ui.admin.dashboard.DashboardScreen
import com.fernandez.shopapp.presentation.ui.admin.notifications.SendNotificationScreen
import com.fernandez.shopapp.presentation.ui.admin.orders.OrderAdminDetailScreen
import com.fernandez.shopapp.presentation.ui.admin.orders.OrdersAdminScreen
import com.fernandez.shopapp.presentation.ui.admin.products.ProductsAdminScreen
import com.fernandez.shopapp.presentation.ui.admin.users.UsersAdminScreen
import com.fernandez.shopapp.presentation.ui.auth.ForgotPasswordScreen
import com.fernandez.shopapp.presentation.ui.auth.LoginScreen
import com.fernandez.shopapp.presentation.ui.auth.RegisterScreen
import com.fernandez.shopapp.presentation.ui.auth.ResetPasswordScreen
import com.fernandez.shopapp.presentation.ui.client.orders.OrderDetailScreen
import com.fernandez.shopapp.presentation.ui.client.orders.OrdersScreen
import com.fernandez.shopapp.presentation.ui.client.profile.ProfileScreen
import com.fernandez.shopapp.presentation.ui.uipublic.cart.CartBottomSheet
import com.fernandez.shopapp.presentation.ui.uipublic.catalog.CatalogScreen
import com.fernandez.shopapp.presentation.ui.uipublic.home.HomeScreen
import com.fernandez.shopapp.presentation.ui.uipublic.product.ProductDetailScreen
import com.fernandez.shopapp.presentation.viewmodel.AuthViewModel
import com.fernandez.shopapp.presentation.viewmodel.CartViewModel
import com.fernandez.shopapp.presentation.viewmodel.CheckoutState
import com.fernandez.shopapp.presentation.viewmodel.SessionState
import com.fernandez.shopapp.theme.Background
import kotlinx.coroutines.launch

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
    val checkout by cartViewModel.checkout.collectAsStateWithLifecycle()
    var showCart by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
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
        if (user == null) {
            showCart = false
            cartViewModel.clearCart()
        }
        navController.navigate(start.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(checkout) {
        val done = checkout as? CheckoutState.Success ?: return@LaunchedEffect
        showCart = false
        // Primero se limpia: si se gira la pantalla con el aviso visible, no debe repetirse.
        cartViewModel.resetCheckout()
        scope.launch {
            val result = snackbar.showSnackbar(
                "Pedido #${done.orderId} confirmado",
                actionLabel = "Ver",
                // Con una acción, el valor por defecto es dejar el aviso hasta que se toque.
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                navController.navigate(Screen.OrderDetail.createRoute(done.orderId))
            }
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
    // El dashboard queda debajo de cada sección: "atrás" siempre vuelve a él.
    val openAdmin: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(Screen.AdminDashboard.route)
            launchSingleTop = true
        }
    }
    val openProduct: (Int) -> Unit = { id -> navController.navigate(Screen.Product.createRoute(id)) }

    // Marco de administración: sin una cuenta staff no se muestra nada (el backend también lo exige).
    val adminPage: @Composable (Screen, @Composable () -> Unit) -> Unit = { screen, content ->
        if (user?.isStaff == true) {
            AdminScaffold(
                current = screen,
                user = user,
                onNavigate = openAdmin,
                onStoreClick = { openTab(Screen.Home) },
                onLogout = authViewModel::logout,
                content = content,
            )
        }
    }

    Scaffold(
        containerColor = Background,
        topBar = { StudentBar() },
        bottomBar = {
            if (currentRoute in Screen.withBottomBar) {
                BottomNavBar(currentRoute, cartCount = cart.totalItems, onSelect = { if (it == Screen.Cart) showCart = true else openTab(it) })
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        if (showCart) {
            CartBottomSheet(
                cart = cart,
                checkout = checkout,
                onQuantityChange = cartViewModel::updateQuantity,
                onRemove = cartViewModel::removeItem,
                onClear = cartViewModel::clearCart,
                onCheckout = cartViewModel::checkout,
                onDismiss = { showCart = false },
            )
        }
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
                    onForgotPassword = {
                        authViewModel.clearError()
                        navController.navigate(Screen.ForgotPassword.route) { launchSingleTop = true }
                    },
                    onFieldChanged = authViewModel::clearError,
                )
            }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onHaveCode = { navController.navigate(Screen.ResetPassword.route) { launchSingleTop = true } },
                    onGoToLogin = { navController.popBackStack(Screen.Login.route, inclusive = false) },
                )
            }
            composable(Screen.ResetPassword.route) {
                ResetPasswordScreen(
                    onPasswordChanged = {
                        navController.popBackStack(Screen.Login.route, inclusive = false)
                        scope.launch { snackbar.showSnackbar("Contraseña actualizada. Ya puedes iniciar sesión.") }
                    },
                    onGoToLogin = { navController.popBackStack(Screen.Login.route, inclusive = false) },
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
            ) {
                ProductDetailScreen(
                    onBack = { navController.popBackStack() },
                    onAddToCart = cartViewModel::addItem,
                )
            }

            // ── Cliente ──
            composable(Screen.Orders.route) {
                OrdersScreen(onOrderClick = { navController.navigate(Screen.OrderDetail.createRoute(it)) })
            }
            composable(
                Screen.OrderDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { OrderDetailScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Profile.route) {
                user?.let {
                    ProfileScreen(
                        user = it,
                        onLogout = authViewModel::logout,
                        onAdminClick = { openAdmin(Screen.AdminDashboard) },
                        onNotificationsClick = { openAdmin(Screen.AdminNotifications) },
                    )
                }
            }

            // ── Administración ──
            composable(Screen.AdminDashboard.route) {
                adminPage(Screen.AdminDashboard) { DashboardScreen(onNavigate = openAdmin) }
            }
            composable(Screen.AdminCategories.route) {
                adminPage(Screen.AdminCategories) { CategoriesAdminScreen() }
            }
            composable(Screen.AdminProducts.route) {
                adminPage(Screen.AdminProducts) { ProductsAdminScreen() }
            }
            composable(Screen.AdminOrders.route) {
                adminPage(Screen.AdminOrders) { OrdersAdminScreen(onOrderClick = { navController.navigate(Screen.AdminOrderDetail.createRoute(it)) }) }
            }
            composable(
                Screen.AdminOrderDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) {
                if (user?.isStaff == true) OrderAdminDetailScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.AdminUsers.route) {
                user?.let { adminPage(Screen.AdminUsers) { UsersAdminScreen(currentUserId = it.id) } }
            }
            composable(Screen.AdminNotifications.route) {
                adminPage(Screen.AdminNotifications) { SendNotificationScreen() }
            }
        }
    }
}
