package com.fernandez.shopapp

import com.fernandez.shopapp.data.remote.dto.CategorySummaryDto
import com.fernandez.shopapp.data.remote.dto.OrderDto
import com.fernandez.shopapp.data.remote.dto.ProductDto
import com.fernandez.shopapp.data.remote.dto.toDomain
import com.fernandez.shopapp.data.remote.parseApiError
import com.fernandez.shopapp.data.remote.resolveMediaUrl
import com.fernandez.shopapp.domain.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DataLayerTest {

    private val base = "http://10.0.2.2:8000/api/"

    @Test
    fun parseApiError_detail() {
        val e = parseApiError(401, """{"detail":"Token inválido"}""")
        assertEquals(401, e.status)
        assertEquals("Token inválido", e.message)
    }

    @Test
    fun parseApiError_errorDeNegocio() {
        assertEquals("Sin stock", parseApiError(400, """{"error":"Sin stock"}""").message)
    }

    @Test
    fun parseApiError_erroresPorCampo() {
        val e = parseApiError(400, """{"username":["Ya existe"],"password":["Muy corta"]}""")
        assertEquals("Ya existe", e.message)
        assertEquals(listOf("Muy corta"), e.fieldErrors["password"])
    }

    @Test
    fun parseApiError_cuerpoVacioOInvalido_usaMensajeGenerico() {
        assertTrue(parseApiError(500, "").message.contains("servidor"))
        assertTrue(parseApiError(404, "<html>").message.contains("No se encontró"))
    }

    @Test
    fun resolveMediaUrl_convierteRutaRelativa() {
        assertEquals("http://10.0.2.2:8000/media/p.jpg", resolveMediaUrl("/media/p.jpg", base))
        assertEquals("http://10.0.2.2:8000/media/p.jpg", resolveMediaUrl("media/p.jpg", base))
        assertEquals("https://cdn.x/p.jpg", resolveMediaUrl("https://cdn.x/p.jpg", base))
        assertNull(resolveMediaUrl(null, base))
    }

    @Test
    fun isLocalBackend_soloIpsPrivadas() {
        assertTrue(isLocalBackend(base))
        assertTrue(isLocalBackend("http://192.168.1.20:8000/api/"))
        assertTrue(isLocalBackend("http://172.16.0.5/api/"))
        assertFalse(isLocalBackend("http://172.32.0.5/api/"))
        assertFalse(isLocalBackend("https://higuera-fastapi-shopapi.francisco-higuera.site/api/"))
    }

    @Test
    fun productDto_precioTextoANumero() {
        val dto = ProductDto(
            id = 1, name = "Mouse", description = "", price = "19.99", priceWithTax = 22.99,
            stock = 3, inStock = true, isActive = true, imageUrl = null,
            category = CategorySummaryDto(2, "Accesorios"), createdAt = "", updatedAt = "",
        )
        val p = dto.toDomain()
        assertEquals(19.99, p.price, 0.0001)
        assertEquals("Accesorios", p.categoryName)
    }

    @Test
    fun orderDto_estadoDesconocido_esPendiente() {
        val dto = OrderDto(1, "ana", "algo_nuevo", "10.00", 0, emptyList(), "", "")
        assertEquals(OrderStatus.PENDING, dto.toDomain().status)
        assertEquals(OrderStatus.SHIPPED, dto.copy(status = "shipped").toDomain().status)
    }
}
