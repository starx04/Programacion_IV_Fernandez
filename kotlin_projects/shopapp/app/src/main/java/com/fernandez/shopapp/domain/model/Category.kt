package com.fernandez.shopapp.domain.model

import java.text.Normalizer

data class Category(
    val id: Int,
    val name: String,
    val slug: String,
    val description: String,
    val isActive: Boolean,
    val totalProducts: Int,
    val createdAt: String,
)

/** Datos para crear o editar una categoría (sin id ni campos calculados). */
data class CategoryPayload(
    val name: String,
    val slug: String,
    val description: String,
    val isActive: Boolean,
)

/** "Electrónica y Niños" -> "electronica-y-ninos" */
fun String.toSlug(): String = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "")
    .replace(Regex("[^a-z0-9]+"), "-")
    .trim('-')

fun isValidSlug(slug: String): Boolean = slug.matches(Regex("[a-z0-9-]+"))
