package com.ute.movilshop.domain.model

data class Usuario(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: Rol = Rol.CLIENTE
)

enum class Rol { CLIENTE, VENDEDOR, ADMINISTRADOR }
