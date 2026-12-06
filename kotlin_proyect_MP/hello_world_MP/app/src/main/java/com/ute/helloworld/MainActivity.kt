// MainActivity.kt
package com.ute.helloworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                MiApp()
            }
        }
    }
}

@Composable
fun MiApp() {
    Column {
        Text("¡Bienvenido a Mobile Store MP!")
        MostrarInventario(150)
        EjemploHelloWorld()
        EjemploLayouts()
    }
}

@Composable
fun MostrarInventario(equipos: Number) {
    Text(text = "Equipos disponibles: $equipos")
}

@Composable
fun EjemploHelloWorld() {
    var mensaje by remember { mutableStateOf("Encuentra tu próximo móvil") }
    var contador by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Equipos agregados al carrito: $contador",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(24.dp))

        Button(onClick = {
            contador++
            mensaje = "${if (contador == 1) "Equipo agregado" else "Equipos agregados"}"
        }) {
            Text("Agregar al carrito")
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(onClick = {
            contador = 0
            mensaje = "Carrito vacío"
        }) {
            Text("Vaciar carrito")
        }
    }
}

@Composable
fun EjemploLayouts() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)  // espacio uniforme entre hijos
    ) {
        Text(
            "Explora nuestros equipos",
            style = MaterialTheme.typography.titleLarge
        )

        // ── COLUMN ─────────────────────────────────────────────────────────
        Text(
            "Categorías disponibles:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CeldaColoreada("Smartphones", Color(0xFF90CAF9))
            CeldaColoreada("Tablets", Color(0xFF64B5F6))
            CeldaColoreada("Accesorios", Color(0xFF42A5F5))
        }

        // ── ROW ────────────────────────────────────────────────────────────
        Text(
            "Marcas destacadas:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // weight distribuye el espacio disponible en proporciones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            Box(
                Modifier.weight(1f).fillMaxHeight().background(Color(0xFFCE93D8)),
                contentAlignment = Alignment.Center
            ) { Text("Samsung") }
            Box(
                Modifier.weight(2f).fillMaxHeight().background(Color(0xFFBA68C8)),
                contentAlignment = Alignment.Center
            ) { Text("Apple") }
            Box(
                Modifier.weight(1f).fillMaxHeight().background(Color(0xFFAB47BC)),
                contentAlignment = Alignment.Center
            ) { Text("Xiaomi") }
        }

        // ── BOX ────────────────────────────────────────────────────────────
        Text(
            "Oferta de la semana:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1565C0)),      // capa de fondo azul
            contentAlignment = Alignment.Center
        ) {
            // Capa 2: caja pequeña en la esquina superior
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF42A5F5))
                    .align(Alignment.TopStart)
            )
            // Capa 3: texto sobre todo
            Text(
                "Smartphones con descuento",
                color = Color.White,
                style = MaterialTheme.typography.labelLarge
            )
        }

        // ── MODIFIER: el orden importa ──────────────────────────────────────
        Text(
            "Modifier — clip ANTES vs DESPUÉS de background:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // ✅ clip antes de background → fondo respeta la forma
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(16.dp))                       // 1° recorta
                    .background(MaterialTheme.colorScheme.primaryContainer), // 2° pinta
                contentAlignment = Alignment.Center
            ) {
                Text("✅ clip\nantes", style = MaterialTheme.typography.labelSmall)
            }

            // ❌ background antes de clip → fondo NO se recorta
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color(0xFFFFCDD2))        // 1° pinta sin recorte
                    .clip(RoundedCornerShape(16.dp)),     // 2° tarde — el bg ya se pintó
                contentAlignment = Alignment.Center
            ) {
                Text("❌ bg\nantes", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun CeldaColoreada(texto: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview(showBackground = true)
@Composable
fun MiAppPreview() {
    MaterialTheme {
        MiApp()
    }
}