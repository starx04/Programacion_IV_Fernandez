package com.fernandez.shopapp.presentation.ui.admin.orders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.presentation.components.ConfirmDialog
import com.fernandez.shopapp.presentation.components.color
import com.fernandez.shopapp.theme.Surface
import com.fernandez.shopapp.theme.TextPrimary
import androidx.compose.material3.Surface as MaterialSurface

/** Estado del pedido que el administrador puede cambiar. Cancelar pide confirmación. */
@Composable
fun StatusDropdown(current: OrderStatus, onChange: (OrderStatus) -> Unit, enabled: Boolean = true) {
    var expanded by remember { mutableStateOf(false) }
    var confirmCancel by remember { mutableStateOf(false) }

    Box {
        MaterialSurface(
            onClick = { expanded = true },
            enabled = enabled,
            shape = CircleShape,
            color = current.color.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, current.color.copy(alpha = 0.4f)),
        ) {
            Row(
                Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    current.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = current.color,
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Cambiar estado", tint = current.color)
            }
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }, containerColor = Surface) {
            OrderStatus.entries.forEach { status ->
                DropdownMenuItem(
                    text = { Text(status.label, color = TextPrimary) },
                    leadingIcon = { Box(Modifier.size(10.dp).background(status.color, CircleShape)) },
                    trailingIcon = {
                        if (status == current) Icon(Icons.Filled.Check, contentDescription = "Estado actual", tint = status.color)
                    },
                    onClick = {
                        expanded = false
                        when (status) {
                            current -> Unit
                            OrderStatus.CANCELLED -> confirmCancel = true
                            else -> onChange(status)
                        }
                    },
                )
            }
        }
    }
    if (confirmCancel) {
        ConfirmDialog(
            title = "¿Cancelar pedido?",
            text = "El cliente verá su pedido como cancelado.",
            confirmLabel = "Cancelar pedido",
            onConfirm = { confirmCancel = false; onChange(OrderStatus.CANCELLED) },
            onDismiss = { confirmCancel = false },
        )
    }
}
