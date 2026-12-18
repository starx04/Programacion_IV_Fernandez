package com.fernandez.shopapp.data.remote

import com.google.gson.JsonParser
import okhttp3.ResponseBody

/**
 * Error del backend ya traducido a un texto que se puede mostrar al usuario.
 *
 * @param status código HTTP (sirve para decidir en la UI, p. ej. 401 -> volver al login)
 * @param fieldErrors errores por campo cuando el backend responde {"campo": ["mensaje"]}
 */
data class ApiError(
    val status: Int,
    override val message: String,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
) : Exception(message)

/**
 * ShopAPI responde errores en tres formatos:
 *  1. {"detail": "..."}            -> 401, 403, 404 y algunos 400
 *  2. {"error": "..."}             -> reglas de negocio
 *  3. {"campo": ["...", ...]}      -> validación por campo
 */
fun parseApiError(status: Int, body: ResponseBody?): ApiError =
    parseApiError(status, runCatching { body?.string() }.getOrNull())

fun parseApiError(status: Int, raw: String?): ApiError {
    if (raw.isNullOrBlank()) return ApiError(status, genericMessage(status))

    val json = runCatching { JsonParser.parseString(raw) }.getOrNull()
        ?.takeIf { it.isJsonObject }?.asJsonObject
        ?: return ApiError(status, genericMessage(status))

    for (key in listOf("detail", "error")) {
        json.get(key)?.takeIf { it.isJsonPrimitive }?.let { return ApiError(status, it.asString) }
    }

    val fieldErrors = json.entrySet()
        .filter { (_, value) -> value.isJsonArray }
        .associate { (field, value) ->
            field to value.asJsonArray.filter { it.isJsonPrimitive }.map { it.asString }
        }
        .filterValues { it.isNotEmpty() }

    if (fieldErrors.isNotEmpty()) {
        return ApiError(status, fieldErrors.values.first().first(), fieldErrors)
    }
    return ApiError(status, genericMessage(status))
}

private fun genericMessage(status: Int) = when (status) {
    401 -> "Tu sesión expiró. Inicia sesión de nuevo."
    403 -> "No tienes permiso para realizar esta acción."
    404 -> "No se encontró lo que buscabas."
    in 500..599 -> "El servidor tuvo un problema. Intenta más tarde."
    else -> "Ocurrió un error inesperado ($status)."
}
