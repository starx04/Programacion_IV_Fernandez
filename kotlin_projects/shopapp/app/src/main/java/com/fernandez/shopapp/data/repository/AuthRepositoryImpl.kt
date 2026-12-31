package com.fernandez.shopapp.data.repository

import com.fernandez.shopapp.data.local.TokenDataStore
import com.fernandez.shopapp.data.remote.api.AuthApi
import com.fernandez.shopapp.data.remote.dto.AuthResponseDto
import com.fernandez.shopapp.data.remote.dto.LoginRequest
import com.fernandez.shopapp.data.remote.dto.LogoutRequest
import com.fernandez.shopapp.data.remote.dto.PasswordResetConfirmRequest
import com.fernandez.shopapp.data.remote.dto.PasswordResetRequest
import com.fernandez.shopapp.data.remote.dto.RegisterRequest
import com.fernandez.shopapp.domain.model.LoggedUser
import com.fernandez.shopapp.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenDataStore: TokenDataStore,
) : AuthRepository {

    // Hay sesión solo si existen el token y los datos del usuario a la vez.
    override val currentUser: Flow<LoggedUser?> =
        combine(tokenDataStore.isLoggedIn, tokenDataStore.userSnapshot) { loggedIn, user ->
            if (loggedIn && user != null) LoggedUser(user.id, user.username, user.email, user.isStaff) else null
        }

    override suspend fun login(username: String, password: String): Result<LoggedUser> =
        apiCall { api.login(LoginRequest(username.trim(), password)) }
            .map { saveSession(it) }

    override suspend fun register(
        username: String,
        email: String,
        password: String,
        password2: String,
    ): Result<LoggedUser> =
        apiCall { api.register(RegisterRequest(username.trim(), email.trim(), password, password2)) }
            .map { saveSession(it) }

    override suspend fun logout() {
        val refresh = tokenDataStore.getRefreshToken()
        // Si el backend no responde, igual se cierra la sesión en el dispositivo.
        if (!refresh.isNullOrBlank()) apiCallUnit { api.logout(LogoutRequest(refresh)) }
        tokenDataStore.clearSession()
    }

    override suspend fun requestPasswordReset(email: String): Result<Unit> =
        apiCallUnit { api.requestPasswordReset(PasswordResetRequest(email)) }

    override suspend fun confirmPasswordReset(
        uid: String,
        token: String,
        password: String,
        password2: String,
    ): Result<Unit> =
        apiCallUnit { api.confirmPasswordReset(PasswordResetConfirmRequest(uid, token, password, password2)) }

    override suspend fun getStoredUser(): LoggedUser? = currentUser.first()

    override suspend fun isLoggedIn(): Boolean = getStoredUser() != null

    private suspend fun saveSession(dto: AuthResponseDto): LoggedUser {
        tokenDataStore.saveTokens(dto.access, dto.refresh)
        tokenDataStore.saveUser(dto.userId, dto.username, dto.email, dto.isStaff)
        return LoggedUser(dto.userId, dto.username, dto.email, dto.isStaff)
    }
}
