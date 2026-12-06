package com.ute.catalogo.model

// Producto local — usado en los pasos 1 al 4
data class Producto(
    val id:        Int,
    val nombre:    String,
    val precio:    Double,
    val categoria: String,
    val stock:     Int,
    val activo:    Boolean = true
)

// Producto de la API — mapea el JSON de los pasos 5 y 6
data class ProductoApi(
    val id:            Int,
    val name:          String,
    val slug:          String,
    val price:         String,
    val stock:         Int,
    val is_active:     Boolean,
    val url_image:     String,
    val category_name: String
)

data class PaginatedResponse(
    val count:    Int,
    val next:     String?,
    val previous: String?,
    val results:  List<ProductoApi>
)

// Datos locales de muestra para los primeros pasos
val productosDeMuestra = listOf(
    Producto(1, "Samsung Galaxy S25", 899.99, "Android", 8),
    Producto(2, "iPhone 16", 999.99, "iOS", 5),
    Producto(3, "Xiaomi 14T", 649.99, "Android", 12),
    Producto(4, "Google Pixel 9", 799.99, "Android", 7),
    Producto(5, "Samsung Galaxy Z Flip6", 1099.99, "Android", 4),
    Producto(6, "iPhone 16e", 699.99, "iOS", 9),
    Producto(7, "Motorola Edge 50 Pro", 599.99, "Android", 10),
    Producto(8, "Nothing Phone (2)", 549.99, "Android", 0, activo = false),
)