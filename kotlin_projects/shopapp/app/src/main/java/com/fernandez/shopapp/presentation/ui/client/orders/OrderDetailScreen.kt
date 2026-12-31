package com.fernandez.shopapp.presentation.ui.client.orders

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderItem
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.model.taxAmount
import com.fernandez.shopapp.domain.model.totalWithTax
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.InfoRow
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.SectionCard
import com.fernandez.shopapp.presentation.components.StatusBadge
import com.fernandez.shopapp.presentation.components.formatDate
import com.fernandez.shopapp.presentation.components.formatPrice
import com.fernandez.shopapp.presentation.viewmodel.OrderDetailUiState
import com.fernandez.shopapp.presentation.viewmodel.OrderDetailViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.AccentOnDark
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

private val progressSteps =
    listOf(OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.SHIPPED, OrderStatus.DELIVERED)

@Composable
fun OrderDetailScreen(
    onBack: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OrderDetailLayout(state, onBack, viewModel::load)
}

/** Detalle del pedido. El administrador reemplaza [statusSlot] y agrega contenido en [extra]. */
@Composable
fun OrderDetailLayout(
    state: OrderDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    statusSlot: @Composable (OrderDetailUiState.Success) -> Unit = { StatusBadge(it.order.status) },
    extra: @Composable (OrderDetailUiState.Success) -> Unit = {},
) {
    val order = (state as? OrderDetailUiState.Success)?.order

    Column(Modifier.fillMaxSize().background(Background)) {
        Row(
            Modifier.fillMaxWidth().background(Surface).padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    if (order == null) "Pedido" else "Pedido #${order.id}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                if (order != null) {
                    Text(formatDate(order.createdAt, withTime = true), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            if (state is OrderDetailUiState.Success) statusSlot(state)
        }
        when (state) {
            OrderDetailUiState.Loading -> LoadingScreen("Cargando pedido…")
            is OrderDetailUiState.Error -> ErrorScreen(state.message, onRetry)
            is OrderDetailUiState.Success -> OrderDetailContent(state.order) { extra(state) }
        }
    }
}

@Composable
private fun OrderDetailContent(order: Order, extra: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (order.status == OrderStatus.CANCELLED) {
            Text(
                "Este pedido fue cancelado",
                color = Error,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Error.copy(alpha = 0.1f), MaterialTheme.shapes.medium)
                    .padding(16.dp),
            )
        } else {
            SectionCard("Estado del pedido") { OrderProgress(order.status) }
        }
        extra()
        SectionCard("Productos (${order.numItems})") {
            if (order.items.isEmpty()) Text("El pedido no tiene productos.", color = TextSecondary)
            order.items.forEach { OrderItemRow(it) }
        }
        SectionCard("Resumen") {
            InfoRow("Subtotal (sin IVA)", formatPrice(order.total))
            InfoRow("IVA (15%)", formatPrice(order.taxAmount))
            HorizontalDivider(color = Border)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Text(formatPrice(order.totalWithTax), style = MaterialTheme.typography.titleLarge, color = Accent)
            }
        }
        Text(
            "Actualizado: ${formatDate(order.updatedAt, withTime = true)}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Cuatro pasos de igual ancho; la línea une los centros y se pinta hasta el estado actual. */
@Composable
private fun OrderProgress(status: OrderStatus) {
    val current = progressSteps.indexOf(status)
    Row(Modifier.fillMaxWidth()) {
        progressSteps.forEachIndexed { i, step ->
            val done = i <= current
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Row(Modifier.fillMaxWidth()) {
                        ProgressLine(visible = i > 0, done = done, Modifier.weight(1f))
                        ProgressLine(visible = i < progressSteps.lastIndex, done = i < current, Modifier.weight(1f))
                    }
                    Box(
                        Modifier.size(30.dp).background(if (done) Accent else Surface2, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (done) Icon(Icons.Filled.Check, contentDescription = null, tint = AccentOnDark, modifier = Modifier.size(16.dp))
                        else Text("${i + 1}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Text(
                    step.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (i == current) FontWeight.Bold else FontWeight.Normal,
                    color = if (done) Accent else TextSecondary,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ProgressLine(visible: Boolean, done: Boolean, modifier: Modifier) {
    val color = when {
        !visible -> Surface
        done -> Accent
        else -> Border
    }
    Box(modifier.height(2.dp).background(color))
}

@Composable
private fun OrderItemRow(item: OrderItem) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.productName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text("${formatPrice(item.unitPrice)} × ${item.quantity}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Text(formatPrice(item.subtotal), fontWeight = FontWeight.Bold, color = Accent)
    }
}
