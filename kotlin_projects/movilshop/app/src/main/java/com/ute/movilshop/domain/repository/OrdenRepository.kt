package com.ute.movilshop.domain.repository

import com.ute.movilshop.domain.model.Orden

interface OrdenRepository {
    fun guardar(orden: Orden): Orden
    fun obtenerOrdenes(usuarioId: Int): List<Orden>
    fun siguienteId(): Int
}
