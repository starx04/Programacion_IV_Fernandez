package com.ute.movilshop.presentation.verificacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ute.movilshop.data.local.DatosDePrueba
import com.ute.movilshop.di.AppContainer
import com.ute.movilshop.domain.model.Carrito

private data class Verificacion(val titulo: String, val detalle: String, val ok: Boolean)

/**
 * Checkpoint 01: comprueba que las capas están conectadas
 * (presentation -> domain -> data) ejecutando los casos de uso con datos de prueba.
 */
@Composable
fun PantallaVerificacion(container: AppContainer) {
    val resultados = remember { ejecutarVerificaciones(container) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "MovilShop · Checkpoint 01",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Clean Architecture: domain · data · presentation",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(resultados) { v ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (v.ok) MaterialTheme.colorScheme.primaryContainer
                                     else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row {
                        Text(if (v.ok) "✔ " else "✘ ", fontWeight = FontWeight.Bold)
                        Text(v.titulo, fontWeight = FontWeight.SemiBold)
                    }
                    Text(v.detalle, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private fun dolares(centavos: Long): String = "$" + "%.2f".format(centavos / 100.0)

private fun ejecutarVerificaciones(c: AppContainer): List<Verificacion> {
    val lista = mutableListOf<Verificacion>()

    val marcas = c.smartphoneRepository.obtenerMarcas()
    lista += Verificacion("Marcas cargadas", marcas.joinToString { it.nombre }, marcas.isNotEmpty())

    val catalogo = c.obtenerCatalogo()
    lista += Verificacion(
        "Catálogo disponible (solo con stock)",
        "${catalogo.size} equipos · desde ${dolares(catalogo.firstOrNull()?.precioCentavos ?: 0)}",
        catalogo.isNotEmpty() &&
            catalogo.none { c.smartphoneRepository.obtenerInventario(it.id)?.stock == 0 }
    )

    val primero = catalogo.firstOrNull()
    lista += Verificacion(
        "Especificaciones",
        primero?.let { "${it.nombreCompleto}: ${it.especificaciones.resumen}" } ?: "Sin equipos",
        primero != null
    )

    var carrito = Carrito()
    catalogo.take(2).forEach { s ->
        c.agregarAlCarrito(carrito, s.id).onSuccess { carrito = it }
    }
    lista += Verificacion(
        "Carrito con IVA",
        "${carrito.cantidadTotal} equipos · total ${dolares(carrito.totalCentavos)}",
        carrito.cantidadTotal == 2 && carrito.totalCentavos > carrito.subtotalCentavos
    )

    val sinStock = c.agregarAlCarrito(Carrito(), smartphoneId = 6)
    lista += Verificacion(
        "Validación de inventario",
        sinStock.exceptionOrNull()?.message ?: "Debió rechazar un equipo sin stock",
        sinStock.isFailure
    )

    val orden = c.crearOrden(DatosDePrueba.usuarioDemo, carrito)
    lista += Verificacion(
        "Orden creada",
        orden.getOrNull()?.let { "Orden #${it.id} · ${it.estado} · ${it.items.size} ítems" }
            ?: (orden.exceptionOrNull()?.message ?: "Error"),
        orden.isSuccess
    )
    return lista
}
