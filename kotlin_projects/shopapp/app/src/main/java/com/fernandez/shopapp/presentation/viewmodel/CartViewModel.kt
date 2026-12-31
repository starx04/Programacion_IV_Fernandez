package com.fernandez.shopapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fernandez.shopapp.domain.model.Cart
import com.fernandez.shopapp.domain.model.Product
import com.fernandez.shopapp.domain.usecase.CheckoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CheckoutState {
    data object Idle : CheckoutState
    data object Loading : CheckoutState
    data class Success(val orderId: Int) : CheckoutState
    data class Error(val message: String) : CheckoutState
}

/** Carrito compartido por toda la app: se crea en la raíz del NavGraph. */
@HiltViewModel
class CartViewModel @Inject constructor(
    private val checkoutCart: CheckoutUseCase,
) : ViewModel() {

    private val _cart = MutableStateFlow(Cart())
    val cart: StateFlow<Cart> = _cart.asStateFlow()

    private val _checkout = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val checkout: StateFlow<CheckoutState> = _checkout.asStateFlow()

    fun addItem(product: Product, quantity: Int = 1) = edit { it.add(product, quantity) }

    fun updateQuantity(productId: Int, quantity: Int) = edit { it.updateQuantity(productId, quantity) }

    fun removeItem(productId: Int) = edit { it.remove(productId) }

    fun clearCart() = edit { Cart() }

    fun checkout() {
        if (_checkout.value == CheckoutState.Loading) return // evita pedidos duplicados
        _checkout.value = CheckoutState.Loading
        viewModelScope.launch {
            checkoutCart(_cart.value)
                .onSuccess { order ->
                    _cart.value = Cart()
                    _checkout.value = CheckoutState.Success(order.id)
                }
                .onFailure { _checkout.value = CheckoutState.Error(it.message ?: "No se pudo completar el pedido") }
        }
    }

    fun resetCheckout() { _checkout.value = CheckoutState.Idle }

    /** El carrito no se toca mientras se envía el pedido; al editarlo se borra el error anterior. */
    private fun edit(change: (Cart) -> Cart) {
        if (_checkout.value == CheckoutState.Loading) return
        if (_checkout.value is CheckoutState.Error) resetCheckout()
        _cart.update(change)
    }
}
