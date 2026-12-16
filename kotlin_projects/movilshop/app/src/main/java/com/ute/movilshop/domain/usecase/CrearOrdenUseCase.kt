package com.ute.movilshop.domain.usecase

import com.ute.movilshop.domain.model.Carrito
import com.ute.movilshop.domain.model.Orden
import com.ute.movilshop.domain.model.Usuario
import com.ute.movilshop.domain.repository.OrdenRepository
import com.ute.movilshop.domain.repository.SmartphoneRepository

/** Convierte el carrito en una orden y descuenta el inventario. */
class CrearOrdenUseCase(
    private val smartphones: SmartphoneRepository,
    private val ordenes: OrdenRepository
) {
    operator fun invoke(usuario: Usuario, carrito: Carrito): Result<Orden> {
        if (carrito.estaVacio) return Result.failure(IllegalStateException("El carrito está vacío"))
        carrito.items.forEach { item ->
            if (!smartphones.descontarStock(item.smartphone.id, item.cantidad)) {
                return Result.failure(IllegalStateException("Sin stock: ${item.smartphone.nombreCompleto}"))
            }
        }
        val orden = Orden(
            id = ordenes.siguienteId(),
            usuario = usuario,
            items = carrito.items,
            totalCentavos = carrito.totalCentavos,
            fechaMillis = System.currentTimeMillis()
        )
        return Result.success(ordenes.guardar(orden))
    }
}
