package com.fernandez.shopapp.presentation.viewmodel

import com.fernandez.shopapp.domain.model.Order
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.repository.OrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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

/** Listado paginado de pedidos con filtro por estado. Lo comparten el cliente y el administrador. */
class OrdersPager(
    private val repository: OrderRepository,
    private val scope: CoroutineScope,
) {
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
        loadJob = scope.launch { fetchPage(1) }
    }

    fun loadMore() {
        val s = _state.value
        if (s.isLoading || s.isLoadingMore || !s.hasMore) return
        _state.update { it.copy(isLoadingMore = true) }
        loadJob = scope.launch { fetchPage(s.page + 1) }
    }

    fun setLocalStatus(id: Int, status: OrderStatus) = _state.update { s ->
        s.copy(orders = s.orders.map { if (it.id == id) it.copy(status = status) else it })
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
