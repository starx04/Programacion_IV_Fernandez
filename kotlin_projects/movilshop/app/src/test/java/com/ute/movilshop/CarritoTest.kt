package com.ute.movilshop

import com.ute.movilshop.data.local.DatosDePrueba
import com.ute.movilshop.di.AppContainer
import com.ute.movilshop.domain.model.Carrito
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CarritoTest {

    @Test
    fun agregarMismoEquipo_sumaCantidad() {
        val a55 = DatosDePrueba.smartphones.first { it.id == 1 }
        val carrito = Carrito().agregar(a55).agregar(a55)
        assertEquals(1, carrito.items.size)
        assertEquals(2, carrito.cantidadTotal)
    }

    @Test
    fun total_incluyeIva15() {
        val a55 = DatosDePrueba.smartphones.first { it.id == 1 }   // 449.00 USD
        val carrito = Carrito().agregar(a55)
        assertEquals(44_900L, carrito.subtotalCentavos)
        assertEquals(6_735L, carrito.ivaCentavos)
        assertEquals(51_635L, carrito.totalCentavos)
    }

    @Test
    fun equipoSinStock_esRechazado() {
        val c = AppContainer()
        assertTrue(c.agregarAlCarrito(Carrito(), smartphoneId = 6).isFailure)
    }

    @Test
    fun crearOrden_descuentaInventario() {
        val c = AppContainer()
        val carrito = c.agregarAlCarrito(Carrito(), smartphoneId = 3).getOrThrow()
        c.crearOrden(DatosDePrueba.usuarioDemo, carrito).getOrThrow()
        assertEquals(1, c.smartphoneRepository.obtenerInventario(3)?.stock)
    }
}
