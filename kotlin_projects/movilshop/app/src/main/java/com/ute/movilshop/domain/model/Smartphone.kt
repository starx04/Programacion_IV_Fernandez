package com.ute.movilshop.domain.model

/** Producto principal del catálogo. El precio se guarda en centavos para evitar errores de redondeo. */
data class Smartphone(
    val id: Int,
    val marca: Marca,
    val modelo: String,
    val especificaciones: Especificaciones,
    val precioCentavos: Long,
    val condicion: Condicion = Condicion.NUEVO
) {
    val nombreCompleto: String get() = "${marca.nombre} $modelo"
    val precio: Double get() = precioCentavos / 100.0
}

enum class Condicion { NUEVO, REACONDICIONADO }
