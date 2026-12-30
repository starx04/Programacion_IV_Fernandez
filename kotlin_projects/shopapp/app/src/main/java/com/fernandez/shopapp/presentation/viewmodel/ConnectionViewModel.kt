package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.ConnectionStatus
import com.fernandez.shopapp.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Prueba de conexión del inicio provisional: pide las categorías una vez.
 * Al vivir en un ViewModel no se repite al rotar la pantalla.
 */
@HiltViewModel
class ConnectionViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _status = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Connecting)
    val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    init { check() }

    fun check() {
        _status.value = ConnectionStatus.Connecting
        viewModelScope.launch {
            _status.value = categoryRepository.getCategories().fold(
                onSuccess = { ConnectionStatus.Connected(it) },
                onFailure = { ConnectionStatus.Failed(it.message ?: "Error desconocido") },
            )
        }
    }
}
