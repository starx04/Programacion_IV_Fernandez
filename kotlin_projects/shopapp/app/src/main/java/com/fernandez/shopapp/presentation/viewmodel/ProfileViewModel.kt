package com.fernandez.shopapp.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.data.local.ImageReader
import com.fernandez.shopapp.domain.model.User
import com.fernandez.shopapp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val profile: User? = null,
    val error: String? = null,
    val upload: FormState = FormState.Idle,
)

/** Datos del perfil que no guarda la sesión: nombre, pedidos y avatar. */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: UserRepository,
    private val imageReader: ImageReader,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(error = null) }
        viewModelScope.launch {
            repository.getProfile()
                .onSuccess { user -> _state.update { it.copy(profile = user) } }
                .onFailure { e -> _state.update { it.copy(error = e.message ?: "No se pudo cargar el perfil") } }
        }
    }

    fun uploadAvatar(uri: Uri) {
        if (_state.value.upload == FormState.Saving) return
        _state.update { it.copy(upload = FormState.Saving) }
        viewModelScope.launch {
            val image = imageReader.read(uri).getOrElse { return@launch uploadFailed(it) }
            repository.uploadAvatar(image)
                .onSuccess { user -> _state.update { it.copy(profile = user, upload = FormState.Saved) } }
                .onFailure(::uploadFailed)
        }
    }

    private fun uploadFailed(e: Throwable) =
        _state.update { it.copy(upload = FormState.Error(e.message ?: "No se pudo subir la foto")) }
}
