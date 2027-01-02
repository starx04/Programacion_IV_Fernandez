package com.fernandez.shopapp.presentation.ui.admin.products

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.ProductPayload
import com.fernandez.shopapp.domain.model.parsePrice
import com.fernandez.shopapp.domain.model.parseStock
import com.fernandez.shopapp.presentation.components.FormSheet
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.components.SwitchRow
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Border
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary
import java.util.Locale

/** Crea un producto, o edita [initial] si no es null. */
@Composable
fun ProductFormSheet(
    initial: Product?,
    categories: List<Category>,
    state: FormState,
    onSave: (ProductPayload) -> Unit,
    onDismiss: () -> Unit,
    imageUpload: FormState,
    onImagePicked: (Uri) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initial?.name.orEmpty()) }
    var description by rememberSaveable { mutableStateOf(initial?.description.orEmpty()) }
    var price by rememberSaveable { mutableStateOf(initial?.let { String.format(Locale.US, "%.2f", it.price) }.orEmpty()) }
    var stock by rememberSaveable { mutableStateOf(initial?.stock?.toString().orEmpty()) }
    var active by rememberSaveable { mutableStateOf(initial?.isActive ?: true) }
    var categoryId by rememberSaveable { mutableStateOf(initial?.categoryId) }

    val nameOk = name.trim().length >= 2
    val priceValue = parsePrice(price)
    val stockValue = parseStock(stock)
    val enabled = state != FormState.Saving

    FormSheet(
        title = if (initial == null) "Nuevo producto" else "Editar producto",
        state = state,
        canSave = nameOk && priceValue != null && stockValue != null && categoryId != null,
        onSave = {
            val category = categoryId
            if (priceValue != null && stockValue != null && category != null) {
                onSave(ProductPayload(name.trim(), description.trim(), priceValue, stockValue, active, category))
            }
        },
        onDismiss = onDismiss,
    ) {
        // Un producto nuevo todavía no tiene id: la foto se agrega al editarlo.
        if (initial != null) ProductImageSection(initial, imageUpload, onImagePicked)
        ShopTextField(
            name, { name = it }, "Nombre *",
            error = if (name.isNotEmpty() && !nameOk) "Mínimo 2 caracteres" else null,
            enabled = enabled,
        )
        ShopTextField(description, { description = it }, "Descripción", singleLine = false, enabled = enabled)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShopTextField(
                price, { price = it }, "Precio sin IVA *", Modifier.weight(1.4f),
                error = if (price.isNotEmpty() && priceValue == null) "Precio inválido" else null,
                enabled = enabled,
                keyboardType = KeyboardType.Decimal,
            )
            ShopTextField(
                stock, { stock = it }, "Stock *", Modifier.weight(1f),
                error = if (stock.isNotEmpty() && stockValue == null) "Stock inválido" else null,
                enabled = enabled,
                keyboardType = KeyboardType.Number,
            )
        }
        CategoryPicker(categories, categoryId, { categoryId = it }, enabled)
        SwitchRow("Producto activo", "Visible en el catálogo", active, { active = it }, enabled)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPicker(categories: List<Category>, selected: Int?, onSelect: (Int) -> Unit, enabled: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded, onExpandedChange = { expanded = enabled && it }) {
        OutlinedTextField(
            value = categories.find { it.id == selected }?.name.orEmpty(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text("Categoría *") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent,
                unfocusedBorderColor = Border,
                focusedLabelColor = Accent,
                unfocusedLabelColor = TextSecondary,
            ),
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded, onDismissRequest = { expanded = false }, containerColor = Surface) {
            // La categoría actual se ofrece aunque esté inactiva, para poder editar sin cambiarla.
            categories.filter { it.isActive || it.id == selected }.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name, color = if (category.id == selected) Accent else TextPrimary) },
                    onClick = { onSelect(category.id); expanded = false },
                )
            }
        }
    }
}
