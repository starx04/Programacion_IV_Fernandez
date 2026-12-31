package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ProductDetailUiState {
    data object Loading : ProductDetailUiState
    data class Success(val product: Product) : ProductDetailUiState
    data class Error(val message: String) : ProductDetailUiState
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: ProductRepository,
) : ViewModel() {

    // Navigation deja aquí los argumentos de la ruta "product/{id}".
    private val productId: Int = checkNotNull(savedState["id"])

    private val _state = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val state: StateFlow<ProductDetailUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.value = ProductDetailUiState.Loading
        viewModelScope.launch {
            _state.value = repository.getProduct(productId).fold(
                onSuccess = { ProductDetailUiState.Success(it) },
                onFailure = { ProductDetailUiState.Error(it.message ?: "No se pudo cargar el producto") },
            )
        }
    }
}
