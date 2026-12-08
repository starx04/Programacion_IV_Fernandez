package com.ute.techdash

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ute.techdash.ui.multimedia.PantallaCamara
import com.ute.techdash.ui.theme.TechdashTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TechdashTheme {
                PantallaCamara(
                    onFotoTomada = { uri -> Log.d("MobileStore", "Foto del equipo guardada: $uri") },
                    onCerrar     = {}
                )
            }
        }
    }
}