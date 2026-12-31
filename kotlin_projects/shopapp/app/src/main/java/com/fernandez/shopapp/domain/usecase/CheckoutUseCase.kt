package com.fernandez.shopapp.domain.usecase

import com.fernandez.shopapp.domain.model.Cart
import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.repository.OrderRepository
import javax.inject.Inject

/**
 * Convierte el carrito en un pedido. ShopAPI lo hace en tres pasos: crear el pedido vacío,
 * agregar cada producto y confirmarlo (ahí descuenta el stock). Si algo falla después de crearlo,
 * el pedido queda pendiente en el servidor y el mensaje indica su número.
 */
class CheckoutUseCase @Inject constructor(
    private val orders: OrderRepository,
) {
    suspend operator fun invoke(cart: Cart): Result<Order> {
        if (cart.items.isEmpty()) return Result.failure(IllegalStateException("El carrito está vacío"))

        val order = orders.createOrder().getOrElse { return Result.failure(it) }
        for (item in cart.items) {
            orders.addItem(order.id, item.product.id, item.quantity).onFailure {
                return pendingFailure(order.id, "No se pudo agregar ${item.product.name}", it)
            }
        }
        return orders.confirmOrder(order.id).fold(
            onSuccess = { Result.success(it) },
            onFailure = { pendingFailure(order.id, "No se pudo confirmar", it) },
        )
    }

    private fun pendingFailure(orderId: Int, what: String, cause: Throwable): Result<Order> =
        Result.failure(
            IllegalStateException("$what: ${cause.message ?: "error desconocido"} El pedido #$orderId quedó pendiente.", cause),
        )
}
