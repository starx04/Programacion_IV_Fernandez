package com.fernandez.shopapp.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.data.local.ImageReader
import com.fernandez.shopapp.domain.model.Category
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.model.ProductFilters
import com.fernandez.shopapp.domain.model.ProductPayload
import com.fernandez.shopapp.domain.repository.CategoryRepository
import com.fernandez.shopapp.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val ADMIN_PAGE_SIZE = 50

enum class ProductStockFilter(val label: String, val matches: (Product) -> Boolean) {
    ALL("Todos", { true }),
    IN_STOCK("Con stock", { it.stock > 0 }),
    OUT_OF_STOCK("Sin stock", { it.stock == 0 }),
    ACTIVE("Activos", { it.isActive }),
    INACTIVE("Inactivos", { !it.isActive }),
}

data class ProductsAdminUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val search: String = "",
    val stockFilter: ProductStockFilter = ProductStockFilter.ALL,
    val form: FormState = FormState.Idle,
    val restock: FormState = FormState.Idle,
    val imageUpload: FormState = FormState.Idle,
    val message: String? = null,
) {
    val filtered: List<Product>
        get() = products.filter { stockFilter.matches(it) && it.name.contains(search.trim(), ignoreCase = true) }
}

@HiltViewModel
class ProductsAdminViewModel @Inject constructor(
    private val repository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val imageReader: ImageReader,
) : ViewModel() {

    private val _state = MutableStateFlow(ProductsAdminUiState())
    val state: StateFlow<ProductsAdminUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init { load() }

    fun load() {
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            launch {
                categoryRepository.getCategories().onSuccess { list -> _state.update { it.copy(categories = list) } }
            }
            loadAllProducts()
                .onSuccess { list -> _state.update { it.copy(products = list, isLoading = false) } }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "Error al cargar productos") }
                }
        }
    }

    /** La búsqueda y los filtros son locales, así que se traen todas las páginas. */
    private suspend fun loadAllProducts(): Result<List<Product>> {
        val all = mutableListOf<Product>()
        var page = 1
        while (true) {
            val (items, total) = repository.getProducts(ProductFilters(page = page, pageSize = ADMIN_PAGE_SIZE))
                .getOrElse { return Result.failure(it) }
            all += items
            if (items.isEmpty() || all.size >= total) return Result.success(all.distinctBy(Product::id))
            page++
        }
    }

    fun setSearch(query: String) = _state.update { it.copy(search = query) }

    fun setStockFilter(filter: ProductStockFilter) = _state.update { it.copy(stockFilter = filter) }

    /** Cambio optimista: se ve al instante y se revierte si el servidor lo rechaza. */
    fun setActive(id: Int, active: Boolean) {
        replace(id) { it.copy(isActive = active) }
        viewModelScope.launch {
            repository.setActive(id, active).onFailure { e ->
                replace(id) { it.copy(isActive = !active) }
                _state.update { it.copy(message = e.message ?: "No se pudo cambiar el estado") }
            }
        }
    }

    /** Crea el producto, o lo edita si [id] no es null. */
    fun save(id: Int?, payload: ProductPayload) {
        if (_state.value.form == FormState.Saving) return
        _state.update { it.copy(form = FormState.Saving) }
        viewModelScope.launch {
            val result = if (id == null) repository.createProduct(payload) else repository.updateProduct(id, payload)
            result
                .onSuccess { saved ->
                    _state.update { s ->
                        s.copy(
                            products = if (id == null) listOf(saved) + s.products
                            else s.products.map { if (it.id == id) saved else it },
                            form = FormState.Saved,
                            message = if (id == null) "Producto creado" else "Producto actualizado",
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(form = FormState.Error(e.message ?: "No se pudo guardar")) } }
        }
    }

    fun restock(id: Int, quantity: Int) {
        if (_state.value.restock == FormState.Saving) return
        _state.update { it.copy(restock = FormState.Saving) }
        viewModelScope.launch {
            repository.restock(id, quantity)
                .onSuccess { stock ->
                    replace(id) { it.copy(stock = stock, inStock = stock > 0) }
                    _state.update { it.copy(restock = FormState.Saved, message = "Stock actualizado: $stock unidades") }
                }
                .onFailure { e ->
                    _state.update { it.copy(restock = FormState.Error(e.message ?: "No se pudo actualizar el stock")) }
                }
        }
    }

    fun uploadImage(id: Int, uri: Uri) {
        if (_state.value.imageUpload == FormState.Saving) return
        _state.update { it.copy(imageUpload = FormState.Saving) }
        viewModelScope.launch {
            val image = imageReader.read(uri).getOrElse { return@launch uploadFailed(it) }
            repository.uploadImage(id, image)
                .onSuccess { saved ->
                    replace(id) { saved }
                    _state.update { it.copy(imageUpload = FormState.Saved) }
                }
                .onFailure(::uploadFailed)
        }
    }

    private fun uploadFailed(e: Throwable) =
        _state.update { it.copy(imageUpload = FormState.Error(e.message ?: "No se pudo subir la foto")) }

    fun delete(id: Int) {
        viewModelScope.launch {
            repository.deleteProduct(id)
                .onSuccess {
                    _state.update { s -> s.copy(products = s.products.filter { it.id != id }, message = "Producto eliminado") }
                }
                .onFailure { e -> _state.update { it.copy(message = e.message ?: "No se pudo eliminar") } }
        }
    }

    fun resetForms() = _state.update {
        it.copy(form = FormState.Idle, restock = FormState.Idle, imageUpload = FormState.Idle)
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    private fun replace(id: Int, change: (Product) -> Product) = _state.update { s ->
        s.copy(products = s.products.map { if (it.id == id) change(it) else it })
    }
}
