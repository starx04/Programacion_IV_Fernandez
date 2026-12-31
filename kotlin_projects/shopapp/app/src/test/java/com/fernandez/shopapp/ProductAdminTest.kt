package com.fernandez.shopapp

import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.parsePrice
import com.fernandez.shopapp.domain.model.parseStock
import com.fernandez.shopapp.presentation.viewmodel.ProductStockFilter
import com.fernandez.shopapp.presentation.viewmodel.ProductsAdminUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductAdminTest {

    private fun product(id: Int, name: String, stock: Int, active: Boolean) = Product(
        id = id, name = name, description = "", price = 10.0, priceWithTax = 11.5, stock = stock,
        inStock = stock > 0, isActive = active, imageUrl = null, categoryId = 1, categoryName = null,
        createdAt = "", updatedAt = "",
    )

    @Test
    fun parsePrice_aceptaComaYRechazaValoresInvalidos() {
        assertEquals(19.99, parsePrice(" 19,99 ")!!, 0.0001)
        assertEquals(5.0, parsePrice("5")!!, 0.0)
        listOf("", "0", "-3", "abc", "NaN", "1.999", "1e3").forEach { assertNull(it, parsePrice(it)) }
    }

    @Test
    fun parseStock_soloEnterosDesdeCero() {
        assertEquals(0, parseStock("0"))
        listOf("", "-1", "2.5", "x").forEach { assertNull(it, parseStock(it)) }
    }

    @Test
    fun filtered_combinaBusquedaYFiltro() {
        val state = ProductsAdminUiState(
            products = listOf(
                product(1, "Audífonos", 0, true),
                product(2, "Audio Pro", 8, true),
                product(3, "Teclado", 0, false),
            ),
        )
        fun ids(search: String, filter: ProductStockFilter) =
            state.copy(search = search, stockFilter = filter).filtered.map { it.id }
        assertEquals(listOf(1, 2), ids(" aud", ProductStockFilter.ALL))
        assertEquals(listOf(1), ids("AUD", ProductStockFilter.OUT_OF_STOCK))
        assertEquals(listOf(3), ids("", ProductStockFilter.INACTIVE))
    }
}
