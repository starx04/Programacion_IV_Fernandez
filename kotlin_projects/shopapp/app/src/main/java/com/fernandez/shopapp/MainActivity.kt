package com.fernandez.shopapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.fernandez.shopapp.presentation.navigation.ShopNavGraph
import com.fernandez.shopapp.theme.ShopAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Iconos oscuros en las barras del sistema, aunque el celular esté en modo oscuro.
        val lightBars = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        setContent {
            ShopAppTheme {
                Surface(Modifier.fillMaxSize()) {
                    // Primero el permiso de red local (API 37+); sin él no se llega al backend.
                    LocalNetworkPermissionGate {
                        ShopNavGraph()
                    }
                }
            }
        }
    }
}
