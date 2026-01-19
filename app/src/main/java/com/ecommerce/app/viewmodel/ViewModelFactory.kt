package com.ecommerce.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ecommerce.app.data.repository.AuthRepository
import com.ecommerce.app.data.repository.CartRepository
import com.ecommerce.app.data.repository.OrderRepository
import com.ecommerce.app.data.repository.ProductRepository
import com.ecommerce.app.util.SessionManager




class ViewModelFactory(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ProductViewModel::class.java) -> {
                ProductViewModel(productRepository) as T
            }
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(authRepository, sessionManager) as T
            }
            // --- ADAUGĂ ACEASTĂ RAMURĂ ---
            modelClass.isAssignableFrom(CartViewModel::class.java) -> {
                CartViewModel( cartRepository, orderRepository, sessionManager ) as T
            }
            // -----------------------------
            else -> throw IllegalArgumentException("Clasă ViewModel necunoscută: ${modelClass.name}")
        }
    }
}