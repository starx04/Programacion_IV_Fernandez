package com.fernandez.shopapp.presentation.ui.admin.products

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.parseStock
import com.fernandez.shopapp.presentation.components.ShopTextField
import com.fernandez.shopapp.presentation.viewmodel.FormState
import com.fernandez.shopapp.theme.Accent
import com.fernandez.shopapp.theme.Error
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextFaint
import com.fernandez.shopapp.theme.TextPrimary
import com.fernandez.shopapp.theme.TextSecondary

@Composable
fun RestockDialog(product: Product, state: FormState, onRestock: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val quantity = parseStock(text)?.takeIf { it > 0 }
    val saving = state == FormState.Saving

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        containerColor = Surface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Reponer stock") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${product.name}: ${product.stock} unidades")
                ShopTextField(
                    text, { text = it }, "Cantidad a agregar *",
                    error = if (text.isNotEmpty() && quantity == null) "Debe ser mayor que 0" else null,
                    enabled = !saving,
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                )
                if (quantity != null) Text("Nuevo stock: ${product.stock + quantity} unidades")
                if (state is FormState.Error) Text(state.message, color = Error)
            }
        },
        confirmButton = {
            val canSave = quantity != null && !saving
            TextButton(onClick = { quantity?.let(onRestock) }, enabled = canSave) {
                Text(
                    if (saving) "Guardando…" else "Agregar",
                    color = if (canSave) Accent else TextFaint,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) { Text("Volver", color = TextSecondary) }
        },
    )
}
