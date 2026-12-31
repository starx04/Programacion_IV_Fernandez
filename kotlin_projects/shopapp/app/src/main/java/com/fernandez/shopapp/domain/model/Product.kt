package com.fernandez.shopapp.domain.model

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val priceWithTax: Double,
    val stock: Int,
    val inStock: Boolean,
    val isActive: Boolean,
    val imageUrl: String?,
    val categoryId: Int?,
    val categoryName: String?,
    val createdAt: String,
    val updatedAt: String,
)

data class ProductPayload(
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int,
    val isActive: Boolean,
    val categoryId: Int,
)

/** Filtros del listado de productos; los null no se envían al backend. */
data class ProductFilters(
    val search: String? = null,
    val category: Int? = null,
    val priceMin: Double? = null,
    val priceMax: Double? = null,
    val stockMin: Int? = null,
    val isActive: Boolean? = null,
    val ordering: String? = null,
    val page: Int = 1,
    val pageSize: Int = 12,
)

/** Precio escrito por el usuario (con punto o coma): mayor que 0 y con hasta dos decimales. */
fun parsePrice(text: String): Double? = text.trim().replace(',', '.')
    .takeIf { it.matches(Regex("\\d+(\\.\\d{1,2})?")) }
    ?.toDoubleOrNull()
    ?.takeIf { it > 0 }

/** Entero desde 0, o null si no es válido. */
fun parseStock(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it >= 0 }
