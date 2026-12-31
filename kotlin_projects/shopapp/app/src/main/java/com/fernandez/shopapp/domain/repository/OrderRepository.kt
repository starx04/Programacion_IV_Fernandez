package com.fernandez.shopapp.domain.repository

import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus

interface OrderRepository {
    /** Devuelve la página pedida y el total de pedidos. Un cliente solo recibe los suyos. */
    suspend fun getOrders(page: Int? = null, status: OrderStatus? = null): Result<Pair<List<Order>, Int>>
    suspend fun getOrder(id: Int): Result<Order>
    suspend fun createOrder(): Result<Order>
    suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order>
    suspend fun confirmOrder(orderId: Int): Result<Order>
    suspend fun updateStatus(orderId: Int, status: OrderStatus): Result<Order>
    suspend fun getStats(): Result<Map<String, Any>>
}
