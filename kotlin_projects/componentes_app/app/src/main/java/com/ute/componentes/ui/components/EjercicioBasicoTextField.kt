// Imports necesarios
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

// Ejercicio básico: promedio de dos notas con condicional
@Composable
fun EjercicioBasicoTextField() {

    var nota1 by remember { mutableStateOf("") }
    var nota2 by remember { mutableStateOf("") }

    // Convertimos los textos a números
    val n1 = nota1.toDoubleOrNull() ?: 0.0
    val n2 = nota2.toDoubleOrNull() ?: 0.0

    // Calculamos el promedio
    val promedio = (n1 + n2) / 2

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Calculadora de promedio",
            style = MaterialTheme.typography.titleMedium
        )

        // Campo para ingresar la primera nota
        OutlinedTextField(
            value = nota1,
            onValueChange = { nota1 = it },
            label = { Text("Nota 1") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Campo para ingresar la segunda nota
        OutlinedTextField(
            value = nota2,
            onValueChange = { nota2 = it },
            label = { Text("Nota 2") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Mostrar promedio
        Text("Promedio: %.2f".format(promedio))

        // Condicional: aprobado o reprobado
        Text(
            text = if (promedio >= 7.0) "Aprobado ✓" else "Reprobado ✗",
            color = if (promedio >= 7.0)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.error
        )
    }
}