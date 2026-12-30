package com.ute.movilshop.data.repository

import com.ute.movilshop.domain.model.Orden
import com.ute.movilshop.domain.repository.OrdenRepository

class OrdenRepositoryImpl : OrdenRepository {

    private val ordenes = mutableListOf<Orden>()

    override fun guardar(orden: Orden): Orden = orden.also { ordenes += it }

    override fun obtenerOrdenes(usuarioId: Int): List<Orden> = ordenes.filter { it.usuario.id == usuarioId }

    override fun siguienteId(): Int = ordenes.size + 1
}
