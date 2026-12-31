package com.fernandez.shopapp.domain.model

/**
 * IVA del catálogo. Es la única regla del backend repetida en la app: los productos ya traen
 * price_with_tax, pero el total de un pedido llega sin impuesto y hay que sumarlo.
 */
const val TAX_RATE = 0.15

val Order.taxAmount: Double get() = total * TAX_RATE

/** Lo que paga el cliente; [Order.total] es el subtotal sin IVA. */
val Order.totalWithTax: Double get() = total + taxAmount
