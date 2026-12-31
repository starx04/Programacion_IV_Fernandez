package com.fernandez.shopapp.presentation.ui.admin.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.DashboardStats
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.SectionCard
import com.fernandez.shopapp.presentation.components.color
import com.fernandez.shopapp.presentation.components.formatPrice
import com.fernandez.shopapp.presentation.navigation.Screen
import com.fernandez.shopapp.presentation.viewmodel.DashboardUiState
import com.fernandez.shopapp.presentation.viewmodel.DashboardViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Info
import com.fernandez.shopapp.theme.Success
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import com.fernandez.shopapp.theme.Warning
import java.time.format.DateTimeFormatter

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

@Composable
fun DashboardScreen(
    onNavigate: (Screen) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Al volver de otra sección los números pueden haber cambiado.
    LaunchedEffect(Unit) { viewModel.load() }

    val stats = state.stats
    val error = state.error
    when {
        stats != null -> DashboardContent(stats, state, onNavigate, viewModel::load)
        error != null && !state.isLoading -> ErrorScreen(error, viewModel::load)
        else -> LoadingScreen("Cargando panel…")
    }
}

@Composable
private fun DashboardContent(
    stats: DashboardStats,
    state: DashboardUiState,
    onNavigate: (Screen) -> Unit,
    onRefresh: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                state.error ?: "Actualizado a las ${state.updatedAt?.format(timeFormat).orEmpty()}",
                style = MaterialTheme.typography.bodySmall,
                color = if (state.error != null) Error else TextSecondary,
                modifier = Modifier.weight(1f),
            )
            if (state.isLoading) CircularProgressIndicator(Modifier.size(24.dp), color = Accent, strokeWidth = 2.dp)
            else IconButton(onClick = onRefresh) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar", tint = Accent) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard(
                "Productos activos", "${stats.activeProducts}", Icons.Outlined.Inventory2, Accent,
                onClick = { onNavigate(Screen.AdminProducts) },
                modifier = Modifier.weight(1f),
                subtitle = if (stats.outOfStockProducts > 0) "${stats.outOfStockProducts} sin stock" else "Todos con stock",
                alert = stats.outOfStockProducts > 0,
            )
            KpiCard(
                "Categorías activas", "${stats.activeCategories}", Icons.Outlined.Category, Info,
                onClick = { onNavigate(Screen.AdminCategories) },
                modifier = Modifier.weight(1f),
                subtitle = "${stats.totalCategories} en total",
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard(
                "Pedidos", "${stats.totalOrders}", Icons.Outlined.ShoppingCart, Success,
                onClick = { onNavigate(Screen.AdminOrders) },
                modifier = Modifier.weight(1f),
                subtitle = "${stats.pendingOrders} pendientes",
                alert = stats.pendingOrders > 0,
            )
            KpiCard(
                "Usuarios activos", "${stats.activeUsers}", Icons.Outlined.Group, Warning,
                onClick = { onNavigate(Screen.AdminUsers) },
                modifier = Modifier.weight(1f),
                subtitle = "${stats.totalUsers} registrados",
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiCard(
                "Facturación", formatPrice(stats.totalRevenue), Icons.Outlined.Payments, Accent,
                onClick = { onNavigate(Screen.AdminOrders) },
                modifier = Modifier.weight(1f),
            )
            KpiCard(
                "Precio medio", formatPrice(stats.avgPrice), Icons.Outlined.Sell, Info,
                onClick = { onNavigate(Screen.AdminProducts) },
                modifier = Modifier.weight(1f),
                subtitle = "por producto",
            )
        }

        SectionCard("Pedidos por estado") {
            stats.ordersByStatus.forEach { (status, count) -> StatusBar(status, count, stats.totalOrders) }
        }
        SectionCard("Stock bajo") {
            if (stats.lowStock.isEmpty()) Text("Sin alertas de stock", color = Success)
            stats.lowStock.forEach { LowStockRow(it) }
        }
    }
}

@Composable
private fun StatusBar(status: OrderStatus, count: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(status.label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text("$count", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Box(Modifier.fillMaxWidth().height(8.dp).background(Surface2, MaterialTheme.shapes.extraSmall)) {
            if (count > 0 && total > 0) {
                Box(
                    Modifier
                        .fillMaxWidth((count.toFloat() / total).coerceIn(0.02f, 1f))
                        .height(8.dp)
                        .background(status.color, MaterialTheme.shapes.extraSmall),
                )
            }
        }
    }
}

@Composable
private fun LowStockRow(product: Product) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            product.name,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            if (product.stock == 0) "Agotado" else "${product.stock} uds.",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (product.stock == 0) Error else Warning,
        )
    }
}
