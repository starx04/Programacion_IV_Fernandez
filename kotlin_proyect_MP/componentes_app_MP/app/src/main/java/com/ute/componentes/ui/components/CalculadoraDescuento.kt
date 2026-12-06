package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Función independiente para calcular la compra
fun calcularCompra(precio: Double, cantidad: Int, tipoCliente: Int): Double {

    val subtotal = precio * cantidad

    var descuento = 0.0

    // Descuento según el tipo de cliente
    if (tipoCliente == 1) {
        descuento = 0.0
    } else if (tipoCliente == 2) {
        descuento = 0.05
    } else if (tipoCliente == 3) {
        descuento = 0.15
    }

    // Descuento adicional si el subtotal supera $200
    if (subtotal > 200) {
        descuento = descuento + 0.05
    }

    val total = subtotal - (subtotal * descuento)

    return total
}

@Composable
fun CalcularDescuento() {

    var precioProducto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var tipoCliente by remember { mutableStateOf("") }

    var resultado by remember { mutableStateOf("") }
    var subtotalTexto by remember { mutableStateOf("") }
    var descuentoTexto by remember { mutableStateOf("") }
    var totalTexto by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Calculadora de descuento",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = precioProducto,
            onValueChange = { precioProducto = it },
            label = { Text("Precio del producto") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tipoCliente,
            onValueChange = { tipoCliente = it },
            label = { Text("Tipo de cliente (1, 2 o 3)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                val bPrecio = precioProducto.toDoubleOrNull()
                val bCantidad = cantidad.toIntOrNull()
                val bCliente = tipoCliente.toIntOrNull()

                // Validar que los datos sean correctos y positivos
                if (bPrecio != null && bCantidad != null && bCliente != null
                    && bPrecio > 0 && bCantidad > 0
                ) {

                    // Validar el tipo de cliente
                    if (bCliente == 1 || bCliente == 2 || bCliente == 3) {

                        val subtotal = bPrecio * bCantidad

                        var porcentajeDescuento = 0.0

                        // Descuento según tipo de cliente
                        if (bCliente == 1) {
                            porcentajeDescuento = 0.0
                        } else if (bCliente == 2) {
                            porcentajeDescuento = 0.05
                        } else if (bCliente == 3) {
                            porcentajeDescuento = 0.15
                        }

                        // Descuento adicional por compras mayores a $200
                        if (subtotal > 200) {
                            porcentajeDescuento = porcentajeDescuento + 0.05
                        }

                        // Calcular el valor del descuento
                        val descuento = subtotal * porcentajeDescuento

                        // Llamar a la función calcularCompra()
                        val total = calcularCompra(
                            bPrecio,
                            bCantidad,
                            bCliente
                        )

                        subtotalTexto = "Subtotal: $%.2f".format(subtotal)
                        descuentoTexto = "Descuento: $%.2f".format(descuento)
                        totalTexto = "Total a pagar: $%.2f".format(total)

                        resultado = "Compra calculada correctamente"

                    } else {
                        resultado = "Tipo de cliente inválido. Ingrese 1, 2 o 3"
                        subtotalTexto = ""
                        descuentoTexto = ""
                        totalTexto = ""
                    }

                } else {
                    resultado = "Ingrese valores válidos y positivos"
                    subtotalTexto = ""
                    descuentoTexto = ""
                    totalTexto = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular compra")
        }

        Text(text = resultado)

        Text(text = subtotalTexto)

        Text(text = descuentoTexto)

        Text(text = totalTexto)
    }
}