package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.data.remote.ApiError
import com.fernandez.shopapp.domain.model.LoggedUser
import com.fernandez.shopapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado de los formularios de login y registro. */
sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val user: LoggedUser) : AuthUiState

    /** [fieldErrors]: errores bajo cada campo (validación local o del backend). */
    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
    ) : AuthUiState
}

/** Sesión del usuario: compartido por toda la app desde la raíz del NavGraph. */
sealed interface SessionState {
    data object Checking : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val user: LoggedUser) : SessionState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    /**
     * Se alimenta del DataStore: arranca en Checking mientras se lee la sesión guardada y cambia
     * solo si alguien la borra (logout o refresh token vencido en el Authenticator).
     */
    val session: StateFlow<SessionState> = repository.currentUser
        .map { user -> if (user != null) SessionState.LoggedIn(user) else SessionState.LoggedOut }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Checking)

    val currentUser: StateFlow<LoggedUser?> = session
        .map { (it as? SessionState.LoggedIn)?.user }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun login(username: String, password: String) {
        val errors = AuthValidation.validateLogin(username, password)
        if (errors.isNotEmpty()) {
            _uiState.value = AuthUiState.Error(errors.values.first(), errors)
            return
        }
        submit { repository.login(username, password) }
    }

    fun register(username: String, email: String, password: String, password2: String) {
        val errors = AuthValidation.validateRegister(username, email, password, password2)
        if (errors.isNotEmpty()) {
            _uiState.value = AuthUiState.Error("Revisa los campos marcados", errors)
            return
        }
        submit { repository.register(username, email, password, password2) }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState.Idle
        }
    }

    /** Limpia el error al editar un campo o al cambiar de pantalla. */
    fun clearError() {
        if (_uiState.value is AuthUiState.Error) _uiState.value = AuthUiState.Idle
    }

    private fun submit(action: suspend () -> Result<LoggedUser>) {
        if (_uiState.value == AuthUiState.Loading) return // evita doble envío
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            _uiState.value = action().fold(
                onSuccess = { AuthUiState.Success(it) },
                onFailure = { it.toUiError() },
            )
        }
    }

    private fun Throwable.toUiError(): AuthUiState.Error {
        val apiError = this as? ApiError
            ?: return AuthUiState.Error(message ?: "Ocurrió un error inesperado")
        // ShopAPI responde 401 en login cuando usuario o contraseña no coinciden.
        val message = if (apiError.status == 401) "Usuario o contraseña incorrectos" else apiError.message
        return AuthUiState.Error(
            message = message,
            fieldErrors = apiError.fieldErrors.mapValues { (_, msgs) -> msgs.first() },
        )
    }
}
