package com.fernandez.shopapp.data.remote.interceptor

import com.fernandez.shopapp.BuildConfig
import com.fernandez.shopapp.data.local.TokenDataStore
import com.fernandez.shopapp.data.remote.dto.TokenRefreshRequest
import com.fernandez.shopapp.data.remote.dto.TokenRefreshResponseDto
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

private const val HEADER_AUTH = "Authorization"
private const val HEADER_RETRY = "X-Retry"

/** Agrega "Authorization: Bearer <access>" a cada petición si hay sesión. */
@Singleton
class BearerTokenInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val access = runBlocking { tokenDataStore.getAccessToken() }
        val request = chain.request().newBuilder().apply {
            if (!access.isNullOrBlank()) header(HEADER_AUTH, "Bearer $access")
        }.build()
        return chain.proceed(request)
    }
}

/**
 * OkHttp llama a este Authenticator cuando una petición responde 401.
 * Renueva el access token con el refresh token y repite la petición una sola vez.
 * Si la renovación falla, borra la sesión (la UI vuelve al login).
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
) : Authenticator {

    private val gson = Gson()

    // Cliente aparte, sin interceptores: si usara el cliente principal, un 401 en el
    // refresh volvería a entrar aquí y quedaría en bucle.
    private val refreshClient by lazy { OkHttpClient() }

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header(HEADER_RETRY) != null) return null
        // En auth/ un 401 significa credenciales incorrectas, no token vencido: no se renueva nada.
        if (response.request.url.encodedPath.contains("/auth/")) return null

        // synchronized: si varias peticiones reciben 401 a la vez, solo una renueva el token.
        synchronized(this) {
            val sentToken = response.request.header(HEADER_AUTH)?.removePrefix("Bearer ")
            val currentToken = runBlocking { tokenDataStore.getAccessToken() }

            // Otra petición ya lo renovó mientras esperábamos: reintentar con el nuevo.
            if (!currentToken.isNullOrBlank() && currentToken != sentToken) {
                return response.request.withToken(currentToken)
            }

            val refresh = runBlocking { tokenDataStore.getRefreshToken() } ?: return null
            val newAccess = requestNewAccessToken(refresh) ?: run {
                runBlocking { tokenDataStore.clearSession() }
                return null
            }
            return response.request.withToken(newAccess)
        }
    }

    /** Llama a auth/token/refresh/ y guarda el par nuevo (ShopAPI rota también el refresh). */
    private fun requestNewAccessToken(refresh: String): String? {
        val request = Request.Builder()
            .url("${BuildConfig.API_BASE_URL}auth/token/refresh/")
            .post(gson.toJson(TokenRefreshRequest(refresh)).toRequestBody("application/json".toMediaType()))
            .build()

        val tokens = runCatching {
            refreshClient.newCall(request).execute().use { res ->
                if (!res.isSuccessful) return null
                gson.fromJson(res.body?.string(), TokenRefreshResponseDto::class.java)
            }
        }.getOrNull() ?: return null

        runBlocking {
            // Guardar solo el access dejaría un refresh ya invalidado: la siguiente renovación daría 401.
            if (tokens.refresh != null) tokenDataStore.saveTokens(tokens.access, tokens.refresh)
            else tokenDataStore.saveAccessToken(tokens.access)
        }
        return tokens.access
    }

    private fun Request.withToken(token: String): Request = newBuilder()
        .header(HEADER_AUTH, "Bearer $token")
        .header(HEADER_RETRY, "true")
        .build()
}
