package com.fernandez.shopapp.presentation.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.LoggedUser
import com.fernandez.shopapp.presentation.navigation.Screen
import com.fernandez.shopapp.presentation.ui.client.profile.LogoutDialog
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentOnDark
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import kotlinx.coroutines.launch

private data class AdminSection(val screen: Screen, val label: String, val icon: ImageVector)

private val sections = listOf(
    AdminSection(Screen.AdminDashboard, "Dashboard", Icons.Outlined.Dashboard),
    AdminSection(Screen.AdminCategories, "Categorías", Icons.Outlined.Category),
    AdminSection(Screen.AdminProducts, "Productos", Icons.Outlined.Inventory2),
    AdminSection(Screen.AdminOrders, "Pedidos", Icons.Outlined.ShoppingCart),
    AdminSection(Screen.AdminUsers, "Usuarios", Icons.Outlined.Group),
    AdminSection(Screen.AdminNotifications, "Notificaciones", Icons.Outlined.Email),
)

/** Marco común de administración: barra superior y menú lateral con las secciones. */
@Composable
fun AdminScaffold(
    current: Screen,
    user: LoggedUser,
    onNavigate: (Screen) -> Unit,
    onStoreClick: () -> Unit,
    onLogout: () -> Unit,
    content: @Composable () -> Unit,
) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    val closeDrawer: () -> Unit = { scope.launch { drawer.close() } }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            AdminDrawer(
                current = current,
                user = user,
                onNavigate = { closeDrawer(); if (it != current) onNavigate(it) },
                onLogout = { closeDrawer(); confirmLogout = true },
            )
        },
    ) {
        BackHandler(enabled = drawer.isOpen, onBack = closeDrawer)
        Column(Modifier.fillMaxSize().background(Background)) {
            Row(
                Modifier.fillMaxWidth().background(Surface).padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { scope.launch { drawer.open() } }) {
                    Icon(Icons.Filled.Menu, contentDescription = "Abrir menú", tint = TextPrimary)
                }
                Text(
                    sections.first { it.screen == current }.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onStoreClick) { Text("Ir a la tienda", color = Accent) }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
    }

    if (confirmLogout) {
        LogoutDialog(onConfirm = { confirmLogout = false; onLogout() }, onDismiss = { confirmLogout = false })
    }
}

@Composable
private fun AdminDrawer(current: Screen, user: LoggedUser, onNavigate: (Screen) -> Unit, onLogout: () -> Unit) {
    ModalDrawerSheet(Modifier.width(300.dp), drawerContainerColor = Surface) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
            Column(Modifier.padding(24.dp)) {
                Text("ShopApp", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Accent)
                Text("Panel de administración", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            HorizontalDivider(color = Border)
            Row(
                Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(40.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
                    Text(user.username.take(1).uppercase(), fontWeight = FontWeight.Bold, color = AccentOnDark)
                }
                Column {
                    Text(user.username, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("Administrador", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            HorizontalDivider(Modifier.padding(bottom = 8.dp), color = Border)
            sections.forEach { DrawerItem(it.label, it.icon, it.screen == current) { onNavigate(it.screen) } }
            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Border)
            DrawerItem("Cerrar sesión", Icons.AutoMirrored.Outlined.ExitToApp, selected = false, color = Error, onClick = onLogout)
        }
    }
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    color: Color = TextSecondary,
    onClick: () -> Unit,
) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
        icon = { Icon(icon, contentDescription = null) },
        selected = selected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = Accent.copy(alpha = 0.12f),
            unselectedContainerColor = Color.Transparent,
            selectedTextColor = Accent,
            selectedIconColor = Accent,
            unselectedTextColor = color,
            unselectedIconColor = color,
        ),
        modifier = Modifier.padding(horizontal = 12.dp),
    )
}
