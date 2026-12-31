package com.fernandez.shopapp.presentation.ui.admin.orders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.presentation.components.AdminListLayout
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.PlaceholderScreen
import com.fernandez.shopapp.presentation.ui.client.orders.OrderStatusFilters
import com.fernandez.shopapp.presentation.ui.client.orders.OrdersList
import com.fernandez.shopapp.presentation.viewmodel.OrdersAdminViewModel

@Composable
fun OrdersAdminScreen(
    onOrderClick: (Int) -> Unit,
    viewModel: OrdersAdminViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    // También al volver del detalle, donde pudo cambiar el estado.
    LaunchedEffect(Unit) { viewModel.refresh() }

    AdminListLayout(
        summary = if (state.total == 1) "1 pedido" else "${state.total} pedidos",
        message = message,
        onMessageShown = viewModel::messageShown,
        filters = { OrderStatusFilters(state.statusFilter, viewModel::setStatusFilter) },
    ) {
        val error = state.error
        when {
            state.orders.isNotEmpty() -> OrdersList(
                state = state,
                onOrderClick = onOrderClick,
                onLoadMore = viewModel::loadMore,
                showCustomer = true,
                statusSlot = { order -> StatusDropdown(order.status, { viewModel.changeStatus(order.id, it) }) },
            )
            state.isLoading -> LoadingScreen("Cargando pedidos…")
            error != null -> ErrorScreen(error, viewModel::refresh)
            else -> PlaceholderScreen("Sin pedidos", "No hay pedidos que mostrar.")
        }
    }
}
