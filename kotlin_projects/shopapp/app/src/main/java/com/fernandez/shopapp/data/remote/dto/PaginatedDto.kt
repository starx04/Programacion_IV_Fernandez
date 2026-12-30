package com.fernandez.shopapp.data.remote.dto

/** Envoltorio de paginación de ShopAPI: { count, next, previous, results }. */
data class PaginatedDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>,
)
