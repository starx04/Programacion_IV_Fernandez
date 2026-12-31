package com.fernandez.shopapp.data.remote.dto

import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.domain.model.CategoryPayload
import com.google.gson.annotations.SerializedName

data class CategoryDto(
    val id: Int,
    val name: String,
    val slug: String,
    val description: String,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("total_products") val totalProducts: Int,
    @SerializedName("created_at") val createdAt: String,
)

data class CategoryRequestDto(
    val name: String,
    val slug: String,
    val description: String,
    @SerializedName("is_active") val isActive: Boolean,
)

/** PATCH parcial: cambia solo el estado, sin reenviar datos que podrían estar desactualizados. */
data class ActiveRequestDto(@SerializedName("is_active") val isActive: Boolean)

data class CategoryStatsDto(
    val total: Int,
    val active: Int,
    val inactive: Int,
)

// ── Mappers ────────────────────────────────────────────────────
fun CategoryDto.toDomain() = Category(
    id = id,
    name = name,
    slug = slug,
    description = description,
    isActive = isActive,
    totalProducts = totalProducts,
    createdAt = createdAt,
)

fun CategoryPayload.toRequest() = CategoryRequestDto(
    name = name,
    slug = slug,
    description = description,
    isActive = isActive,
)
