package com.fernandez.shopapp.presentation.ui.admin.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fernandez.shopapp.domain.model.LOW_STOCK_LIMIT
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.presentation.components.AdminCard
import com.fernandez.shopapp.presentation.components.AdminListLayout
import com.fernandez.shopapp.presentation.components.ConfirmDialog
import com.fernandez.shopapp.presentation.components.ErrorScreen
import com.fernandez.shopapp.presentation.components.LoadingScreen
import com.fernandez.shopapp.presentation.components.PlaceholderScreen
import com.fernandez.shopapp.presentation.components.ProductImage
import com.fernandez.shopapp.presentation.components.ShopFilterChip
import com.fernandez.shopapp.presentation.components.ShopSwitch
import com.fernandez.shopapp.presentation.components.Tag
import com.fernandez.shopapp.presentation.components.countLabel
import com.fernandez.shopapp.presentation.components.formatPrice
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.presentation.viewmodel.ProductStockFilter
import com.fernandez.shopapp.presentation.viewmodel.ProductsAdminViewModel
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Success
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import com.fernandez.shopapp.theme.Warning

@Composable
fun ProductsAdminScreen(viewModel: ProductsAdminViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showForm by rememberSaveable { mutableStateOf(false) }
    var editId by rememberSaveable { mutableStateOf<Int?>(null) }
    var restockId by rememberSaveable { mutableStateOf<Int?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Int?>(null) }

    val closeForms = { showForm = false; restockId = null; viewModel.resetForms() }
    LaunchedEffect(state.form, state.restock) {
        if (state.form == FormState.Saved || state.restock == FormState.Saved) closeForms()
    }

    AdminListLayout(
        summary = countLabel(state.filtered.size, state.products.size, "producto", "productos"),
        search = state.search,
        onSearch = viewModel::setSearch,
        searchLabel = "Buscar producto",
        message = state.message,
        onMessageShown = viewModel::messageShown,
        onNew = { editId = null; showForm = true },
        filters = {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProductStockFilter.entries) { filter ->
                    ShopFilterChip(filter.label, state.stockFilter == filter) { viewModel.setStockFilter(filter) }
                }
            }
        },
    ) {
        val error = state.error
        when {
            state.isLoading -> LoadingScreen("Cargando productos…")
            error != null -> ErrorScreen(error, viewModel::load)
            state.filtered.isEmpty() -> PlaceholderScreen("Sin resultados", "No hay productos que mostrar.")
            else -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.filtered, key = Product::id) { product ->
                    ProductRow(
                        product = product,
                        onActiveChange = { viewModel.setActive(product.id, it) },
                        onEdit = { editId = product.id; showForm = true },
                        onRestock = { restockId = product.id },
                        onDelete = { deleteId = product.id },
                    )
                }
            }
        }
    }

    if (showForm) {
        ProductFormSheet(
            initial = state.products.find { it.id == editId },
            categories = state.categories,
            state = state.form,
            onSave = { viewModel.save(editId, it) },
            onDismiss = closeForms,
            imageUpload = state.imageUpload,
            onImagePicked = { uri -> editId?.let { viewModel.uploadImage(it, uri) } },
        )
    }
    state.products.find { it.id == restockId }?.let { product ->
        RestockDialog(product, state.restock, { viewModel.restock(product.id, it) }, closeForms)
    }
    state.products.find { it.id == deleteId }?.let { product ->
        ConfirmDialog(
            title = "¿Eliminar producto?",
            text = "${product.name} se eliminará de forma permanente.",
            confirmLabel = "Eliminar",
            onConfirm = { viewModel.delete(product.id); deleteId = null },
            onDismiss = { deleteId = null },
        )
    }
}

@Composable
private fun ProductRow(
    product: Product,
    onActiveChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onRestock: () -> Unit,
    onDelete: () -> Unit,
) {
    AdminCard {
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                ProductImage(product.imageUrl, product.name, Modifier.size(56.dp).clip(MaterialTheme.shapes.medium))
                Column(Modifier.weight(1f)) {
                    Text(
                        product.name,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        product.categoryName ?: "Sin categoría",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ShopSwitch(product.isActive, onActiveChange, "Activar ${product.name}")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(formatPrice(product.price), fontWeight = FontWeight.Bold, color = Accent)
                when {
                    product.stock == 0 -> Tag("Agotado", Error)
                    product.stock < LOW_STOCK_LIMIT -> Tag("${product.stock} uds.", Warning)
                    else -> Tag("${product.stock} uds.", Success)
                }
                Spacer(Modifier.weight(1f))
                RowAction(Icons.Outlined.AddBox, "Reponer ${product.name}", Accent, onRestock)
                RowAction(Icons.Filled.Edit, "Editar ${product.name}", TextSecondary, onEdit)
                RowAction(Icons.Filled.Delete, "Eliminar ${product.name}", Error, onDelete)
            }
        }
    }
}

@Composable
private fun RowAction(
    icon: ImageVector,
    description: String,
    color: Color,
    onClick: () -> Unit,
) {
    IconButton(onClick, Modifier.size(40.dp)) {
        Icon(icon, contentDescription = description, tint = color, modifier = Modifier.size(20.dp))
    }
}
