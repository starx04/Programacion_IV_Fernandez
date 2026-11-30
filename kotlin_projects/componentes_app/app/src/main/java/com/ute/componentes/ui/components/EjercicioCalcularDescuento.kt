package com.ute.componentes.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

// FUNCIÓN PARA CALCULAR EL VALOR FINAL DE LA COMPRA
fun calcularCompra(
    precio: String,
    cantidad: String,
    tipoCliente: String
): String {
    val price = precio.toDoubleOrNull()
    val cant = cantidad.toIntOrNull()
    val tp = tipoCliente.toIntOrNull()

    if (price != null && cant != null && tp != null && price > 0 && cant > 0) {
        val subtotal = price * cant

        val porcentajeCliente = when (tp) {
            1 -> 0.0
            2 -> 0.05
            3 -> 0.15
            else -> return "Error: Tipo de cliente no válido (1 = Normal, 2 = Frecuente, 3 = VIP)"
        }

        // Si supera los $200, se suma 5% adicional acumulable
        val porcentajeAdicional = if (subtotal > 200) 0.05 else 0.0
        val porcentajeTotal = porcentajeCliente + porcentajeAdicional

        val descuento = subtotal * porcentajeTotal
        val totalFinal = subtotal - descuento

        return """
            Subtotal: $${"%.2f".format(subtotal)}
            Descuento (${(porcentajeTotal * 100).toInt()}%): -$${"%.2f".format(descuento)}
            Total a pagar: $${"%.2f".format(totalFinal)}
        """.trimIndent()
    } else {
        return "Error: Ingrese valores numéricos válidos y mayores que cero"
    }
}

// COMPOSABLE PARA INGRESAR LOS DATOS Y MOSTRAR EL RESULTADO
@Composable
fun EjercicioCalcularDescuento() {

    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var tipoCliente by remember { mutableStateOf("") }

    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Calculadora de descuento en compra",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = precio,
            onValueChange = { precio = it },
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
            label = { Text("Tipo de cliente (1: Normal, 2: Frecuente, 3: VIP)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                resultado = calcularCompra(
                    precio = precio,
                    cantidad = cantidad,
                    tipoCliente = tipoCliente
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular compra")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}