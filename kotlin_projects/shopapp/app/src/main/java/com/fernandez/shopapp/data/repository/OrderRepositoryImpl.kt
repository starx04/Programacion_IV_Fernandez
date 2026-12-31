package com.fernandez.shopapp.data.repository

import com.fernandez.shopapp.data.remote.api.OrderApi
import com.fernandez.shopapp.data.remote.dto.AddItemRequestDto
import com.fernandez.shopapp.data.remote.dto.UpdateStatusRequestDto
import com.fernandez.shopapp.data.remote.dto.toDomain
import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.repository.OrderRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val api: OrderApi,
) : OrderRepository {

    override suspend fun getOrders(page: Int?, status: OrderStatus?): Result<Pair<List<Order>, Int>> =
        apiCall { api.getOrders(page = page, status = status?.value) }
            .map { body -> body.results.map { it.toDomain() } to body.count }

    override suspend fun getOrder(id: Int): Result<Order> =
        apiCall { api.getOrder(id) }.map { it.toDomain() }

    override suspend fun createOrder(): Result<Order> =
        apiCall { api.createOrder() }.map { it.toDomain() }

    override suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order> =
        apiCall { api.addItem(orderId, AddItemRequestDto(productId, quantity)) }.map { it.toDomain() }

    override suspend fun confirmOrder(orderId: Int): Result<Order> =
        apiCall { api.confirmOrder(orderId) }.map { it.toDomain() }

    override suspend fun updateStatus(orderId: Int, status: OrderStatus): Result<Order> =
        apiCall { api.updateStatus(orderId, UpdateStatusRequestDto(status.value)) }.map { it.toDomain() }

    override suspend fun getStats(): Result<Map<String, Any>> =
        apiCall { api.getStats() }.map { s ->
            mapOf(
                "total_orders" to s.totalOrders,
                "total_revenue" to s.totalRevenue,
                "by_status" to s.byStatus,
            )
        }
}
