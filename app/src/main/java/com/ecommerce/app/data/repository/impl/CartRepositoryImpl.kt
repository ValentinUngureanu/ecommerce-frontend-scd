package com.ecommerce.app.data.repository.impl

import com.ecommerce.app.data.model.CartItem
import com.ecommerce.app.data.network.ApiService
import com.ecommerce.app.data.repository.CartRepository
import retrofit2.Response

class CartRepositoryImpl(private val apiService: ApiService) : CartRepository {

    override suspend fun getCart(userId: Long): Response<List<CartItem>> {
        return apiService.getCart(userId)
    }

    override suspend fun addToCart(userId: Long, productId: Long): Response<Map<String, String>> {
        val request = mapOf("userId" to userId, "productId" to productId)
        return apiService.addToCart(request)
    }

    override suspend fun removeFromCart(cartItemId: Long): Response<Map<String, String>> {
        return apiService.removeFromCart(cartItemId)
    }

    override suspend fun updateQuantity(
        cartItemId: Long,
        quantity: Int
    ): Response<Map<String, String>> {
        return apiService.updateQuantity(cartItemId, mapOf("quantity" to quantity))
    }
}