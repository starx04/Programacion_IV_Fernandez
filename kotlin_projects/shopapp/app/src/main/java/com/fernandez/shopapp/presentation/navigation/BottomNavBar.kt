package com.fernandez.shopapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextSecondary

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
    val iconSelected: ImageVector,
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Inicio", Icons.Outlined.Home, Icons.Filled.Home),
    BottomNavItem(Screen.Catalog, "Catálogo", Icons.Outlined.GridView, Icons.Filled.GridView),
    BottomNavItem(Screen.Cart, "Carrito", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart),
    BottomNavItem(Screen.Orders, "Pedidos", Icons.AutoMirrored.Outlined.ReceiptLong, Icons.AutoMirrored.Filled.ReceiptLong),
    BottomNavItem(Screen.Profile, "Perfil", Icons.Outlined.AccountCircle, Icons.Filled.AccountCircle),
)

@Composable
fun BottomNavBar(
    currentRoute: String?,
    cartCount: Int,
    onSelect: (Screen) -> Unit,
) {
    NavigationBar(containerColor = Surface, tonalElevation = 0.dp) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            val count = if (item.screen == Screen.Cart) cartCount else 0
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(item.screen) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (count > 0) {
                                Badge(
                                    containerColor = Error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ) { Text(if (count > 99) "99+" else "$count") }
                            }
                        },
                    ) {
                        Icon(if (selected) item.iconSelected else item.icon, contentDescription = null)
                    }
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Accent,
                    selectedTextColor = Accent,
                    indicatorColor = Accent.copy(alpha = 0.12f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                ),
            )
        }
    }
}
