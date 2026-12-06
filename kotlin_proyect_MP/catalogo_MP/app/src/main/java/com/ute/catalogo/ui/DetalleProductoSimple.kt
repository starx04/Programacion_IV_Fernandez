package com.ute.catalogo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun DetalleProductoSimple(productoId: Int, onVolver: () -> Unit) {
    // En el Paso 4 esto vendrá de un DetalleViewModel
    val producto = com.ute.catalogo.model.productosDeMuestra
        .find { it.id == productoId }

    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        if (producto == null) {
            Text("Producto #$productoId no encontrado")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(producto.nombre, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Categoría: ${producto.categoria}")
                Text("Precio: $${"%.2f".format(producto.precio)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text("Stock: ${producto.stock}")
                OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.ArrowBack, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Volver a la lista")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetalleProductoSimple_Preview() {
    MaterialTheme { Paso03_NavigationLoza() }
}