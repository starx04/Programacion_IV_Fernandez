package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Los dos pasos para recuperar la contraseña. Cada pantalla usa su propia instancia. */
@HiltViewModel
class PasswordResetViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<FormState>(FormState.Idle)
    val state: StateFlow<FormState> = _state.asStateFlow()

    fun requestReset(email: String) = submit { repository.requestPasswordReset(email.trim()) }

    fun confirmReset(uid: String, token: String, password: String, password2: String) =
        submit { repository.confirmPasswordReset(uid.trim(), token.trim(), password, password2) }

    fun clearError() { if (_state.value is FormState.Error) _state.value = FormState.Idle }

    private fun submit(call: suspend () -> Result<Unit>) {
        if (_state.value == FormState.Saving) return
        _state.value = FormState.Saving
        viewModelScope.launch {
            _state.value = call().fold(
                onSuccess = { FormState.Saved },
                onFailure = { FormState.Error(it.message ?: "No se pudo completar la solicitud") },
            )
        }
    }
}
