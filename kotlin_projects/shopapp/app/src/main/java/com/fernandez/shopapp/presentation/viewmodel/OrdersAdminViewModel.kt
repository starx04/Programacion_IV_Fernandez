package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Pedidos de todos los clientes: el backend los devuelve completos a las cuentas staff. */
@HiltViewModel
class OrdersAdminViewModel @Inject constructor(
    private val repository: OrderRepository,
) : ViewModel() {

    private val pager = OrdersPager(repository, viewModelScope)
    val state: StateFlow<OrdersUiState> = pager.state

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun setStatusFilter(status: OrderStatus?) = pager.setStatusFilter(status)
    fun refresh() = pager.refresh()
    fun loadMore() = pager.loadMore()

    /** Cambio optimista: se ve al instante y se revierte si el servidor lo rechaza. */
    fun changeStatus(id: Int, status: OrderStatus) {
        val previous = state.value.orders.find { it.id == id }?.status ?: return
        pager.setLocalStatus(id, status)
        viewModelScope.launch {
            repository.updateStatus(id, status)
                .onSuccess { _message.value = "Pedido #$id: ${status.label.lowercase()}" }
                .onFailure { e ->
                    pager.setLocalStatus(id, previous)
                    _message.value = e.message ?: "No se pudo cambiar el estado"
                }
        }
    }

    fun messageShown() { _message.value = null }
}
