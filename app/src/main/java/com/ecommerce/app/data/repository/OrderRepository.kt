package com.ecommerce.app.data.repository

import com.ecommerce.app.data.model.OrderHistoryItem
import com.ecommerce.app.data.model.OrderResponse
import retrofit2.Response

interface OrderRepository {
    suspend fun placeOrder(userId: Long): Response<OrderResponse>
    suspend fun getMyOrders(userId: Long): Response<List<OrderHistoryItem>>
}