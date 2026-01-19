package com.ecommerce.app.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecommerce.app.data.model.CartItem
import com.ecommerce.app.data.model.OrderHistoryItem
import com.ecommerce.app.data.model.Product
import com.ecommerce.app.data.repository.CartRepository
import com.ecommerce.app.data.repository.OrderRepository
import com.ecommerce.app.util.SessionManager
import kotlinx.coroutines.launch

class CartViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _cartItems = mutableStateListOf<CartItem>()
    val cartItems: List<CartItem> = _cartItems
    var orderHistory by mutableStateOf<List<OrderHistoryItem>>(emptyList())
        private set

    init {
        loadCartFromServer()
    }
    fun loadOrderHistory() {
        val userId = sessionManager.getUserId()
        if (userId == -1L) return

        viewModelScope.launch {
            try {
                val response = orderRepository.getMyOrders(userId)
                if (response.isSuccessful) {
                    orderHistory = response.body() ?: emptyList()
                } else {
                    Log.e("OrderHistory", "Eroare la server: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e("OrderHistory", "Eroare rețea: ${e.message}")
            }
        }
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
    fun updateQuantity(cartItemId: Long, newQuantity: Int) {
        viewModelScope.launch {
            try {
                // Presupunem că ai adăugat această metodă în CartRepository
                val response = cartRepository.updateQuantity(cartItemId, newQuantity)
                if (response.isSuccessful) {
                    // Reîncărcăm datele pentru a vedea noua cantitate și prețul total actualizat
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
    fun checkout(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val userId = sessionManager.getUserId()
        if (userId == -1L) return

        viewModelScope.launch {
            try {
                // Folosim orderRepository pentru a plasa comanda în baza de date MySQL
                val response = orderRepository.placeOrder(userId)

                if (response.isSuccessful) {
                    _cartItems.clear() // Golește lista din interfață (Android)
                    val orderNo = response.body()?.orderNumber ?: "N/A"
                    onSuccess(orderNo)
                } else {
                    onError("Eroare server: ${response.code()}")
                }
            } catch (e: Exception) {
                onError("Eroare rețea: ${e.message}")
            }
        }
    }

}