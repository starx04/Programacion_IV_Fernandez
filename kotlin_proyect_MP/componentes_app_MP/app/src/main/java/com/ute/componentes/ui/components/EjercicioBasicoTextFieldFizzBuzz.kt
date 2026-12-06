package com.ute.componentes.ui.components
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions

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
// Ejercicio básico: ciclo for + condicional en cascada (when)

@Composable
fun EjercicioBasicoTextFieldFizzBuzz() {
    var limiteTexto by remember { mutableStateOf("") }
    // coerceIn evita generar una lista enorme si el usuario escribe un número gigante
    val limite = (limiteTexto.toIntOrNull() ?: 0).coerceIn(0, 50)

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("FizzBuzz interactivo", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = limiteTexto,
            onValueChange = { limiteTexto = it },
            label = { Text("Hasta qué número (máx. 50)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // El ciclo recorre 1..limite; 'when' decide qué texto corresponde
        // a cada número según sus condiciones (de la más específica a la más general)
        for (numero in 1..limite) {
            val texto = when {
                numero % 15 == 0 -> "FizzBuzz"
                numero % 3  == 0 -> "Fizz"
                numero % 5  == 0 -> "Buzz"
                else              -> numero.toString()
            }
            Text(texto)
        }
    }
}