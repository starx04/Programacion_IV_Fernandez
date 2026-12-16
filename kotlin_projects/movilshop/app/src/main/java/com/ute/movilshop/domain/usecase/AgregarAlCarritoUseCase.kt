package com.ute.movilshop.domain.usecase

import com.ute.movilshop.domain.model.Carrito
import com.ute.movilshop.domain.repository.SmartphoneRepository

/** Agrega un equipo al carrito validando que haya stock suficiente. */
class AgregarAlCarritoUseCase(private val repositorio: SmartphoneRepository) {
    operator fun invoke(carrito: Carrito, smartphoneId: Int, cantidad: Int = 1): Result<Carrito> {
        val smartphone = repositorio.obtenerPorId(smartphoneId)
            ?: return Result.failure(IllegalArgumentException("Equipo no encontrado"))
        val stock = repositorio.obtenerInventario(smartphoneId)?.stock ?: 0
        val enCarrito = carrito.items.find { it.smartphone.id == smartphoneId }?.cantidad ?: 0
        if (enCarrito + cantidad > stock) {
            return Result.failure(IllegalStateException("Stock insuficiente de ${smartphone.nombreCompleto}"))
        }
        return Result.success(carrito.agregar(smartphone, cantidad))
    }
}
