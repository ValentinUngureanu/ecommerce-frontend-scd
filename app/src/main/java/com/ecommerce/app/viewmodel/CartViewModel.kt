package com.ecommerce.app.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecommerce.app.data.model.CartItem
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.data.repository.CartRepository
import com.ecommerce.app.util.SessionManager
import kotlinx.coroutines.launch

class CartViewModel(
    private val cartRepository: CartRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _cartItems = mutableStateListOf<CartItem>()
    val cartItems: List<CartItem> = _cartItems

    init {
        loadCartFromServer()
    }

    fun loadCartFromServer() {
        val userId = sessionManager.getUserId()
        if (userId == -1L) return

        viewModelScope.launch {
            try {
                val response = cartRepository.getCart(userId)
                if (response.isSuccessful) {
                    _cartItems.clear()
                    response.body()?.let { _cartItems.addAll(it) }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addToCart(product: Product) {
        val userId = sessionManager.getUserId()
        if (userId == -1L) return

        viewModelScope.launch {
            try {
                val response = cartRepository.addToCart(userId, product.id ?: 0L)
                if (response.isSuccessful) {
                    loadCartFromServer()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun removeFromCart(cartItem: CartItem) {
        viewModelScope.launch {
            try {
                val response = cartRepository.removeFromCart(cartItem.id)
                if (response.isSuccessful) {
                    _cartItems.remove(cartItem)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getTotalPrice(): Double {
        return _cartItems.sumOf { it.product.price * it.quantity }
    }
}