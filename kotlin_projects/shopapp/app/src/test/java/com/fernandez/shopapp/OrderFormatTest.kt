package com.fernandez.shopapp

import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.model.taxAmount
import com.fernandez.shopapp.domain.model.totalWithTax
import com.fernandez.shopapp.presentation.components.countLabel
import com.fernandez.shopapp.presentation.components.formatDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderFormatTest {

    private val quito = ZoneId.of("America/Guayaquil")

    @Test
    fun totalDelPedido_sumaElIva() {
        val order = Order(1, "ana", OrderStatus.CONFIRMED, 100.0, 2, emptyList(), "", "")
        assertEquals(15.0, order.taxAmount, 0.001)
        assertEquals(115.0, order.totalWithTax, 0.001)
    }

    @Test
    fun formatDate_convierteDeUtcALaHoraLocal() {
        // 02:30 UTC del 14 son las 21:30 del 13 en Quito.
        val text = formatDate("2026-12-14T02:30:00.071989Z", withTime = true, zone = quito)
        assertTrue(text, text.startsWith("13") && text.endsWith("21:30"))
    }

    @Test
    fun formatDate_textoInvalido_noFalla() = assertEquals("2026-12-14", formatDate("2026-12-14 raro"))

    @Test
    fun countLabel_singularPluralYFiltro() {
        assertEquals("1 producto", countLabel(1, one = "producto", many = "productos"))
        assertEquals("0 productos", countLabel(0, one = "producto", many = "productos"))
        assertEquals("1 de 38 usuarios", countLabel(1, 38, "usuario", "usuarios"))
    }
}
