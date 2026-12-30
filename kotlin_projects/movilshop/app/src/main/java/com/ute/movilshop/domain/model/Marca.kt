package com.ute.movilshop.domain.model

/** Fabricante de equipos (Samsung, Apple, Xiaomi...). */
data class Marca(
    val id: Int,
    val nombre: String,
    val paisOrigen: String
)
