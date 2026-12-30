package com.ute.movilshop.domain.repository

import com.ute.movilshop.domain.model.Inventario
import com.ute.movilshop.domain.model.Marca
import com.ute.movilshop.domain.model.Smartphone

/** Contrato del catálogo. El dominio no sabe si los datos vienen de memoria, Room o una API. */
interface SmartphoneRepository {
    fun obtenerMarcas(): List<Marca>
    fun obtenerCatalogo(): List<Smartphone>
    fun obtenerPorId(id: Int): Smartphone?
    fun obtenerInventario(smartphoneId: Int): Inventario?
    fun descontarStock(smartphoneId: Int, cantidad: Int): Boolean
}
