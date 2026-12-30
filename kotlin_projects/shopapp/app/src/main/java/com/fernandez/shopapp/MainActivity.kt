package com.fernandez.shopapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.fernandez.shopapp.domain.repository.CategoryRepository
import com.fernandez.shopapp.theme.ShopAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Checkpoint 02: se inyecta el repositorio directamente solo para probar la conexión.
    // En el checkpoint 03 esto pasa a un ViewModel.
    @Inject lateinit var categoryRepository: CategoryRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopAppTheme {
                Surface(Modifier.fillMaxSize()) {
                    var status by remember { mutableStateOf<ConnectionStatus>(ConnectionStatus.Connecting) }
                    VerificationScreen(status)
                    // La petición sale solo después de resolver el permiso de red local (API 37+).
                    LocalNetworkPermissionGate {
                        LaunchedEffect(Unit) {
                            status = categoryRepository.getCategories().fold(
                                onSuccess = { ConnectionStatus.Connected(it) },
                                onFailure = { ConnectionStatus.Failed(it.message ?: "Error desconocido") },
                            )
                        }
                    }
                }
            }
        }
    }
}
