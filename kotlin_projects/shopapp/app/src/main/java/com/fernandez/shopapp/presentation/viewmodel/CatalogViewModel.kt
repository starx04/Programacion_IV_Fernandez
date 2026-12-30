package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.ProductFilters
import com.fernandez.shopapp.domain.repository.CategoryRepository
import com.fernandez.shopapp.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val PAGE_SIZE = 12
private const val SEARCH_DEBOUNCE_MS = 400L

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val total: Int = 0,
    val search: String = "",
    val selectedCategory: Int? = null,
    val ordering: String = "",
    /** Última página cargada; 0 si todavía no hay ninguna. */
    val page: Int = 0,
) {
    val hasMore: Boolean get() = products.size < total
}

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    // Un solo trabajo a la vez: al cambiar un filtro se cancela la carga anterior y así una
    // respuesta lenta no pisa los resultados nuevos.
    private var loadJob: Job? = null

    init { refresh() }

    /** Espera a que el usuario deje de escribir antes de consultar. */
    fun setSearch(query: String) {
        _state.update { it.copy(search = query) }
        reload(delayMs = SEARCH_DEBOUNCE_MS)
    }

    fun setCategory(id: Int?) {
        _state.update { it.copy(selectedCategory = id) }
        reload()
    }

    fun setOrdering(ordering: String) {
        _state.update { it.copy(ordering = ordering) }
        reload()
    }

    fun refresh() {
        if (_state.value.categories.isEmpty()) loadCategories()
        reload()
    }

    fun loadMore() {
        val current = _state.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore) return
        _state.update { it.copy(isLoadingMore = true) }
        loadJob = viewModelScope.launch { fetchPage(current.page + 1) }
    }

    private fun reload(delayMs: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMs)
            _state.update { it.copy(isLoading = true, isLoadingMore = false, error = null) }
            fetchPage(1)
        }
    }

    private suspend fun fetchPage(page: Int) {
        val s = _state.value
        val filters = ProductFilters(
            search = s.search.trim().ifEmpty { null },
            category = s.selectedCategory,
            ordering = s.ordering.ifEmpty { null },
            isActive = true,
            page = page,
            pageSize = PAGE_SIZE,
        )
        productRepository.getProducts(filters)
            .onSuccess { (products, total) ->
                _state.update {
                    it.copy(
                        // distinctBy: si se crea un producto entre dos páginas, uno puede repetirse
                        // y la grilla exige claves únicas.
                        products = if (page == 1) products else (it.products + products).distinctBy(Product::id),
                        // Una página vacía significa que no hay más, aunque el total diga otra cosa.
                        total = if (products.isEmpty() && page > 1) it.products.size else total,
                        page = page,
                        isLoading = false,
                        isLoadingMore = false,
                        error = null,
                    )
                }
            }
            .onFailure { e ->
                _state.update {
                    it.copy(isLoading = false, isLoadingMore = false, error = e.message ?: "Error al cargar productos")
                }
            }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            categoryRepository.getCategories().onSuccess { list ->
                _state.update { it.copy(categories = list.filter(Category::isActive)) }
            }
        }
    }
}
