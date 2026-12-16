package com.ute.movilstore

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ute.movilstore.ui.theme.MovilstoreTheme

class MainActivityCicloVida : ComponentActivity() {

    private val TAG = "CicloVida"

    // Se llama al CREAR la actividad — o tras rotación
    // Aquí: inflar la UI, inicializar el ViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.d(TAG, "onCreate — savedInstanceState: ${savedInstanceState != null}")

        // Restaurar estado si la actividad fue recreada
        val textoGuardado = savedInstanceState?.getString("texto_usuario")
        Log.d(TAG, "Texto restaurado: $textoGuardado")

        setContent {
            MovilstoreTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Gira la pantalla para revisar el estado de la venta")
                }
            }
        }
    }

    // La actividad se vuelve VISIBLE
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart — actividad visible")
    }

    // La actividad pasa al PRIMER PLANO — usuario puede interactuar
    // Aquí: reanudar la captura de productos, ubicacion de sucursal y sensores
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume — primer plano")
    }

    // Otra actividad toma el foco PARCIALMENTE (diálogo, permiso)
    // Aquí: pausar la captura de productos y liberar la camara si es exclusiva
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause — foco parcialmente perdido")
    }

    // La actividad ya NO es visible (app al fondo, otra app encima)
    // Aquí: guardar cambios del inventario y detener operaciones costosas
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop — actividad no visible")
    }

    // Guardar estado ANTES de que la actividad sea destruida
    // Se llama antes de onStop — sobrevive a rotaciones
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("texto_usuario", "venta en curso")
        Log.d(TAG, "onSaveInstanceState — guardando estado")
    }

    // La actividad es DESTRUIDA definitivamente
    // Aquí: liberar recursos finales (no el ViewModel — él sobrevive)
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy — actividad destruida")
    }
}