package com.ute.movilshop.domain.model

/** Existencias de un smartphone en la tienda. */
data class Inventario(
    val smartphoneId: Int,
    val stock: Int,
    val stockMinimo: Int = 3
) {
    val disponible: Boolean get() = stock > 0
    val bajoStock: Boolean get() = stock in 1..stockMinimo
}
