package com.fernandez.shopapp.domain.repository

import com.fernandez.shopapp.domain.model.LoggedUser
import kotlinx.coroutines.flow.Flow

/** Autenticación contra ShopAPI y sesión guardada en el dispositivo. */
interface AuthRepository {
    /**
     * Usuario con sesión activa, o null. Es un Flow para que la UI reaccione también cuando
     * la sesión se borra desde fuera (p. ej. el Authenticator al fallar la renovación del token).
     */
    val currentUser: Flow<LoggedUser?>

    suspend fun login(username: String, password: String): Result<LoggedUser>

    suspend fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Result<LoggedUser>

    /** Invalida el refresh token en el backend (si se puede) y siempre borra la sesión local. */
    suspend fun logout()

    /** Pide el correo de recuperación. Tiene éxito aunque el correo no esté registrado. */
    suspend fun requestPasswordReset(email: String): Result<Unit>

    suspend fun confirmPasswordReset(uid: String, token: String, password: String, password2: String): Result<Unit>

    suspend fun getStoredUser(): LoggedUser?

    suspend fun isLoggedIn(): Boolean
}
