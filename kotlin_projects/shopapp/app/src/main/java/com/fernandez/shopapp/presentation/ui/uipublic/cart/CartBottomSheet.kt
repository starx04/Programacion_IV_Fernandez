package com.fernandez.shopapp.presentation.ui.uipublic.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.Cart
import com.fernandez.shopapp.domain.model.CartItem
import com.fernandez.shopapp.presentation.components.ProductImage
import com.fernandez.shopapp.presentation.components.QuantitySelector
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.formatPrice
import com.fernandez.shopapp.presentation.viewmodel.CheckoutState
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextFaint
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartBottomSheet(
    cart: Cart,
    checkout: CheckoutState,
    onQuantityChange: (productId: Int, quantity: Int) -> Unit,
    onRemove: (productId: Int) -> Unit,
    onClear: () -> Unit,
    onCheckout: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Surface,
    ) {
        if (cart.items.isEmpty()) {
            EmptyCart()
            return@ModalBottomSheet
        }
        val sending = checkout is CheckoutState.Loading

        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Mi carrito (${cart.totalItems})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )
            TextButton(onClick = onClear, enabled = !sending) { Text("Vaciar", color = Error) }
        }

        // weight sin relleno: la lista ocupa lo que necesita y nunca empuja los totales fuera.
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(cart.items, key = { it.product.id }) { item ->
                CartItemRow(
                    item = item,
                    enabled = !sending,
                    onQuantityChange = { onQuantityChange(item.product.id, it) },
                    onRemove = { onRemove(item.product.id) },
                )
            }
        }

        Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HorizontalDivider(color = Border)
            TotalRow("Subtotal", cart.subtotal)
            TotalRow("IVA (15%)", cart.totalWithTax - cart.subtotal)
            TotalRow("Total", cart.totalWithTax, highlight = true)
            if (checkout is CheckoutState.Error) {
                Text(checkout.message, color = Error, style = MaterialTheme.typography.bodyMedium)
            }
            ShopButton("Confirmar pedido", onCheckout, loading = sending)
        }
    }
}

@Composable
private fun EmptyCart() {
    Column(
        Modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.ShoppingCart, contentDescription = null, tint = TextFaint, modifier = Modifier.size(56.dp))
        Text("Tu carrito está vacío", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text("Agrega productos desde el catálogo.", color = TextSecondary)
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    enabled: Boolean,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().background(Surface2, MaterialTheme.shapes.medium).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProductImage(item.product.imageUrl, item.product.name, Modifier.size(64.dp).clip(MaterialTheme.shapes.small))
        Column(Modifier.weight(1f)) {
            Text(
                item.product.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${formatPrice(item.product.price)} c/u",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            QuantitySelector(item.quantity, onQuantityChange, max = item.product.stock, enabled = enabled)
        }
        Column(horizontalAlignment = Alignment.End) {
            IconButton(onClick = onRemove, enabled = enabled) {
                Icon(Icons.Filled.Close, contentDescription = "Quitar ${item.product.name}", tint = TextSecondary)
            }
            Text(formatPrice(item.product.price * item.quantity), fontWeight = FontWeight.Bold, color = Accent)
        }
    }
}

@Composable
private fun TotalRow(label: String, value: Double, highlight: Boolean = false) {
    val style = if (highlight) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = style, color = if (highlight) TextPrimary else TextSecondary)
        Text(formatPrice(value), style = style, color = if (highlight) Accent else TextPrimary)
    }
}
