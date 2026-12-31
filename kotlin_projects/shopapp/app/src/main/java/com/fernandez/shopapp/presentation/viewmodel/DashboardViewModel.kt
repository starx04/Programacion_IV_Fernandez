package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.DashboardStats
import com.fernandez.shopapp.domain.model.ProductFilters
import com.fernandez.shopapp.domain.model.dashboardStats
import com.fernandez.shopapp.domain.repository.CategoryRepository
import com.fernandez.shopapp.domain.repository.OrderRepository
import com.fernandez.shopapp.domain.repository.ProductRepository
import com.fernandez.shopapp.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

data class DashboardUiState(
    val stats: DashboardStats? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val updatedAt: LocalTime? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val products: ProductRepository,
    private val categories: CategoryRepository,
    private val orders: OrderRepository,
    private val users: UserRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    /** Las cinco consultas van en paralelo: se espera lo que tarde la más lenta. */
    fun load() {
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            val productStats = async { products.getStats() }
            val categoryStats = async { categories.getStats() }
            val orderStats = async { orders.getStats() }
            val userStats = async { users.getStats() }
            val leastStocked = async {
                products.getProducts(ProductFilters(isActive = true, ordering = "stock", pageSize = 5))
            }
            // Result guarda el error sin lanzarlo, así una falla no cancela a las demás consultas.
            val result = runCatching {
                dashboardStats(
                    products = productStats.await().getOrThrow(),
                    categories = categoryStats.await().getOrThrow(),
                    orders = orderStats.await().getOrThrow(),
                    users = userStats.await().getOrThrow(),
                    leastStocked = leastStocked.await().getOrThrow().first,
                )
            }
            _state.update { s ->
                result.fold(
                    onSuccess = { DashboardUiState(it, isLoading = false, updatedAt = LocalTime.now()) },
                    onFailure = { s.copy(isLoading = false, error = it.message ?: "No se pudo cargar el panel") },
                )
            }
        }
    }
}
