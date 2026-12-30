package com.fernandez.shopapp.data.repository

import com.fernandez.shopapp.data.remote.ApiError
import com.fernandez.shopapp.data.remote.parseApiError
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Ejecuta una llamada de Retrofit y la convierte en Result:
 *  - 2xx con cuerpo -> success
 *  - error HTTP     -> failure(ApiError) con el mensaje del backend
 *  - sin conexión   -> failure(ApiError) con un mensaje legible
 * Evita repetir el mismo if/else en cada repositorio.
 */
internal suspend fun <T> apiCall(call: suspend () -> Response<T>): Result<T> =
    execute(call).mapCatching { body -> body ?: throw ApiError(0, "Respuesta vacía del servidor") }

/** Variante para endpoints sin cuerpo útil (DELETE, logout...). */
internal suspend fun <T> apiCallUnit(call: suspend () -> Response<T>): Result<Unit> =
    execute(call).map { }

private suspend fun <T> execute(call: suspend () -> Response<T>): Result<T?> = try {
    val response = call()
    if (response.isSuccessful) Result.success(response.body())
    else Result.failure(parseApiError(response.code(), response.errorBody()))
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    Result.failure(ApiError(0, "No se pudo conectar con el servidor. Revisa tu conexión."))
}
