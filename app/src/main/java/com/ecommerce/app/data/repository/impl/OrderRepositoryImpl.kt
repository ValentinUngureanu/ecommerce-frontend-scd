package com.ecommerce.app.data.repository.impl

import com.ecommerce.app.data.model.OrderHistoryItem
import com.ecommerce.app.data.model.OrderResponse
import com.ecommerce.app.data.network.ApiService
import com.ecommerce.app.data.repository.OrderRepository
import retrofit2.Response

class OrderRepositoryImpl(private val apiService: ApiService) : OrderRepository {
    override suspend fun placeOrder(userId: Long): Response<OrderResponse> {
        return apiService.placeOrder(userId)
    }

    override suspend fun getMyOrders(userId: Long): Response<List<OrderHistoryItem>> {
        return apiService.getMyOrders(userId)
    }
}