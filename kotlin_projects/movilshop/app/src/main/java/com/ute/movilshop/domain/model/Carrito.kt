package com.ute.movilshop.domain.model

data class ItemCarrito(
    val smartphone: Smartphone,
    val cantidad: Int
) {
    val subtotalCentavos: Long get() = smartphone.precioCentavos * cantidad
}

/** Carrito inmutable: cada operación devuelve un carrito nuevo. */
data class Carrito(
    val items: List<ItemCarrito> = emptyList()
) {
    val cantidadTotal: Int get() = items.sumOf { it.cantidad }
    val subtotalCentavos: Long get() = items.sumOf { it.subtotalCentavos }
    val ivaCentavos: Long get() = subtotalCentavos * IVA_PORCENTAJE / 100
    val totalCentavos: Long get() = subtotalCentavos + ivaCentavos
    val estaVacio: Boolean get() = items.isEmpty()

    fun agregar(smartphone: Smartphone, cantidad: Int = 1): Carrito {
        val existente = items.find { it.smartphone.id == smartphone.id }
        val nuevos = if (existente != null) {
            items.map {
                if (it.smartphone.id == smartphone.id) it.copy(cantidad = it.cantidad + cantidad) else it
            }
        } else {
            items + ItemCarrito(smartphone, cantidad)
        }
        return copy(items = nuevos)
    }

    fun quitar(smartphoneId: Int): Carrito = copy(items = items.filterNot { it.smartphone.id == smartphoneId })

    companion object {
        const val IVA_PORCENTAJE = 15L   // IVA Ecuador
    }
}
