package com.fernandez.shopapp.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fernandez.shopapp.theme.TextFaint
import com.fernandez.shopapp.theme.TextPrimary

/** Botones − y + con la cantidad en medio, limitados a [min]..[max]. */
@Composable
fun QuantitySelector(
    quantity: Int,
    onChange: (Int) -> Unit,
    max: Int,
    modifier: Modifier = Modifier,
    min: Int = 1,
    enabled: Boolean = true,
) {
    val colors = IconButtonDefaults.iconButtonColors(contentColor = TextPrimary, disabledContentColor = TextFaint)
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onChange(quantity - 1) }, enabled = enabled && quantity > min, colors = colors) {
            Icon(Icons.Filled.Remove, contentDescription = "Quitar uno")
        }
        Text(
            "$quantity",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 24.dp),
        )
        IconButton(onClick = { onChange(quantity + 1) }, enabled = enabled && quantity < max, colors = colors) {
            Icon(Icons.Filled.Add, contentDescription = "Agregar uno")
        }
    }
}
