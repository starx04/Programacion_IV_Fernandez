package com.fernandez.shopapp.domain.model

/** Un producto con menos unidades que esto aparece en la alerta de stock bajo. */
const val LOW_STOCK_LIMIT = 5

data class DashboardStats(
    val activeProducts: Int,
    val outOfStockProducts: Int,
    val avgPrice: Double,
    val activeCategories: Int,
    val totalCategories: Int,
    val totalOrders: Int,
    val totalRevenue: Double,
    val ordersByStatus: Map<OrderStatus, Int>,
    val activeUsers: Int,
    val totalUsers: Int,
    val lowStock: List<Product>,
) {
    val pendingOrders: Int get() = ordersByStatus[OrderStatus.PENDING] ?: 0
}

/** Une las estadísticas de cada repositorio; un dato ausente cuenta como cero. */
fun dashboardStats(
    products: Map<String, Any>,
    categories: Map<String, Any>,
    orders: Map<String, Any>,
    users: Map<String, Any>,
    leastStocked: List<Product>,
): DashboardStats {
    fun Map<String, Any>.int(key: String) = (this[key] as? Number)?.toInt() ?: 0
    fun Map<String, Any>.double(key: String) = (this[key] as? Number)?.toDouble() ?: 0.0
    val byStatus = orders["by_status"] as? Map<*, *> ?: emptyMap<Any, Any>()

    return DashboardStats(
        activeProducts = products.int("total_active"),
        outOfStockProducts = products.int("out_of_stock"),
        avgPrice = products.double("avg_price"),
        activeCategories = categories.int("active"),
        totalCategories = categories.int("total"),
        totalOrders = orders.int("total_orders"),
        totalRevenue = orders.double("total_revenue"),
        ordersByStatus = OrderStatus.entries.associateWith { (byStatus[it.value] as? Number)?.toInt() ?: 0 },
        activeUsers = users.int("active"),
        totalUsers = users.int("total"),
        lowStock = leastStocked.filter { it.stock < LOW_STOCK_LIMIT },
    )
}
