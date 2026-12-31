package com.fernandez.shopapp.presentation.navigation

/** Rutas de la app. Las que faltan se agregan en los siguientes checkpoints. */
sealed class Screen(val route: String) {
    // Autenticación
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Tienda
    data object Home : Screen("home")
    data object Catalog : Screen("catalog")
    /** No es una ruta del NavHost: abre el carrito como hoja inferior sobre la pantalla actual. */
    data object Cart : Screen("cart")
    data object Product : Screen("product/{id}") {
        fun createRoute(id: Int) = "product/$id"
    }

    // Cliente
    data object Orders : Screen("orders")
    data object OrderDetail : Screen("orders/{id}") {
        fun createRoute(id: Int) = "orders/$id"
    }
    data object Profile : Screen("profile")

    // Administración (solo staff)
    data object AdminDashboard : Screen("admin")
    data object AdminCategories : Screen("admin/categories")
    data object AdminProducts : Screen("admin/products")
    data object AdminOrders : Screen("admin/orders")
    data object AdminOrderDetail : Screen("admin/orders/{id}") {
        fun createRoute(id: Int) = "admin/orders/$id"
    }
    data object AdminUsers : Screen("admin/users")

    companion object {
        /** Pantallas principales: las únicas que muestran la barra inferior. */
        val withBottomBar = setOf(Home.route, Catalog.route, Orders.route, Profile.route)
        val auth = setOf(Login.route, Register.route)

        /** Pantalla inicial según la sesión. */
        fun startFor(loggedIn: Boolean, isStaff: Boolean): Screen = when {
            !loggedIn -> Login
            isStaff -> AdminDashboard
            else -> Home
        }
    }
}
