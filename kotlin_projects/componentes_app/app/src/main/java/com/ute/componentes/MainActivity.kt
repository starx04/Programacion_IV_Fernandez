// MainActivity.kt
package com.tuapp.contactos

import EjercicioBasicoTextField
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.ute.componentes.ui.components.CalcularTrapecio
import com.ute.componentes.ui.components.ConteoConBoton
import com.ute.componentes.ui.components.EjercicioBasicoTextFieldFizzBuzz
import com.ute.contactos.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // ◀ CAMBIA AQUÍ para probar cada paso:
                EjercicioBasicoTextField()
                EjercicioBasicoTextFieldFizzBuzz()
                CalcularTrapecio()
                ConteoConBoton()

                // Paso01_TextFieldScreen()
                // Paso02_CardScreen()
                // Paso03_LazyColumnScreen()
                // Paso04_ScaffoldScreen()
                // Paso05_NavBarScreen()
                // Paso06_DialogosScreen()   // ← paso activo
            }
        }
    }
}