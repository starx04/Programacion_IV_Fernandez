package com.fernandez.shopapp

import com.fernandez.shopapp.domain.model.Cart
import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.repository.OrderRepository
import com.fernandez.shopapp.domain.usecase.CheckoutUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CheckoutUseCaseTest {

    /** Repositorio falso: anota las llamadas y falla al agregar el producto [failOn]. */
    private class FakeOrders(val failOn: Int? = null) : OrderRepository {
        val calls = mutableListOf<String>()
        private fun order(status: OrderStatus) = Order(7, "ana", status, 0.0, 0, emptyList(), "", "")

        override suspend fun createOrder(): Result<Order> {
            calls += "crear"
            return Result.success(order(OrderStatus.PENDING))
        }
        override suspend fun addItem(orderId: Int, productId: Int, quantity: Int): Result<Order> {
            calls += "agregar $productId x$quantity"
            return if (productId == failOn) Result.failure(Exception("Sin stock."))
            else Result.success(order(OrderStatus.PENDING))
        }
        override suspend fun confirmOrder(orderId: Int): Result<Order> {
            calls += "confirmar"
            return Result.success(order(OrderStatus.CONFIRMED))
        }
        override suspend fun getOrders(page: Int?, status: OrderStatus?) = error("no usado")
        override suspend fun getOrder(id: Int) = error("no usado")
        override suspend fun updateStatus(orderId: Int, status: OrderStatus) = error("no usado")
        override suspend fun getStats() = error("no usado")
    }

    private fun product(id: Int) = Product(
        id = id, name = "P$id", description = "", price = 10.0, priceWithTax = 11.5, stock = 5,
        inStock = true, isActive = true, imageUrl = null, categoryId = 1, categoryName = null,
        createdAt = "", updatedAt = "",
    )

    @Test
    fun checkout_creaAgregaYConfirma() = runBlocking {
        val orders = FakeOrders()
        val result = CheckoutUseCase(orders)(Cart().add(product(1), 2).add(product(2)))
        assertEquals(OrderStatus.CONFIRMED, result.getOrThrow().status)
        assertEquals(listOf("crear", "agregar 1 x2", "agregar 2 x1", "confirmar"), orders.calls)
    }

    @Test
    fun checkout_siFallaUnProducto_noConfirmaEIndicaElPedido() = runBlocking {
        val orders = FakeOrders(failOn = 2)
        val message = CheckoutUseCase(orders)(Cart().add(product(1)).add(product(2))).exceptionOrNull()?.message.orEmpty()
        assertTrue(message, message.contains("P2") && message.contains("Sin stock") && message.contains("#7"))
        assertTrue("confirmar" !in orders.calls)
    }

    @Test
    fun checkout_carritoVacio_noLlamaAlBackend() = runBlocking {
        val orders = FakeOrders()
        assertTrue(CheckoutUseCase(orders)(Cart()).isFailure)
        assertTrue(orders.calls.isEmpty())
    }
}
