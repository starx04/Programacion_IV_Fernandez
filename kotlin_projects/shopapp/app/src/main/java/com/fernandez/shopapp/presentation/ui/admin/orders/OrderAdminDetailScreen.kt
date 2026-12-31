package com.fernandez.shopapp.presentation.ui.admin.orders

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.presentation.components.InfoRow
import com.fernandez.shopapp.presentation.components.SectionCard
import com.fernandez.shopapp.presentation.components.formatDate
import com.fernandez.shopapp.presentation.ui.client.orders.OrderDetailLayout
import com.fernandez.shopapp.presentation.viewmodel.OrderDetailViewModel
import com.fernandez.shopapp.theme.Error

/** El mismo detalle que ve el cliente, más sus datos y el selector de estado. */
@Composable
fun OrderAdminDetailScreen(
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OrderDetailLayout(
        state = state,
        onBack = onBack,
        onRetry = viewModel::load,
        statusSlot = { StatusDropdown(it.order.status, viewModel::changeStatus, enabled = !it.updating) },
        extra = {
            it.updateError?.let { message -> Text(message, color = Error) }
            SectionCard("Información del pedido") {
                InfoRow("Cliente", it.order.username)
                InfoRow("Fecha", formatDate(it.order.createdAt, withTime = true))
            }
        },
    )
}
