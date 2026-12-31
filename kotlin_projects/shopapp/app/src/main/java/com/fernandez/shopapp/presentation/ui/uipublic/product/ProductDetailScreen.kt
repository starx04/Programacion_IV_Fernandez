package com.fernandez.shopapp.presentation.ui.uipublic.product

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.ProductImage
import com.fernandez.shopapp.presentation.components.QuantitySelector
import com.fernandez.shopapp.presentation.components.ShopButton
import com.fernandez.shopapp.presentation.components.formatPrice
import com.fernandez.shopapp.presentation.viewmodel.ProductDetailUiState
import com.fernandez.shopapp.presentation.viewmodel.ProductDetailViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Background
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Success
import com.fernandez.shopapp.theme.Surface2
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import kotlinx.coroutines.delay

private const val ADDED_FEEDBACK_MS = 2_000L

@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    onAddToCart: (Product, Int) -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(Background)) {
        when (val s = state) {
            ProductDetailUiState.Loading -> LoadingScreen("Cargando producto…")
            is ProductDetailUiState.Error -> ErrorScreen(s.message, viewModel::load)
            is ProductDetailUiState.Success -> ProductDetail(s.product, onAddToCart)
        }
        // Encima de todos los estados: también se puede volver si la carga falla.
        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(8.dp).background(Background.copy(alpha = 0.75f), CircleShape),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
        }
    }
}

@Composable
private fun ProductDetail(product: Product, onAddToCart: (Product, Int) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ProductImage(product.imageUrl, product.name, Modifier.fillMaxWidth().height(320.dp))

        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                (product.categoryName ?: "Sin categoría").uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Accent,
            )
            Text(product.name, style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
            Text(formatPrice(product.price), style = MaterialTheme.typography.displayMedium, color = Accent)
            Text(
                "${formatPrice(product.priceWithTax)} con IVA (15%)",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            StockLabel(product)

            if (product.description.isNotBlank()) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Border)
                Text(product.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Border)

            if (product.inStock) AddToCart(product, onAddToCart)
            else ShopButton("Producto agotado", onClick = {}, enabled = false)
        }
    }
}

@Composable
private fun StockLabel(product: Product) {
    val color = if (product.inStock) Success else Error
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(
            when {
                !product.inStock -> "Producto agotado"
                product.stock == 1 -> "1 unidad disponible"
                else -> "${product.stock} unidades disponibles"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (product.inStock) TextSecondary else Error,
        )
    }
}

@Composable
private fun AddToCart(product: Product, onAddToCart: (Product, Int) -> Unit) {
    var quantity by rememberSaveable(product.id) { mutableIntStateOf(1) }
    var added by remember { mutableStateOf(false) }

    LaunchedEffect(added) {
        if (added) {
            delay(ADDED_FEEDBACK_MS)
            added = false
        }
    }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Cantidad", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        QuantitySelector(quantity, onChange = { quantity = it }, max = product.stock)
    }
    Row(
        Modifier.fillMaxWidth().background(Surface2, MaterialTheme.shapes.medium).padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("Subtotal", color = TextSecondary)
        Text(formatPrice(product.price * quantity), fontWeight = FontWeight.Bold, color = Accent)
    }
    Spacer(Modifier.height(8.dp))
    ShopButton(
        if (added) "Agregado al carrito ✓" else "Agregar al carrito",
        onClick = {
            onAddToCart(product, quantity)
            added = true
        },
        enabled = !added,
    )
}
