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

// FUNCIÓN PARA CALCULAR EL ÁREA DEL TRAPECIO
fun calcularAreaTrapecio(
    baseMayor: String,
    baseMenor: String,
    altura: String
): String {
    val bMayor = baseMayor.toDoubleOrNull()
    val bMenor = baseMenor.toDoubleOrNull()
    val h = altura.toDoubleOrNull()
    if (
        bMayor != null &&
        bMenor != null &&
        h != null &&
        bMayor > 0 &&
        bMenor > 0 &&
        h > 0
    ) {
        val area = ((bMayor + bMenor) * h) / 2
        return "Área del trapecio: %.2f".format(area)
    } else {
        return "Ingrese valores numéricos mayores que cero"
    }
}

// COMPOSABLE PARA INGRESAR LOS DATOS Y MOSTRAR EL RESULTADO
@Composable
fun EjercicioTrapecio() {

    var baseMayor by remember { mutableStateOf("") }
    var baseMenor by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }

    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Calculadora de área del trapecio",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = baseMayor,
            onValueChange = { baseMayor = it },
            label = { Text("Base mayor") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = baseMenor,
            onValueChange = { baseMenor = it },
            label = { Text("Base menor") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = altura,
            onValueChange = { altura = it },
            label = { Text("Altura") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                resultado = calcularAreaTrapecio(
                    baseMayor = baseMayor,
                    baseMenor = baseMenor,
                    altura = altura
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular área")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
