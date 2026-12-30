package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.fernandez.shopapp.domain.model.Cart
import com.fernandez.shopapp.domain.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/** Carrito compartido por toda la app: se crea en la raíz del NavGraph. */
@HiltViewModel
class CartViewModel @Inject constructor() : ViewModel() {

    private val _cart = MutableStateFlow(Cart())
    val cart: StateFlow<Cart> = _cart.asStateFlow()

    fun addItem(product: Product, quantity: Int = 1) = _cart.update { it.add(product, quantity) }

    fun updateQuantity(productId: Int, quantity: Int) = _cart.update { it.updateQuantity(productId, quantity) }

    fun removeItem(productId: Int) = _cart.update { it.remove(productId) }

    fun clearCart() { _cart.value = Cart() }
}
