package com.ute.movilshop.domain.model

/** Venta confirmada a partir de un carrito. */
data class Orden(
    val id: Int,
    val usuario: Usuario,
    val items: List<ItemCarrito>,
    val totalCentavos: Long,
    val fechaMillis: Long,
    val estado: EstadoOrden = EstadoOrden.PENDIENTE
)

enum class EstadoOrden { PENDIENTE, PAGADA, ENVIADA, ENTREGADA, CANCELADA }
