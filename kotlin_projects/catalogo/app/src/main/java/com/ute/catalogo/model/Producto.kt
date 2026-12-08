package com.ute.catalogo.model

data class Producto(
    val id: Int,
    val marca: String,
    val modelo: String,
    val almacenamiento: String,
    val ram: String,
    val color: String,
    val precio: Double,
    val stock: Int,
    val activo: Boolean = true
) {
    val nombre: String
        get() = "$marca $modelo"

    val categoria: String
        get() = "Celular"
}

val productosDeMuestra = listOf(
    Producto(1, "Samsung", "Galaxy S25", "256 GB", "12 GB", "Negro", 899.0, 8),
    Producto(2, "Apple", "iPhone 16", "256 GB", "8 GB", "Azul", 999.0, 5),
    Producto(3, "Xiaomi", "14T", "512 GB", "12 GB", "Verde", 649.0, 12)
)