package com.fernandez.shopapp

import com.fernandez.shopapp.data.repository.toQueryMap
import com.fernandez.shopapp.domain.model.Cart
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.ProductFilters
import com.fernandez.shopapp.presentation.components.formatPrice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartTest {

    private fun product(id: Int, price: Double = 10.0, stock: Int = 5) = Product(
        id = id, name = "P$id", description = "", price = price, priceWithTax = price * 1.15,
        stock = stock, inStock = stock > 0, isActive = true, imageUrl = null,
        categoryId = 1, categoryName = "Cat", createdAt = "", updatedAt = "",
    )

    @Test
    fun add_mismoProducto_sumaCantidad() {
        val cart = Cart().add(product(1)).add(product(1), 2)
        assertEquals(1, cart.items.size)
        assertEquals(3, cart.totalItems)
    }

    @Test
    fun add_noSuperaElStock() {
        assertEquals(5, Cart().add(product(1), 9).totalItems)
        assertEquals(5, Cart().add(product(1), 4).add(product(1), 4).totalItems)
        assertTrue(Cart().add(product(1, stock = 0)).items.isEmpty())
    }

    @Test
    fun updateQuantity_limitaYElimina() {
        val cart = Cart().add(product(1)).add(product(2))
        assertEquals(5, cart.updateQuantity(1, 50).items.first().quantity)
        assertEquals(listOf(2), cart.updateQuantity(1, 0).items.map { it.product.id })
    }

    @Test
    fun totales_conYSinIva() {
        val cart = Cart().add(product(1, 10.0), 2).add(product(2, 5.0))
        assertEquals(25.0, cart.subtotal, 0.001)
        assertEquals(28.75, cart.totalWithTax, 0.001)
    }

    @Test
    fun totalConIva_coincideConElDelPedido() {
        // 2 x 182.49 = 364.98; con IVA 419.727. El precio unitario redondeado daría 419.72.
        val cart = Cart().add(product(1, 182.49).copy(priceWithTax = 209.86), 2)
        assertEquals("$419.73", formatPrice(cart.totalWithTax))
    }

    @Test
    fun filtros_omiteLosVacios() {
        assertEquals(mapOf("page" to "1", "page_size" to "12"), ProductFilters().toQueryMap())
        val q = ProductFilters(search = "mouse", category = 3, isActive = true, page = 2).toQueryMap()
        assertEquals("mouse", q["search"])
        assertEquals("3", q["category"])
        assertEquals("true", q["is_active"])
        assertEquals("2", q["page"])
    }

    @Test
    fun formatPrice_dosDecimalesConPunto() = assertEquals("$49.90", formatPrice(49.9))
}
