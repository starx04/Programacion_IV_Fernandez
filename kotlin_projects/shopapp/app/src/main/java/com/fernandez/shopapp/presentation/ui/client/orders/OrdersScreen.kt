package com.fernandez.shopapp.presentation.ui.client.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.model.totalWithTax
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.PlaceholderScreen
import com.fernandez.shopapp.presentation.components.ShopFilterChip
import com.fernandez.shopapp.presentation.components.StatusBadge
import com.fernandez.shopapp.presentation.components.formatDate
import com.fernandez.shopapp.presentation.components.formatPrice
import com.fernandez.shopapp.presentation.viewmodel.OrdersUiState
import com.fernandez.shopapp.presentation.viewmodel.OrdersViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.BorderLight
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import androidx.compose.material3.Surface as MaterialSurface

@Composable
fun OrdersScreen(
    onOrderClick: (Int) -> Unit,
    viewModel: OrdersViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Al volver a la pestaña se consulta de nuevo: puede haber un pedido recién creado.
    LaunchedEffect(Unit) { viewModel.refresh() }

    Column(Modifier.fillMaxSize().background(Background)) {
        OrdersHeader(state, viewModel::refresh, viewModel::setStatusFilter)
        val error = state.error
        when {
            state.orders.isNotEmpty() -> OrdersList(state, onOrderClick, viewModel::loadMore)
            state.isLoading -> LoadingScreen("Cargando pedidos…")
            error != null -> ErrorScreen(error, viewModel::refresh)
            else -> PlaceholderScreen(
                "Sin pedidos",
                if (state.statusFilter == null) "Tus pedidos aparecerán aquí." else "No tienes pedidos con este estado.",
            )
        }
    }
}

@Composable
private fun OrdersHeader(state: OrdersUiState, onRefresh: () -> Unit, onFilter: (OrderStatus?) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Surface).padding(vertical = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Mis pedidos", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(
                    if (state.total == 1) "1 pedido" else "${state.total} pedidos",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar", tint = TextSecondary)
            }
        }
        OrderStatusFilters(state.statusFilter, onFilter, PaddingValues(horizontal = 16.dp))
    }
}

/** Chips de estado; los usan el historial del cliente y la administración. */
@Composable
fun OrderStatusFilters(
    selected: OrderStatus?,
    onSelect: (OrderStatus?) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    LazyRow(contentPadding = contentPadding, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { ShopFilterChip("Todos", selected == null) { onSelect(null) } }
        items(OrderStatus.entries) { status ->
            ShopFilterChip(status.label, selected == status) { onSelect(status) }
        }
    }
}

/** Lista paginada. [statusSlot] permite al administrador cambiar la etiqueta por un selector. */
@Composable
fun OrdersList(
    state: OrdersUiState,
    onOrderClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    showCustomer: Boolean = false,
    statusSlot: @Composable (Order) -> Unit = { StatusBadge(it.status) },
) {
    val listState = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 2
        }
    }
    LaunchedEffect(nearEnd, state.orders.size) {
        if (nearEnd && state.hasMore) onLoadMore()
    }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(state.orders, key = Order::id) { OrderCard(it, showCustomer, statusSlot, onClick = { onOrderClick(it.id) }) }
        if (state.isLoadingMore) {
            item {
                Box(Modifier.fillMaxWidth().padding(12.dp), Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp), color = Accent, strokeWidth = 2.dp)
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: Order,
    showCustomer: Boolean,
    statusSlot: @Composable (Order) -> Unit,
    onClick: () -> Unit,
) {
    MaterialSurface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = Surface,
        border = BorderStroke(1.dp, BorderLight),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Pedido #${order.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        (if (showCustomer) "${order.username} · " else "") + formatDate(order.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                statusSlot(order)
            }
            if (order.items.isNotEmpty()) {
                Text(
                    order.items.joinToString(" · ") { "${it.quantity}× ${it.productName}" },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HorizontalDivider(color = BorderLight)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (order.numItems == 1) "1 producto" else "${order.numItems} productos",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Text(formatPrice(order.totalWithTax), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Accent)
            }
        }
    }
}
