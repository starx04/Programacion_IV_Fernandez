package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.OrderStatus
import com.fernandez.shopapp.domain.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** Historial del cliente. La pantalla llama a [refresh] cada vez que se muestra. */
@HiltViewModel
class OrdersViewModel @Inject constructor(repository: OrderRepository) : ViewModel() {

    private val pager = OrdersPager(repository, viewModelScope)
    val state: StateFlow<OrdersUiState> = pager.state

    fun setStatusFilter(status: OrderStatus?) = pager.setStatusFilter(status)
    fun refresh() = pager.refresh()
    fun loadMore() = pager.loadMore()
}
