package com.ute.movilshop.data.repository

import com.ute.movilshop.data.local.DatosDePrueba
import com.ute.movilshop.domain.model.Inventario
import com.ute.movilshop.domain.model.Marca
import com.ute.movilshop.domain.model.Smartphone
import com.ute.movilshop.domain.repository.SmartphoneRepository

/** Implementación en memoria del catálogo. */
class SmartphoneRepositoryImpl : SmartphoneRepository {

    private val stock: MutableMap<Int, Inventario> =
        DatosDePrueba.inventario.associateBy { it.smartphoneId }.toMutableMap()

    override fun obtenerMarcas(): List<Marca> = DatosDePrueba.marcas

    override fun obtenerCatalogo(): List<Smartphone> = DatosDePrueba.smartphones

    override fun obtenerPorId(id: Int): Smartphone? = DatosDePrueba.smartphones.find { it.id == id }

    override fun obtenerInventario(smartphoneId: Int): Inventario? = stock[smartphoneId]

    override fun descontarStock(smartphoneId: Int, cantidad: Int): Boolean {
        val actual = stock[smartphoneId] ?: return false
        if (actual.stock < cantidad) return false
        stock[smartphoneId] = actual.copy(stock = actual.stock - cantidad)
        return true
    }
}
