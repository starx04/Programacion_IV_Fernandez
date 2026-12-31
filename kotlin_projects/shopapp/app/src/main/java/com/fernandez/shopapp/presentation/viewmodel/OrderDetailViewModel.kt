package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface OrderDetailUiState {
    data object Loading : OrderDetailUiState
    data class Success(
        val order: Order,
        val updating: Boolean = false,
        val updateError: String? = null,
    ) : OrderDetailUiState
    data class Error(val message: String) : OrderDetailUiState
}

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: OrderRepository,
) : ViewModel() {

    private val orderId: Int = checkNotNull(savedState["id"])

    private val _state = MutableStateFlow<OrderDetailUiState>(OrderDetailUiState.Loading)
    val state: StateFlow<OrderDetailUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.value = OrderDetailUiState.Loading
        viewModelScope.launch {
            _state.value = repository.getOrder(orderId).fold(
                onSuccess = { OrderDetailUiState.Success(it) },
                onFailure = { OrderDetailUiState.Error(it.message ?: "No se pudo cargar el pedido") },
            )
        }
    }

    /** Solo lo usa el administrador; el backend rechaza el cambio si la cuenta no es staff. */
    fun changeStatus(status: OrderStatus) {
        val current = _state.value as? OrderDetailUiState.Success ?: return
        if (current.updating) return
        _state.value = current.copy(updating = true, updateError = null)
        viewModelScope.launch {
            _state.value = repository.updateStatus(orderId, status).fold(
                onSuccess = { OrderDetailUiState.Success(it) },
                onFailure = { current.copy(updateError = it.message ?: "No se pudo cambiar el estado") },
            )
        }
    }
}
