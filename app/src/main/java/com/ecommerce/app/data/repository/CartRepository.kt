package com.ecommerce.app.data.repository

import com.ecommerce.app.data.model.CartItem
import retrofit2.Response

interface CartRepository {
    suspend fun getCart(userId: Long): Response<List<CartItem>>
    suspend fun addToCart(userId: Long, productId: Long): Response<Map<String, String>>
    suspend fun removeFromCart(cartItemId: Long): Response<Map<String, String>>
    suspend fun updateQuantity(cartItemId: Long, quantity: Int): Response<Map<String, String>>
}