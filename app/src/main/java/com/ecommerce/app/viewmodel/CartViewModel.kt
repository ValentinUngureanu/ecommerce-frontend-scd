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
import java.time.LocalTime
import java.time.format.DateTimeFormatter

// Model simplu pentru notificările locale
data class NotificationModel(
    val message: String,
    val time: String
)

class CartViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _cartItems = mutableStateListOf<CartItem>()
    val cartItems: List<CartItem> = _cartItems

    var orderHistory by mutableStateOf<List<OrderHistoryItem>>(emptyList())
        private set

    // --- LOGICA PENTRU NOTIFICĂRI ---
    // Folosim mutableStateListOf pentru ca UI-ul să se actualizeze automat
    private val _notifications = mutableStateListOf<NotificationModel>()
    val notifications: List<NotificationModel> = _notifications

    init {
        loadCartFromServer()
    }

    private fun addLocalNotification(message: String) {
        val currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        _notifications.add(0, NotificationModel(message, currentTime)) // Adăugăm la începutul listei
    }

    fun clearNotifications() {
        _notifications.clear()
    }
    // --------------------------------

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
                    // NOTIFICARE: Produs adăugat
                    addLocalNotification("Ai adăugat ${product.name} în coș.")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateQuantity(cartItemId: Long, newQuantity: Int) {
        viewModelScope.launch {
            try {
                val response = cartRepository.updateQuantity(cartItemId, newQuantity)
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
                    addLocalNotification("Ai eliminat ${cartItem.product.name} din coș.")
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
                val response = orderRepository.placeOrder(userId)

                if (response.isSuccessful) {
                    _cartItems.clear()
                    val orderNo = response.body()?.orderNumber ?: "N/A"
                    // NOTIFICARE: Comandă plasată
                    addLocalNotification("Comanda $orderNo a fost plasată cu succes! 🎉")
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