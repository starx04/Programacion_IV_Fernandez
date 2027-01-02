package com.fernandez.shopapp.domain.model

data class CartItem(
    val product: Product,
    val quantity: Int,
)

/**
 * Carrito inmutable: cada operación devuelve uno nuevo. Las reglas viven aquí y no en el
 * ViewModel para poder probarlas sin Android. Nunca se guarda más cantidad que el stock.
 */
data class Cart(val items: List<CartItem> = emptyList()) {

    val totalItems: Int get() = items.sumOf { it.quantity }
    val subtotal: Double get() = items.sumOf { it.product.price * it.quantity }
    /** IVA sobre el subtotal, igual que en el pedido: sumar precios ya redondeados descuadra centavos. */
    val totalWithTax: Double get() = subtotal * (1 + TAX_RATE)

    fun add(product: Product, quantity: Int = 1): Cart {
        val current = items.find { it.product.id == product.id }?.quantity ?: 0
        val target = (current + quantity).coerceAtMost(product.stock)
        return when {
            target <= 0 -> this
            current == 0 -> Cart(items + CartItem(product, target))
            // Se reemplaza también el producto: puede traer precio o stock más recientes.
            else -> Cart(items.map { if (it.product.id == product.id) CartItem(product, target) else it })
        }
    }

    fun updateQuantity(productId: Int, quantity: Int): Cart =
        if (quantity <= 0) remove(productId)
        else Cart(
            items.map {
                if (it.product.id == productId) it.copy(quantity = quantity.coerceAtMost(it.product.stock)) else it
            },
        )

    fun remove(productId: Int): Cart = Cart(items.filter { it.product.id != productId })
}
