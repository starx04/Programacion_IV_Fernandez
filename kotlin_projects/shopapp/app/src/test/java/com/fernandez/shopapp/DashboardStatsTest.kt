package com.fernandez.shopapp

import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.dashboardStats
import org.junit.Assert.assertEquals
import org.junit.Test

class DashboardStatsTest {

    private fun product(id: Int, stock: Int) = Product(
        id = id, name = "P$id", description = "", price = 10.0, priceWithTax = 11.5, stock = stock,
        inStock = stock > 0, isActive = true, imageUrl = null, categoryId = 1, categoryName = null,
        createdAt = "", updatedAt = "",
    )

    @Test
    fun uneLasEstadisticasDeCadaRepositorio() {
        val stats = dashboardStats(
            products = mapOf("total_active" to 14, "out_of_stock" to 1, "avg_price" to 25.5),
            categories = mapOf("total" to 9, "active" to 8),
            orders = mapOf("total_orders" to 6, "total_revenue" to 320, "by_status" to mapOf("pending" to 2, "confirmed" to 4)),
            users = mapOf("total" to 5, "active" to 4),
            leastStocked = listOf(product(1, 0), product(2, 4), product(3, 5)),
        )
        assertEquals(14, stats.activeProducts)
        assertEquals(320.0, stats.totalRevenue, 0.001)
        assertEquals(2, stats.pendingOrders)
        assertEquals(4, stats.ordersByStatus[OrderStatus.CONFIRMED])
        assertEquals(0, stats.ordersByStatus[OrderStatus.SHIPPED])
        assertEquals(listOf(1, 2), stats.lowStock.map { it.id })
    }

    @Test
    fun datosAusentes_cuentanComoCero() {
        val stats = dashboardStats(emptyMap(), emptyMap(), emptyMap(), emptyMap(), emptyList())
        assertEquals(0, stats.totalOrders)
        assertEquals(0.0, stats.avgPrice, 0.0)
        assertEquals(0, stats.pendingOrders)
    }
}
