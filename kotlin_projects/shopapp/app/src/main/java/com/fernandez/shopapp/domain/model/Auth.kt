package com.fernandez.shopapp.domain.model

/** Par de tokens JWT que entrega ShopAPI al autenticarse. */
data class AuthTokens(
    val access: String,
    val refresh: String,
)

/** Usuario con sesión iniciada (lo que la app necesita saber de él). */
data class LoggedUser(
    val id: Int,
    val username: String,
    val email: String,
    val isStaff: Boolean,
)
