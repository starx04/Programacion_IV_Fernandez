package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrdersUiState(
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val total: Int = 0,
    /** null = todos los estados. */
    val statusFilter: OrderStatus? = null,
    val page: Int = 0,
) {
    val hasMore: Boolean get() = orders.size < total
}

/** Historial del cliente. La pantalla llama a [refresh] cada vez que se muestra. */
@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val repository: OrderRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersUiState())
    val state: StateFlow<OrdersUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    fun setStatusFilter(status: OrderStatus?) {
        if (status == _state.value.statusFilter) return
        _state.update { it.copy(statusFilter = status, orders = emptyList(), total = 0) }
        refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true, isLoadingMore = false, error = null) }
        loadJob = viewModelScope.launch { fetchPage(1) }
    }

    fun loadMore() {
        val s = _state.value
        if (s.isLoading || s.isLoadingMore || !s.hasMore) return
        _state.update { it.copy(isLoadingMore = true) }
        loadJob = viewModelScope.launch { fetchPage(s.page + 1) }
    }

    private suspend fun fetchPage(page: Int) {
        repository.getOrders(page, _state.value.statusFilter)
            .onSuccess { (orders, total) ->
                _state.update {
                    it.copy(
                        orders = if (page == 1) orders else (it.orders + orders).distinctBy(Order::id),
                        total = if (orders.isEmpty() && page > 1) it.orders.size else total,
                        page = page,
                        isLoading = false,
                        isLoadingMore = false,
                        error = null,
                    )
                }
            }
            .onFailure { e ->
                _state.update {
                    it.copy(isLoading = false, isLoadingMore = false, error = e.message ?: "Error al cargar pedidos")
                }
            }
    }
}
